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

import com.zerostudio.idea.widget.drawer.panel.DrawerPanelContent
import android.view.View
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerNavigationControllerTest {
    private fun page(id: String) = DrawerPage(id, id, object : DrawerPanelContent {
        override fun createView(): View = error("View must not be created by navigation state")
    })

    @Test fun selectsPagesAndPreservesSelectionAcrossUpdates() {
        val controller = DrawerNavigationController()
        controller.submitPages(listOf(page("one"), page("two")))
        assertEquals("one", controller.selectedPage()?.id)
        assertTrue(controller.selectPage("two"))
        controller.submitPages(listOf(page("two"), page("three")))
        assertEquals("two", controller.selectedPage()?.id)
    }

    @Test fun rejectsUnknownPageAndInvalidIndex() {
        val controller = DrawerNavigationController()
        controller.submitPages(listOf(page("one")))
        assertFalse(controller.selectPage("missing"))
        assertFalse(controller.selectPage(4))
        assertEquals(0, controller.selectedIndex())
    }

    @Test fun observersReceiveInitialAndUpdatedSnapshots() {
        val controller = DrawerNavigationController()
        val selected = mutableListOf<String?>()
        val listener = DrawerNavigationController.Listener { snapshot, _ ->
            selected += snapshot.selectedPageId
        }
        controller.addListener(listener)
        controller.submitPages(listOf(page("a"), page("b")))
        controller.selectPage("b")
        controller.removeListener(listener)
        assertEquals(listOf(null, "a", "b"), selected)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicatePageIds() {
        DrawerNavigationController().submitPages(listOf(page("same"), page("same")))
    }
}
