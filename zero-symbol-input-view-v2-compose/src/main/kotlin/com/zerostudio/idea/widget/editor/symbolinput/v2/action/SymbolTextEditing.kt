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

/**
 * Historical JVM result type retained for binary compatibility.
 * New integrations should use drawer.action.SymbolTextMacroExpansion.
 */
data class SymbolTextMacroExpansion(
    val text: String,
    val insertionOffset: Int,
    val selectionEndOffset: Int
)

/** Historical JVM range type retained for binary compatibility. */
data class SymbolTextRange(val start: Int, val end: Int) {
    init { require(start >= 0 && end >= start) }
}

/** Historical JVM insertion type retained for binary compatibility. */
data class SymbolTextInsertion(
    val line: Int,
    val column: Int,
    val text: String
)

/**
 * Binary-compatible forwarding facade. The implementation and canonical
 * result types now live in the editor-neutral drawer.action package.
 */
object SymbolTextEditing {
    @JvmStatic
    @JvmOverloads
    fun expandMacro(
        template: String,
        selectedText: String,
        currentLineText: String = "",
        currentWordText: String = "",
        lineSeparator: String = "\n",
        currentIndent: String = currentLineText.takeWhile { it == ' ' || it == '\t' }
    ): SymbolTextMacroExpansion {
        val result = com.zerostudio.idea.widget.drawer.action.SymbolTextEditing.expandMacro(
            template = template,
            selectedText = selectedText,
            currentLineText = currentLineText,
            currentWordText = currentWordText,
            lineSeparator = lineSeparator,
            currentIndent = currentIndent
        )
        return SymbolTextMacroExpansion(
            result.text,
            result.insertionOffset,
            result.selectionEndOffset
        )
    }

    @JvmStatic
    fun codePointDeletionRange(
        text: CharSequence,
        cursorOffset: Int,
        backwards: Boolean
    ): SymbolTextRange? =
        com.zerostudio.idea.widget.drawer.action.SymbolTextEditing
            .codePointDeletionRange(text, cursorOffset, backwards)
            ?.let { SymbolTextRange(it.start, it.end) }

    @JvmStatic
    fun duplicateLineInsertion(
        line: Int,
        lineCount: Int,
        lineLength: Int,
        lineContent: String,
        lineSeparator: String = "\n"
    ): SymbolTextInsertion {
        val result = com.zerostudio.idea.widget.drawer.action.SymbolTextEditing
            .duplicateLineInsertion(line, lineCount, lineLength, lineContent, lineSeparator)
        return SymbolTextInsertion(result.line, result.column, result.text)
    }
}
