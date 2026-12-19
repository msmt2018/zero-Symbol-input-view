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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolActionRegistryTest {
    @Test fun numericIdsReverseResolveToRegisteredFunctions() {
        val registry = SymbolActionRegistry<String>()
        val calls = mutableListOf<String>()
        val handle = registry.register(54) { context, payload ->
            calls += "$context:paste:$payload"
            true
        }

        val resolved = registry.get(54)
        assertSame(resolved, registry.get(SymbolActionId.legacy(54)))
        assertTrue(requireNotNull(registry.execute(54, "editor-1", "clipboard")))
        assertEquals(listOf("editor-1:paste:clipboard"), calls)

        handle.close()
        handle.close()
        assertNull(registry.get(54))
        assertNull(registry.execute(54, "editor-1"))
    }

    @Test fun namespacesAllowSameValueWithoutCollisions() {
        val registry = SymbolActionRegistry<Unit>()
        registry.register(SymbolActionId("builtin", "paste")) { _, _ -> true }
        registry.register(SymbolActionId("plugin", "paste")) { _, _ -> false }

        assertEquals(true, registry.execute(SymbolActionId("builtin", "paste"), Unit))
        assertEquals(false, registry.execute(SymbolActionId("plugin", "paste"), Unit))
        assertEquals(2, registry.size)
    }

    @Test fun closingReplacedRegistrationDoesNotRemoveNewHandler() {
        val registry = SymbolActionRegistry<Unit>()
        val id = SymbolActionId.extension("sample.action")
        val old = registry.register(id) { _, _ -> false }
        registry.register(id) { _, _ -> true }

        old.close()
        assertTrue(requireNotNull(registry.execute(id, Unit)))
        assertTrue(registry.unregister(id))
        assertFalse(registry.unregister(id))
    }

    @Test fun namespacedContextIdsCanUseUriLikeStableIdentifiers() {
        val id = SymbolActionId.extension("com.example/editor:paste")
        assertEquals("com.example/editor:paste", id.value)
    }


    @Test fun clearRemovesEveryRegisteredHandlerAndAllowsReRegistration() {
        val registry = SymbolActionRegistry<String>()
        val first = SymbolActionId("builtin", "first")
        val second = SymbolActionId("plugin", "second")
        registry.register(first) { _, _ -> true }
        registry.register(second) { _, _ -> false }
        assertEquals(2, registry.size)
        assertEquals(true, registry.execute(first, "ctx"))
        assertEquals(false, registry.execute(second, "ctx"))

        registry.clear()
        assertEquals(0, registry.size)
        assertNull(registry.get(first))
        assertNull(registry.get(second))
        assertNull(registry.execute(first, "ctx"))

        registry.register(first) { context, payload -> context == "ctx" && payload == "again" }
        assertEquals(true, registry.execute(first, "ctx", "again"))
        assertEquals(1, registry.size)
    }

    @Test fun handlerExceptionsPropagateToTheCallingContext() {
        val registry = SymbolActionRegistry<Unit>()
        val failure = IllegalStateException("handler failure")
        registry.register(SymbolActionId("builtin", "throws")) { _, _ -> throw failure }

        val actual = runCatching {
            registry.execute(SymbolActionId("builtin", "throws"), Unit)
        }.exceptionOrNull()

        assertSame(failure, actual)
    }

    @Test fun invalidIdsAreRejected() {
        assertTrue(runCatching { SymbolActionId("", "x") }.isFailure)
        assertTrue(runCatching { SymbolActionId("plugin", "has space") }.isFailure)
    }
}
