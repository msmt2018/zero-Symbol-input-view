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
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.CursorTarget
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.LegacySymbolAction
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SelectionTransform
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction

/**
 * Compatibility boundary used only while importing first-generation data.
 * Unknown legacy IDs remain explicit host extensions instead of being silently
 * discarded or becoming V2's runtime action protocol.
 */
object LegacySymbolActionAdapter {
    fun convert(legacy: LegacySymbolAction): SymbolAction {
        val payload = legacy.payload
        return when (legacy.type) {
            0 -> SymbolAction.InsertText(payload.orEmpty())
            // Historical MT Manager imports use IDs 1/2 for copy/cut long
            // actions. V1's numeric dispatcher did not handle these IDs, but V2
            // can provide their intended clipboard behavior through the typed
            // host contract without changing the V1 dispatcher.
            1 -> SymbolAction.Clipboard(ClipboardOperation.COPY)
            2 -> SymbolAction.Clipboard(ClipboardOperation.CUT)
            // V1 cutLine() delegates to deleteLine() and does not touch the clipboard.
            // Preserve that exact numeric-ID behavior; real clipboard cut is 29/53.
            3, 34 -> SymbolAction.Delete(DeleteKind.CURRENT_LINE)
            4 -> SymbolAction.EditorCommand("line.clear")
            7 -> SymbolAction.TransformSelection(SelectionTransform.UPPERCASE)
            8 -> SymbolAction.TransformSelection(SelectionTransform.LOWERCASE)
            9 -> SymbolAction.EditorCommand("editor.indent")
            11 -> SymbolAction.EditorCommand("editor.toggleLineComment")
            16 -> SymbolAction.MoveCursor(CursorTarget.LINE_START)
            17 -> SymbolAction.MoveCursor(CursorTarget.LINE_END)
            18 -> SymbolAction.MoveCursor(CursorTarget.LEFT)
            19 -> SymbolAction.MoveCursor(CursorTarget.RIGHT)
            20 -> SymbolAction.MoveCursor(CursorTarget.UP)
            21 -> SymbolAction.MoveCursor(CursorTarget.DOWN)
            22 -> SymbolAction.OpenManager
            23 -> SymbolAction.MoveCursor(CursorTarget.DOCUMENT_START)
            24 -> SymbolAction.MoveCursor(CursorTarget.DOCUMENT_END)
            25 -> SymbolAction.EditorCommand("selection.selectAll")
            28, 52 -> SymbolAction.Clipboard(ClipboardOperation.COPY)
            29, 53 -> SymbolAction.Clipboard(ClipboardOperation.CUT)
            30, 54 -> SymbolAction.Clipboard(ClipboardOperation.PASTE)
            32 -> SymbolAction.EditorCommand("editor.format")
            33, 35 -> SymbolAction.EditorCommand("line.duplicate")
            36 -> SymbolAction.EditorCommand("line.replace", payload)
            37 -> SymbolAction.InsertText(payload ?: "\n")
            38 -> SymbolAction.InsertText(payload ?: "\t")
            39 -> SymbolAction.EditorCommand("editor.unindent")
            in 40..51 -> SymbolAction.InsertText(payload ?: "<F${legacy.type - 39}>")
            55 -> SymbolAction.EditorCommand("history.undo")
            56 -> SymbolAction.EditorCommand("history.redo")
            else -> SymbolAction.Extension("legacy.action.${legacy.type}", payload)
        }
    }
}
