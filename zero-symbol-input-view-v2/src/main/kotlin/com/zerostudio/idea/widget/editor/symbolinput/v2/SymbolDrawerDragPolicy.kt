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
package com.zerostudio.idea.widget.editor.symbolinput.v2

import com.zerostudio.idea.widget.drawer.core.DrawerInteractionController

/**
 * @deprecated Gesture arbitration is now owned by the feature-neutral drawer
 * core. Kept as a source-compatible bridge for existing tests and integrations.
 */
@Deprecated("Use DrawerInteractionController.shouldInterceptVerticalDrag")
internal object SymbolDrawerDragPolicy {
    fun shouldInterceptVerticalDrag(
        fingerDeltaY: Float,
        currentHeightPx: Int,
        collapsedHeightPx: Int,
        expandedHeightPx: Int,
        childCanScrollUp: Boolean
    ): Boolean = DrawerInteractionController.shouldInterceptVerticalDrag(
        fingerDeltaY = fingerDeltaY,
        currentHeightPx = currentHeightPx,
        collapsedHeightPx = collapsedHeightPx,
        expandedHeightPx = expandedHeightPx,
        childCanScrollUp = childCanScrollUp
    )
}
