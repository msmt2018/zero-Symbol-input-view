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
package com.zerostudio.idea.widget.drawer.navigation

import org.junit.Assert.*
import org.junit.Test

class DrawerNavigationConfigContractTest {
    @Test fun indicatorAcceptsBoundaryValues() {
        assertEquals(0f, DrawerIndicatorStyle(heightDp = 0f, widthFraction = 0f, cornerRadiusDp = 0f).widthFraction)
        assertEquals(1f, DrawerIndicatorStyle(widthFraction = 1f).widthFraction)
    }

    @Test fun indicatorRejectsInvalidDimensionsAndFractions() {
        assertThrows(IllegalArgumentException::class.java) { DrawerIndicatorStyle(heightDp = -1f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerIndicatorStyle(widthFraction = -0.01f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerIndicatorStyle(widthFraction = 1.01f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerIndicatorStyle(cornerRadiusDp = -1f) }
    }

    @Test fun navigationConfigValidatesSizingAndTextScales() {
        assertThrows(IllegalArgumentException::class.java) { DrawerNavigationConfig(itemMinWidthDp = -1f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerNavigationConfig(itemHorizontalPaddingDp = -1f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerNavigationConfig(itemVerticalPaddingDp = -1f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerNavigationConfig(titleTextSizeSp = 0f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerNavigationConfig(selectedTitleTextSizeSp = -1f) }
        assertThrows(IllegalArgumentException::class.java) { DrawerNavigationConfig(itemMinWidthDp = Float.POSITIVE_INFINITY) }
    }

    @Test fun navigationModesAndVisibilityFlagsAreIndependent() {
        val config = DrawerNavigationConfig(
            enabled = false,
            placement = DrawerNavigationPlacement.HIDDEN,
            scrollable = false,
            showTitles = false,
            showIcons = true,
            selectedTitleBold = true,
            keepSelectedPageVisible = false,
            showInPeekPanel = true
        )
        assertFalse(config.enabled)
        assertEquals(DrawerNavigationPlacement.HIDDEN, config.placement)
        assertFalse(config.scrollable)
        assertFalse(config.showTitles)
        assertTrue(config.showIcons)
        assertTrue(config.selectedTitleBold)
        assertFalse(config.keepSelectedPageVisible)
        assertTrue(config.showInPeekPanel)
    }
}
