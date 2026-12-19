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
 * Decorates the existing editor host with runtime action-registry dispatch.
 *
 * All non-extension operations remain delegated unchanged. Registered V2
 * extension handlers take precedence over the host's extension fallback.
 * Unknown V1 numeric actions are represented by LegacySymbolActionAdapter as
 * "legacy.action.<id>"; those first resolve through the registry's numeric
 * compatibility namespace and then fall back to the original host callback.
 *
 * A registered handler returning false is authoritative (declined); fallback
 * is used only when no handler is registered. This distinction prevents an
 * action from being executed twice.
 */
class RegistryBackedSymbolActionHost(
    private val delegate: SymbolActionHost,
    private val registry: SymbolActionRegistry<SymbolActionHost>,
    private val fallback: (String, String?) -> Boolean = { id, payload ->
        delegate.executeExtension(id, payload)
    }
) : SymbolActionHost by delegate {

    override fun executeExtension(extensionId: String, payload: String?): Boolean {
        val legacyId = extensionId
            .takeIf { it.startsWith(LEGACY_EXTENSION_PREFIX) }
            ?.removePrefix(LEGACY_EXTENSION_PREFIX)
            ?.toIntOrNull()
            ?.takeIf { it >= 0 }

        if (legacyId != null) {
            val legacyResult = registry.execute(legacyId, delegate, payload)
            if (legacyResult != null) return legacyResult
        }

        val extensionResult = registry.execute(
            SymbolActionId.extension(extensionId),
            delegate,
            payload
        )
        return extensionResult ?: fallback(extensionId, payload)
    }

    private companion object {
        const val LEGACY_EXTENSION_PREFIX = "legacy.action."
    }
}
