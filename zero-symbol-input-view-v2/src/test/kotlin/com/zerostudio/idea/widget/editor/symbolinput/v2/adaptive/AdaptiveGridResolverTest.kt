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

class AdaptiveGridResolverTest {
    @Test fun compactWindowsReflowToFitMinimumCellWidth() {
        val spec = AdaptiveGridResolver.resolve(
            window = WindowAdaptiveInfo(360f, 800f),
            preferredColumns = 12,
            minimumCellWidthDp = 40f,
            baseHorizontalSpacingDp = 2
        )
        assertEquals(8, spec.columnCount)
        assertEquals(2, spec.horizontalSpacingDp)
        assertEquals(2, spec.verticalSpacingDp)
    }

    @Test fun expandedWindowsUseMoreColumnsWithoutExceedingConfiguredMaximum() {
        val spec = AdaptiveGridResolver.resolve(
            window = WindowAdaptiveInfo(1000f, 800f),
            preferredColumns = 18,
            minimumCellWidthDp = 40f,
            baseHorizontalSpacingDp = 2
        )
        assertEquals(18, spec.columnCount)
        assertEquals(5, spec.horizontalSpacingDp)
        assertEquals(5, spec.verticalSpacingDp)
    }

    @Test fun fixedDimensionModePreservesConfiguredColumnsAndSpacing() {
        val spec = AdaptiveGridResolver.resolve(
            window = WindowAdaptiveInfo(360f, 800f),
            preferredColumns = 12,
            minimumCellWidthDp = 40f,
            baseHorizontalSpacingDp = -8,
            adaptive = false
        )
        assertEquals(12, spec.columnCount)
        assertEquals(-8, spec.horizontalSpacingDp)
        assertEquals(-8, spec.verticalSpacingDp)
    }


    @Test fun horizontalAndVerticalSpacingCanUseDifferentBaseValues() {
        val spec = AdaptiveGridResolver.resolve(
            window = WindowAdaptiveInfo(1000f, 800f),
            preferredColumns = 12,
            minimumCellWidthDp = 40f,
            baseHorizontalSpacingDp = 2,
            baseVerticalSpacingDp = 6
        )
        assertEquals(5, spec.horizontalSpacingDp)
        assertEquals(9, spec.verticalSpacingDp)
    }


    @Test fun explicitColumnPreferenceIsNotSilentlyReducedOnCompactWindows() {
        val spec = AdaptiveGridResolver.resolve(
            window = WindowAdaptiveInfo(360f, 800f),
            preferredColumns = 6,
            minimumCellWidthDp = 48f,
            baseHorizontalSpacingDp = 2,
            lockColumnCount = true
        )
        assertEquals(6, spec.columnCount)
    }

    @Test fun acceptsFullPersistedSpacingRangeWithoutCrashingDuringLayout() {
        val minimum = AdaptiveGridResolver.resolve(
            WindowAdaptiveInfo(360f, 800f), 10, 40f, -24,
            baseVerticalSpacingDp = -24, lockColumnCount = true
        )
        assertEquals(-24, minimum.horizontalSpacingDp)
        assertEquals(-24, minimum.verticalSpacingDp)
        val maximum = AdaptiveGridResolver.resolve(
            WindowAdaptiveInfo(1000f, 800f), 10, 40f, 48,
            baseVerticalSpacingDp = 48, lockColumnCount = true
        )
        assertEquals(48, maximum.horizontalSpacingDp)
        assertEquals(48, maximum.verticalSpacingDp)
    }

    @Test fun outOfRangeRuntimeSpacingIsClampedInsteadOfCrashingLayout() {
        val spec = AdaptiveGridResolver.resolve(
            window = WindowAdaptiveInfo(360f, 800f),
            preferredColumns = 10,
            minimumCellWidthDp = 40f,
            baseHorizontalSpacingDp = -100,
            baseVerticalSpacingDp = 100,
            lockColumnCount = true
        )
        assertEquals(-24, spec.horizontalSpacingDp)
        assertEquals(48, spec.verticalSpacingDp)
    }

    @Test fun gridAlwaysKeepsAtLeastOneColumn() {
        val spec = AdaptiveGridResolver.resolve(
            window = WindowAdaptiveInfo(100f, 800f),
            preferredColumns = 12,
            minimumCellWidthDp = 48f,
            baseHorizontalSpacingDp = 24
        )
        assertEquals(1, spec.columnCount)
    }
}
