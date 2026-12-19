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

/**
 * Platform-neutral one-way migration from the legacy compact JSON schema.
 *
 * The Android preference lookup belongs to [AndroidLegacySymbolDataMigration];
 * decoding, validation, repository precedence and migration state remain here.
 * The supplied JSON is never mutated or rewritten.
 */
object LegacySymbolDataMigration {
    fun importIfV2Empty(
        legacyJson: String?,
        repository: SymbolGroupRepository
    ): Boolean {
        if (repository.isLegacyMigrationComplete()) return false
        if (repository.loadGroups().isNotEmpty()) {
            repository.markLegacyMigrationComplete()
            return false
        }

        val json = legacyJson?.takeIf(String::isNotBlank) ?: run {
            repository.markLegacyMigrationComplete()
            return false
        }

        // Reuse the strict V1 codec so migration enforces the same schema,
        // identifier, action-ID, payload and size limits as explicit imports.
        val imported = runCatching {
            LegacySymbolDataCodec.decode(json).filter { it.symbols.isNotEmpty() }
        }.getOrElse { return false }

        if (imported.isEmpty()) {
            repository.markLegacyMigrationComplete()
            return false
        }

        // Decoding, model validation and persistence share one failure boundary.
        // A rejected snapshot leaves migration pending for a later retry.
        return runCatching {
            SymbolGroupBundleCodec.validateGroups(imported)
            repository.saveGroups(imported)
            repository.markLegacyMigrationComplete()
            true
        }.getOrDefault(false)
    }
}
