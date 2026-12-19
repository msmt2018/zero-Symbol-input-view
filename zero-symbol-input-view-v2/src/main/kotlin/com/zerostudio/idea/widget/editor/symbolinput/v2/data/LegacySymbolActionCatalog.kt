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
import com.zerostudio.idea.widget.editor.symbolinput.v2.R

/** Action IDs and ordering copied from V1 res/values/arrays.xml. */
object LegacySymbolActionCatalog {
    val values = intArrayOf(
        0, 3, 4, 7, 8, 9, 11, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25,
        28, 29, 30, 32, 33, 34, 35, 36, 37, 38, 39, 52, 53, 54, 55, 56
    )
    // Legacy F1-F12 IDs remain decodable for existing data, but are not offered
    // as new choices: V1 only inserted literal "<F1>" text rather than dispatching
    // a function key. Historical clipboard IDs 1/2 are also import-only.
    val importableValues: Set<Int> = values.toSet() + setOf(1, 2) + (40..51)

    /** V1 text payloads are used by insertion and replace-current-line actions. */
    fun hasTextPayload(actionId: Int): Boolean = actionId == 0 || actionId == 36

    val labels = listOf(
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

    fun labels(context: Context): List<String> = listOf(
        context.getString(R.string.legacy_action_insert_text),
        context.getString(R.string.legacy_action_delete_line),
        context.getString(R.string.legacy_action_clear_line),
        context.getString(R.string.legacy_action_convert_to_uppercase),
        context.getString(R.string.legacy_action_convert_to_lowercase),
        context.getString(R.string.legacy_action_indent_tab),
        context.getString(R.string.legacy_action_toggle_comment),
        context.getString(R.string.legacy_action_go_to_line_start),
        context.getString(R.string.legacy_action_go_to_line_end),
        context.getString(R.string.legacy_action_move_cursor_left),
        context.getString(R.string.legacy_action_move_cursor_right),
        context.getString(R.string.legacy_action_move_cursor_up),
        context.getString(R.string.legacy_action_move_cursor_down),
        context.getString(R.string.legacy_action_open_symbol_toolbar_manager),
        context.getString(R.string.legacy_action_go_to_document_start),
        context.getString(R.string.legacy_action_go_to_document_end),
        context.getString(R.string.legacy_action_select_all),
        context.getString(R.string.legacy_action_copy),
        context.getString(R.string.legacy_action_cut),
        context.getString(R.string.legacy_action_paste),
        context.getString(R.string.legacy_action_format_code),
        context.getString(R.string.legacy_action_copy_line),
        context.getString(R.string.legacy_action_cut_line),
        context.getString(R.string.legacy_action_duplicate_line),
        context.getString(R.string.legacy_action_replace_line),
        context.getString(R.string.legacy_action_enter_key),
        context.getString(R.string.legacy_action_tab_key),
        context.getString(R.string.legacy_action_shift_tab),
        context.getString(R.string.legacy_action_clipboard_copy),
        context.getString(R.string.legacy_action_clipboard_cut),
        context.getString(R.string.legacy_action_clipboard_paste),
        context.getString(R.string.legacy_action_undo),
        context.getString(R.string.legacy_action_redo)
    )
    init { check(values.size == labels.size) }
}
