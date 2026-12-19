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
import org.junit.Test

class AdaptiveDimensionsTest {
    @Test fun scalesDecorativeDimensionsByWindowClass() {
        assertEquals(96f, AdaptiveDimensions(WindowAdaptiveInfo(400f, 800f)).dp(100f), 0.001f)
        assertEquals(100f, AdaptiveDimensions(WindowAdaptiveInfo(700f, 800f)).dp(100f), 0.001f)
        assertEquals(106f, AdaptiveDimensions(WindowAdaptiveInfo(1000f, 800f)).dp(100f), 0.001f)
    }

    @Test fun preservesMinimumTouchTarget() {
        val dimensions = AdaptiveDimensions(WindowAdaptiveInfo(400f, 800f))
        assertEquals(48f, dimensions.touchTargetDp(40f), 0.001f)
        assertEquals(48f, dimensions.touchTargetDp(48f), 0.001f)
    }

    @Test fun convertsScaledDimensionsToPixels() {
        val dimensions = AdaptiveDimensions(WindowAdaptiveInfo(1000f, 800f, density = 2f))
        assertEquals(212, dimensions.px(100f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteDimensionPolicyScale() {
        AdaptiveDimensionPolicy(compactScale = Float.POSITIVE_INFINITY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteTouchTargetPolicy() {
        AdaptiveDimensionPolicy(minimumTouchTargetDp = Float.NaN)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteMaximumDimension() {
        AdaptiveDimensionPolicy(maximumScaledDimensionDp = Float.POSITIVE_INFINITY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteDimensionInput() {
        AdaptiveDimensions(WindowAdaptiveInfo(400f, 800f)).dp(Float.POSITIVE_INFINITY)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonFiniteTouchTargetInput() {
        AdaptiveDimensions(WindowAdaptiveInfo(400f, 800f)).touchTargetDp(Float.NaN)
    }

    @Test
    fun pixelConversionSaturatesInsteadOfOverflowing() {
        val dimensions = AdaptiveDimensions(WindowAdaptiveInfo(1000f, 800f, density = Float.MAX_VALUE))
        assertEquals(Int.MAX_VALUE, dimensions.px(100f))
    }

}
