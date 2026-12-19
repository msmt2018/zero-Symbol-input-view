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



/** A user-facing, editor-neutral action that can be persisted as EditorCommand. */
data class BuiltinSymbolActionOption(
    val commandId: String,
    val label: String,
    val payloadHint: String? = null
) {
    val hasPayload: Boolean get() = payloadHint != null
}

/** Stable V2 action palette; V1 numeric entries remain separately available. */
object BuiltinSymbolActionCatalog {
    /** English fallback retained for callers that use the original context-free API. */
    val options: List<BuiltinSymbolActionOption> = listOf(
        BuiltinSymbolActionOption("line.duplicate", "Line: Duplicate current line"),
        BuiltinSymbolActionOption("line.delete", "Line: Delete current line"),
        BuiltinSymbolActionOption("line.clear", "Line: Clear current line"),
        BuiltinSymbolActionOption("line.replace", "Line: Replace current line", "Enter the replacement line text"),
        BuiltinSymbolActionOption("line.insertAbove", "Line: Insert blank line above"),
        BuiltinSymbolActionOption("line.insertBelow", "Line: Insert blank line below"),
        BuiltinSymbolActionOption("line.joinNext", "Line: Join with next line"),
        BuiltinSymbolActionOption("line.moveUp", "Line: Move up"),
        BuiltinSymbolActionOption("line.moveDown", "Line: Move down"),
        BuiltinSymbolActionOption("line.select", "Line: Select current line"),
        BuiltinSymbolActionOption("line.uppercase", "Line: Convert to uppercase"),
        BuiltinSymbolActionOption("line.lowercase", "Line: Convert to lowercase"),
        BuiltinSymbolActionOption("line.toggleCase", "Line: Toggle case"),
        BuiltinSymbolActionOption("line.trimTrailingWhitespace", "Line: Remove trailing whitespace"),
        BuiltinSymbolActionOption("line.trimLeadingWhitespace", "Line: Remove leading whitespace"),
        BuiltinSymbolActionOption("line.duplicateAbove", "Line: Duplicate current line above"),
        BuiltinSymbolActionOption("line.toggleComment", "Line: Toggle line comment", "Comment marker; defaults to //"),
        BuiltinSymbolActionOption("editor.toggleLineComment", "Editor: Toggle line comment", "Comment marker; defaults to //"),
        BuiltinSymbolActionOption("line.indent", "Line: Indent", "Indent text; defaults to Tab"),
        BuiltinSymbolActionOption("line.unindent", "Line: Unindent"),
        BuiltinSymbolActionOption("selection.delete", "Selection: Delete"),
        BuiltinSymbolActionOption("selection.duplicate", "Selection: Duplicate after"),
        BuiltinSymbolActionOption("selection.uppercase", "Selection: Convert to uppercase"),
        BuiltinSymbolActionOption("selection.lowercase", "Selection: Convert to lowercase"),
        BuiltinSymbolActionOption("selection.toggleCase", "Selection: Toggle case"),
        BuiltinSymbolActionOption("selection.wrapParentheses", "Selection: Wrap in parentheses"),
        BuiltinSymbolActionOption("selection.wrapBrackets", "Selection: Wrap in square brackets"),
        BuiltinSymbolActionOption("selection.wrapBraces", "Selection: Wrap in braces"),
        BuiltinSymbolActionOption("selection.wrapQuotes", "Selection: Wrap in double quotes"),
        BuiltinSymbolActionOption("selection.wrapSingleQuotes", "Selection: Wrap in single quotes"),
        BuiltinSymbolActionOption("selection.wrapBackticks", "Selection: Wrap in backticks"),
        BuiltinSymbolActionOption("selection.wrapAngleBrackets", "Selection: Wrap in angle brackets"),
        BuiltinSymbolActionOption("selection.wrapAsterisks", "Selection: Wrap in asterisks"),
        BuiltinSymbolActionOption("selection.wrapUnderscores", "Selection: Wrap in underscores"),
        BuiltinSymbolActionOption("selection.wrapHtmlTag", "Selection: Wrap in HTML tag", "Tag name, for example span"),
        BuiltinSymbolActionOption("selection.indentLines", "Selection: Indent multiple lines", "Indent text; defaults to Tab"),
        BuiltinSymbolActionOption("selection.unindentLines", "Selection: Unindent multiple lines"),
        BuiltinSymbolActionOption("selection.reverseLines", "Selection: Reverse line order"),
        BuiltinSymbolActionOption("selection.sortLines", "Selection: Sort lines alphabetically"),
        BuiltinSymbolActionOption("selection.comment", "Selection: Toggle comments", "Comment marker; defaults to //"),
        BuiltinSymbolActionOption("cursor.wordLeft", "Cursor: Move to previous word"),
        BuiltinSymbolActionOption("cursor.wordRight", "Cursor: Move to next word"),
        BuiltinSymbolActionOption("cursor.deleteWordBackward", "Cursor: Delete previous word"),
        BuiltinSymbolActionOption("cursor.deleteWordForward", "Cursor: Delete next word"),
        BuiltinSymbolActionOption("cursor.selectWord", "Cursor: Select current word"),
        BuiltinSymbolActionOption("cursor.selectLine", "Cursor: Select current line"),
        BuiltinSymbolActionOption("cursor.lineStart", "Cursor: Move to line start"),
        BuiltinSymbolActionOption("cursor.lineEnd", "Cursor: Move to line end"),
        BuiltinSymbolActionOption("cursor.selectToLineStart", "Cursor: Select to line start"),
        BuiltinSymbolActionOption("cursor.selectToLineEnd", "Cursor: Select to line end"),
        BuiltinSymbolActionOption("cursor.selectToDocumentStart", "Cursor: Select to document start"),
        BuiltinSymbolActionOption("cursor.selectToDocumentEnd", "Cursor: Select to document end"),
        BuiltinSymbolActionOption("cursor.documentStart", "Cursor: Move to document start"),
        BuiltinSymbolActionOption("cursor.documentEnd", "Cursor: Move to document end"),
        BuiltinSymbolActionOption("document.selectAll", "Document: Select all"),
        BuiltinSymbolActionOption("document.trimTrailingWhitespace", "Document: Remove trailing whitespace"),
        BuiltinSymbolActionOption("document.trimLeadingWhitespace", "Document: Remove leading whitespace"),
        BuiltinSymbolActionOption("document.ensureFinalNewline", "Document: Ensure final newline", "Newline sequence; defaults to \\\\n"),
        BuiltinSymbolActionOption("document.removeBlankLines", "Document: Remove blank lines"),
        BuiltinSymbolActionOption("document.toggleComment", "Document: Toggle comments", "Comment marker; defaults to //"),
        BuiltinSymbolActionOption("undo", "Editor: Undo"),
        BuiltinSymbolActionOption("redo", "Editor: Redo"),
        BuiltinSymbolActionOption("indent", "Editor: Indent selection"),
        BuiltinSymbolActionOption("unindent", "Editor: Unindent selection"),
        BuiltinSymbolActionOption("format", "Editor: Format code"),
        BuiltinSymbolActionOption("insert_payload", "Editor: Insert payload text", "Text to insert")
    )

    private val byId = options.associateBy(BuiltinSymbolActionOption::commandId)
    fun find(commandId: String): BuiltinSymbolActionOption? = byId[commandId]
}
