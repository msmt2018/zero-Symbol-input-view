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
 * Pure drag policy shared by the manager gesture implementation and unit tests.
 */
internal object SymbolDrawerDragPolicy {
    private fun edgePenetration(
        pointerY: Float,
        viewportHeight: Float,
        edgeSize: Float
    ): Float {
        if (!pointerY.isFinite() || !viewportHeight.isFinite() || !edgeSize.isFinite() ||
            viewportHeight <= 0f || edgeSize <= 0f
        ) return 0f
        val edge = edgeSize.coerceAtMost(viewportHeight / 2f)
        return when {
            pointerY < edge -> ((edge - pointerY) / edge).coerceIn(0f, 1f)
            pointerY > viewportHeight - edge ->
                ((pointerY - (viewportHeight - edge)) / edge).coerceIn(0f, 1f)
            else -> 0f
        }
    }

    /**
     * Edge dwell interval, measured as seconds per item-height of scrolling.
     * Shallow edge penetration is deliberately slow; deep penetration targets
     * 0.1s/item. Holding at the edge ramps from 2s/item to the position target.
     */
    fun edgeScrollIntervalSeconds(
        pointerY: Float,
        viewportHeight: Float,
        edgeSize: Float,
        edgeHoldSeconds: Float
    ): Float {
        val penetration = edgePenetration(pointerY, viewportHeight, edgeSize)
        if (penetration <= 0f) return Float.POSITIVE_INFINITY

        val stops = floatArrayOf(0f, 0.16f, 0.32f, 0.48f, 0.64f, 0.82f, 1f)
        val intervals = floatArrayOf(2f, 1f, 0.8f, 0.6f, 0.4f, 0.2f, 0.1f)
        var target = intervals.last()
        for (index in 0 until stops.lastIndex) {
            if (penetration <= stops[index + 1]) {
                val fraction = ((penetration - stops[index]) /
                    (stops[index + 1] - stops[index])).coerceIn(0f, 1f)
                target = intervals[index] + (intervals[index + 1] - intervals[index]) * fraction
                break
            }
        }
        val acceleration = (edgeHoldSeconds / 1f).coerceIn(0f, 1f)
        return 2f + (target - 2f) * acceleration
    }

    /** Convert the cadence into a pixel velocity using the actual item extent. */
    fun edgeAutoScrollVelocityForDrag(
        pointerY: Float,
        viewportHeight: Float,
        edgeSize: Float,
        itemExtentPx: Float,
        edgeHoldSeconds: Float
    ): Float {
        if (!itemExtentPx.isFinite() || itemExtentPx <= 0f) return 0f
        val interval = edgeScrollIntervalSeconds(
            pointerY, viewportHeight, edgeSize, edgeHoldSeconds
        )
        if (!interval.isFinite() || interval <= 0f) return 0f
        val direction = if (pointerY < viewportHeight / 2f) -1f else 1f
        return direction * itemExtentPx / interval
    }

    /** Compatibility helper for callers that need a normalized edge velocity. */
    fun edgeAutoScrollVelocity(
        pointerY: Float,
        viewportHeight: Float,
        edgeSize: Float,
        maxSpeedPxPerSecond: Float
    ): Float {
        if (!maxSpeedPxPerSecond.isFinite() || maxSpeedPxPerSecond <= 0f) return 0f
        val penetration = edgePenetration(pointerY, viewportHeight, edgeSize)
        if (penetration <= 0f) return 0f
        return (if (pointerY < viewportHeight / 2f) -1f else 1f) *
            penetration * kotlin.math.sqrt(penetration) * maxSpeedPxPerSecond
    }

    /** A reorder update can move the dragged entry by at most one list position. */
    fun limitReorderStep(
        itemCount: Int,
        fromIndex: Int,
        requestedIndex: Int,
        maxStep: Int = 1
    ): Int? {
        if (itemCount <= 1 || fromIndex !in 0 until itemCount ||
            requestedIndex !in 0 until itemCount || maxStep < 1
        ) return null
        if (requestedIndex == fromIndex) return null
        val effectiveStep = maxStep.coerceAtMost(1)
        return requestedIndex.coerceIn(
            (fromIndex - effectiveStep).coerceAtLeast(0),
            (fromIndex + effectiveStep).coerceAtMost(itemCount - 1)
        ).takeIf { it != fromIndex }
    }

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
     * Returns the next adjacent index toward a hit target.
     *
     * A grid drag is an item-to-item swap interaction, not a text insertion
     * cursor. The exact center of the immediate next item must still swap;
     * deriving before/after from pointer position around the target center
     * incorrectly produced a no-op for that case.
     */
    fun adjacentReorderIndex(
        itemCount: Int,
        fromIndex: Int,
        targetIndex: Int
    ): Int? {
        if (itemCount <= 1 || fromIndex !in 0 until itemCount ||
            targetIndex !in 0 until itemCount || fromIndex == targetIndex
        ) return null
        return if (targetIndex > fromIndex) fromIndex + 1 else fromIndex - 1
    }

    fun resolveReorderIndex(
        itemCount: Int,
        draggedIndex: Int,
        targetIndex: Int,
        insertAfterTarget: Boolean
    ): Int? {
        if (itemCount <= 1 || draggedIndex !in 0 until itemCount ||
            targetIndex !in 0 until itemCount || draggedIndex == targetIndex
        ) return null
        val insertionIndex = targetIndex + if (insertAfterTarget) 1 else 0
        return (if (draggedIndex < insertionIndex) insertionIndex - 1 else insertionIndex)
            .coerceIn(0, itemCount - 1)
    }
}
