/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.preferences.impl.yolo

import io.element.android.libraries.yolo.Design
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.libraries.designsystem.components.list.ListItemContent
import io.element.android.libraries.designsystem.components.preferences.PreferenceCategory
import io.element.android.libraries.designsystem.components.preferences.PreferencePage
import io.element.android.libraries.designsystem.components.preferences.PreferenceSwitch
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.IconSource
import io.element.android.libraries.designsystem.theme.components.ListItem
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.yolo.LocalLine
import io.element.android.libraries.yolo.YoloAppIcon
import io.element.android.libraries.yolo.YoloColor
import io.element.android.libraries.yolo.YoloConfig
import io.element.android.libraries.yolo.YoloCorners
import io.element.android.libraries.yolo.YoloDensity
import io.element.android.libraries.yolo.YoloLauncher
import io.element.android.libraries.yolo.YoloLockDelay
import io.element.android.libraries.yolo.YoloProxy
import io.element.android.libraries.yolo.YoloProxyMode
import io.element.android.libraries.yolo.YoloSetting
import io.element.android.libraries.yolo.YoloWallpaper
import io.element.android.libraries.yolo.R as YoloR

private val doubleTapEmojis = listOf("❤️", "👍", "🔥", "😂", "😮", "😢", "👀", "🎉")

/** The settings are local to the device and applied at once, so there is no presenter: see [YoloConfig]. */
@Composable
fun YoloSettingsView(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PreferencePage(
        title = stringResource(YoloR.string.yolo_settings_title),
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        AppearanceSection()
        PrivacySection()
        ChatsSection()
        ConnectionSection()
    }
}

@Composable
private fun AppearanceSection() {
    PreferenceCategory(title = stringResource(YoloR.string.yolo_section_appearance), showTopDivider = false) {
        val context = LocalContext.current
        val designs = listOf(false to stringResource(YoloR.string.yolo_design_new), true to "Material")
        Label(stringResource(YoloR.string.yolo_design))
        Chips(designs, designs.first { it.first == Design.material }, { it.second }) { Design.choose(context, it.first) }
        Label(stringResource(YoloR.string.yolo_color))
        ColorSwatches()
        Choice(YoloR.string.yolo_density, YoloConfig.density, YoloDensity.entries) {
            when (it) {
                YoloDensity.Compact -> YoloR.string.yolo_density_compact
                YoloDensity.Large -> YoloR.string.yolo_density_large
                YoloDensity.Huge -> YoloR.string.yolo_density_huge
            }
        }
        Choice(YoloR.string.yolo_corners, YoloConfig.corners, YoloCorners.entries) {
            when (it) {
                YoloCorners.Soft -> YoloR.string.yolo_corners_soft
                YoloCorners.Round -> YoloR.string.yolo_corners_round
                YoloCorners.Pill -> YoloR.string.yolo_corners_pill
            }
        }
        Choice(YoloR.string.yolo_wallpaper, YoloConfig.wallpaper, YoloWallpaper.entries) {
            when (it) {
                YoloWallpaper.None -> YoloR.string.yolo_wallpaper_none
                YoloWallpaper.Gradient -> YoloR.string.yolo_wallpaper_gradient
                YoloWallpaper.Dots -> YoloR.string.yolo_wallpaper_dots
                YoloWallpaper.Waves -> YoloR.string.yolo_wallpaper_waves
            }
        }
        AppIconChoice()
    }
}

