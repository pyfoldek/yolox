/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Plain text source of the values, so that the settings can be tested without Android. */
interface YoloStorage {
    fun read(key: String): String?
    fun write(key: String, value: String)
}

private class PreferencesStorage(private val prefs: SharedPreferences) : YoloStorage {
    override fun read(key: String): String? = prefs.getString(key, null)
    override fun write(key: String, value: String) = prefs.edit { putString(key, value) }
}

/**
 * One setting. [value] can be read from a composable, which is then recomposed on change, and from any thread.
 * [flow] is for the code which does not use Compose.
 */
class YoloSetting<T> internal constructor(
    private val key: String,
    private val default: T,
    private val encode: (T) -> String,
    private val decode: (String) -> T?,
) {
    private var state by mutableStateOf(default)
    private val mutableFlow = MutableStateFlow(default)
    private var storage: YoloStorage? = null

    val flow: StateFlow<T> = mutableFlow

    var value: T
        get() = state
        set(newValue) {
            state = newValue
            mutableFlow.value = newValue
            storage?.write(key, encode(newValue))
        }

    internal fun attach(newStorage: YoloStorage) {
        storage = newStorage
        val stored = newStorage.read(key)?.let(decode) ?: default
        state = stored
        mutableFlow.value = stored
    }
}

enum class YoloColor(val seed: Int?) {
    /** Colours of the wallpaper, Android 12 and above. */
    System(null),
    Violet(0xFF7B4DDB.toInt()),
    Blue(0xFF2F6FE0.toInt()),
    Teal(0xFF00897B.toInt()),
    Green(0xFF3E8E41.toInt()),
    Olive(0xFF7A7A1E.toInt()),
    Orange(0xFFD9731A.toInt()),
    Red(0xFFCF3F3F.toInt()),
    Pink(0xFFC8468F.toInt()),
    Graphite(0xFF6B7078.toInt()),
}

enum class YoloDensity(val rowVerticalPadding: Int, val rowGap: Int, val previewLines: Int) {
    Compact(rowVerticalPadding = 8, rowGap = 2, previewLines = 1),
    Large(rowVerticalPadding = 12, rowGap = 4, previewLines = 1),
    Huge(rowVerticalPadding = 14, rowGap = 6, previewLines = 2),
}

enum class YoloCorners(val card: Int, val bubble: Int, val tile: Int) {
    Soft(card = 16, bubble = 14, tile = 10),
    Round(card = 28, bubble = 22, tile = 14),
    Pill(card = 38, bubble = 28, tile = 22),
}

enum class YoloWallpaper { None, Gradient, Dots, Waves }

enum class YoloProxyMode { Off, Tor, Custom }

enum class YoloLockDelay(val seconds: Int?) {
    /** Keep the delay of the app configuration. */
    Default(null),
    Immediately(0),
    HalfMinute(30),
    FiveMinutes(300),
}

/** All the settings added by YoloX. They are stored on the device only. */
object YoloConfig {
    private val settings = mutableListOf<YoloSetting<*>>()

    // Appearance
    val color = choice("color", YoloColor.System)
    val density = choice("density", YoloDensity.Large)
    val corners = choice("corners", YoloCorners.Round)
    val wallpaper = choice("wallpaper", YoloWallpaper.None)

    // Privacy
    val ghostMode = boolean("ghost_mode", false)
    val blockScreenshots = boolean("block_screenshots", false)
    val hideNotificationText = boolean("hide_notification_text", false)
    val incognitoKeyboard = boolean("incognito_keyboard", true)
    val cleanLinks = boolean("clean_links", true)
    val lockDelay = choice("lock_delay", YoloLockDelay.Default)
    val hiddenRooms = strings("hidden_rooms")

    // Chats
    val keepDeleted = boolean("keep_deleted", false)
    val doubleTapReaction = boolean("double_tap_reaction", true)
    val doubleTapEmoji = text("double_tap_emoji", "❤️")
    val swipeToReply = boolean("swipe_to_reply", true)

    // Connection, read once when the app starts
    val proxyMode = choice("proxy_mode", YoloProxyMode.Off)
    val customProxy = text("custom_proxy", "")

    /** True while the user has unlocked the list of the hidden chats. Never stored. */
    val hiddenRoomsRevealed = MutableStateFlow(false)

    fun init(context: Context) = init(PreferencesStorage(context.getSharedPreferences("yolo", Context.MODE_PRIVATE)))

    fun init(storage: YoloStorage) = settings.forEach { it.attach(storage) }

    fun isRoomHidden(roomId: String): Boolean = roomId in hiddenRooms.flow.value

    /** True while the room must not appear in the lists and in the search. */
    fun mustConcealRoom(roomId: String): Boolean = isRoomHidden(roomId) && !hiddenRoomsRevealed.value

    fun setRoomHidden(roomId: String, hidden: Boolean) {
        val current = hiddenRooms.value
        hiddenRooms.value = if (hidden) current + roomId else current - roomId
    }

    /** True if the notifications of the room must not tell who wrote and what. */
    fun mustHideNotification(roomId: String): Boolean = hideNotificationText.flow.value || isRoomHidden(roomId)

    private fun <T> add(setting: YoloSetting<T>) = setting.also { settings.add(it) }

    private fun boolean(key: String, default: Boolean) =
        add(YoloSetting(key, default, { it.toString() }, { it.toBooleanStrictOrNull() }))

    private fun text(key: String, default: String) =
        add(YoloSetting(key, default, { it }, { it }))

    private fun strings(key: String) =
        add(YoloSetting(key, emptySet<String>(), { it.joinToString("\n") }, { text -> text.lines().filter(String::isNotEmpty).toSet() }))

    private inline fun <reified E : Enum<E>> choice(key: String, default: E) =
        add(YoloSetting(key, default, { it.name }, { name -> enumValues<E>().firstOrNull { it.name == name } }))
}
