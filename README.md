<p align="center"><img src="docs/icon.svg" width="120" alt="YoloX"></p>

<h1 align="center">YoloX</h1>

<p align="center">Большой, плотный и круглый клиент Matrix<br>с невидимкой, скрытыми чатами и Tor</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android: 8+">
  <a href="https://github.com/element-hq/element-x-android"><img src="https://img.shields.io/badge/%D0%BE%D1%81%D0%BD%D0%BE%D0%B2%D0%B0-Element%20X-6750A4?style=for-the-badge" alt="основа: Element X"></a>
  <img src="https://img.shields.io/badge/%D0%BB%D0%B8%D1%86%D0%B5%D0%BD%D0%B7%D0%B8%D1%8F-AGPL--3.0-4F378B?style=for-the-badge" alt="лицензия: AGPL-3.0">
</p>

<p align="center"><a href="../../releases/latest"><b>Скачать APK</b></a> · <a href="https://yolo.pyfold.org">Все приложения Yolo</a></p>

<p align="center">
  <img src="docs/screens/chats.png" width="24%" alt="Список чатов">
  <img src="docs/screens/chat.png" width="24%" alt="Чат">
  <img src="docs/screens/settings.png" width="24%" alt="Вид и приватность">
  <img src="docs/screens/light.png" width="24%" alt="Светлая тема">
</p>

Неофициальный форк. С Element и Matrix.org Foundation не связан.

## Приватность

- **Невидимка.** Собеседники не видят, что вы прочитали сообщение и что печатаете. Включается кнопкой над списком чатов или плиткой в шторке
- **Скрытые чаты.** Пропадают из списка и поиска, в уведомлении нет ни имени, ни текста. Открываются долгим нажатием на заголовок после отпечатка или PIN телефона
- **Скрытые уведомления** для всех чатов сразу
- **Tor и прокси.** Если прокси не отвечает, приложение остаётся без сети и напрямую не подключается
- **Чистые ссылки.** `utm`, `fbclid` и другие метки убираются при открытии и отправке
- Запрет скриншотов, клавиатура инкогнито, своя задержка PIN-кода
- Нет аналитики и сервисов Google

Сквозное шифрование, проверка устройств и удаление геометок из фото работают как в Element X.

## Удобство

- Реакция двойным нажатием, эмодзи на выбор
- Удалённый собеседником текст остаётся на экране, пока приложение не закрыто. По умолчанию выключено, на диск ничего не пишется
- Иконка-маскировка: «Заметки» или «Калькулятор» вместе с названием в лаунчере

## Оформление

- Material Design 3, тёмная, светлая и чёрная темы
- Цвета из обоев (Android 12+) или девять готовых
- Крупные карточки чатов, плавающая нижняя панель, три размера списка и три скругления
- Фон чата рисуется кодом, без картинок

## Что стоит знать

- Уведомления в фоне идут через UnifiedPush: нужно приложение-доставщик, например [ntfy](https://ntfy.sh)
- Звонки и страницы, открытые в браузере, идут мимо прокси
- Маскировка меняет только лаунчер: в настройках системы и в уведомлениях останется YoloX

## Какой файл скачать

`arm64-v8a` подходит почти всем телефонам, `armeabi-v7a` нужен старым 32-битным.

## Сборка

```bash
./gradlew :app:assembleFdroidRelease
```

Нужны JDK 21 и Android SDK. APK для релизов собирает [GitHub Actions](.github/workflows/build.yml): там же приложение запускается на эмуляторе, входит на временный сервер Matrix и проходит по основным экранам ([сценарий](tools/emulator.py)).

## Лицензия

[AGPL v3](LICENSE). Форк [Element X Android](https://github.com/element-hq/element-x-android) v26.12.3, авторские права на исходный код принадлежат Element Creations Ltd. и New Vector Ltd. Оформление в духе [Yologram](https://github.com/pyfoldek/yologram).
