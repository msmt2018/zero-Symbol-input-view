/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.drawer.navigation

import com.zerostudio.idea.widget.drawer.panel.DrawerPanelContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawerNavigationControllerTest {
    private fun page(id: String) = DrawerPage(id, id, DrawerPanelContent { })

    @Test fun composeStatePublishesImmutableNavigationSnapshots() {
        val controller = DrawerNavigationController()
        assertEquals(null, controller.state.selectedPageId)
        controller.submitPages(listOf(page("first"), page("second")))
        assertEquals(listOf("first", "second"), controller.state.pageIds)
        assertEquals("first", controller.state.selectedPageId)
        controller.selectPage("second")
        assertEquals("second", controller.state.selectedPageId)
    }

    @Test
    fun publishedSnapshotPageIdsCannotBeMutatedByConsumers() {
        val controller = DrawerNavigationController()
        controller.submitPages(listOf(page("first"), page("second")))
        val published = controller.state

        assertThrows(UnsupportedOperationException::class.java) {
            (published.pageIds as MutableList<String>).clear()
        }
        assertEquals(listOf("first", "second"), controller.state.pageIds)
    }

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

    @Test
    fun listenerCallbacksRunSynchronouslyOnTheCallingThread() {
        val controller = DrawerNavigationController()
        val caller = Thread.currentThread()
        val callbackThreads = mutableListOf<Thread>()
        val listener = DrawerNavigationController.Listener { _, _ ->
            callbackThreads += Thread.currentThread()
        }

        controller.addListener(listener)
        controller.submitPages(listOf(page("a")))

        assertEquals(listOf(caller, caller), callbackThreads)
    }

    @Test
    fun addingSameNavigationListenerTwiceDoesNotDuplicateSubscription() {
        val controller = DrawerNavigationController()
        var calls = 0
        val listener = DrawerNavigationController.Listener { _, _ -> calls++ }

        controller.addListener(listener)
        controller.addListener(listener)
        controller.submitPages(listOf(page("a")))

        assertEquals(2, calls)
    }

    @Test
    fun distinctListenersThatCompareEqualRemainIndependentSubscriptions() {
        class EqualListener(
            private val onChanged: () -> Unit
        ) : DrawerNavigationController.Listener {
            override fun onNavigationChanged(
                snapshot: DrawerNavigationSnapshot,
                selectedIndex: Int
            ) = onChanged()

            override fun equals(other: Any?) = other is EqualListener
            override fun hashCode() = 0
        }

        val controller = DrawerNavigationController()
        var firstCalls = 0
        var secondCalls = 0
        val first = EqualListener { firstCalls++ }
        val second = EqualListener { secondCalls++ }

        controller.addListener(first)
        controller.addListener(second)
        assertEquals(1, firstCalls)
        assertEquals(1, secondCalls)

        controller.submitPages(listOf(page("first"), page("second")))
        assertEquals(2, firstCalls)
        assertEquals(2, secondCalls)

        controller.selectPage("second")
        assertEquals(3, firstCalls)
        assertEquals(3, secondCalls)

        controller.removeListener(first)
        controller.selectPage("first")
        assertEquals(3, firstCalls)
        assertEquals(4, secondCalls)
    }

    @Test
    fun listenerRejectingInitialNavigationSnapshotIsNotRegistered() {
        val controller = DrawerNavigationController()
        var calls = 0
        val listener = DrawerNavigationController.Listener { _, _ ->
            calls++
            throw IllegalStateException("initial snapshot rejected")
        }

        try {
            controller.addListener(listener)
            throw AssertionError("Expected initial listener failure")
        } catch (expected: IllegalStateException) {
            assertEquals("initial snapshot rejected", expected.message)
        }

        controller.submitPages(listOf(page("a")))
        assertEquals(1, calls)
    }

    @Test
    fun failingObserverDoesNotBlockOtherNavigationObservers() {
        val controller = DrawerNavigationController()
        val observed = mutableListOf<String?>()
        controller.addListener { snapshot, _ ->
            if (snapshot.selectedPageId == "a") {
                throw IllegalStateException("observer failure")
            }
        }
        controller.addListener { snapshot, _ ->
            if (snapshot.selectedPageId != null) observed += snapshot.selectedPageId
        }

        try {
            controller.submitPages(listOf(page("a"), page("b")))
            throw AssertionError("Expected observer failure to be reported")
        } catch (expected: IllegalStateException) {
            assertEquals("observer failure", expected.message)
        }

        assertEquals(listOf("a"), observed)
        assertEquals("a", controller.selectedPage()?.id)
    }

    @Test
    fun reentrantSelectionIsDeliveredAfterCurrentSnapshotToEveryObserver() {
        val controller = DrawerNavigationController()
        val firstObserver = mutableListOf<String?>()
        val secondObserver = mutableListOf<String?>()
        var reentered = false

        controller.addListener { snapshot, _ ->
            firstObserver += snapshot.selectedPageId
            if (snapshot.selectedPageId == "first" && !reentered) {
                reentered = true
                assertTrue(controller.selectPage("second"))
            }
        }
        controller.addListener { snapshot, _ ->
            secondObserver += snapshot.selectedPageId
        }

        controller.submitPages(listOf(page("first"), page("second")))

        assertEquals(listOf(null, "first", "second"), firstObserver)
        assertEquals(listOf(null, "first", "second"), secondObserver)
        assertEquals("second", controller.state.selectedPageId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicatePageIds() {
        DrawerNavigationController().submitPages(listOf(page("same"), page("same")))
    }
}
