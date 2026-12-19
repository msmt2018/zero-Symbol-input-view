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

/**
 * Pure gesture arbitration helper retained for callers migrating to Compose
 * draggable/nested-scroll modifiers.
 */
internal object SymbolDrawerDragPolicy {
    fun shouldInterceptVerticalDrag(
        fingerDeltaY: Float,
        currentHeightPx: Int,
        collapsedHeightPx: Int,
        expandedHeightPx: Int,
        childCanScrollUp: Boolean
    ): Boolean {
        if (!fingerDeltaY.isFinite() || expandedHeightPx <= collapsedHeightPx) return false
        if (fingerDeltaY > 0f && childCanScrollUp) return false
        return when {
            fingerDeltaY < 0f -> currentHeightPx < expandedHeightPx
            fingerDeltaY > 0f -> currentHeightPx > collapsedHeightPx
            else -> false
        }
    }

    /**
     * Resolves the final index after removing the dragged item from the order.
     * The target index is measured in the current LazyGrid item order.
     */
    fun resolveReorderIndex(
        itemCount: Int,
        draggedIndex: Int,
        targetIndex: Int,
        insertAfterTarget: Boolean
    ): Int? {
        if (itemCount <= 1 ||
            draggedIndex !in 0 until itemCount ||
            targetIndex !in 0 until itemCount ||
            draggedIndex == targetIndex
        ) return null

        val insertionIndex = targetIndex + if (insertAfterTarget) 1 else 0
        return (if (draggedIndex < insertionIndex) insertionIndex - 1 else insertionIndex)
            .coerceIn(0, itemCount - 1)
    }
}
