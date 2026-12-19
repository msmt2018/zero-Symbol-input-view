/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
