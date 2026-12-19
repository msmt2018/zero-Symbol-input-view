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
package com.zerostudio.idea.widget.drawer.action;

/** Compile-only proof that the editor-neutral text utility exposes Java ABI. */
final class JavaEditorNeutralTextEditingCompileFixture {
    static boolean verify() {
        SymbolTextMacroExpansion expansion = SymbolTextEditing.expandMacro("a$S$T$E", "x");
        SymbolTextRange range = SymbolTextEditing.codePointDeletionRange("A😀B", 3, true);
        SymbolTextInsertion insertion =
            SymbolTextEditing.duplicateLineInsertion(0, 1, 3, "abc", "\r\n");
        return expansion.getText().equals("ax")
            && expansion.getInsertionOffset() == 1
            && range != null && range.getStart() == 1 && range.getEnd() == 3
            && insertion.getLine() == 0 && insertion.getColumn() == 3;
    }
}
