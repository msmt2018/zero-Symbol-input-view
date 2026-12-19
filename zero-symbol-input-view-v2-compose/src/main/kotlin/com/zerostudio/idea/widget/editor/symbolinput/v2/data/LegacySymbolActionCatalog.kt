/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
