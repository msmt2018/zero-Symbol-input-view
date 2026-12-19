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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SymbolTextEditingTest {
    @Test fun macroOffsetsAreMeasuredAfterTextAndSelectionSubstitution() {
        assertEquals(
            SymbolTextMacroExpansion("abcdef", 1, 3),
            SymbolTextEditing.expandMacro("a\$Sbc\$Edef", "")
        )
        assertEquals(
            SymbolTextMacroExpansion("aXY", 1, 3),
            SymbolTextEditing.expandMacro("a\$S\$T\$E", "XY")
        )
        assertEquals(
            SymbolTextMacroExpansion("[long]", 6, 6),
            SymbolTextEditing.expandMacro("[\$T]\$S\$E", "long")
        )
    }

    @Test fun macroKeepsEscapedDollarAndUnknownTokensLiteral() {
        assertEquals(
            SymbolTextMacroExpansion("\$Sx", 2, 3),
            SymbolTextEditing.expandMacro("\$\$S\$Sx\$E", "")
        )
        assertEquals(
            SymbolTextMacroExpansion("before\$Qafter", 13, 13),
            SymbolTextEditing.expandMacro("before\$Qafter", "")
        )
    }

    @Test fun macroWithoutMarkersLeavesCursorAtExpandedOutputEnd() {
        assertEquals(
            SymbolTextMacroExpansion("a<selected>b", 12, 12),
            SymbolTextEditing.expandMacro("a\$Tb", "<selected>")
        )
    }

    @Test fun macroExpandsLineWordIndentAndWhitespaceTokens() {
        val expansion = SymbolTextEditing.expandMacro(
            "[\$W]\$N\$TAB\$I\$L\$S\$E",
            selectedText = "selected",
            currentLineText = "    val value = 1",
            currentWordText = "value",
            lineSeparator = "\r\n",
            currentIndent = "    "
        )
        assertEquals("[value]\r\n\t        val value = 1", expansion.text)
        assertEquals(expansion.text.length, expansion.insertionOffset)
        assertEquals(expansion.text.length, expansion.selectionEndOffset)
    }

    @Test fun selectedTextCanBeTransformedByShortAndLongDirectives() {
        assertEquals("HELLO", SymbolTextEditing.expandMacro("\$U", "hello").text)
        assertEquals("hello", SymbolTextEditing.expandMacro("\$V", "HELLO").text)
        assertEquals("olleh", SymbolTextEditing.expandMacro("\$R", "hello").text)
        assertEquals("hello", SymbolTextEditing.expandMacro("\$TRIM", "  hello  ").text)
        assertEquals("Hello", SymbolTextEditing.expandMacro("\$CAP", "hello").text)
        assertEquals("HELLO", SymbolTextEditing.expandMacro("\$UP", "hello").text)
        assertEquals("hello", SymbolTextEditing.expandMacro("\$LOW", "HELLO").text)
        assertEquals("olleh", SymbolTextEditing.expandMacro("\$REV", "hello").text)
    }

    @Test fun cursorMarkerPlacesCaretWithoutSelectingText() {
        assertEquals(
            SymbolTextMacroExpansion("ab", 1, 1),
            SymbolTextEditing.expandMacro("a\$Cb", "")
        )
    }

    @Test fun backwardAndForwardDeletionKeepSurrogatePairsIntact() {
        val emoji = "A😀B"
        assertEquals(SymbolTextRange(1, 3),
            SymbolTextEditing.codePointDeletionRange(emoji, 3, backwards = true))
        assertEquals(SymbolTextRange(1, 3),
            SymbolTextEditing.codePointDeletionRange(emoji, 1, backwards = false))
        assertEquals(SymbolTextRange(0, 1),
            SymbolTextEditing.codePointDeletionRange(emoji, 1, backwards = true))
        assertEquals(SymbolTextRange(3, 4),
            SymbolTextEditing.codePointDeletionRange(emoji, 3, backwards = false))
        // An interior UTF-16 caret snaps to the pair's leading boundary.
        assertEquals(SymbolTextRange(0, 1),
            SymbolTextEditing.codePointDeletionRange(emoji, 2, backwards = true))
        assertEquals(SymbolTextRange(1, 3),
            SymbolTextEditing.codePointDeletionRange(emoji, 2, backwards = false))
        assertNull(SymbolTextEditing.codePointDeletionRange(emoji, 0, backwards = true))
        assertNull(SymbolTextEditing.codePointDeletionRange(emoji, emoji.length, backwards = false))
    }

    @Test fun reverseMacroPreservesSupplementaryCodePoints() {
        assertEquals("B😀A", SymbolTextEditing.expandMacro("$" + "R", "A😀B").text)
        assertEquals("B😀A", SymbolTextEditing.expandMacro("$" + "REV", "A😀B").text)
    }

    @Test fun duplicateLineInsertionPreservesHostLineSeparator() {
        assertEquals(
            SymbolTextInsertion(0, 3, "\r\nabc"),
            SymbolTextEditing.duplicateLineInsertion(0, 1, 3, "abc", "\r\n")
        )
        assertEquals(
            SymbolTextInsertion(1, 0, "abc\r\n"),
            SymbolTextEditing.duplicateLineInsertion(0, 2, 3, "abc", "\r\n")
        )
    }

    @Test fun duplicateLineInsertionHandlesFinalAndNonFinalLines() {
        assertEquals(
            SymbolTextInsertion(0, 3, "\nabc"),
            SymbolTextEditing.duplicateLineInsertion(0, 1, 3, "abc")
        )
        assertEquals(
            SymbolTextInsertion(1, 0, "abc\n"),
            SymbolTextEditing.duplicateLineInsertion(0, 2, 3, "abc")
        )
    }
}
