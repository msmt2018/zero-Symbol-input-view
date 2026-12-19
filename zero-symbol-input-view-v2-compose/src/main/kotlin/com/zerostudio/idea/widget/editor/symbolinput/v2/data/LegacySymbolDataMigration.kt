/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