@Composable
private fun PrivacySection() {
    PreferenceCategory(title = stringResource(YoloR.string.yolo_section_privacy)) {
        Toggle(YoloConfig.ghostMode, YoloR.string.yolo_ghost, YoloR.string.yolo_ghost_summary, CompoundIcons.VisibilityOff())
        Toggle(YoloConfig.hideNotificationText, YoloR.string.yolo_hide_notifications, YoloR.string.yolo_hide_notifications_summary, CompoundIcons.NotificationsOff())
        Toggle(YoloConfig.blockScreenshots, YoloR.string.yolo_block_screenshots, YoloR.string.yolo_block_screenshots_summary, CompoundIcons.Shield())
        Toggle(YoloConfig.incognitoKeyboard, YoloR.string.yolo_incognito_keyboard, YoloR.string.yolo_incognito_keyboard_summary, CompoundIcons.Keyboard())
        Toggle(YoloConfig.cleanLinks, YoloR.string.yolo_clean_links, YoloR.string.yolo_clean_links_summary, CompoundIcons.Link())
        ListItem(
            content = { Text(stringResource(YoloR.string.yolo_hidden_chats)) },
            supportingContent = { Text(stringResource(YoloR.string.yolo_hidden_chats_summary)) },
            leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Lock())),
            trailingContent = ListItemContent.Text(YoloConfig.hiddenRooms.value.size.toString()),
        )
        Choice(YoloR.string.yolo_lock_delay, YoloConfig.lockDelay, YoloLockDelay.entries) {
            when (it) {
                YoloLockDelay.Default -> YoloR.string.yolo_lock_delay_default
                YoloLockDelay.Immediately -> YoloR.string.yolo_lock_delay_now
                YoloLockDelay.HalfMinute -> YoloR.string.yolo_lock_delay_half_minute
                YoloLockDelay.FiveMinutes -> YoloR.string.yolo_lock_delay_five_minutes
            }
        }
    }
}

@Composable
private fun ChatsSection() {
    PreferenceCategory(title = stringResource(YoloR.string.yolo_section_chats)) {
        Toggle(YoloConfig.swipeToReply, YoloR.string.yolo_swipe_to_reply, null, CompoundIcons.Reply())
        Toggle(YoloConfig.doubleTapReaction, YoloR.string.yolo_double_tap, YoloR.string.yolo_double_tap_summary, CompoundIcons.Reaction())
        if (YoloConfig.doubleTapReaction.value) {
            Chips(doubleTapEmojis, YoloConfig.doubleTapEmoji.value, { it }) { YoloConfig.doubleTapEmoji.value = it }
        }
        Toggle(YoloConfig.keepDeleted, YoloR.string.yolo_keep_deleted, YoloR.string.yolo_keep_deleted_summary, CompoundIcons.History())
    }
}

@Composable
private fun ConnectionSection() {
    val context = LocalContext.current
    val initialMode = remember { YoloConfig.proxyMode.value }
    val initialProxy = remember { YoloConfig.customProxy.value }
    PreferenceCategory(title = stringResource(YoloR.string.yolo_section_connection)) {
        Choice(YoloR.string.yolo_proxy, YoloConfig.proxyMode, YoloProxyMode.entries) {
            when (it) {
                YoloProxyMode.Off -> YoloR.string.yolo_proxy_off
                YoloProxyMode.Tor -> YoloR.string.yolo_proxy_tor
                YoloProxyMode.Custom -> YoloR.string.yolo_proxy_custom
            }
        }
        if (YoloConfig.proxyMode.value == YoloProxyMode.Custom) {
            val proxy = YoloConfig.customProxy.value
            OutlinedTextField(
                value = proxy,
                onValueChange = { YoloConfig.customProxy.value = it.trim() },
                isError = !YoloProxy.isValid(proxy),
                singleLine = true,
                shape = CircleShape,
                placeholder = { Text("socks5h://127.0.0.1:1080") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
        Label(
            text = stringResource(YoloR.string.yolo_proxy_summary),
            isSecondary = true,
        )
        if (YoloConfig.proxyMode.value != initialMode || YoloConfig.customProxy.value != initialProxy) {
            ListItem(
                content = { Text(stringResource(YoloR.string.yolo_restart)) },
                supportingContent = { Text(stringResource(YoloR.string.yolo_restart_summary)) },
                leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Restart())),
                onClick = { YoloLauncher.restart(context) },
            )
        }
    }
}

@Composable
private fun Toggle(
    setting: YoloSetting<Boolean>,
    @StringRes title: Int,
    @StringRes summary: Int?,
    icon: ImageVector,
) {
    PreferenceSwitch(
        title = stringResource(title),
        subtitle = summary?.let { stringResource(it) },
        icon = icon,
        isChecked = setting.value,
        onCheckedChange = { setting.value = it },
    )
}

@Composable
private fun Label(
    text: String,
    isSecondary: Boolean = false,
) {
    Text(
        text = text,
        style = if (isSecondary) ElementTheme.typography.fontBodyMdRegular else ElementTheme.typography.fontBodyLgRegular,
        color = if (isSecondary) ElementTheme.colors.textSecondary else ElementTheme.colors.textPrimary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
    )
}

@Composable
private fun <T> Choice(
    @StringRes title: Int,
    setting: YoloSetting<T>,
    entries: List<T>,
    label: (T) -> Int,
) {
    Label(stringResource(title))
    Chips(entries, setting.value, { stringResource(label(it)) }) { setting.value = it }
}

@Composable
private fun <T> Chips(
    entries: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        entries.forEach { entry ->
            FilterChip(
                selected = entry == selected,
                onClick = { onSelect(entry) },
                label = { Text(text = label(entry), modifier = Modifier.padding(vertical = 10.dp)) },
                shape = CircleShape,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = entry == selected,
                    borderColor = Design.pick(LocalLine.current) { outlineVariant },
                    selectedBorderColor = Design.pick(LocalLine.current) { Color.Transparent },
                    borderWidth = if (Design.material) 1.dp else 2.dp,
                    selectedBorderWidth = if (Design.material) 0.dp else 2.dp,
                ),
            )
        }
    }
}

