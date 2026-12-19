/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.editor.symbolinput.v2.data

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolGroup

/**
 * Platform-neutral compatibility facade for the default symbol catalogue.
 * Localized presentation is provided by the Compose UI adapter.
 */
object SymbolDrawerDefaults {
    @JvmStatic
    fun createGroups(): List<SymbolGroup> = SymbolDrawerDefaultGroups.createGroups()

}
