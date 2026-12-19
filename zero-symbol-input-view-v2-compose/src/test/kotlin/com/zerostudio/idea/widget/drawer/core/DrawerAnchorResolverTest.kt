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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerAnchorResolverTest {
    private val input = DrawerAnchorInput(
        minHeightPx = 120,
        maxHeightPx = 900,
        viewportHeightPx = 1000,
        contentHeightPx = 640,
        existingExpandedHeightPx = 720,
        viewportWidthPx = 400
    )

    @Test fun existingHeightStrategyPreservesCurrentTwoAnchorLayout() {
        val anchors = DrawerAnchorResolver.resolve(ExistingHeightAnchorStrategy(), input)
        assertEquals(listOf(120, 720), anchors.map { it.heightPx })
        assertEquals(listOf(DrawerAnchorState.PEEK, DrawerAnchorState.EXPANDED), anchors.map { it.state })
    }

    @Test fun threeStageStrategyCreatesIndependentThreeAnchors() {
        val anchors = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        assertEquals(listOf(120, 500, 900), anchors.map { it.heightPx })
        assertEquals(
            listOf(DrawerAnchorState.PEEK, DrawerAnchorState.HALF_EXPANDED, DrawerAnchorState.EXPANDED),
            anchors.map { it.state }
        )
    }

    @Test fun contentBasedStrategyUsesMeasuredContentHeight() {
        val anchors = DrawerAnchorResolver.resolve(ContentBasedAnchorStrategy(), input)
        assertEquals(listOf(120, 640), anchors.map { it.heightPx })
    }

    @Test fun customStrategyClampsAndSortsDeveloperAnchors() {
        val strategy = CustomAnchorStrategy(listOf(
            DrawerAnchor("high", 1200, DrawerAnchorState.EXPANDED),
            DrawerAnchor("low", 40, DrawerAnchorState.PEEK),
            DrawerAnchor("middle", 400, DrawerAnchorState.CUSTOM)
        ))
        val anchors = DrawerAnchorResolver.resolve(strategy, input)
        assertEquals(listOf(120, 400, 900), anchors.map { it.heightPx })
    }

    @Test fun resolvedAnchorSnapshotCannotBeMutatedByConsumers() {
        val anchors = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        try {
            (anchors as MutableList<DrawerAnchor>).add(
                DrawerAnchor("injected", 300, DrawerAnchorState.CUSTOM)
            )
            throw AssertionError("Resolved anchor snapshots must be immutable")
        } catch (expected: UnsupportedOperationException) {
            assertEquals(3, anchors.size)
        }
    }

    @Test fun duplicateHeightsAreCollapsed() {
        val anchors = DrawerAnchorResolver.resolve(
            ThreeStageAnchorStrategy(halfExpandedFraction = 0.1f, useAutomaticPeekHeight = false),
            input.copy(viewportHeightPx = 100, minHeightPx = 120, maxHeightPx = 120)
        )
        assertEquals(1, anchors.size)
        assertEquals(120, anchors.single().heightPx)
    }

    @Test fun zeroVelocitySettlesToNearestAnchorEvenWhenFlingThresholdIsZero() {
        val anchors = DrawerAnchorResolver.resolve(
            ThreeStageAnchorStrategy(useAutomaticPeekHeight = false), input
        )
        assertEquals("half", DrawerAnchorResolver.flingTarget(anchors, 570, 0f, 0f).id)
        assertEquals("expanded", DrawerAnchorResolver.flingTarget(anchors, 780, 0f, 0f).id)
    }


    @Test fun flingMovesAtMostOneAnchorPerGesture() {
        val anchors = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        val target = DrawerAnchorResolver.flingTarget(anchors, 500, 1600f, 500f)
        assertEquals("expanded", target.id)
    }

    @Test fun flingChoosesFirstAnchorInTravelDirectionFromIntermediateHeight() {
        val anchors = DrawerAnchorResolver.resolve(
            ThreeStageAnchorStrategy(useAutomaticPeekHeight = false), input
        )
        assertEquals("half", DrawerAnchorResolver.flingTarget(anchors, 430, 1600f, 500f).id)
        assertEquals("expanded", DrawerAnchorResolver.flingTarget(anchors, 570, 1600f, 500f).id)
        assertEquals("half", DrawerAnchorResolver.flingTarget(anchors, 570, -1600f, 500f).id)
        assertEquals("peek", DrawerAnchorResolver.flingTarget(anchors, 430, -1600f, 500f).id)
    }

    @Test fun dragIntermediateHeightsAreNotQuantizedToAnchors() {
        val anchors = DrawerAnchorResolver.resolve(
            ThreeStageAnchorStrategy(useAutomaticPeekHeight = false), input
        )
        val intermediateHeights = listOf(180, 240, 360, 499, 500, 620, 780, 899)
        assertTrue(intermediateHeights.all { it in anchors.first().heightPx..anchors.last().heightPx })
        assertEquals("half", DrawerAnchorResolver.nearestAnchor(anchors, 620).id)
        assertEquals("expanded", DrawerAnchorResolver.nearestAnchor(anchors, 780).id)
    }

    @Test fun automaticPeekUsesMeasuredWidthWithoutCollapsingHalfState() {
        val portrait = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        assertEquals(120, portrait.first().heightPx)
        assertEquals(500, portrait[1].heightPx)

        val wide = DrawerAnchorResolver.resolve(
            ThreeStageAnchorStrategy(),
            input.copy(viewportHeightPx = 600, viewportWidthPx = 600, maxHeightPx = 600)
        )
        assertEquals(263, wide.first().heightPx)
        assertEquals(300, wide[1].heightPx)
    }

    @Test fun halfAndExpandedAreDerivedFromMeasuredViewportAndMaximum() {
        val measured = input.copy(viewportHeightPx = 1200, viewportWidthPx = 500, maxHeightPx = 1000)
        val anchors = DrawerAnchorResolver.resolve(
            ThreeStageAnchorStrategy(useAutomaticPeekHeight = false), measured
        )
        assertEquals(listOf(120, 600, 1000), anchors.map { it.heightPx })
    }

    @Test fun nearestAnchorChoosesClosestHeight() {
        val anchors = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        assertEquals("half", DrawerAnchorResolver.nearestAnchor(anchors, 530).id)
        assertTrue(anchors.zipWithNext().all { (a, b) -> a.heightPx <= b.heightPx })
    }

    @Test fun resolverRejectsDuplicateIdsFromThirdPartyStrategies() {
        val strategy = object : DrawerAnchorStrategy {
            override val id = "invalid-duplicate-ids"
            override fun resolve(input: DrawerAnchorInput) = listOf(
                DrawerAnchor("same", input.minHeightPx, DrawerAnchorState.PEEK),
                DrawerAnchor("same", input.maxHeightPx, DrawerAnchorState.EXPANDED)
            )
        }
        try {
            DrawerAnchorResolver.resolve(strategy, input)
            throw AssertionError("Expected duplicate anchor IDs to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("must be unique"))
        }
    }

    @Test fun nearestAnchorMidpointTieAlwaysChoosesMoreCollapsedAnchor() {
        val low = DrawerAnchor("peek", 200, DrawerAnchorState.PEEK)
        val high = DrawerAnchor("expanded", 400, DrawerAnchorState.EXPANDED)
        assertEquals("peek", DrawerAnchorResolver.nearestAnchor(listOf(high, low), 300).id)
        assertEquals("peek", DrawerAnchorResolver.nearestAnchor(listOf(low, high), 300).id)
    }

    @Test fun nearestAnchorUsesLongDistanceArithmeticForExtremeHeights() {
        val low = DrawerAnchor("low", 0, DrawerAnchorState.PEEK)
        val high = DrawerAnchor("high", Int.MAX_VALUE, DrawerAnchorState.EXPANDED)
        assertEquals("low", DrawerAnchorResolver.nearestAnchor(listOf(high, low), Int.MIN_VALUE).id)
    }

    @Test fun flingRejectsNonFiniteVelocityAndNegativeThreshold() {
        val anchors = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        try {
            DrawerAnchorResolver.flingTarget(anchors, 400, Float.NaN, 500f)
            throw AssertionError("Expected NaN velocity to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("finite"))
        }
        try {
            DrawerAnchorResolver.flingTarget(anchors, 400, 1200f, -1f)
            throw AssertionError("Expected negative threshold to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("non-negative"))
        }
    }

    @Test fun drawerStateDefensivelyCopiesAndProtectsItsAnchorSnapshot() {
        val source = mutableListOf(
            DrawerAnchor("peek", 120, DrawerAnchorState.PEEK),
            DrawerAnchor("expanded", 900, DrawerAnchorState.EXPANDED)
        )
        val state = DrawerState("peek", 120, source)

        source.clear()
        assertEquals(listOf("peek", "expanded"), state.anchors.map { it.id })

        try {
            (state.anchors as MutableList<DrawerAnchor>).clear()
            throw AssertionError("DrawerState anchors must be immutable")
        } catch (expected: UnsupportedOperationException) {
            assertEquals(2, state.anchors.size)
        }
    }

    @Test fun drawerStateRetainsDataClassCopyDestructuringAndValueSemantics() {
        val anchors = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        val state = DrawerState("half", 500, anchors)
        val duplicate = state.copy()

        assertEquals(state, duplicate)
        assertEquals(state.hashCode(), duplicate.hashCode())
        val (anchorId, height, stateAnchors, dragging, animating, target) = state
        assertEquals("half", anchorId)
        assertEquals(500, height)
        assertEquals(anchors, stateAnchors)
        assertEquals(false, dragging)
        assertEquals(false, animating)
        assertEquals(null, target)
    }

    @Test fun drawerStateRequiresCurrentAnchorToBelongToSnapshot() {
        val anchors = DrawerAnchorResolver.resolve(ThreeStageAnchorStrategy(), input)
        try {
            DrawerState("missing", 500, anchors)
            throw AssertionError("Expected missing current anchor to be rejected")
        } catch (expected: IllegalArgumentException) {
            assertTrue(expected.message.orEmpty().contains("must exist"))
        }
    }


    @Test fun customStrategyDefensivelySnapshotsConstructorAnchors() {
        val source = mutableListOf(
            DrawerAnchor("peek", 120, DrawerAnchorState.PEEK),
            DrawerAnchor("expanded", 900, DrawerAnchorState.EXPANDED)
        )
        val strategy = CustomAnchorStrategy(source)

        source.clear()
        assertEquals(listOf("peek", "expanded"), strategy.anchors.map { it.id })
        assertEquals(listOf(120, 900), strategy.resolve(input).map { it.heightPx })
    }

    @Test fun customStrategyCopyCreatesAnIndependentImmutableSnapshot() {
        val original = CustomAnchorStrategy(
            listOf(DrawerAnchor("peek", 120, DrawerAnchorState.PEEK))
        )
        val replacement = mutableListOf(
            DrawerAnchor("expanded", 900, DrawerAnchorState.EXPANDED)
        )
        val copied = original.copy(anchors = replacement)

        replacement.clear()
        assertEquals(listOf("peek"), original.anchors.map { it.id })
        assertEquals(listOf("expanded"), copied.anchors.map { it.id })
        assertEquals(original, original.copy())
    }

    @Test fun resolverDetachesSnapshotsFromThirdPartyMutableStrategyOutput() {
        val mutableOutput = mutableListOf(
            DrawerAnchor("peek", 120, DrawerAnchorState.PEEK),
            DrawerAnchor("expanded", 900, DrawerAnchorState.EXPANDED)
        )
        val strategy = object : DrawerAnchorStrategy {
            override val id = "mutable-output"
            override fun resolve(input: DrawerAnchorInput): List<DrawerAnchor> = mutableOutput
        }

        val resolved = DrawerAnchorResolver.resolve(strategy, input)
        mutableOutput.clear()

        assertEquals(listOf("peek", "expanded"), resolved.map { it.id })
    }

}
