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

import com.google.gson.JsonParser
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.*
import org.junit.Assert.*
import org.junit.Test

class SymbolActionJsonCodecContractTest {
    @Test fun roundTripsEveryActionVariantIncludingNullablePayloads() {
        val actions = listOf(
            SymbolAction.InsertText("text"),
            SymbolAction.ReplaceSelection("replace"),
            SymbolAction.SurroundSelection("(", ")"),
            SymbolAction.MoveCursor(CursorTarget.LINE_START),
            SymbolAction.Delete(DeleteKind.TO_LINE_END),
            SymbolAction.TransformSelection(SelectionTransform.LOWERCASE),
            SymbolAction.EditorCommand("editor.format"),
            SymbolAction.EditorCommand("editor.run", "payload"),
            SymbolAction.Clipboard(ClipboardOperation.CUT),
            SymbolAction.OpenManager,
            SymbolAction.Composite(listOf(SymbolAction.InsertText("nested"), SymbolAction.OpenManager)),
            SymbolAction.Extension("extension.run"),
            SymbolAction.Extension("extension.run", "payload")
        )
        actions.forEach { action ->
            assertEquals(action, SymbolActionJsonCodec.decode(SymbolActionJsonCodec.encode(action)))
        }
    }

    @Test fun encodedObjectsUseExplicitDiscriminatorAndDoNotEmitNullPayload() {
        val command = SymbolActionJsonCodec.encode(SymbolAction.EditorCommand("editor.run"))
        assertEquals("editorCommand", command.get("kind").asString)
        assertFalse(command.has("payload"))
        val extension = SymbolActionJsonCodec.encode(SymbolAction.Extension("plugin.run"))
        assertEquals("extension", extension.get("kind").asString)
        assertFalse(extension.has("payload"))
    }

    @Test fun rejectsMissingDiscriminatorAndRequiredFields() {
        assertDecodeFails("""{}""")
        assertDecodeFails("""{"kind":"insertText"}""")
        assertDecodeFails("""{"kind":"replaceSelection"}""")
        assertDecodeFails("""{"kind":"surroundSelection","prefix":"("}""")
        assertDecodeFails("""{"kind":"moveCursor"}""")
        assertDecodeFails("""{"kind":"delete"}""")
        assertDecodeFails("""{"kind":"transformSelection"}""")
        assertDecodeFails("""{"kind":"editorCommand"}""")
        assertDecodeFails("""{"kind":"clipboard"}""")
        assertDecodeFails("""{"kind":"extension"}""")
    }

    @Test fun rejectsInvalidEnumValuesAndUnknownActionKinds() {
        assertDecodeFails("""{"kind":"moveCursor","target":"SIDEWAYS"}""")
        assertDecodeFails("""{"kind":"delete","deleteKind":"EVERYTHING"}""")
        assertDecodeFails("""{"kind":"transformSelection","transform":"REVERSE"}""")
        assertDecodeFails("""{"kind":"clipboard","operation":"SHARE"}""")
        assertDecodeFails("""{"kind":"unrecognized"}""")
    }

    @Test fun rejectsCompositeMissingArrayEmptyArrayAndOversizedArray() {
        assertDecodeFails("""{"kind":"composite"}""")
        assertDecodeFails("""{"kind":"composite","actions":[]}""")
        val tooMany = (1..65).joinToString(",") { """{"kind":"openManager"}""" }
        assertDecodeFails("""{"kind":"composite","actions":[$tooMany]}""")
    }

    @Test fun rejectsCompositeNestingBeyondEightLevels() {
        var json = """{"kind":"openManager"}"""
        repeat(9) { json = """{"kind":"composite","actions":[$json]}""" }
        assertDecodeFails(json)
    }

    @Test fun rejectsWrongJsonNodeTypesForRequiredFields() {
        assertDecodeFails("""{"kind":"insertText","template":12}""")
        assertDecodeFails("""{"kind":"composite","actions":[null]}""")
    }

    @Test fun acceptsMaximumSupportedCompositeDepth() {
        var action: SymbolAction = SymbolAction.OpenManager
        repeat(8) { action = SymbolAction.Composite(listOf(action)) }
        val encoded = SymbolActionJsonCodec.encode(action)
        assertEquals(action, SymbolActionJsonCodec.decode(encoded))
    }


    @Test fun writesAnExplicitActionSchemaVersionAndReadsLegacyUnversionedActions() {
        val encoded = SymbolActionJsonCodec.encode(SymbolAction.InsertText("ok"))
        assertEquals(1, encoded.get("schemaVersion").asInt)
        assertEquals(
            SymbolAction.InsertText("legacy"),
            SymbolActionJsonCodec.decode(JsonParser.parseString("""{"kind":"insertText","template":"legacy"}""").asJsonObject)
        )
    }

    @Test fun rejectsUnsupportedOrNonIntegralActionSchemaVersions() {
        assertDecodeFails("""{"schemaVersion":2,"kind":"openManager"}""")
        assertDecodeFails("""{"schemaVersion":1.5,"kind":"openManager"}""")
        assertDecodeFails("""{"schemaVersion":"1","kind":"openManager"}""")
    }

    @Test fun rejectsOversizedTextAndInvalidExtensionIdentifiersDuringDecode() {
        val oversized = "x".repeat(1_048_577)
        assertDecodeFails(com.google.gson.JsonObject().apply {
            addProperty("schemaVersion", 1)
            addProperty("kind", "insertText")
            addProperty("template", oversized)
        }.toString())
        assertDecodeFails("""{"kind":"extension","extensionId":"../escape"}""")
        assertDecodeFails("""{"kind":"editorCommand","commandId":"../escape"}""")
    }

    @Test fun rejectsActionTreesExceedingTheAggregateNodeBudget() {
        val leaves = (1..64).joinToString(",") { """{"kind":"openManager"}""" }
        val level = """{"kind":"composite","actions":[$leaves]}"""
        val nested = """{"kind":"composite","actions":[$level,$level,$level,$level,$level]}"""
        assertDecodeFails(nested)
    }

    private fun assertDecodeFails(json: String) {
        try {
            SymbolActionJsonCodec.decode(JsonParser.parseString(json).asJsonObject)
            fail("Expected malformed action JSON to be rejected: $json")
        } catch (_: IllegalArgumentException) {
            // Expected contract behavior.
        }
    }
}
