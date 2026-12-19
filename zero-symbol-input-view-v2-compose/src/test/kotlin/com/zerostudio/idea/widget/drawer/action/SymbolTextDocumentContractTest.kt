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
package com.zerostudio.idea.widget.drawer.action

import org.junit.Assert.*
import org.junit.Test

class SymbolTextDocumentContractTest {
    private open class Buffer(var value: String) : SymbolTextDocument {
        private var selectionAnchor = 0
        private var selectionActive = 0
        val transactionEvents = mutableListOf<Boolean>()
        var failRollback = false
        override val isEditable = true
        override val textLength get() = value.length
        override val lineCount get() = value.split("\n").size
        override val cursorOffset get() = selectionActive
        override val selectionStart get() = selectionAnchor
        override val selectionEnd get() = selectionActive
        private fun starts(): List<Int> = buildList {
            add(0)
            value.forEachIndexed { index, char -> if (char == '\n') add(index + 1) }
        }
        override fun lineForOffset(offset: Int): Int =
            starts().indexOfLast { it <= offset.coerceIn(0, value.length) }.coerceAtLeast(0)
        override fun lineStartOffset(line: Int) = starts()[line]
        override fun lineEndOffset(line: Int): Int {
            val start = lineStartOffset(line)
            val next = starts().getOrNull(line + 1) ?: value.length
            return if (next > start && value[next - 1] == '\n') next - 1 else next
        }
        override fun lineText(line: Int) = textBetween(lineStartOffset(line), lineEndOffset(line))
        override fun textBetween(start: Int, end: Int) = value.substring(start, end)
        override fun charAt(offset: Int) = value[offset]
        override open fun replace(start: Int, end: Int, replacement: String): Boolean {
            value = value.replaceRange(start, end, replacement)
            selectionAnchor = start + replacement.length
            selectionActive = selectionAnchor
            return true
        }
        override fun setSelection(start: Int, end: Int) {
            selectionAnchor = start
            selectionActive = end
        }
        override fun beginEditTransaction() { transactionEvents += true }
        override open fun endEditTransaction(commit: Boolean) {
            transactionEvents += commit
            if (!commit && failRollback) error("rollback callback failed")
        }
    }

    @Test fun convertsBetweenUtf16OffsetsAndLineColumn() {
        val document = Buffer("abc\nxy")
        assertEquals(TextDocumentPosition(1, 1), document.positionForOffset(5))
        assertEquals(5, document.offsetForPosition(TextDocumentPosition(1, 1)))
        assertEquals(6, document.offsetForPosition(TextDocumentPosition(1, 99)))
    }

    @Test fun appliesNonOverlappingEditsFromRightToLeft() {
        val document = Buffer("abcdef")
        assertTrue(document.applyEdits(listOf(
            TextDocumentEdit(1, 2, "XX"),
            TextDocumentEdit(4, 6, "!")
        )))
        assertEquals("aXXcd!", document.value)
    }


    @Test fun allowsAdjacentNonOverlappingEdits() {
        val document = Buffer("abcd")
        assertTrue(document.applyEdits(listOf(
            TextDocumentEdit(2, 4, "Y"),
            TextDocumentEdit(0, 2, "X")
        )))
        assertEquals("XY", document.value)
    }

    @Test fun rejectsMultipleInsertionsAtSameOffsetAsAmbiguous() {
        val document = Buffer("abcd")
        assertFalse(document.applyEdits(listOf(
            TextDocumentEdit(2, 2, "X"),
            TextDocumentEdit(2, 2, "Y")
        )))
        assertEquals("abcd", document.value)
    }

    @Test fun applyEditsCommitsSuccessfulBatchesAndRollsBackRejectedBatches() {
        val success = Buffer("abcdef")
        assertTrue(success.applyEdits(listOf(TextDocumentEdit(1, 2, "X"), TextDocumentEdit(4, 5, "Y"))))
        assertEquals(listOf(true, true), success.transactionEvents)

        val rejected = object : Buffer("abcdef") {
            override fun replace(start: Int, end: Int, replacement: String): Boolean {
                if (start == 1) return false
                return super.replace(start, end, replacement)
            }
        }
        rejected.setSelection(2, 4)
        assertFalse(rejected.applyEdits(listOf(TextDocumentEdit(1, 2, "X"), TextDocumentEdit(4, 5, "Y"))))
        assertEquals("abcdef", rejected.value)
        assertEquals(4, rejected.cursorOffset)
        assertEquals(listOf(true, false), rejected.transactionEvents)
    }

    @Test fun restoresEarlierEditsWhenLaterReplacementThrows() {
        val document = object : Buffer("abcdef") {
            override fun replace(start: Int, end: Int, replacement: String): Boolean {
                if (start == 1) error("host replace failed")
                return super.replace(start, end, replacement)
            }
        }
        document.setSelection(1, 3)
        val failure = runCatching {
            document.applyEdits(listOf(
                TextDocumentEdit(1, 2, "X"),
                TextDocumentEdit(4, 5, "Y")
            ))
        }.exceptionOrNull()
        assertEquals("host replace failed", failure?.message)
        assertEquals("abcdef", document.value)
        assertEquals(3, document.cursorOffset)
        assertEquals(listOf(true, false), document.transactionEvents)
    }

    @Test fun rollbackCallbackFailureIsNotInvokedTwice() {
        val document = object : Buffer("abcdef") {
            override fun replace(start: Int, end: Int, replacement: String): Boolean = false
            override fun endEditTransaction(commit: Boolean) {
                transactionEvents += commit
                if (!commit) error("rollback callback failed")
            }
        }
        val failure = runCatching {
            document.applyEdits(listOf(TextDocumentEdit(1, 2, "X")))
        }.exceptionOrNull()
        assertEquals("rollback callback failed", failure?.message)
        assertEquals(listOf(true, false), document.transactionEvents)
    }


    @Test fun selectedTextExpandsSplitSurrogateBoundaries() {
        val document = Buffer("a𐐀b")
        document.setSelection(2, 3)
        assertEquals("𐐀", document.selectedText())
    }

    @Test fun rejectsBatchEditsThatSplitSurrogatePairsBeforeMutatingDocument() {
        val document = Buffer("a𐐀b")

        assertFalse(document.applyEdits(listOf(TextDocumentEdit(2, 3, "x"))))
        assertEquals("a𐐀b", document.value)
        assertFalse(document.applyEdits(listOf(TextDocumentEdit(1, 2, "x"))))
        assertEquals("a𐐀b", document.value)
    }

    @Test fun rejectsOverlappingEditsBeforeMutatingDocument() {
        val document = Buffer("abcdef")
        assertFalse(document.applyEdits(listOf(
            TextDocumentEdit(1, 4, "x"),
            TextDocumentEdit(3, 5, "y")
        )))
        assertEquals("abcdef", document.value)
    }
}
