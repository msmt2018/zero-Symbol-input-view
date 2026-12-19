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
package com.zerostudio.idea.widget.drawer.panel

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable

/**
 * Declarative panel slot. Content is composed only while its host is in the
 * composition; there is no View factory or attach/detach lifecycle contract.
 */
data class DrawerPanelContent(
    val content: @Composable ColumnScope.() -> Unit
)

/** Distinguishes compact content from expanded content. */
enum class DrawerPanelSlot {
    PEEK,
    EXPANDED
}

/** Convenience factory for a composable panel slot. */
fun drawerPanelContent(
    content: @Composable ColumnScope.() -> Unit
): DrawerPanelContent = DrawerPanelContent(content)
