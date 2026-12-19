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
import com.zerostudio.idea.widget.editor.symbolinput.v2.manager.SymbolUsageRepository
import com.zerostudio.idea.widget.editor.symbolinput.v2.manager.SymbolUsageSnapshot

/**
 * SharedPreferences adapter for manager favorites and recent symbol history.
 * Uses the same preference file and keys as the legacy manager for continuity.
 */
class SharedPreferencesSymbolUsageRepository(context: Context) : SymbolUsageRepository {
    private val preferences = context.applicationContext.getSharedPreferences(
        "zero_symbol_manager_usage_v2",
        Context.MODE_PRIVATE
    )

    override fun load(): SymbolUsageSnapshot {
        val favorites = preferences.getStringSet(KEY_FAVORITES, emptySet())
            .orEmpty()
            .mapNotNull(String::toLongOrNull)
            .filterTo(linkedSetOf()) { it != 0L }
        val recent = preferences.getString(KEY_RECENT, "")
            .orEmpty()
            .split(',')
            .mapNotNull(String::toLongOrNull)
            .filter { it != 0L }
            .distinct()
            .take(RECENT_LIMIT)
        return SymbolUsageSnapshot(favorites, recent)
    }

    override fun save(snapshot: SymbolUsageSnapshot) {
        preferences.edit()
            .putStringSet(KEY_FAVORITES, snapshot.favorites.map(Long::toString).toSet())
            .putString(KEY_RECENT, snapshot.recent.joinToString(","))
            .apply()
    }

    private companion object {
        const val KEY_FAVORITES = "favorites"
        const val KEY_RECENT = "recent"
        const val RECENT_LIMIT = 30
    }
}
