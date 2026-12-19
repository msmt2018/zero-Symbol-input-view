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

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.CursorTarget
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolDrawerDefaultsTest {
    @Test fun preservesCompleteV1FallbackSymbolSet() {
        val group = SymbolDrawerDefaults.createGroups().single()
        assertEquals("Common", group.title)
        assertEquals(39, group.symbols.size)
        assertEquals(SymbolAction.MoveCursor(CursorTarget.LINE_START), group.symbols[0].longAction)
        assertEquals(SymbolAction.MoveCursor(CursorTarget.DOCUMENT_START), group.symbols[1].longAction)
        assertEquals(SymbolAction.MoveCursor(CursorTarget.LINE_END), group.symbols[2].longAction)
        assertEquals(SymbolAction.MoveCursor(CursorTarget.DOCUMENT_END), group.symbols[11].longAction)
        assertEquals(SymbolAction.InsertText("()"), group.symbols[25].longAction)
        assertEquals(SymbolAction.OpenManager, group.symbols.last().shortAction)
    }

    @Test fun platformNeutralFactorySupportsCallerSuppliedGroupTitles() {
        val group = SymbolDrawerDefaultGroups.createGroups("Localized title").single()

        assertEquals("Localized title", group.title)
        assertEquals(39, group.symbols.size)
        assertEquals(SymbolAction.OpenManager, group.symbols.last().shortAction)
    }

    @Test fun newlineTabAndDollarDefaultsKeepTheirActualCharacters() {
        val symbols = SymbolDrawerDefaults.createGroups().single().symbols
        assertEquals("\n", (symbols[35].shortAction as SymbolAction.InsertText).template)
        assertEquals("\t", (symbols[36].shortAction as SymbolAction.InsertText).template)
        assertEquals("\$\$", (symbols[31].shortAction as SymbolAction.InsertText).template)
    }
}
