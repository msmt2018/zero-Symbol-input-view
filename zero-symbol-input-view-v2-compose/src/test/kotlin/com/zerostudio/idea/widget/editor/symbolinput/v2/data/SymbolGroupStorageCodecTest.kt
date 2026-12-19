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
package com.zerostudio.idea.widget.editor.symbolinput.v2.data

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolEntry
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class SymbolGroupStorageCodecTest {
    @Test
    fun decodeRepairsDuplicateIdsAcrossGroupsWithoutChangingActionsOrStableIds() {
        val groups = listOf(
            SymbolGroup("one", "One", listOf(
                SymbolEntry(10L, "A", SymbolAction.InsertText("a")),
                SymbolEntry(11L, "B", SymbolAction.InsertText("b"))
            )),
            SymbolGroup("two", "Two", listOf(
                SymbolEntry(10L, "C", SymbolAction.InsertText("c")),
                SymbolEntry(1L, "Existing low ID", SymbolAction.InsertText("reserved")),
                SymbolEntry(12L, "D", SymbolAction.InsertText("d"))
            ))
        )

        // Simulate an early V2 snapshot written before repository-wide ID uniqueness.
        val earlyV2 = SymbolGroupBundleCodec.encode(groups)
        val decoded = SymbolGroupStorageCodec.decode(earlyV2)

        assertEquals(listOf(10L, 11L), decoded[0].symbols.map { it.id })
        assertEquals(listOf(2L, 1L, 12L), decoded[1].symbols.map { it.id })
        assertEquals(
            listOf("a", "b", "c", "reserved", "d"),
            decoded.flatMap { it.symbols }.map { (it.shortAction as SymbolAction.InsertText).template }
        )
        assertEquals(5, decoded.flatMap { it.symbols }.map { it.id }.distinct().size)
    }

    @Test
    fun encodeRejectsDuplicateIdsAcrossDifferentGroups() {
        val groups = listOf(
            SymbolGroup("one", "One", listOf(SymbolEntry(7L, "A", SymbolAction.InsertText("a")))),
            SymbolGroup("two", "Two", listOf(SymbolEntry(7L, "B", SymbolAction.InsertText("b"))))
        )

        assertEquals(true, runCatching { SymbolGroupStorageCodec.encode(groups) }.isFailure)
    }

    @Test
    fun decodeKeepsAllAlreadyUniqueIdsUnchanged() {
        val groups = listOf(
            SymbolGroup("one", "One", listOf(SymbolEntry(41L, "A", SymbolAction.InsertText("a")))),
            SymbolGroup("two", "Two", listOf(SymbolEntry(99L, "B", SymbolAction.InsertText("b"))))
        )

        val decoded = SymbolGroupStorageCodec.decode(SymbolGroupStorageCodec.encode(groups))

        assertEquals(listOf(41L, 99L), decoded.flatMap { it.symbols }.map { it.id })
    }
}
