/*
 * This file is part of zero-Symbol-input-view-V2.
 *
 * Copyright (C) 2026 android_zero
 *
 * SPDX-License-Identifier: AGPL-3.0-only AND GPL-3.0-only AND Apache-2.0
 *
 * License Information:
 *
 * This file is distributed under the following licenses, which apply
 * cumulatively to the same work:
 *
 * 1. GNU Affero General Public License v3.0 only (AGPL-3.0-only):
 *    Grants the rights to use, study, modify, and redistribute this work.
 *    When a modified version is used to provide network services to users,
 *    the corresponding source code must be made available under the
 *    applicable AGPL terms.
 *
 * 2. GNU General Public License v3.0 only (GPL-3.0-only):
 *    Grants the rights to use, study, modify, and redistribute this work.
 *    Distribution of covered binaries requires compliance with the source
 *    code, license notice, attribution, and other applicable GPL terms.
 *
 * 3. Apache License 2.0 (Apache-2.0):
 *    Grants copyright and applicable patent rights to use, modify, and
 *    distribute this work, subject to its license conditions, including
 *    preservation of notices, inclusion of the license, and marking changes.
 *
 * The SPDX operator "AND" means that all listed license terms apply
 * cumulatively. It does not mean that recipients may choose only one
 * of the listed licenses.
 *
 * You must comply with the applicable terms of all three licenses.
 * This notice is a summary and does not replace the full license texts.
 *
 * Full license texts:
 * - GNU AGPL v3.0: https://www.gnu.org/licenses/agpl-3.0.html
 * - GNU GPL v3.0:  https://www.gnu.org/licenses/gpl-3.0.html
 * - Apache 2.0:    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Author: android_zero
 * GitHub: https://github.com/msmt2018
 * WeChat: android_zero
 */
package com.zerostudio.idea.widget.editor.symbolinput.v2

/**
 * Pure gesture arbitration helper retained for callers migrating to Compose
 * draggable/nested-scroll modifiers.
 */
internal object SymbolDrawerDragPolicy {\n    /**\n     * Returns a signed edge-scroll velocity. Speed rises smoothly with penetration\n     * into either edge zone and is zero throughout the center of the viewport.\n     */\n    fun edgeAutoScrollVelocity(\n        pointerY: Float,\n        viewportHeight: Float,\n        edgeSize: Float,\n        maxSpeedPxPerSecond: Float\n    ): Float {\n        if (!pointerY.isFinite() || !viewportHeight.isFinite() ||\n            !edgeSize.isFinite() || !maxSpeedPxPerSecond.isFinite() ||\n            viewportHeight <= 0f || edgeSize <= 0f || maxSpeedPxPerSecond <= 0f\n        ) return 0f\n\n        val effectiveEdge = edgeSize.coerceAtMost(viewportHeight / 2f)\n        val signedPenetration = when {\n            pointerY < effectiveEdge -> -((effectiveEdge - pointerY) / effectiveEdge).coerceIn(0f, 1f)\n            pointerY > viewportHeight - effectiveEdge ->\n                ((pointerY - (viewportHeight - effectiveEdge)) / effectiveEdge).coerceIn(0f, 1f)\n            else -> 0f\n        }\n        if (signedPenetration == 0f) return 0f\n\n        val fraction = kotlin.math.abs(signedPenetration)\n        val easedFraction = fraction * kotlin.math.sqrt(fraction)\n        return kotlin.math.sign(signedPenetration) * easedFraction * maxSpeedPxPerSecond\n    }\n\n    /** Limits one reorder update to a single row or column of the grid. */\n    fun limitReorderStep(\n        itemCount: Int,\n        fromIndex: Int,\n        requestedIndex: Int,\n        maxStep: Int\n    ): Int? {\n        if (itemCount <= 1 || fromIndex !in 0 until itemCount ||\n            requestedIndex !in 0 until itemCount || maxStep < 1\n        ) return null\n        if (requestedIndex == fromIndex) return null\n        return requestedIndex.coerceIn(\n            (fromIndex - maxStep).coerceAtLeast(0),\n            (fromIndex + maxStep).coerceAtMost(itemCount - 1)\n        ).takeIf { it != fromIndex }\n    }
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
