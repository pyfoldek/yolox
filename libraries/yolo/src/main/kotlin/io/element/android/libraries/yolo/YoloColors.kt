/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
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

fun yoloColorScheme(seed: Int, dark: Boolean): ColorScheme {
    val (hue, seedChroma) = TonalPalette.hueAndChroma(seed)
    // A grey seed keeps a grey interface
    val strength = (seedChroma / 40).coerceIn(0.1, 1.0)
    val primary = TonalPalette(hue, 60 * strength)
    val secondary = TonalPalette(hue, 18 * strength)
    val tertiary = TonalPalette(hue + Math.PI / 3, 32 * strength)
    val neutral = TonalPalette(hue, 6 * strength)
    val variant = TonalPalette(hue, 11 * strength)
    return if (dark) {
        darkColorScheme(
            primary = primary.tone(80),
            onPrimary = primary.tone(20),
            primaryContainer = primary.tone(30),
            onPrimaryContainer = primary.tone(90),
            inversePrimary = primary.tone(40),
            secondary = secondary.tone(80),
            onSecondary = secondary.tone(20),
            secondaryContainer = secondary.tone(30),
            onSecondaryContainer = secondary.tone(90),
            tertiary = tertiary.tone(80),
            onTertiary = tertiary.tone(20),
            tertiaryContainer = tertiary.tone(30),
            onTertiaryContainer = tertiary.tone(90),
            background = neutral.tone(6),
            onBackground = neutral.tone(90),
            surface = neutral.tone(6),
            onSurface = neutral.tone(90),
            surfaceVariant = variant.tone(30),
            onSurfaceVariant = variant.tone(80),
            surfaceTint = primary.tone(80),
            inverseSurface = neutral.tone(90),
            inverseOnSurface = neutral.tone(20),
            outline = variant.tone(60),
            outlineVariant = variant.tone(30),
            scrim = Color.Black,
            surfaceBright = neutral.tone(24),
            surfaceDim = neutral.tone(6),
            surfaceContainerLowest = neutral.tone(4),
            surfaceContainerLow = neutral.tone(10),
            surfaceContainer = neutral.tone(12),
            surfaceContainerHigh = neutral.tone(17),
            surfaceContainerHighest = neutral.tone(22),
        )
    } else {
        lightColorScheme(
            primary = primary.tone(40),
            onPrimary = Color.White,
            primaryContainer = primary.tone(90),
            onPrimaryContainer = primary.tone(10),
            inversePrimary = primary.tone(80),
            secondary = secondary.tone(40),
            onSecondary = Color.White,
            secondaryContainer = secondary.tone(90),
            onSecondaryContainer = secondary.tone(10),
            tertiary = tertiary.tone(40),
            onTertiary = Color.White,
            tertiaryContainer = tertiary.tone(90),
            onTertiaryContainer = tertiary.tone(10),
            background = neutral.tone(98),
            onBackground = neutral.tone(10),
            surface = neutral.tone(98),
            onSurface = neutral.tone(10),
            surfaceVariant = variant.tone(90),
            onSurfaceVariant = variant.tone(30),
            surfaceTint = primary.tone(40),
            inverseSurface = neutral.tone(20),
            inverseOnSurface = neutral.tone(95),
            outline = variant.tone(50),
            outlineVariant = variant.tone(80),
            scrim = Color.Black,
            surfaceBright = neutral.tone(98),
            surfaceDim = neutral.tone(87),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = neutral.tone(96),
            surfaceContainer = neutral.tone(94),
            surfaceContainerHigh = neutral.tone(92),
            surfaceContainerHighest = neutral.tone(90),
        )
    }
}

@Composable
fun rememberYoloColorScheme(dark: Boolean, color: YoloColor = YoloConfig.color.value): ColorScheme {
    val context = LocalContext.current
    return if (color == YoloColor.System && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // The configuration changes with the wallpaper colours
        val configuration = LocalConfiguration.current
        remember(context, configuration, dark) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
    } else {
        remember(color, dark) { yoloColorScheme(color.seed ?: YoloColor.Violet.seed!!, dark) }
    }
}
