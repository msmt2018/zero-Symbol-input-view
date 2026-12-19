/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
