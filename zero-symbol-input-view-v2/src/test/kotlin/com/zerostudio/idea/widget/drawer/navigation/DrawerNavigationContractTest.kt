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

import android.view.View
import com.zerostudio.idea.widget.drawer.panel.DrawerPanelContent
import org.junit.Assert.*
import org.junit.Test

class DrawerNavigationContractTest {
    private fun page(id: String, title: String = id) = DrawerPage(id, title, object : DrawerPanelContent {
        override fun createView(): View = error("Navigation must not instantiate page views")
    })

    @Test fun pageRejectsBlankIdAndEmptyTitle() {
        assertThrows(IllegalArgumentException::class.java) { page(" ") }
        assertThrows(IllegalArgumentException::class.java) { page("valid", "") }
    }

    @Test fun submittedPageListsAndSnapshotsAreDefensiveCopies() {
        val source = mutableListOf(page("one"), page("two"))
        val controller = DrawerNavigationController()
        controller.submitPages(source)
        source.clear()
        assertEquals(listOf("one", "two"), controller.pages().map { it.id })
        val snapshot = controller.snapshot()
        snapshot.pageIds.toMutableList().clear()
        assertEquals(listOf("one", "two"), controller.snapshot().pageIds)
    }

    @Test fun selectionCanBePreservedOrResetWhenPageDisappears() {
        val controller = DrawerNavigationController()
        controller.submitPages(listOf(page("one"), page("two")))
        assertTrue(controller.selectPage("two"))
        controller.submitPages(listOf(page("three"), page("two")), preserveSelection = true)
        assertEquals("two", controller.selectedPage()?.id)
        controller.submitPages(listOf(page("three"), page("four")), preserveSelection = false)
        assertEquals("three", controller.selectedPage()?.id)
        assertEquals(0, controller.selectedIndex())
    }

    @Test fun selectingCurrentPageDoesNotDispatchDuplicateChange() {
        val controller = DrawerNavigationController()
        controller.submitPages(listOf(page("one")))
        var calls = 0
        controller.addListener { _, _ -> calls++ }
        assertTrue(controller.selectPage("one"))
        assertEquals(1, calls)
    }

    @Test fun listenerRemovalIsIdempotentAndStopsFutureNotifications() {
        val controller = DrawerNavigationController()
        var calls = 0
        val listener = DrawerNavigationController.Listener { _, _ -> calls++ }
        controller.addListener(listener)
        controller.removeListener(listener)
        controller.removeListener(listener)
        controller.submitPages(listOf(page("one")))
        assertEquals(1, calls)
    }

    @Test fun listenerCanRemoveItselfDuringDispatch() {
        val controller = DrawerNavigationController()
        var calls = 0
        lateinit var listener: DrawerNavigationController.Listener
        listener = DrawerNavigationController.Listener { _, _ ->
            calls++
            controller.removeListener(listener)
        }
        controller.addListener(listener)
        controller.submitPages(listOf(page("one")))
        controller.submitPages(listOf(page("two")))
        assertEquals(1, calls)
    }

    @Test fun invalidPageReplacementDoesNotDestroyCurrentSelection() {
        val controller = DrawerNavigationController()
        controller.submitPages(listOf(page("one"), page("two")))
        controller.selectPage("two")
        assertThrows(IllegalArgumentException::class.java) {
            controller.submitPages(listOf(page("duplicate"), page("duplicate")))
        }
        assertEquals(listOf("one", "two"), controller.pages().map { it.id })
        assertEquals("two", controller.selectedPage()?.id)
    }

    @Test fun snapshotTracksIdsAndSelectedIndexAcrossEmptyState() {
        val controller = DrawerNavigationController()
        assertEquals(-1, controller.selectedIndex())
        assertEquals(DrawerNavigationSnapshot(null, emptyList()), controller.snapshot())
        controller.submitPages(emptyList())
        assertNull(controller.selectedPage())
        assertEquals(-1, controller.selectedIndex())
    }
}
