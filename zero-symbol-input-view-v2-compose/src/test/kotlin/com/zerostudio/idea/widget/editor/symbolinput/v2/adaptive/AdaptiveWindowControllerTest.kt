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

class AdaptiveWindowControllerTest {
    private fun info(width: Float, height: Float) = WindowAdaptiveInfo(
        widthDp = width,
        heightDp = height,
        density = 1f,
        insets = WindowInsetsDp(),
        foldingFeature = FoldingFeatureInfo()
    )

    @Test
    fun updatePublishesObservableSnapshotWithoutListenerRegistration() {
        val initial = info(400f, 800f)
        val updated = info(720f, 540f)
        val controller = AdaptiveWindowController(initial)

        assertEquals(initial, controller.snapshot)
        controller.update(updated)

        assertEquals(updated, controller.snapshot)
        assertEquals(updated, controller.latest())
    }

    @Test
    fun equalSnapshotDoesNotReplacePublishedValue() {
        val initial = info(400f, 800f)
        val controller = AdaptiveWindowController(initial)

        controller.update(initial)

        assertEquals(initial, controller.snapshot)
    }
    @Test
    fun reentrantUpdateIsDeliveredAfterCurrentSnapshotToEveryListener() {
        val initial = info(400f, 800f)
        val first = info(600f, 800f)
        val second = info(840f, 800f)
        val controller = AdaptiveWindowController(initial)
        val firstObserver = mutableListOf<Float>()
        val secondObserver = mutableListOf<Float>()
        var reentered = false

        controller.addListener(emitCurrent = false) { snapshot ->
            firstObserver += snapshot.widthDp
            if (snapshot == first && !reentered) {
                reentered = true
                controller.update(second)
            }
        }
        controller.addListener(emitCurrent = false) { snapshot ->
            secondObserver += snapshot.widthDp
        }

        controller.update(first)

        assertEquals(listOf(600f, 840f), firstObserver)
        assertEquals(listOf(600f, 840f), secondObserver)
        assertEquals(second, controller.snapshot)
    }

    @Test
    fun refreshReemitsLatestSnapshotAndClosedListenersAreNotCalled() {
        val initial = info(400f, 800f)
        val updated = info(720f, 540f)
        val controller = AdaptiveWindowController(initial)
        val received = mutableListOf<WindowAdaptiveInfo>()
        val subscription = controller.addListener(emitCurrent = false) {
            received += it
        }

        controller.update(updated)
        controller.refresh()

        assertEquals(listOf(updated, updated), received)

        subscription.close()
        controller.update(info(900f, 700f))
        controller.refresh()

        assertEquals(listOf(updated, updated), received)
    }

}
