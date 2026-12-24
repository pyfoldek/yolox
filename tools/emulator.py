#!/usr/bin/env python3
"""Проход по приложению на эмуляторе с настоящим сервером Matrix (Synapse в Docker на той же машине).

Снимки складываются в screens/, итог в screens/result.txt. Учётные записи живут только внутри задания.
"""
import json
import pathlib
import re
import secrets
import subprocess
import sys
import time
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET

APP = 'org.pyfold.yolox'
API = 'http://127.0.0.1:8008'
OUT = pathlib.Path('screens')
OUT.mkdir(exist_ok=True)
results = []


def sh(*args, check=False):
    return subprocess.run(args, capture_output=True, text=True, check=check, timeout=90).stdout


def adb(*args):
    return sh('adb', 'shell', *args)


# --- сервер
def api(method, path, token=None, body=None):
    request = urllib.request.Request(API + path, method=method, data=None if body is None else json.dumps(body).encode())
    request.add_header('Content-Type', 'application/json')
    if token:
        request.add_header('Authorization', f'Bearer {token}')
    with urllib.request.urlopen(request, timeout=30) as response:
        return json.load(response)


def q(value):
    return urllib.parse.quote(value, safe='')


class User:
    def __init__(self, login, name):
        self.login, self.password = login, secrets.token_hex(8)
        sh('docker', 'exec', 'synapse', 'register_new_matrix_user', '-u', login, '-p', self.password, '--no-admin',
           '-c', '/data/homeserver.yaml', 'http://localhost:8008', check=True)
        answer = api('POST', '/_matrix/client/v3/login', body={
            'type': 'm.login.password', 'identifier': {'type': 'm.id.user', 'user': login}, 'password': self.password})
        self.id, self.token = answer['user_id'], answer['access_token']
        api('PUT', f'/_matrix/client/v3/profile/{q(self.id)}/displayname', self.token, {'displayname': name})

    def room(self, *others, name=None, texts=()):
        body = {'preset': 'trusted_private_chat', 'invite': [u.id for u in others], 'is_direct': name is None}
        if name:
            body['name'] = name
        room = api('POST', '/_matrix/client/v3/createRoom', self.token, body)['room_id']
        for user in others:
            api('POST', f'/_matrix/client/v3/join/{q(room)}', user.token, {})
            if name is None:
                api('PUT', f'/_matrix/client/v3/user/{q(user.id)}/account_data/m.direct', user.token,
                    {self.id: [room]})
        for text in texts:
            self.say(room, text)
        return room

    def say(self, room, text):
        return api('PUT', f'/_matrix/client/v3/rooms/{q(room)}/send/m.room.message/{secrets.token_hex(6)}', self.token,
                   {'msgtype': 'm.text', 'body': text})['event_id']

    def relations(self, room, event):
        return api('GET', f'/_matrix/client/v1/rooms/{q(room)}/relations/{q(event)}', self.token)['chunk']


def receipts(user, event):
    """Виды отметок о прочтении [event], которые сервер получил от [user]. Прямо из базы: приватные другим не видны."""
    code = ('import sqlite3,json;c=sqlite3.connect("/data/homeserver.db");'
            f'print(json.dumps([r[0] for r in c.execute("select receipt_type from receipts_linearized where user_id=? and event_id=?",("{user.id}","{event}"))]))')
    return json.loads(sh('docker', 'exec', 'synapse', 'python', '-c', code, check=True))


def wait_receipt(user, event, kind):
    for _ in range(15):
        found = receipts(user, event)
        if kind in found:
            return found
        time.sleep(2)
    raise AssertionError(f'ждали {kind}, на сервере: {receipts(user, event)}')


# --- экран
def nodes():
    for _ in range(4):
        adb('uiautomator', 'dump', '/sdcard/ui.xml')
        text = adb('cat', '/sdcard/ui.xml')
        try:
            return list(ET.fromstring(text[text.index('<?xml'):]).iter('node'))
        except (ValueError, ET.ParseError):
            time.sleep(1)
    return []


def matches(node, text=None, tag=None):
    if tag:
        return node.get('resource-id', '').endswith(tag)
    return any(re.search(text, node.get(key) or '') for key in ('text', 'content-desc'))


def find(text=None, tag=None):
    return next((n for n in nodes() if matches(n, text, tag)), None)


def wait(text=None, tag=None, seconds=30):
    end = time.time() + seconds
    while time.time() < end:
        node = find(text, tag)
        if node is not None:
            return node
        time.sleep(0.7)
    raise AssertionError(f'нет на экране: {text or tag}')


def center(node):
    a, b, c, d = map(int, re.findall(r'\d+', node.get('bounds')))
    return (a + c) // 2, (b + d) // 2


def tap(text=None, tag=None, seconds=30, long=False):
    x, y = center(wait(text, tag, seconds))
    if long:
        adb('input', 'swipe', *map(str, (x, y, x, y, 900)))
    else:
        adb('input', 'tap', str(x), str(y))
    time.sleep(0.8)


