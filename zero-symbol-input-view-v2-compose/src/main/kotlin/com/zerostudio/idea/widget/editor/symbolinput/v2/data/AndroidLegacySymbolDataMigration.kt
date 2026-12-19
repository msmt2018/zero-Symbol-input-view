/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.editor.symbolinput.v2.data

import android.content.Context

/**
 * Android SharedPreferences adapter for [LegacySymbolDataMigration].
 * Uses applicationContext and exposes no Activity, Fragment or lifecycle API.
 */
object AndroidLegacySymbolDataMigration {
    private const val LEGACY_PREFS = "advanced_symbol_prefs"
    private const val LEGACY_DATA_KEY = "symbol_json_data"

    fun importIfV2Empty(context: Context, repository: SymbolGroupRepository): Boolean {
        val legacyJson = context.applicationContext
            .getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
            .getString(LEGACY_DATA_KEY, null)
        return LegacySymbolDataMigration.importIfV2Empty(legacyJson, repository)
    }
}
