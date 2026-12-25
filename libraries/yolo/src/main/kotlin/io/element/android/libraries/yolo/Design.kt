/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Which of the two looks the app wears: neobrutalism or the Material it had before. */
object Design {
    var material by mutableStateOf(false)
        private set
    private var read = false

    private fun prefs(context: Context) = context.getSharedPreferences("yolo_design", Context.MODE_PRIVATE)

    /** Reads the choice once. */
    fun load(context: Context) {
        if (read) return
        read = true
        material = prefs(context).getBoolean("material", false)
    }

    fun choose(context: Context, on: Boolean) {
        read = true
        material = on
        prefs(context).edit().putBoolean("material", on).apply()
    }

    /** [bright] in the new look, the colour the place had before in Material. */
    @Composable
    fun pick(bright: Color, calm: @Composable ColorScheme.() -> Color): Color = if (material) MaterialTheme.colorScheme.calm() else bright
}