@Composable
private fun ColorSwatches() {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .selectableGroup()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        YoloColor.entries.forEach { color ->
            val isSelected = YoloConfig.color.value == color
            val name = stringResource(color.label())
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(color.seed?.let { Color(it) } ?: ElementTheme.colors.bgSubtlePrimary)
                    .then(if (isSelected) Modifier.border(3.dp, ElementTheme.colors.textPrimary, CircleShape) else Modifier)
                    .selectable(selected = isSelected, role = Role.RadioButton) { YoloConfig.color.value = color }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isSelected -> Icon(
                        imageVector = CompoundIcons.Check(),
                        tint = if (color.seed == null) ElementTheme.colors.iconPrimary else Color.White,
                        contentDescription = null,
                    )
                    color.seed == null -> Icon(
                        imageVector = CompoundIcons.Theme(),
                        tint = ElementTheme.colors.iconPrimary,
                        contentDescription = null,
                    )
                }
            }
        }
    }
}

@StringRes
private fun YoloColor.label() = when (this) {
    YoloColor.System -> YoloR.string.yolo_color_system
    YoloColor.Violet -> YoloR.string.yolo_color_violet
    YoloColor.Blue -> YoloR.string.yolo_color_blue
    YoloColor.Teal -> YoloR.string.yolo_color_teal
    YoloColor.Green -> YoloR.string.yolo_color_green
    YoloColor.Olive -> YoloR.string.yolo_color_olive
    YoloColor.Orange -> YoloR.string.yolo_color_orange
    YoloColor.Red -> YoloR.string.yolo_color_red
    YoloColor.Pink -> YoloR.string.yolo_color_pink
    YoloColor.Graphite -> YoloR.string.yolo_color_graphite
}

@Composable
private fun AppIconChoice() {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(YoloLauncher.current(context)) }
    Column {
        Label(stringResource(YoloR.string.yolo_app_icon))
        Chips(
            entries = YoloAppIcon.entries,
            selected = selected,
            label = {
                stringResource(
                    when (it) {
                        YoloAppIcon.Violet -> YoloR.string.yolo_color_violet
                        YoloAppIcon.Dark -> YoloR.string.yolo_app_icon_dark
                        YoloAppIcon.Mint -> YoloR.string.yolo_app_icon_mint
                        YoloAppIcon.Notes -> YoloR.string.yolo_disguise_notes
                        YoloAppIcon.Calculator -> YoloR.string.yolo_disguise_calculator
                    }
                )
            },
            onSelect = {
                YoloLauncher.select(context, it)
                selected = it
            },
        )
        Label(stringResource(YoloR.string.yolo_app_icon_summary), isSecondary = true)
    }
}

@PreviewsDayNight
@Composable
internal fun YoloSettingsViewPreview() = ElementPreview {
    YoloSettingsView(onBackClick = {})
}
