/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * Shades of one colour. The tone is the L* of CIELAB, so two tones always have the same contrast, whatever the hue is:
 * 50 of difference gives at least 4.5:1, as in the Material 3 palettes.
 */
class TonalPalette(private val hue: Double, private val chroma: Double) {
    fun tone(tone: Int): Color {
        var current = chroma
        while (true) {
            val rgb = labToLinearRgb(tone.toDouble(), current * cos(hue), current * sin(hue))
            if (current <= 0.0 || rgb.all { it in -0.0005..1.0005 }) {
                return Color(rgb[0].toSrgb(), rgb[1].toSrgb(), rgb[2].toSrgb())
            }
            // Out of sRGB: a paler colour with the same lightness
            current = (current - 1.0).coerceAtLeast(0.0)
        }
    }

    companion object {
        fun hueAndChroma(argb: Int): Pair<Double, Double> {
            val r = ((argb shr 16) and 0xFF).toLinear()
            val g = ((argb shr 8) and 0xFF).toLinear()
            val b = (argb and 0xFF).toLinear()
            val x = labF((0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / WHITE_X)
            val y = labF(0.2126729 * r + 0.7151522 * g + 0.0721750 * b)
            val z = labF((0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / WHITE_Z)
            val labA = 500 * (x - y)
            val labB = 200 * (y - z)
            return atan2(labB, labA) to hypot(labA, labB)
        }
    }
}

private const val WHITE_X = 0.95047
private const val WHITE_Z = 1.08883

private fun Int.toLinear(): Double {
    val c = this / 255.0
    return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
}

private fun Double.toSrgb(): Float {
    val c = coerceIn(0.0, 1.0)
    return (if (c <= 0.0031308) c * 12.92 else 1.055 * c.pow(1 / 2.4) - 0.055).toFloat().coerceIn(0f, 1f)
}

private fun labF(t: Double) = if (t > 216.0 / 24_389) cbrt(t) else (24_389.0 / 27 * t + 16) / 116

private fun labInverse(t: Double): Double {
    val cube = t * t * t
    return if (cube > 216.0 / 24_389) cube else (116 * t - 16) * 27 / 24_389
}

private fun labToLinearRgb(l: Double, a: Double, b: Double): DoubleArray {
    val fy = (l + 16) / 116
    val x = labInverse(fy + a / 500) * WHITE_X
    val y = labInverse(fy)
    val z = labInverse(fy - b / 200) * WHITE_Z
    return doubleArrayOf(
        3.2404542 * x - 1.5371385 * y - 0.4985314 * z,
        -0.9692660 * x + 1.8760108 * y + 0.0415560 * z,
        0.0556434 * x - 0.2040259 * y + 1.0572252 * z,
    )
}

fun yoloColorScheme(seed: Int, dark: Boolean): ColorScheme = scheme(Color(seed), dark, false)

@Composable
fun rememberYoloColorScheme(dark: Boolean, color: YoloColor = YoloConfig.color.value): ColorScheme {
    val context = LocalContext.current
    Design.load(context)
    return if (color == YoloColor.System && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // The configuration changes with the wallpaper colours
        val configuration = LocalConfiguration.current
        remember(context, configuration, dark, Design.material) {
            scheme(if (dark) dynamicDarkColorScheme(context).primary else dynamicLightColorScheme(context).primary, dark, false)
        }
    } else {
        remember(color, dark, Design.material) { yoloColorScheme(color.seed ?: YoloColor.Violet.seed!!, dark) }
    }
}
