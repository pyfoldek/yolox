/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** True on the settings pages, where the leading icons are drawn on a coloured tile. */
val LocalYoloIconTiles = staticCompositionLocalOf { false }

@Composable
fun yoloCardShape() = RoundedCornerShape(YoloConfig.corners.value.card.dp)

@Composable
fun rememberYoloShapes(): Shapes {
    val corners = YoloConfig.corners.value
    return remember(corners) {
        Shapes(
            extraSmall = RoundedCornerShape((corners.card / 3).dp),
            small = RoundedCornerShape((corners.card / 2).dp),
            medium = RoundedCornerShape((corners.card * 2 / 3).dp),
            large = RoundedCornerShape((corners.card * 5 / 6).dp),
            extraLarge = RoundedCornerShape(corners.card.dp),
        )
    }
}

/** A group of rows on a rounded surface. */
@Composable
fun YoloCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(yoloCardShape())
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 6.dp),
        content = content,
    )
}

/** Background of the timeline, drawn by the app: there is no image to decode. */
@Composable
fun Modifier.yoloWallpaper(wallpaper: YoloWallpaper = YoloConfig.wallpaper.value): Modifier {
    val accent = MaterialTheme.colorScheme.primary
    val second = MaterialTheme.colorScheme.tertiary
    return when (wallpaper) {
        YoloWallpaper.None -> this
        YoloWallpaper.Gradient -> drawWithCache {
            val brush = Brush.linearGradient(
                colors = listOf(accent.copy(alpha = 0.16f), second.copy(alpha = 0.04f), accent.copy(alpha = 0.10f)),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
            onDrawBehind { drawRect(brush) }
        }
        YoloWallpaper.Dots -> drawWithCache {
            val step = 28.dp.toPx()
            val radius = 1.6.dp.toPx()
            val dots = Path().apply {
                var row = 0
                var y = step / 2
                while (y < size.height) {
                    var x = if (row % 2 == 0) step / 2 else step
                    while (x < size.width) {
                        addOval(androidx.compose.ui.geometry.Rect(Offset(x, y), radius))
                        x += step
                    }
                    y += step
                    row++
                }
            }
            onDrawBehind { drawPath(dots, accent.copy(alpha = 0.18f)) }
        }
        YoloWallpaper.Waves -> drawWithCache {
            val step = 40.dp.toPx()
            val height = 7.dp.toPx()
            val length = 120.dp.toPx()
            val waves = Path().apply {
                var y = step / 2
                while (y < size.height + height) {
                    moveTo(0f, y)
                    var x = 0f
                    while (x < size.width) {
                        x += length / 16
                        lineTo(x, y + height * sin(2 * PI * x / length).toFloat())
                    }
                    y += step
                }
            }
            val stroke = Stroke(width = 1.5.dp.toPx())
            onDrawBehind { drawPath(waves, accent.copy(alpha = 0.13f), style = stroke) }
        }
    }
}
