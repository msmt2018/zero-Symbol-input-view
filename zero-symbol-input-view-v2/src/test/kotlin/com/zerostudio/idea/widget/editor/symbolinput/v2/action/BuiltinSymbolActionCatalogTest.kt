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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuiltinSymbolActionCatalogTest {
    @Test fun everyGenericActionIsAvailableAndEveryHostActionHasAHostContract() {
        val genericIds = GenericSymbolTextActions.supportedCommandIds()
        val catalogIds = BuiltinSymbolActionCatalog.options.map { it.commandId }
        val hostCommandIds = setOf("undo", "redo", "indent", "unindent", "format")
        val registry = GenericSymbolTextActions.createRegistry()

        assertEquals("Built-in action IDs must be unique", catalogIds.size, catalogIds.toSet().size)
        assertEquals(
            "Every catalog entry must resolve to a generic handler or an explicit host command",
            hostCommandIds,
            catalogIds.toSet() - genericIds
        )
        genericIds.forEach { id ->
            assertNotNull("Generic action '$id' must have a reverse-lookup handler",
                registry.get(SymbolActionId("builtin", id)))
        }
        assertEquals(61, genericIds.size)
        assertEquals(66, catalogIds.size)
    }
}
