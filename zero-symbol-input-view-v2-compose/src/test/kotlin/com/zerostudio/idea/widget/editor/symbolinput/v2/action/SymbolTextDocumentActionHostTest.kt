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

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.CursorTarget
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SelectionTransform
import org.junit.Assert.*
import org.junit.Test

class SymbolTextDocumentActionHostTest {
    private open class Document(var value: String) : SymbolTextDocument {
        override var isEditable: Boolean = true
        override val textLength get() = value.length
        override open val lineCount get() = value.split("\n").size
        final override var cursorOffset: Int = 0
            private set
        final override var selectionStart: Int = 0
            private set
        final override var selectionEnd: Int = 0
            private set

        override fun lineForOffset(offset: Int): Int =
            value.substring(0, offset.coerceIn(0, value.length)).count { it == '\n' }

        override fun lineStartOffset(line: Int): Int {
            if (line <= 0) return 0
            var current = 0
            repeat(line) {
                val next = value.indexOf('\n', current)
                if (next < 0) return value.length
                current = next + 1
            }
            return current
        }

        override fun lineEndOffset(line: Int): Int {
            val start = lineStartOffset(line)
            val end = value.indexOf('\n', start)
            return if (end < 0) value.length else end
        }

        override fun lineText(line: Int): String =
            value.substring(lineStartOffset(line), lineEndOffset(line))

        override fun textBetween(start: Int, end: Int): String = value.substring(start, end)
        override fun charAt(offset: Int): Char = value[offset]

        override fun replace(start: Int, end: Int, replacement: String): Boolean {
            if (!isEditable || start !in 0..value.length || end !in start..value.length) return false
            value = value.substring(0, start) + replacement + value.substring(end)
            return true
        }

        override fun setSelection(start: Int, end: Int) {
            selectionStart = start.coerceIn(0, value.length)
            selectionEnd = end.coerceIn(0, value.length)
            cursorOffset = selectionEnd
        }
    }

    @Test fun insertTextSafelyDeclinesDocumentsWithoutAnyLines() {
        val document = object : Document("") {
            override val lineCount: Int = 0
        }
        val host = SymbolTextDocumentActionHost(document)
        assertFalse(host.insertText("text"))
        assertEquals("", document.value)
    }

