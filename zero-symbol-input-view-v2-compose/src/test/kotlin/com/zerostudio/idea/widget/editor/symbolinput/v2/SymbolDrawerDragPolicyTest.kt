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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolDrawerDragPolicyTest {
    @Test fun edgeAutoScrollIsZeroOutsideTheEdgeZonesAndRampsUpMonotonically() {
        val edge = 88f
        val viewport = 800f
        val maxSpeed = 420f

        assertEquals(0f, SymbolDrawerDragPolicy.edgeAutoScrollVelocity(
            pointerY = edge, viewportHeight = viewport,
            edgeSize = edge, maxSpeedPxPerSecond = maxSpeed
        ), 0.001f)
        assertEquals(0f, SymbolDrawerDragPolicy.edgeAutoScrollVelocity(
            pointerY = viewport / 2f, viewportHeight = viewport,
            edgeSize = edge, maxSpeedPxPerSecond = maxSpeed
        ), 0.001f)

        val shallow = SymbolDrawerDragPolicy.edgeAutoScrollVelocity(
            pointerY = edge * 0.75f, viewportHeight = viewport,
            edgeSize = edge, maxSpeedPxPerSecond = maxSpeed
        )
        val middle = SymbolDrawerDragPolicy.edgeAutoScrollVelocity(
            pointerY = edge * 0.5f, viewportHeight = viewport,
            edgeSize = edge, maxSpeedPxPerSecond = maxSpeed
        )
        val deep = SymbolDrawerDragPolicy.edgeAutoScrollVelocity(
            pointerY = 0f, viewportHeight = viewport,
            edgeSize = edge, maxSpeedPxPerSecond = maxSpeed
        )
        // Top-edge velocities are negative. Compare magnitudes for the
        // monotonic acceleration assertion, then verify the signed direction.
        assertTrue(kotlin.math.abs(shallow) < kotlin.math.abs(middle))
        assertTrue(kotlin.math.abs(middle) < kotlin.math.abs(deep))
        assertEquals(-maxSpeed, deep, 0.001f)
        assertEquals(-shallow, SymbolDrawerDragPolicy.edgeAutoScrollVelocity(
            pointerY = viewport - edge * 0.75f, viewportHeight = viewport,
            edgeSize = edge, maxSpeedPxPerSecond = maxSpeed
        ), 0.001f)
    }

    @Test fun reorderStepAlwaysMovesExactlyOneAdjacentItem() {
        assertEquals(1, SymbolDrawerDragPolicy.limitReorderStep(
            itemCount = 20, fromIndex = 0, requestedIndex = 15, maxStep = 4
        ))
        assertEquals(9, SymbolDrawerDragPolicy.limitReorderStep(
            itemCount = 20, fromIndex = 10, requestedIndex = 2, maxStep = 3
        ))
        assertEquals(null, SymbolDrawerDragPolicy.limitReorderStep(
            itemCount = 20, fromIndex = 10, requestedIndex = 10, maxStep = 3
        ))
    }



    @Test fun edgeCadenceGetsFasterDeeperIntoTheEdgeAndWhileHeld() {
        val viewport = 800f
        val edge = 120f
        val shallow = SymbolDrawerDragPolicy.edgeScrollIntervalSeconds(
            pointerY = 110f, viewportHeight = viewport, edgeSize = edge, edgeHoldSeconds = 1f
        )
        val middle = SymbolDrawerDragPolicy.edgeScrollIntervalSeconds(
            pointerY = 60f, viewportHeight = viewport, edgeSize = edge, edgeHoldSeconds = 1f
        )
        val deep = SymbolDrawerDragPolicy.edgeScrollIntervalSeconds(
            pointerY = 0f, viewportHeight = viewport, edgeSize = edge, edgeHoldSeconds = 1f
        )
        assertTrue(shallow > middle)
        assertTrue(middle > deep)
        assertEquals(0.1f, deep, 0.001f)

        val rampStart = SymbolDrawerDragPolicy.edgeScrollIntervalSeconds(
            pointerY = 0f, viewportHeight = viewport, edgeSize = edge, edgeHoldSeconds = 0f
        )
        assertEquals(2f, rampStart, 0.001f)
        assertTrue(rampStart > deep)
    }

    @Test fun edgeVelocityUsesActualItemHeightAndDirection() {
        val down = SymbolDrawerDragPolicy.edgeAutoScrollVelocityForDrag(
            pointerY = 800f, viewportHeight = 800f, edgeSize = 120f,
            itemExtentPx = 80f, edgeHoldSeconds = 1f
        )
        val up = SymbolDrawerDragPolicy.edgeAutoScrollVelocityForDrag(
            pointerY = 0f, viewportHeight = 800f, edgeSize = 120f,
            itemExtentPx = 80f, edgeHoldSeconds = 1f
        )
        assertEquals(800f, down, 0.1f)
        assertEquals(-800f, up, 0.1f)
    }

    @Test fun upwardGestureExpandsOnlyWhileBelowExpandedHeight() {
        assertFalse(SymbolDrawerDragPolicy.shouldInterceptVerticalDrag(
            fingerDeltaY = -24f,
            currentHeightPx = 300,
            collapsedHeightPx = 80,
            expandedHeightPx = 300,
            childCanScrollUp = false
        ))
        assertTrue(SymbolDrawerDragPolicy.shouldInterceptVerticalDrag(
            fingerDeltaY = -24f,
            currentHeightPx = 180,
            collapsedHeightPx = 80,
            expandedHeightPx = 300,
            childCanScrollUp = false
        ))
    }

    @Test fun downwardGestureLetsScrollableChildReachItsStartBeforeCollapsing() {
        assertFalse(SymbolDrawerDragPolicy.shouldInterceptVerticalDrag(
            fingerDeltaY = 24f,
            currentHeightPx = 300,
            collapsedHeightPx = 80,
            expandedHeightPx = 300,
            childCanScrollUp = true
        ))
        assertTrue(SymbolDrawerDragPolicy.shouldInterceptVerticalDrag(
            fingerDeltaY = 24f,
            currentHeightPx = 300,
            collapsedHeightPx = 80,
            expandedHeightPx = 300,
            childCanScrollUp = false
        ))
    }

    @Test fun collapsedDrawerDoesNotConsumeDownwardGestures() {
        assertFalse(SymbolDrawerDragPolicy.shouldInterceptVerticalDrag(
            fingerDeltaY = 24f,
            currentHeightPx = 80,
            collapsedHeightPx = 80,
            expandedHeightPx = 300,
            childCanScrollUp = false
        ))
    }

    @Test fun noMovementOrNoExpansionRangeNeverIntercepts() {
        assertFalse(SymbolDrawerDragPolicy.shouldInterceptVerticalDrag(
            fingerDeltaY = 0f,
            currentHeightPx = 180,
            collapsedHeightPx = 80,
            expandedHeightPx = 300,
            childCanScrollUp = false
        ))
        assertFalse(SymbolDrawerDragPolicy.shouldInterceptVerticalDrag(
            fingerDeltaY = -10f,
            currentHeightPx = 80,
            collapsedHeightPx = 80,
            expandedHeightPx = 80,
            childCanScrollUp = false
        ))
    }

    @Test fun reorderIndexAccountsForRemovalBeforeInsertion() {
        assertEquals(
            2,
            SymbolDrawerDragPolicy.resolveReorderIndex(
                itemCount = 5,
                draggedIndex = 0,
                targetIndex = 2,
                insertAfterTarget = true
            )
        )
        assertEquals(
            1,
            SymbolDrawerDragPolicy.resolveReorderIndex(
                itemCount = 5,
                draggedIndex = 4,
                targetIndex = 1,
                insertAfterTarget = false
            )
        )
    }

    @Test
    fun hitOnExactCenterOfAdjacentItemStillMovesOnePosition() {
        assertEquals(1, SymbolDrawerDragPolicy.adjacentReorderIndex(
            itemCount = 12,
            fromIndex = 0,
            targetIndex = 1
        ))
        assertEquals(1, SymbolDrawerDragPolicy.adjacentReorderIndex(
            itemCount = 12,
            fromIndex = 0,
            targetIndex = 8
        ))
        assertEquals(4, SymbolDrawerDragPolicy.adjacentReorderIndex(
            itemCount = 12,
            fromIndex = 5,
            targetIndex = 2
        ))
        assertEquals(null, SymbolDrawerDragPolicy.adjacentReorderIndex(
            itemCount = 12,
            fromIndex = 0,
            targetIndex = 0
        ))
    }

    @Test fun reorderIndexDoesNotMoveAnItemBeforeItselfOrOutsideTheGrid() {
        assertEquals(
            null,
            SymbolDrawerDragPolicy.resolveReorderIndex(4, 2, 2, insertAfterTarget = false)
        )
        assertEquals(
            null,
            SymbolDrawerDragPolicy.resolveReorderIndex(4, -1, 2, insertAfterTarget = false)
        )
        assertEquals(
            3,
            SymbolDrawerDragPolicy.resolveReorderIndex(4, 0, 3, insertAfterTarget = true)
        )
    }
}
