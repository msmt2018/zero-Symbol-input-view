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
package com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveLayoutResolverTest {
    @Test fun listDetailUsesSinglePaneUntilExpandedWidth() {
        assertEquals(
            PaneArrangement.SINGLE,
            AdaptiveLayoutResolver.resolve(WindowAdaptiveInfo(700f, 900f), CanonicalLayoutType.LIST_DETAIL).arrangement
        )
        assertEquals(
            PaneArrangement.SIDE_BY_SIDE,
            AdaptiveLayoutResolver.resolve(WindowAdaptiveInfo(840f, 900f), CanonicalLayoutType.LIST_DETAIL).arrangement
        )
    }

    @Test fun feedColumnsFollowAvailableWidthAndRemainBounded() {
        assertEquals(1, AdaptiveLayoutResolver.resolve(WindowAdaptiveInfo(500f, 900f), CanonicalLayoutType.FEED).feedColumnCount)
        assertEquals(2, AdaptiveLayoutResolver.resolve(WindowAdaptiveInfo(600f, 900f), CanonicalLayoutType.FEED).feedColumnCount)
        assertEquals(4, AdaptiveLayoutResolver.resolve(WindowAdaptiveInfo(1800f, 900f), CanonicalLayoutType.FEED).feedColumnCount)
    }

    @Test fun supportingPaneIsStackedOnCompactAndSplitOnMedium() {
        val compact = AdaptiveLayoutResolver.resolve(WindowAdaptiveInfo(400f, 900f), CanonicalLayoutType.SUPPORTING_PANE)
        val medium = AdaptiveLayoutResolver.resolve(WindowAdaptiveInfo(700f, 900f), CanonicalLayoutType.SUPPORTING_PANE)
        assertEquals(PaneArrangement.STACKED, compact.arrangement)
        assertEquals(PaneArrangement.MAIN_WITH_SUPPORTING, medium.arrangement)
        assertEquals(0.7f, medium.primaryPaneWeight)
        assertEquals(0.3f, medium.secondaryPaneWeight)
    }

    @Test fun separatingFoldCanEnableDualPaneWithinNarrowWindow() {
        val fold = FoldingFeatureInfo(
            posture = WindowPosture.HALF_OPENED,
            isSeparating = true,
            boundsLeftDp = 390f,
            boundsRightDp = 410f,
            boundsBottomDp = 800f
        )
        val spec = AdaptiveLayoutResolver.resolve(
            WindowAdaptiveInfo(800f, 900f, foldingFeature = fold),
            CanonicalLayoutType.LIST_DETAIL
        )
        assertEquals(PaneArrangement.SIDE_BY_SIDE, spec.arrangement)
        assertTrue(spec.useHingeAsBoundary)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfiniteLayoutBreakpoint() {
        AdaptiveLayoutPolicy(listDetailBreakpointDp = Float.POSITIVE_INFINITY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNanPaneWeight() {
        AdaptiveLayoutPolicy(supportingPaneMainWeight = Float.NaN)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfiniteResolvedPaneWeight() {
        AdaptiveLayoutSpec(
            layoutType = CanonicalLayoutType.SUPPORTING_PANE,
            arrangement = PaneArrangement.MAIN_WITH_SUPPORTING,
            primaryPaneWeight = Float.POSITIVE_INFINITY
        )
    }

}
