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
package com.zerostudio.idea.widget.editor.symbolinput.v2.action

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

class SymbolActionJsonCodecTest {
    @Test fun roundTripsNestedActions() {
        val action = SymbolAction.Composite(listOf(
            SymbolAction.InsertText("fun "),
            SymbolAction.SurroundSelection("{", "}"),
            SymbolAction.MoveCursor(CursorTarget.LINE_END)
        ))
        assertEquals(action, SymbolActionJsonCodec.decode(SymbolActionJsonCodec.encode(action)))
    }


    @Test fun roundTripsGenericCommandIdsAndExtensionPayloads() {
        val actions = listOf(
            SymbolAction.EditorCommand("line.moveUp"),
            SymbolAction.EditorCommand("line.toggleComment", "#"),
            SymbolAction.Extension("com.example/editor:paste", "payload")
        )
        actions.forEach { action ->
            assertEquals(action, SymbolActionJsonCodec.decode(SymbolActionJsonCodec.encode(action)))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsCyclicCompositeDuringEncoding() {
        val children = mutableListOf<SymbolAction>()
        val composite = SymbolAction.Composite(children)
        children += composite

        SymbolActionJsonCodec.encode(composite)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsActionTreesBeyondAggregateNodeLimitDuringEncoding() {
        val action = SymbolAction.Composite(
            List(64) {
                SymbolAction.Composite(List(4) { SymbolAction.OpenManager })
            }
        )

        SymbolActionJsonCodec.encode(action)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOversizedTextDuringEncoding() {
        SymbolActionJsonCodec.encode(SymbolAction.InsertText("x".repeat(1_048_577)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidExtensionIdentifiersDuringEncoding() {
        SymbolActionJsonCodec.encode(SymbolAction.Extension("../invalid"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownDiscriminator() {
        SymbolActionJsonCodec.decode(com.google.gson.JsonParser.parseString("""{"kind":"unknown"}""").asJsonObject)
    }
}
