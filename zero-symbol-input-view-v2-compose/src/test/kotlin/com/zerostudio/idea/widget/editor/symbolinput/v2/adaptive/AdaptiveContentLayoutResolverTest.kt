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

class AdaptiveContentLayoutResolverTest {
    @Test fun contentMetricsExpandWithTheCurrentWindowClass() {
        val compact = AdaptiveContentLayoutResolver.resolve(WindowAdaptiveInfo(400f, 800f))
        val medium = AdaptiveContentLayoutResolver.resolve(WindowAdaptiveInfo(700f, 900f))
        val expanded = AdaptiveContentLayoutResolver.resolve(WindowAdaptiveInfo(1000f, 800f))

        assertEquals(12f, compact.horizontalPaddingDp)
        assertEquals(24f, medium.horizontalPaddingDp)
        assertEquals(32f, expanded.horizontalPaddingDp)
        assertEquals(1, compact.cardColumns)
        assertEquals(1, medium.cardColumns)
        assertEquals(2, expanded.cardColumns)
    }

    @Test fun contentWidthAndDialogWidthAreBoundedByTheAvailableWindow() {
        val info = WindowAdaptiveInfo(1600f, 1000f, density = 2f)
        val spec = AdaptiveContentLayoutResolver.resolve(info)
        val dialogWidth = AdaptiveContentLayoutResolver.resolveDialogWidthPx(
            windowWidthPx = 3200,
            density = 2f,
            window = info
        )
        assertEquals(1440f, spec.maxContentWidthDp)
        assertTrue(dialogWidth <= 2880)
        assertTrue(dialogWidth > 0)
    }

    @Test fun narrowSplitWindowNeverProducesDialogWiderThanItsWindow() {
        val info = WindowAdaptiveInfo(520f, 800f, density = 2f)
        val width = AdaptiveContentLayoutResolver.resolveDialogWidthPx(
            windowWidthPx = 1040,
            density = 2f,
            window = info
        )
        assertTrue(width <= 1040)
        assertEquals(998, width)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidDialogDensity() {
        AdaptiveContentLayoutResolver.resolveDialogWidthPx(100, 0f, WindowAdaptiveInfo(400f, 800f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfiniteContentWidthPolicy() {
        AdaptiveContentLayoutPolicy(compactMaxWidthDp = Float.POSITIVE_INFINITY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNanPaddingPolicy() {
        AdaptiveContentLayoutPolicy(mediumPaddingDp = Float.NaN)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfiniteDialogFraction() {
        AdaptiveContentLayoutSpec(
            maxContentWidthDp = 500f,
            horizontalPaddingDp = 12f,
            verticalSpacingDp = 8f,
            cardColumns = 1,
            dialogWidthFraction = Float.POSITIVE_INFINITY
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInfiniteDialogDensity() {
        AdaptiveContentLayoutResolver.resolveDialogWidthPx(
            100, Float.POSITIVE_INFINITY, WindowAdaptiveInfo(400f, 800f)
        )
    }
}
