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
import org.junit.Assert.assertTrue
import org.junit.Test

class GenericSymbolTextActionsPublicApiTest {
    @Test
    fun publicEditorNeutralPackageOwnsGenericActionRegistry() {
        val commands = GenericSymbolTextActions.supportedCommandIds()
        val registry = GenericSymbolTextActions.createRegistry()

        assertTrue(commands.size >= 30)
        assertEquals(commands.size, registry.size)
        assertTrue(commands.contains("document.removeBlankLines"))
        assertTrue(commands.contains("selection.wrapParentheses"))
    }
}
