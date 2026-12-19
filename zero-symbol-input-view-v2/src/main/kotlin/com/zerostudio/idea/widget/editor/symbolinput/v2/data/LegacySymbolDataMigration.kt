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

import android.content.Context

/**
 * One-way, non-destructive migration from the legacy compact JSON schema.
 * The old preference is read-only; the imported copy is saved to the V2 store.
 */
object LegacySymbolDataMigration {
    private const val LEGACY_PREFS = "advanced_symbol_prefs"
    private const val LEGACY_DATA_KEY = "symbol_json_data"

    fun importIfV2Empty(context: Context, repository: SymbolGroupRepository): Boolean {
        if (repository.isLegacyMigrationComplete()) return false
        if (repository.loadGroups().isNotEmpty()) {
            repository.markLegacyMigrationComplete()
            return false
        }
        val json = context.applicationContext
            .getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
            .getString(LEGACY_DATA_KEY, null)
            ?.takeIf { it.isNotBlank() } ?: run {
                repository.markLegacyMigrationComplete()
                return false
            }

        // Reuse the strict V1 codec so migration enforces the same schema,
        // identifier, action-ID, payload and size limits as explicit imports.
        // This avoids an unbounded Gson parse of untrusted legacy preferences.
        val imported = runCatching {
            LegacySymbolDataCodec.decode(json).filter { it.symbols.isNotEmpty() }
        }.getOrElse { return false }

        if (imported.isEmpty()) {
            repository.markLegacyMigrationComplete()
            return false
        }
        // Model validation and persistence are part of the same failure
        // boundary as decoding. Keep the original preference untouched and
        // leave migration pending when either operation rejects the snapshot.
        return runCatching {
            SymbolGroupBundleCodec.validateGroups(imported)
            repository.saveGroups(imported)
            repository.markLegacyMigrationComplete()
            true
        }.getOrDefault(false)
    }

}
