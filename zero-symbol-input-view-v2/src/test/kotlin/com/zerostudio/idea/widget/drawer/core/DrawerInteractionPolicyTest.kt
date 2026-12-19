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
package com.zerostudio.idea.widget.drawer.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerInteractionPolicyTest {
    @Test fun upwardDragIsAcceptedOnlyBelowExpandedBound() {
        assertTrue(DrawerInteractionController.shouldInterceptVerticalDrag(-20f, 180, 80, 300, false))
        assertFalse(DrawerInteractionController.shouldInterceptVerticalDrag(-20f, 300, 80, 300, false))
    }

    @Test fun downwardDragWaitsUntilNestedChildReachesTop() {
        assertFalse(DrawerInteractionController.shouldInterceptVerticalDrag(20f, 300, 80, 300, true))
        assertTrue(DrawerInteractionController.shouldInterceptVerticalDrag(20f, 300, 80, 300, false))
    }

    @Test fun collapsedDrawerDoesNotConsumeDownwardDrag() {
        assertFalse(DrawerInteractionController.shouldInterceptVerticalDrag(20f, 80, 80, 300, false))
    }

    @Test fun zeroMovementAndZeroRangeAreNeverIntercepted() {
        assertFalse(DrawerInteractionController.shouldInterceptVerticalDrag(0f, 180, 80, 300, false))
        assertFalse(DrawerInteractionController.shouldInterceptVerticalDrag(-20f, 80, 80, 80, false))
    }

    @Test fun downwardDragCanCollapseFromAnIntermediateHeight() {
        assertTrue(DrawerInteractionController.shouldInterceptVerticalDrag(1f, 81, 80, 300, false))
    }

    @Test fun upwardDragCanExpandFromTheFirstPixelAbovePeek() {
        assertTrue(DrawerInteractionController.shouldInterceptVerticalDrag(-1f, 81, 80, 300, false))
    }
}
