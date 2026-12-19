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

/** Compile-only proof that Java hosts can implement the document contract. */
final class JavaTextDocumentCompileFixture implements SymbolTextDocument {
    private String text = "";
    private int cursor;

    @Override public boolean isEditable() { return true; }
    @Override public int getTextLength() { return text.length(); }
    @Override public int getLineCount() { return 1; }
    @Override public int getCursorOffset() { return cursor; }
    @Override public int getSelectionStart() { return cursor; }
    @Override public int getSelectionEnd() { return cursor; }
    @Override public int lineForOffset(int offset) { return 0; }
    @Override public int lineStartOffset(int line) { return 0; }
    @Override public int lineEndOffset(int line) { return text.length(); }
    @Override public String lineText(int line) { return text; }
    @Override public String textBetween(int start, int end) { return text.substring(start, end); }
    @Override public char charAt(int offset) { return text.charAt(offset); }
    @Override public boolean replace(int start, int end, String replacement) {
        text = text.substring(0, start) + replacement + text.substring(end);
        cursor = start + replacement.length();
        return true;
    }
    @Override public void setSelection(int start, int end) { cursor = end; }

    SymbolActionHost createHost() {
        return new SymbolTextDocumentActionHost(
            this,
            (document, operation) -> false,
            () -> false,
            (extensionId, payload) -> false
        );
    }
}
