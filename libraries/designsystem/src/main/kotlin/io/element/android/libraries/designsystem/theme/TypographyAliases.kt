/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.designsystem.theme

import io.element.android.libraries.yolo.Design
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.element.android.compound.tokens.generated.TypographyTokens
import io.element.android.libraries.yolo.Wide

/*
 * This file contains aliases for TypographyTokens.
 */

val TypographyTokens.aliasScreenTitle: TextStyle
    get() = if (Design.material) fontHeadingSmMedium else fontHeadingSmMedium.copy(fontFamily = Wide, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = (-0.3).sp)

val TypographyTokens.aliasButtonText: TextStyle
    get() = fontBodyLgMedium
