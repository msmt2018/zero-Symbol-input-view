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
 * Platform-neutral compatibility facade for V1 action metadata.
 *
 * Stable IDs, import rules and fallback labels live in
 * [LegacySymbolActionDefinitions]; this catalog owns no Android resources.
 */
object LegacySymbolActionCatalog {
    val values: IntArray
        get() = LegacySymbolActionDefinitions.values

    val importableValues: Set<Int>
        get() = LegacySymbolActionDefinitions.importableValues

    val labels: List<String>
        get() = LegacySymbolActionDefinitions.labels

    fun hasTextPayload(actionId: Int): Boolean =
        LegacySymbolActionDefinitions.hasTextPayload(actionId)

}
