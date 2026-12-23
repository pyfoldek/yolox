/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.home.impl.components

import android.app.Activity
import android.app.KeyguardManager
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.getSystemService
import io.element.android.libraries.androidutils.system.toast
import io.element.android.libraries.yolo.YoloConfig
import io.element.android.libraries.yolo.R as YoloR

/**
 * Shows the hidden chats once the owner of the phone is confirmed by the system (fingerprint, PIN, pattern),
 * or hides them again.
 */
@Composable
internal fun rememberHiddenRoomsToggle(): () -> Unit {
    // There is no result registry in the previews
    if (LocalActivityResultRegistryOwner.current == null) return {}
    val context = LocalContext.current
    val title = stringResource(YoloR.string.yolo_hidden_chats)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) YoloConfig.hiddenRoomsRevealed.value = true
    }
    return {
        @Suppress("DEPRECATION")
        val confirmation = context.getSystemService<KeyguardManager>()?.createConfirmDeviceCredentialIntent(title, null)
        when {
            YoloConfig.hiddenRoomsRevealed.value -> YoloConfig.hiddenRoomsRevealed.value = false
            YoloConfig.hiddenRooms.value.isEmpty() -> context.toast(YoloR.string.yolo_hidden_chats_empty)
            // Null when the phone has no screen lock
            confirmation == null -> YoloConfig.hiddenRoomsRevealed.value = true
            else -> launcher.launch(confirmation)
        }
    }
}
