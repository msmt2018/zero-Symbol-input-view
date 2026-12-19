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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerNavigationConfigTest {
    @Test fun defaultsProvideOptionalTopScrollableNavigation() {
        val config = DrawerNavigationConfig()
        assertTrue(config.enabled)
        assertEquals(DrawerNavigationPlacement.TOP, config.placement)
        assertTrue(config.scrollable)
        assertTrue(config.showTitles)
        assertFalse(config.showIcons)
        assertFalse(config.showInPeekPanel)
    }

    @Test fun indicatorSupportsLinePillAndHiddenModes() {
        assertEquals(DrawerIndicatorShape.LINE, DrawerIndicatorStyle().shape)
        assertEquals(DrawerIndicatorShape.PILL, DrawerIndicatorStyle(shape = DrawerIndicatorShape.PILL).shape)
        assertEquals(DrawerIndicatorShape.NONE, DrawerIndicatorStyle(shape = DrawerIndicatorShape.NONE).shape)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOutOfRangeIndicatorWidth() {
        DrawerIndicatorStyle(widthFraction = 1.2f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveNavigationTextSize() {
        DrawerNavigationConfig(titleTextSizeSp = 0f)
    }
}