def scroll_to(text, tries=9):
    for _ in range(tries):
        node = find(text)
        if node is not None and center(node)[1] < 2150:
            return node
        adb('input', 'swipe', '540', '1700', '540', '900', '400')
        time.sleep(0.5)
    raise AssertionError(f'не долистал до: {text}')


def back():
    adb('input', 'keyevent', 'BACK')
    time.sleep(0.8)


def close_warning():
    """На эмуляторе нет доставщика уведомлений, приложение честно об этом предупреждает."""
    if find('Не показывать больше') is not None:
        tap('Не показывать больше')
        tap(tag='dialog-positive')


def shot(name):
    time.sleep(1)
    (OUT / f'{name}.png').write_bytes(subprocess.run(['adb', 'exec-out', 'screencap', '-p'], capture_output=True, timeout=60).stdout)


def stacks(name):
    """Стеки всех потоков приложения: по ним видно, где оно зависло."""
    pid = adb('pidof', APP).strip()
    if not pid:
        return
    sh('adb', 'root')
    sh('adb', 'wait-for-device')
    adb('kill', '-3', pid)
    time.sleep(4)
    (OUT / f'{name}-stacks.txt').write_text(adb('cat $(ls -t /data/anr/* | head -1)'))


def step(title):
    def run(function):
        try:
            function()
            results.append((True, title, ''))
        except Exception as error:  # noqa: BLE001 — остальные проверки должны пройти
            results.append((False, title, f'{type(error).__name__}: {error}'))
            index = len(results)
            shot(f'fail-{index}')
            if index <= 2:
                stacks(f'fail-{index}')
            (OUT / f'fail-{index}.txt').write_text('\n'.join(
                f"{n.get('resource-id')} | {n.get('text')} | {n.get('content-desc')} | {n.get('bounds')}" for n in nodes()))
        print(results[-1], flush=True)
    return run


def home():
    for _ in range(6):
        if find('Поиск чатов') is not None:
            return
        back()
    adb('monkey', '-p', APP, '-c', 'android.intent.category.LAUNCHER', '1')
    wait('Поиск чатов')


alice, bob, carol = User('alice', 'Алиса'), User('bob', 'Борис'), User('carol', 'Вера')
dm = bob.room(alice, texts=['Привет! Как тебе новый клиент?', 'Списки крупные, углы круглые', 'Напиши, как поставишь'])
secret = carol.room(alice, texts=['Сюрприз для Бориса обсуждаем тут'])
bob.room(alice, carol, name='Поездка на море', texts=['Билеты взял на пятницу', 'Кто берёт палатку?'])
carol.room(alice, bob, name='Книжный клуб', texts=['В этот раз читаем «Пикник на обочине»'])
api('POST', '/_matrix/client/v3/logout', alice.token, {})

apk = next(pathlib.Path('apk').glob('*x86_64.apk'))
print(sh('adb', 'install', '-r', '-g', str(apk)))
adb('cmd', 'locale', 'set-app-locales', APP, '--locales', 'ru')
adb('cmd', 'uimode', 'night', 'yes')
sh('adb', 'logcat', '-c')
adb('monkey', '-p', APP, '-c', 'android.intent.category.LAUNCHER', '1')


@step('Приложение запускается')
def _():
    wait(tag='onboarding-sign_in', seconds=90)
    shot('01-start')


@step('Вход на свой сервер')
def _():
    tap(tag='onboarding-sign_in')
    field = wait(tag='change_server-server')
    adb('input', 'tap', *map(str, center(field)))
    adb('input', 'keyevent', 'KEYCODE_MOVE_END')
    adb('input', 'keyevent', *['KEYCODE_DEL'] * 40)
    adb('input', 'text', 'http://10.0.2.2:8008')
    tap(tag='login-continue')
    tap(tag='login-email_username', seconds=60)
    adb('input', 'text', 'alice')
    tap(tag='login-password')
    adb('input', 'text', alice.password)
    back()  # клавиатура закрывает кнопку
    shot('02-login')
    tap(tag='login-continue')
    end = time.time() + 120
    while time.time() < end:
        close_warning()
        if find('^Борис$') is not None:
            return
        # Предложения первого запуска
        for text in (r'^Не сейчас$', r'^Not now$', r'^Пропустить$', r'^OK$'):
            node = find(text)
            if node is not None:
                adb('input', 'tap', *map(str, center(node)))
        time.sleep(1.5)
    raise AssertionError('список чатов не появился')


@step('Список чатов')
def _():
    wait('Поездка на море')
    if find('Сделайте резервную копию') is not None:
        tap('^Закрыть$')
    wait('Книжный клуб')
    shot('03-chats')


@step('Невидимка: отметка о прочтении не уходит')
def _():
    tap('невидимки')
    last = bob.say(dm, 'Это сообщение прочитают тайно')
    wait('прочитают тайно', seconds=40)
    tap('^Борис$')
    wait(tag='timeline')
    wait('прочитают тайно')
    found = wait_receipt(alice, last, 'm.read.private')
    shot('04-chat')
    assert 'm.read' not in found, 'сервер получил публичную отметку о прочтении'
    home()


