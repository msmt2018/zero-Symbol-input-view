/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.editor.symbolinput.v2

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolDrawerDragPolicyTest {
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
