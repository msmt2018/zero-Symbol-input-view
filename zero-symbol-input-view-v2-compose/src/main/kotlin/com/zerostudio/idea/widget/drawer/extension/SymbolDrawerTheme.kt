/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.drawer.extension

import com.zerostudio.idea.widget.editor.symbolinput.v2.settings.SymbolDrawerSettings

/** Immutable theme token snapshot. Color values use Android-compatible ARGB encoding. */
data class SymbolDrawerTheme(
    val primary: Int,
    val onPrimary: Int,
    val surface: Int,
    val onSurface: Int,
    val secondaryText: Int,
    val outline: Int,
    val drawerBackground: Int = surface,
    val selectedCellBackground: Int = primary
)

/**
 * Platform-neutral palette provider. Implementations return immutable tokens;
 * the Compose host maps them to Material 3 ColorScheme values.
 */
interface SymbolDrawerThemeExtension {
    val id: String
    val title: String
    val priority: Int get() = 0
    fun resolve(settings: SymbolDrawerSettings): SymbolDrawerTheme
}
