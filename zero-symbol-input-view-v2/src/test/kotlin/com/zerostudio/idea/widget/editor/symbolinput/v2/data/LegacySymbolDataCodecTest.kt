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

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.ClipboardOperation
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction
import org.junit.Assert.assertEquals
import org.junit.Test

class LegacySymbolDataCodecTest {
    @Test
    fun decodeAllocatesSymbolIdsAcrossAllGroupsAndPreservesLegacyActions() {
        val json = """
            [
              {"n":"First","d":[{"a":0,"b":"A","c":"alpha"},{"a":3,"b":"B"}]},
              {"n":"Second","d":[{"a":7,"b":"C","c":"payload"}]}
            ]
        """.trimIndent()

        val groups = LegacySymbolDataCodec.decode(json)

        assertEquals(listOf(1L, 2L), groups[0].symbols.map { it.id })
        assertEquals(listOf(3L), groups[1].symbols.map { it.id })
        assertEquals(listOf(1L, 2L, 3L), groups.flatMap { it.symbols }.map { it.id })
        assertEquals(0, groups[0].symbols[0].legacyShortActionId)
        assertEquals("alpha", groups[0].symbols[0].legacyShortText)
        assertEquals(3, groups[0].symbols[1].legacyShortActionId)
        assertEquals(7, groups[1].symbols[0].legacyShortActionId)
        assertEquals("payload", groups[1].symbols[0].legacyShortText)
    }

    @Test fun historicalClipboardActionIdsRoundTripWithoutRenumbering() {
        val legacy = """[{"n":"剪贴板","d":[{"a":0,"b":"复制","d":1},{"a":0,"b":"剪切","d":2}]}]"""
        val decoded = LegacySymbolDataCodec.decode(legacy)
        assertEquals(SymbolAction.Clipboard(ClipboardOperation.COPY), decoded[0].symbols[0].longAction)
        assertEquals(SymbolAction.Clipboard(ClipboardOperation.CUT), decoded[0].symbols[1].longAction)
        val roundTrip = LegacySymbolDataCodec.decode(LegacySymbolDataCodec.encode(decoded))
        assertEquals(SymbolAction.Clipboard(ClipboardOperation.COPY), roundTrip[0].symbols[0].longAction)
        assertEquals(SymbolAction.Clipboard(ClipboardOperation.CUT), roundTrip[0].symbols[1].longAction)
        assertEquals(1, roundTrip[0].symbols[0].legacyLongActionId)
        assertEquals(2, roundTrip[0].symbols[1].legacyLongActionId)
    }

    @Test fun v1CompactExportPreservesGroupAndSymbolActions() {
        val json = """[{"n":"常用","d":[{"a":0,"b":"括号","c":"()","d":0,"e":"[]"}]}]"""
        val decoded = LegacySymbolDataCodec.decode(json)
        assertEquals(json, LegacySymbolDataCodec.encode(decoded))
    }

    @Test(expected = IllegalStateException::class)
    fun v1CompactExportRejectsV2OnlyCompositeAction() {
        val group = com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolGroup(
            id = "custom",
            title = "Custom",
            symbols = listOf(
                com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolEntry(
                    id = 1L,
                    label = "Composite",
                    shortAction = com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction.Composite(
                        listOf(com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction.InsertText("a"))
                    )
                )
            )
        )
        LegacySymbolDataCodec.encode(listOf(group))
    }

    @Test fun historicalLineDeleteIdKeepsItsV1DeleteSemantics() {
        val legacy = """[{"n":"行","d":[{"a":34,"b":"删除行"}]}]"""
        val decoded = LegacySymbolDataCodec.decode(legacy)
        assertEquals(
            com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction.Delete(
                com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.CURRENT_LINE
            ),
            decoded[0].symbols[0].shortAction
        )
        assertEquals(legacy, LegacySymbolDataCodec.encode(decoded))
    }
}
