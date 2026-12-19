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

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacySymbolActionAdapterTest {
    @Test fun convertsKnownInsertActionToTypedAction() {
        assertEquals(
            SymbolAction.InsertText("abc"),
            LegacySymbolActionAdapter.convert(LegacySymbolAction(0, "abc"))
        )
    }

    @Test fun convertsManagerActionToDedicatedAction() {
        assertEquals(
            SymbolAction.OpenManager,
            LegacySymbolActionAdapter.convert(LegacySymbolAction(22))
        )
    }

    @Test fun retainsUnknownActionAsExtension() {
        val result = LegacySymbolActionAdapter.convert(LegacySymbolAction(987, "data"))
        assertTrue(result is SymbolAction.Extension)
        assertEquals("legacy.action.987", (result as SymbolAction.Extension).extensionId)
    }
    @Test fun mapsEveryBuiltInV1ActionToAnImplementedV2Contract() {
        val expected = mapOf(
            0 to SymbolAction.InsertText("payload"),
            1 to SymbolAction.Extension("legacy.action.1"),
            2 to SymbolAction.Extension("legacy.action.2"),
            3 to SymbolAction.Delete(DeleteKind.CURRENT_LINE),
            4 to SymbolAction.EditorCommand("line.clear"),
            7 to SymbolAction.TransformSelection(SelectionTransform.UPPERCASE),
            8 to SymbolAction.TransformSelection(SelectionTransform.LOWERCASE),
            9 to SymbolAction.EditorCommand("editor.indent"),
            11 to SymbolAction.EditorCommand("editor.toggleLineComment"),
            16 to SymbolAction.MoveCursor(CursorTarget.LINE_START),
            17 to SymbolAction.MoveCursor(CursorTarget.LINE_END),
            18 to SymbolAction.MoveCursor(CursorTarget.LEFT),
            19 to SymbolAction.MoveCursor(CursorTarget.RIGHT),
            20 to SymbolAction.MoveCursor(CursorTarget.UP),
            21 to SymbolAction.MoveCursor(CursorTarget.DOWN),
            22 to SymbolAction.OpenManager,
            23 to SymbolAction.MoveCursor(CursorTarget.DOCUMENT_START),
            24 to SymbolAction.MoveCursor(CursorTarget.DOCUMENT_END),
            25 to SymbolAction.EditorCommand("selection.selectAll"),
            28 to SymbolAction.Clipboard(ClipboardOperation.COPY),
            29 to SymbolAction.Clipboard(ClipboardOperation.CUT),
            30 to SymbolAction.Clipboard(ClipboardOperation.PASTE),
            32 to SymbolAction.EditorCommand("editor.format"),
            33 to SymbolAction.EditorCommand("line.duplicate"),
            34 to SymbolAction.Delete(DeleteKind.CURRENT_LINE),
            35 to SymbolAction.EditorCommand("line.duplicate"),
            36 to SymbolAction.EditorCommand("line.replace", "payload"),
            37 to SymbolAction.InsertText("\n"),
            38 to SymbolAction.InsertText("\t"),
            39 to SymbolAction.EditorCommand("editor.unindent"),
            52 to SymbolAction.Clipboard(ClipboardOperation.COPY),
            53 to SymbolAction.Clipboard(ClipboardOperation.CUT),
            54 to SymbolAction.Clipboard(ClipboardOperation.PASTE),
            55 to SymbolAction.EditorCommand("history.undo"),
            56 to SymbolAction.EditorCommand("history.redo")
        )
        expected.forEach { (id, action) ->
            assertEquals("legacy action $id", action,
                LegacySymbolActionAdapter.convert(LegacySymbolAction(id, if (id == 0 || id == 36) "payload" else null)))
        }
        for (id in 40..51) {
            assertEquals(SymbolAction.InsertText("<F${id - 39}>"),
                LegacySymbolActionAdapter.convert(LegacySymbolAction(id)))
        }
    }

    @Test fun actionPickerContainsOnlyImplementedLegacyActions() {
        assertEquals(LegacySymbolActionCatalog.values.size, LegacySymbolActionCatalog.labels.size)
        assertFalse(LegacySymbolActionCatalog.values.contains(26))
        for (id in 40..51) {
            assertFalse("F$id must not be offered as a real function-key action",
                LegacySymbolActionCatalog.values.contains(id))
            assertTrue("F$id remains readable for existing V1 data",
                id in LegacySymbolActionCatalog.importableValues)
            assertEquals(
                SymbolAction.InsertText("<F${id - 39}>"),
                LegacySymbolActionAdapter.convert(LegacySymbolAction(id))
            )
        }
        assertEquals(listOf("Copy", "Cut", "Paste"),
            LegacySymbolActionCatalog.labels.takeLast(5).take(3))
    }

    @Test fun preservesDollarMacroPayloadForLegacyInsert() {
        assertEquals(
            SymbolAction.InsertText("val name = \$Svalue\$E"),
            LegacySymbolActionAdapter.convert(LegacySymbolAction(0, "val name = \$Svalue\$E"))
        )
    }

    @Test fun definitionsKeepV1IdsImportRulesAndPayloadContractPlatformNeutral() {
        assertEquals(
            listOf(
                0, 3, 4, 7, 8, 9, 11, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 32, 33, 34, 35, 36, 37, 38, 39, 52, 53, 54, 55, 56
            ),
            LegacySymbolActionDefinitions.values.toList()
        )
        assertEquals(LegacySymbolActionDefinitions.values.toList(), LegacySymbolActionCatalog.values.toList())
        assertEquals(LegacySymbolActionDefinitions.labels, LegacySymbolActionCatalog.labels)
        assertEquals(47, LegacySymbolActionDefinitions.importableValues.size)
        assertTrue(LegacySymbolActionDefinitions.importableValues.containsAll(
            LegacySymbolActionDefinitions.values.toList()
        ))
        assertTrue((40..51).all { it in LegacySymbolActionDefinitions.importableValues })
        assertTrue(1 in LegacySymbolActionDefinitions.importableValues)
        assertTrue(2 in LegacySymbolActionDefinitions.importableValues)
        assertFalse(26 in LegacySymbolActionDefinitions.importableValues)
        assertFalse(27 in LegacySymbolActionDefinitions.importableValues)
        assertFalse(57 in LegacySymbolActionDefinitions.importableValues)
        assertTrue(LegacySymbolActionDefinitions.hasTextPayload(0))
        assertTrue(LegacySymbolActionDefinitions.hasTextPayload(36))
        assertFalse(LegacySymbolActionDefinitions.hasTextPayload(1))
        assertFalse(LegacySymbolActionDefinitions.hasTextPayload(40))

        val mutableCopy = LegacySymbolActionDefinitions.values
        mutableCopy[0] = 999
        assertEquals(0, LegacySymbolActionDefinitions.values.first())
    }

}
