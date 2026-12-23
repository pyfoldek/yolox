/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Icons of the launcher. Each one is an activity-alias of the manifest, named after the entry. */
enum class YoloAppIcon {
    Violet,
    Dark,
    Mint,

    /** The two last ones hide what the app is: they also change its name in the launcher. */
    Notes,
    Calculator,
}

object YoloLauncher {
    private const val ALIAS_PREFIX = "io.element.android.x.launcher."

    fun current(context: Context): YoloAppIcon = YoloAppIcon.entries.firstOrNull {
        context.packageManager.getComponentEnabledSetting(it.component(context)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    } ?: YoloAppIcon.Violet

    fun select(context: Context, icon: YoloAppIcon) {
        // Enable the new one first: there must always be one entry in the launcher
        val others = YoloAppIcon.entries - icon
        (listOf(icon) + others).forEach {
            context.packageManager.setComponentEnabledSetting(
                it.component(context),
                if (it == icon) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    /** The proxy is given to the network clients when they are created, so the process has to start again. */
    fun restart(context: Context) {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        Runtime.getRuntime().exit(0)
    }

    private fun YoloAppIcon.component(context: Context) = ComponentName(context.packageName, ALIAS_PREFIX + name)
}
