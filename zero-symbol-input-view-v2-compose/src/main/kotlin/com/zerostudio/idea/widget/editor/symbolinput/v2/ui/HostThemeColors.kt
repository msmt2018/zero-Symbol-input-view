/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.editor.symbolinput.v2.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import com.zerostudio.idea.widget.drawer.style.DrawerColors

/** Captures the active Material 3 host palette as immutable ARGB tokens. */
@Composable
internal fun hostThemeColors(): DrawerColors {
    val scheme = MaterialTheme.colorScheme
    return DrawerColors(
        surface = scheme.surface.toArgb(),
        primaryText = scheme.onSurface.toArgb(),
        secondaryText = scheme.onSurfaceVariant.toArgb(),
        accent = scheme.primary.toArgb(),
        outline = scheme.outline.toArgb(),
        scrim = scheme.scrim.toArgb()
    )
}
