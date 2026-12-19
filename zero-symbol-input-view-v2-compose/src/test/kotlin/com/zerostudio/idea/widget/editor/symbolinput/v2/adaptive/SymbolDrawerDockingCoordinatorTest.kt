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

import com.zerostudio.idea.widget.editor.symbolinput.v2.settings.SymbolDrawerSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolDrawerDockingCoordinatorTest {
    @Test
    fun reentrantWindowUpdateIsDeliveredAfterCurrentLayout() {
        val widths = mutableListOf<Float>()
        lateinit var coordinator: SymbolDrawerDockingCoordinator
        var updated = false
        coordinator = SymbolDrawerDockingCoordinator(
            initialWindow = window(400),
            settings = SymbolDrawerSettings(
                largeScreenLayoutMode = com.zerostudio.idea.widget.editor.symbolinput.v2.settings.LargeScreenLayoutMode.SIDE
            ),
            bottomCollapsedHeightDp = 48f,
            bottomExpandedHeightDp = 240f
        ) { layout ->
            widths += layout.expandedExtentDp
            if (layout.remainingEditorWidthDp == 360f && !updated) {
                updated = true
                coordinator.updateWindow(window(800))
            }
        }

        coordinator.updateWindow(window(600))

        assertEquals(listOf(240f, 440f), widths)
    }

    @Test
    fun invalidBottomGeometryIsRejectedBeforeStateMutation() {
        val widths = mutableListOf<Float>()
        val coordinator = SymbolDrawerDockingCoordinator(
            initialWindow = window(400),
            settings = SymbolDrawerSettings(),
            bottomCollapsedHeightDp = 48f,
            bottomExpandedHeightDp = 240f
        ) { widths += it.collapsedExtentDp }

        assertTrue(runCatching {
            coordinator.updateBottomGeometry(Float.POSITIVE_INFINITY, 300f)
        }.isFailure)
        coordinator.refresh()

        assertEquals(listOf(48f), widths)
    }

    private fun window(width: Int) = WindowAdaptiveInfo(
        widthDp = width.toFloat(),
        heightDp = 700f
    )
}
