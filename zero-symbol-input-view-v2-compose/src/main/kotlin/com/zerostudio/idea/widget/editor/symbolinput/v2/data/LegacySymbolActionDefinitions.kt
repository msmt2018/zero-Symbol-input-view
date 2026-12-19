/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.editor.symbolinput.v2.data

/**
 * Platform-neutral source of truth for the V1 action identifier contract.
 *
 * Picker ordering is distinct from the importable set: function-key IDs and
 * historical clipboard IDs remain readable without being offered as choices.
 */
object LegacySymbolActionDefinitions {
    private val orderedActionIds = intArrayOf(
        0, 3, 4, 7, 8, 9, 11, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25,
        28, 29, 30, 32, 33, 34, 35, 36, 37, 38, 39, 52, 53, 54, 55, 56
    )

    /** Defensive copy; external callers cannot mutate the stable V1 ID order. */
    val values: IntArray
        get() = orderedActionIds.copyOf()

    /** Includes picker IDs and import-only historical IDs. */
    val importableValues: Set<Int> =
        orderedActionIds.toSet() + setOf(1, 2) + (40..51)

    /** V1 text payloads are used by insertion and replace-current-line actions. */
    fun hasTextPayload(actionId: Int): Boolean = actionId == 0 || actionId == 36

    /** Stable English fallback labels in the same order as [values]. */
    val labels: List<String> = listOf(
        "Insert text",
        "Delete line",
        "Clear line",
        "Convert to uppercase",
        "Convert to lowercase",
        "Indent (Tab)",
        "Toggle comment",
        "Go to line start",
        "Go to line end",
        "Move cursor left",
        "Move cursor right",
        "Move cursor up",
        "Move cursor down",
        "Open symbol toolbar manager",
        "Go to document start",
        "Go to document end",
        "Select all",
        "Copy",
        "Cut",
        "Paste",
        "Format code",
        "Copy line",
        "Cut line",
        "Duplicate line",
        "Replace line",
        "Enter key",
        "Tab key",
        "Shift + Tab",
        "Copy",
        "Cut",
        "Paste",
        "Undo",
        "Redo"
    )

    init {
        check(orderedActionIds.size == labels.size)
        check(orderedActionIds.distinct().size == orderedActionIds.size)
        check(importableValues.containsAll(orderedActionIds.toList()))
    }
}
