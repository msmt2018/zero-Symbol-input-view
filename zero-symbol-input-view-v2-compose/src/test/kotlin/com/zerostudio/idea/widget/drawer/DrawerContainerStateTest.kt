/*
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
package com.zerostudio.idea.widget.drawer

import com.zerostudio.idea.widget.drawer.core.DrawerAnchorInput
import com.zerostudio.idea.widget.drawer.core.ThreeStageAnchorStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerContainerStateTest {
    private fun geometry() = DrawerAnchorInput(
        minHeightPx = 80,
        maxHeightPx = 800,
        viewportHeightPx = 800,
        contentHeightPx = 800,
        existingExpandedHeightPx = 800
    )

    @Test
    fun collapsedContainerDelegatesExpansionToSharedAnchorEngine() {
        val state = DrawerContainerState(initiallyExpanded = false)
        state.synchronizeGeometry(geometry(), ThreeStageAnchorStrategy())

        assertFalse(state.expanded)
        assertEquals("peek", state.stateHolder.snapshot.currentAnchorId)

        state.expand()

        assertEquals("expanded", state.stateHolder.snapshot.targetAnchorId)
        assertTrue(state.expanded)
        assertTrue(state.stateHolder.isAnimating)
    }

    @Test
    fun expandedContainerInitializesAtTheMaximumResolvedAnchor() {
        val state = DrawerContainerState(initiallyExpanded = true)
        state.synchronizeGeometry(geometry(), ThreeStageAnchorStrategy())

        assertTrue(state.expanded)
        assertEquals("expanded", state.stateHolder.snapshot.currentAnchorId)
        assertTrue(state.stateHolder.snapshot.isAtStableAnchor)
    }

    @Test
    fun toggleUsesTheSharedStateHolderInsteadOfLocalExpansionState() {
        val state = DrawerContainerState(initiallyExpanded = false)
        state.synchronizeGeometry(geometry(), ThreeStageAnchorStrategy())

        state.toggle()
        assertEquals("expanded", state.stateHolder.snapshot.targetAnchorId)

        val generation = state.stateHolder.activeAnimationGeneration!!
        assertTrue(state.stateHolder.finishAnimation("expanded", generation))

        state.toggle()
        assertEquals("peek", state.stateHolder.snapshot.targetAnchorId)
    }


    @Test
    fun controllerAndContainerShareExactlyOneAnchorStateEngine() {
        val state = DrawerContainerState(initiallyExpanded = false)
        val strategy = ThreeStageAnchorStrategy()
        state.synchronizeGeometry(geometry(), strategy)

        assertTrue(state.controller.stateHolder === state.stateHolder)
        assertEquals(strategy, state.controller.config.anchorStrategy)
        assertEquals(state.stateHolder.snapshot, state.controller.currentState())
    }

    @Test
    fun hostControllerCommandsDriveContainerStateWithoutDuplicatingGeometry() {
        val state = DrawerContainerState(initiallyExpanded = false)
        state.synchronizeGeometry(geometry(), ThreeStageAnchorStrategy())

        state.controller.expand(animated = false)
        assertEquals("expanded", state.stateHolder.snapshot.currentAnchorId)
        assertTrue(state.expanded)

        state.controller.collapse(animated = false)
        assertEquals("peek", state.stateHolder.snapshot.currentAnchorId)
        assertFalse(state.expanded)
    }

    @Test
    fun geometryChangesPreserveExpansionFractionThroughTheCoreEngine() {
        val state = DrawerContainerState(initiallyExpanded = false)
        state.synchronizeGeometry(geometry(), ThreeStageAnchorStrategy())
        state.stateHolder.synchronizeHeight(440)

        val resized = geometry().copy(maxHeightPx = 1000, viewportHeightPx = 1000)
        state.synchronizeGeometry(resized, ThreeStageAnchorStrategy())

        assertEquals(540, state.stateHolder.currentHeightPx)
    }
}
