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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SymbolTextEditingPublicApiTest {
    @Test
    fun macroExpansionUsesCanonicalEditorNeutralTypes() {
        assertEquals(
            SymbolTextMacroExpansion("aXY", 1, 3),
            SymbolTextEditing.expandMacro("a\$S\$T\$E", "XY")
        )
    }

    @Test
    fun codePointRangesRemainSurrogateSafe() {
        assertEquals(
            SymbolTextRange(1, 3),
            SymbolTextEditing.codePointDeletionRange("A😀B", 3, backwards = true)
        )
        assertNull(SymbolTextEditing.codePointDeletionRange("A😀B", 0, backwards = true))
    }

    @Test
    fun duplicateLineInsertionPreservesExplicitSeparator() {
        assertEquals(
            SymbolTextInsertion(0, 3, "\r\nabc"),
            SymbolTextEditing.duplicateLineInsertion(0, 1, 3, "abc", "\r\n")
        )
    }
}
