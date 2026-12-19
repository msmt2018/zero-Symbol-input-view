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
package com.zerostudio.idea.widget.editor.symbolinput.v2.state

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.DrawerConfig
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolEntry
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolGroup
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction
import org.junit.Assert.assertEquals
import org.junit.Test

class DrawerGeometryTest {
    private val config = DrawerConfig(columns = 4, collapsedRows = 2, cellHeightDp = 30)

    @Test
    fun collapsedHeightUsesConfiguredRows() {
        assertEquals(70, DrawerGeometry.collapsedHeightPx(config, 1f))
    }

    @Test
    fun collapsedHeightTracksConfiguredRowsInsteadOfAViewHardcodedRowCount() {
        listOf(1, 2, 3, 5, 8).forEach { rows ->
            val configured = config.copy(collapsedRows = rows)
            assertEquals(
                DrawerGeometry.gridHeightPx(rows, configured, 1f),
                DrawerGeometry.collapsedHeightPx(configured, 1f)
            )
        }
    }

    @Test
    fun expandedHeightUsesLargestGroup() {
        val groups = listOf(group("a", 5), group("b", 9))
        assertEquals(102, DrawerGeometry.expandedHeightPx(groups, config, 1f))
    }

    @Test
    fun minimumTouchTargetContributesToGridHeight() {
        val accessible = config.copy(minimumTouchTargetDp = 48)
        assertEquals(106, DrawerGeometry.collapsedHeightPx(accessible, 1f))
    }

    @Test
    fun expandedHeightRespectsConfiguredMaximum() {
        val limited = config.copy(maxExpandedHeightDp = 120)
        val groups = listOf(group("large", 100))
        assertEquals(94, DrawerGeometry.expandedHeightPx(groups, limited, 1f))
    }

    @Test
    fun indicatorRevealIsClampedAndInterpolated() {
        assertEquals(0f, DrawerGeometry.indicatorReveal(0f), 0.0001f)
        assertEquals(0.315f, DrawerGeometry.indicatorReveal(0.315f), 0.0001f)
        assertEquals(1f, DrawerGeometry.indicatorReveal(1f), 0.0001f)
    }

    private fun group(id: String, count: Int) = SymbolGroup(
        id = id,
        title = id,
        symbols = (0 until count).map {
            SymbolEntry(it.toLong(), it.toString(), SymbolAction.InsertText(it.toString()))
        }
    )
}