@step('Без невидимки уходит обычная отметка')
def _():
    tap('невидимки')
    last = bob.say(dm, 'А это прочитают открыто')
    wait('прочитают открыто', seconds=40)
    tap('^Борис$')
    wait('прочитают открыто')
    wait_receipt(alice, last, 'm.read')
    home()


@step('Реакция двойным нажатием')
def _():
    event = bob.say(dm, 'Нажми дважды')
    tap('^Борис$')
    x, y = center(wait('Нажми дважды'))
    subprocess.run(['adb', 'shell', f'input tap {x} {y} & sleep 0.12; input tap {x} {y}; wait'], timeout=30)
    for _ in range(10):
        if any(e['type'] == 'm.reaction' and e['sender'] == alice.id for e in bob.relations(dm, event)):
            shot('05-reaction')
            home()
            return
        time.sleep(1.5)
    raise AssertionError('реакция не пришла на сервер')


@step('Скрытый чат пропадает из списка')
def _():
    tap('^Вера$', long=True)
    tap('Скрыть чат')
    shot('06-hide')
    back()
    time.sleep(1)
    assert find('^Вера$') is None, 'чат остался в списке'
    # На эмуляторе нет блокировки экрана, поэтому подтверждение не спрашивают
    x, y = min((center(n) for n in nodes() if matches(n, '^Чаты$')), key=lambda point: point[1])
    adb('input', 'swipe', *map(str, (x, y, x, y, 900)))
    wait('^Вера$', seconds=10)
    adb('input', 'keyevent', 'HOME')
    time.sleep(3)
    adb('monkey', '-p', APP, '-c', 'android.intent.category.LAUNCHER', '1')
    wait('Поездка на море')
    assert find('^Вера$') is None, 'после сворачивания чат снова виден'


@step('Настройки')
def _():
    tap('^Настройки$')
    wait('YoloX: вид')
    shot('07-settings')
    tap('YoloX: вид')
    wait('Внешний вид')
    shot('08-yolox')
    for index, name in enumerate(('Приватность', 'Показывать удалённые', 'Подключение')):
        scroll_to(name)
        shot(f'09-yolox-{index + 1}')


@step('Удалённое сообщение остаётся на экране')
def _():
    scroll_to('Показывать удалённые')
    tap('Показывать удалённые')
    home()
    event = bob.say(dm, 'Сейчас я это удалю')
    tap('^Борис$')
    wait('Сейчас я это удалю')
    time.sleep(2)
    api('PUT', f'/_matrix/client/v3/rooms/{q(dm)}/redact/{q(event)}/{secrets.token_hex(6)}', bob.token, {})
    wait('Удалено: Сейчас я это удалю')
    shot('10-deleted')
    # Выход из чата не должен его стереть
    home()
    tap('^Борис$')
    wait('Удалено: Сейчас я это удалю')
    home()


@step('Цвет и фон')
def _():
    tap('^Настройки$')
    tap('YoloX: вид')
    tap('^Фиолетовый$')
    scroll_to('^Волны$')
    tap('^Волны$')
    shot('11-violet')
    home()
    shot('12-chats-violet')
    tap('^Борис$')
    wait(tag='timeline')
    shot('13-chat-violet')
    home()
    adb('cmd', 'uimode', 'night', 'no')
    time.sleep(2)
    shot('14-chats-light')
    adb('cmd', 'uimode', 'night', 'yes')


@step('Маскировка под «Заметки»')
def _():
    tap('^Настройки$')
    tap('YoloX: вид')
    scroll_to('^Заметки$')
    tap('^Заметки$')
    time.sleep(3)
    answer = adb('cmd', 'package', 'query-activities', '--brief', '-a', 'android.intent.action.MAIN', '-c', 'android.intent.category.LAUNCHER')
    mine = [line.strip() for line in answer.splitlines() if APP in line]
    assert mine == [f'{APP}/io.element.android.x.launcher.Notes'], f'в лаунчере: {mine}'
    adb('input', 'keyevent', 'HOME')
    adb('monkey', '-p', APP, '-c', 'android.intent.category.LAUNCHER', '1')
    wait('Поездка на море|Не показывать больше', seconds=40)
    close_warning()
    wait('Поездка на море')
    assert 'launcher.Notes' in adb('dumpsys', 'activity', 'activities'), 'запущен не псевдоним «Заметки»'


@step('Приложение не падало')
def _():
    log = sh('adb', 'logcat', '-d', '-b', 'crash')
    (OUT / 'crash.txt').write_text(log)
    assert APP not in log, 'есть падения, см. crash.txt'


(OUT / 'logcat.txt').write_text(sh('adb', 'logcat', '-d')[-3_000_000:])
lines = [f"{'✅' if ok else '❌'} {title}{': ' + why if why else ''}" for ok, title, why in results]
(OUT / 'result.txt').write_text('\n'.join(lines) + '\n')
print('\n'.join(lines))
sys.exit(not all(ok for ok, *_ in results))
