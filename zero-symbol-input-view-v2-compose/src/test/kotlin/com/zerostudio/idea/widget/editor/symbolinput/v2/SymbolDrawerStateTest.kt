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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolDrawerStateTest {

    @Test
    fun initialExpandedSelectionIsAppliedAfterFirstMeasuredGeometry() {
        val state = SymbolDrawerState(initialPage = 2, initiallyExpanded = true)

        assertEquals(2, state.selectedPage)
        state.synchronizeGeometry(
            collapsedHeightPx = 120,
            expandedHeightPx = 720,
            density = 1f
        )

        assertTrue(state.expanded)
        assertEquals(720, state.stateHolder.currentHeightPx)
        assertFalse(state.stateHolder.isAnimating)
    }

    @Test
    fun semanticExpansionCommandsUseTheSharedAnchorHolder() {
        val state = SymbolDrawerState(initialPage = 0, initiallyExpanded = false)
        state.synchronizeGeometry(120, 720, 1f)

        state.expand()

        assertTrue(state.expanded)
        assertEquals("expanded", state.stateHolder.snapshot.targetAnchorId)
        state.stateHolder.finishAnimation(
            "expanded",
            state.stateHolder.activeAnimationGeneration!!
        )

        state.toggle()

        assertFalse(state.expanded)
        assertEquals("peek", state.stateHolder.snapshot.targetAnchorId)
    }

    @Test
    fun geometryChangesPreserveExpansionFractionAndPageSelection() {
        val state = SymbolDrawerState(initialPage = 1, initiallyExpanded = false)
        state.synchronizeGeometry(100, 700, 1f)
        state.stateHolder.synchronizeHeight(400)

        state.synchronizeGeometry(200, 1000, 1f)

        assertEquals(600, state.stateHolder.currentHeightPx)
        assertEquals(1, state.selectedPage)
        assertFalse(state.expanded)
    }
}
