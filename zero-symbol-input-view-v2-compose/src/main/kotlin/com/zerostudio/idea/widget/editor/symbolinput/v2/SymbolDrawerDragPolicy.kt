/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
