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
package com.zerostudio.idea.widget.drawer.extension

typealias SymbolDrawerExtensionRegistry = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerExtensionRegistry
typealias SymbolDrawerExtensionSnapshot = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerExtensionSnapshot
typealias SymbolDrawerActionExtension = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerActionExtension
typealias SymbolGroupIndicatorExtension = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolGroupIndicatorExtension
typealias SymbolGroupIndicatorState = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolGroupIndicatorState
typealias SymbolGroupIndicatorComponent = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolGroupIndicatorComponent
typealias SymbolDrawerSettingsTabExtension = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerSettingsTabExtension
typealias SymbolDrawerSettingExtension = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerSettingExtension
typealias SymbolDrawerSettingsScope = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerSettingsScope
typealias SymbolDrawerItemViewExtension = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerItemViewExtension
typealias SymbolDrawerItemViewState = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerItemViewState
typealias SymbolDrawerLegacyGroupProvider = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerLegacyGroupProvider
typealias SymbolDrawerLifecycleExtension = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerLifecycleExtension
typealias LegacySymbolGroup = com.zerostudio.idea.widget.editor.symbolinput.v2.model.legacy.SymbolGroup
typealias LegacySymbolItem = com.zerostudio.idea.widget.editor.symbolinput.v2.model.legacy.SymbolItem
typealias SymbolDrawerSettings = com.zerostudio.idea.widget.editor.symbolinput.v2.settings.SymbolDrawerSettings
typealias SymbolDrawerSettingsRepository = com.zerostudio.idea.widget.editor.symbolinput.v2.settings.SymbolDrawerSettingsRepository
typealias SymbolActionHost = com.zerostudio.idea.widget.editor.symbolinput.v2.action.SymbolActionHost
typealias SymbolActionHandler<H> = com.zerostudio.idea.widget.editor.symbolinput.v2.action.SymbolActionHandler<H>

/**
 * Stable IDs for built-in features whose original UI consumers are wired to
 * the extension registry. These constants are part of the public API contract.
 */
object SymbolDrawerBuiltInFeatures {
    const val SEARCH = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerBuiltInFeatures.SEARCH
    const val FAVORITES = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerBuiltInFeatures.FAVORITES
    const val RECENT = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerBuiltInFeatures.RECENT
    const val SETTINGS = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerBuiltInFeatures.SETTINGS
    const val MANAGER = com.zerostudio.idea.widget.editor.symbolinput.v2.extension.SymbolDrawerBuiltInFeatures.MANAGER
}