    @Test fun insertTextExpandsMacroAndPlacesSelection() {
        val document = Document("selected")
        document.setSelection(0, 8)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.insertText("before(\$S\$T\$E)"))
        assertEquals("before(selected)", document.value)
        assertEquals(7, document.selectionStart)
        assertEquals(15, document.selectionEnd)
    }

    @Test fun insertTextUsesCurrentLineWordIndentAndDocumentNewlineContext() {
        val document = Document("    val value = 1")
        document.setSelection(10, 10)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.insertText("[\$W]\$N\$TAB\$I\$W"))
        assertEquals("    val va[value]\n\t    valuelue = 1", document.value)
    }

    @Test fun currentWordMacroIncludesSupplementaryUnicodeLetters() {
        val word = "𐐀alpha"
        val document = Document("$word tail")
        document.setSelection(word.length, word.length)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.insertText("[\$W]"))
        // $W expands the current word at the caret; insertText does not replace
        // the word unless the document selection explicitly covers it.
        assertEquals("𐐀alpha[𐐀alpha] tail", document.value)
    }

    @Test fun currentWordMacroNormalizesCaretInsideSurrogatePair() {
        val document = Document("𐐀alpha tail")
        document.setSelection(1, 1)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.insertText("[\$W]"))
        // The insertion point is normalized to the code point start, preserving
        // the original supplementary character as a valid surrogate pair.
        assertEquals("[𐐀alpha]𐐀alpha tail", document.value)
        assertTrue(document.value.contains("𐐀"))
    }

    @Test fun currentLineMacroPreservesItsLeadingIndentation() {
        val document = Document("    val value = 1")
        document.setSelection(10, 10)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.insertText("\$L"))
        assertEquals("    val va    val value = 1lue = 1", document.value)
    }

    @Test fun middleLineInsertionUsesCrLfSeparator() {
        val document = Document("first\r\nlast")
        document.setSelection(2, 2)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.insertText("\$N"))
        assertEquals("fi\r\nrst\r\nlast", document.value)
    }

    @Test fun finalLineInsertionPreservesPreviousCrLfSeparator() {
        val document = Document("first\r\nlast")
        document.setSelection(document.value.length, document.value.length)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.insertText("x\$N"))
        assertEquals("first\r\nlastx\r\n", document.value)
    }

    @Test fun surroundSelectionKeepsInnerTextSelected() {
        val document = Document("hello")
        document.setSelection(1, 4)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.surroundSelection("<", ">"))
        assertEquals("h<ell>o", document.value)
        assertEquals(2, document.selectionStart)
        assertEquals(5, document.selectionEnd)
    }

    @Test fun genericEditorCommandUsesBuiltInTextRegistry() {
        val document = Document("one")
        document.setSelection(3, 3)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.executeEditorCommand("line.duplicate", null))
        assertEquals("one\none", document.value)
    }

    @Test fun selectionTransformUsesDocumentAdapter() {
        val document = Document("hello")
        document.setSelection(1, 4)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.transformSelection(SelectionTransform.UPPERCASE))
        assertEquals("hELLo", document.value)
    }

    @Test fun cursorMovementUsesGenericOffsets() {
        val document = Document("abc")
        document.setSelection(2, 2)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.moveCursor(CursorTarget.LEFT))
        assertEquals(1, document.cursorOffset)
    }
    @Test fun replaceSelectionExpandsSurrogatePairSplitBySelection() {
        val document = Document("a𐐀b")
        document.setSelection(2, 3)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.replaceSelection("x"))
        assertEquals("axb", document.value)
    }

    @Test fun surroundSelectionExpandsSurrogatePairSplitBySelection() {
        val document = Document("a𐐀b")
        document.setSelection(2, 3)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.surroundSelection("<", ">"))
        assertEquals("a<𐐀>b", document.value)
        assertEquals("𐐀", document.value.substring(document.selectionStart, document.selectionEnd))
    }

    @Test fun transformSelectionExpandsSurrogatePairSplitBySelection() {
        val document = Document("𐐨x")
        document.setSelection(0, 1)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.transformSelection(SelectionTransform.UPPERCASE))
        assertEquals("𐐀x", document.value)
    }

    @Test fun deleteSelectionExpandsSurrogatePairSplitBySelection() {
        val document = Document("a𐐀b")
        document.setSelection(2, 3)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.delete(com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.BACKWARD))
        assertEquals("ab", document.value)
    }

    @Test fun backwardDeleteRemovesWholeSupplementaryCodePoint() {
        val document = Document("a😀b")
        document.setSelection(3, 3)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.delete(com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.BACKWARD))
        assertEquals("ab", document.value)
    }

    @Test fun deleteToLineStartNormalizesCaretInsideSurrogatePair() {
        val document = Document("a𐐀b")
        document.setSelection(2, 2)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.delete(com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.TO_LINE_START))
        assertEquals("𐐀b", document.value)
        assertEquals(0, document.selectionStart)
    }

    @Test fun deleteToLineEndNormalizesCaretInsideSurrogatePair() {
        val document = Document("a𐐀b")
        document.setSelection(2, 2)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.delete(com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.TO_LINE_END))
        assertEquals("a", document.value)
        assertEquals(1, document.selectionStart)
    }

    @Test fun deletingFinalCrLfLineRemovesWholeSeparator() {
        val document = Document("first\r\nlast")
        document.setSelection(document.value.length, document.value.length)
        val host = SymbolTextDocumentActionHost(document)
        assertTrue(host.delete(com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.CURRENT_LINE))
        assertEquals("first", document.value)
    }


    @Test fun horizontalCursorMovementRepairsCaretInsideSurrogatePair() {
        val document = Document("𐐀x")
        val host = SymbolTextDocumentActionHost(document)

        document.setSelection(1, 1)
        assertTrue(host.moveCursor(CursorTarget.LEFT))
        assertEquals(0, document.cursorOffset)

        document.setSelection(1, 1)
        assertTrue(host.moveCursor(CursorTarget.RIGHT))
        assertEquals(2, document.cursorOffset)
    }

    @Test fun backwardDeleteAtSurrogatePairInteriorRemovesWholeCodePoint() {
        val document = Document("a𐐀b")
        document.setSelection(2, 2)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.delete(com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.BACKWARD))
        assertEquals("ab", document.value)
    }

    @Test fun forwardDeleteAtSurrogatePairInteriorRemovesWholeCodePoint() {
        val document = Document("a𐐀b")
        document.setSelection(2, 2)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.delete(com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind.FORWARD))
        assertEquals("ab", document.value)
    }

    @Test fun toggleCasePreservesSupplementaryPlaneLetters() {
        val document = Document("𐐀x")
        document.setSelection(0, 2)
        val host = SymbolTextDocumentActionHost(document)

        assertTrue(host.transformSelection(SelectionTransform.TOGGLE_CASE))
        assertEquals("𐐨x", document.value)
        assertEquals("𐐨", document.value.substring(0, 2))
    }
}
