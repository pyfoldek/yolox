/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.compositeOver
import io.element.android.compound.tokens.generated.SemanticColors

/** Maps the Material 3 colours on the Compound tokens, so that all the existing screens follow the theme of the user. */
fun SemanticColors.withScheme(scheme: ColorScheme): SemanticColors {
    val primaryHovered = scheme.onPrimary.copy(alpha = 0.08f).compositeOver(scheme.primary)
    val primaryPressed = scheme.onPrimary.copy(alpha = 0.14f).compositeOver(scheme.primary)
    val disabled = scheme.onSurface.copy(alpha = 0.38f)
    return copy(
        bgAccentHovered = primaryHovered,
        bgAccentPressed = primaryPressed,
        bgAccentRest = scheme.primary,
        bgAccentSelected = scheme.primaryContainer,
        bgAccentSubtle = scheme.primaryContainer.copy(alpha = 0.5f),
        bgActionPrimaryDisabled = scheme.onSurface.copy(alpha = 0.12f),
        bgActionPrimaryHovered = primaryHovered,
        bgActionPrimaryPressed = primaryPressed,
        bgActionPrimaryRest = scheme.primary,
        bgActionSecondaryHovered = scheme.surfaceContainerHigh,
        bgActionSecondaryPressed = scheme.surfaceContainerHighest,
        bgActionSecondaryRest = scheme.surfaceContainer,
        bgActionTertiaryHovered = scheme.surfaceContainerHigh,
        bgActionTertiarySelected = scheme.secondaryContainer,
        bgBadgeAccent = scheme.primaryContainer,
        bgBadgeDefault = scheme.surfaceContainerHigh,
        bgCanvasDefault = scheme.surface,
        bgCanvasDefaultLevel1 = scheme.surfaceContainer,
        bgCanvasDisabled = scheme.surfaceContainerLow,
        bgSubtlePrimary = scheme.surfaceContainerHighest,
        bgSubtleSecondary = scheme.surfaceContainer,
        bgSubtleSecondaryLevel0 = scheme.surfaceContainerLow,
        bgSubtleTertiary = scheme.surfaceContainerLow,
        borderAccentPrimary = scheme.primary,
        borderAccentSubtle = scheme.primaryContainer,
        borderDisabled = scheme.outlineVariant,
        borderFocused = scheme.primary,
        borderInteractiveHovered = scheme.onSurfaceVariant,
        borderInteractivePrimary = scheme.outline,
        borderInteractiveSecondary = scheme.outlineVariant,
        gradientActionStop1 = scheme.primary,
        gradientActionStop2 = scheme.primary,
        gradientActionStop3 = scheme.tertiary,
        gradientActionStop4 = scheme.tertiary,
        gradientSubtleStop1 = scheme.primaryContainer.copy(alpha = 0.55f),
        gradientSubtleStop2 = scheme.primaryContainer.copy(alpha = 0.40f),
        gradientSubtleStop3 = scheme.primaryContainer.copy(alpha = 0.28f),
        gradientSubtleStop4 = scheme.primaryContainer.copy(alpha = 0.16f),
        gradientSubtleStop5 = scheme.primaryContainer.copy(alpha = 0.07f),
        gradientSubtleStop6 = scheme.primaryContainer.copy(alpha = 0f),
        iconAccentPrimary = scheme.primary,
        iconAccentTertiary = scheme.primary,
        iconDisabled = disabled,
        iconOnSolidPrimary = scheme.onPrimary,
        iconPrimary = scheme.onSurface,
        iconQuaternary = scheme.outline,
        iconSecondary = scheme.onSurfaceVariant,
        iconTertiary = scheme.onSurfaceVariant,
        separatorPrimary = scheme.outlineVariant,
        separatorSecondary = scheme.outlineVariant.copy(alpha = 0.5f),
        textActionAccent = scheme.primary,
        textActionPrimary = scheme.onSurface,
        textBadgeAccent = scheme.onPrimaryContainer,
        textDisabled = disabled,
        textLinkExternal = scheme.primary,
        textOnSolidPrimary = scheme.onPrimary,
        textPrimary = scheme.onSurface,
        textSecondary = scheme.onSurfaceVariant,
    )
}
