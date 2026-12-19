/*
 * Copyright (C) 2026 android_zero
 *
 * This file is part of zero-Symbol-input-view.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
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
