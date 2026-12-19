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
package com.zerostudio.idea.widget.editor.symbolinput.v2.model

/**
 * Immutable symbol data consumed by the drawer UI.
 * IDs must remain stable across refreshes. The UI never mutates caller-owned lists.
 */
data class SymbolGroup(
    val id: String,
    val title: String,
    val symbols: List<SymbolEntry>
)

data class SymbolEntry(
    val id: Long,
    val label: String,
    val shortAction: SymbolAction,
    val longAction: SymbolAction? = null,
    /** V1 numeric action IDs and payloads are retained verbatim for lossless JSON compatibility. */
    val icon: String? = null,
    val legacyShortActionId: Int? = null,
    val legacyShortText: String? = null,
    val legacyLongActionId: Int? = null,
    val legacyLongText: String? = null
)

/** Typed V2 action contract, independent from legacy integer IDs and editor APIs. */
sealed interface SymbolAction {
    data class InsertText(val template: String) : SymbolAction
    data class ReplaceSelection(val text: String) : SymbolAction
    data class SurroundSelection(val prefix: String, val suffix: String) : SymbolAction
    data class MoveCursor(val target: CursorTarget) : SymbolAction
    data class Delete(val kind: DeleteKind) : SymbolAction
    data class TransformSelection(val transform: SelectionTransform) : SymbolAction
    data class EditorCommand(val commandId: String, val payload: String? = null) : SymbolAction
    data class Clipboard(val operation: ClipboardOperation) : SymbolAction
    data object OpenManager : SymbolAction
    data class Composite(val actions: List<SymbolAction>) : SymbolAction
    data class Extension(val extensionId: String, val payload: String? = null) : SymbolAction
}

enum class CursorTarget {
    LEFT, RIGHT, UP, DOWN, LINE_START, LINE_END, DOCUMENT_START, DOCUMENT_END
}
enum class DeleteKind { BACKWARD, FORWARD, CURRENT_LINE, TO_LINE_START, TO_LINE_END }
enum class SelectionTransform { UPPERCASE, LOWERCASE, TOGGLE_CASE }
enum class ClipboardOperation { COPY, CUT, PASTE }

/** Migration-only representation of the first-generation action schema. */
data class LegacySymbolAction(val type: Int, val payload: String? = null)

data class DrawerConfig(
    val columns: Int = 10,
    val collapsedRows: Int = 2,
    val cellHeightDp: Int = 28,
    val cellHorizontalSpacingDp: Int = 2,
    val cellVerticalSpacingDp: Int = 2,
    val indicatorHeightDp: Int = 26,
    val animationDurationMs: Long = 200L,
    val flingVelocityDpPerSecond: Int = 900,
    val maxExpandedHeightDp: Int = 480,
    val minimumTouchTargetDp: Int = 28
) {
    init {
        require(columns in 1..30) { "columns must be in 1..30" }
        require(collapsedRows in 1..16) { "collapsedRows must be in 1..16" }
        require(cellHeightDp in 6..128) { "cellHeightDp must be in 6..128" }
        require(indicatorHeightDp in 0..96) { "indicatorHeightDp must be in 0..96" }
        require(cellHorizontalSpacingDp in -24..48)
        require(cellVerticalSpacingDp in -24..48)
        require(animationDurationMs in 0L..1200L)
        require(flingVelocityDpPerSecond in 100..6000)
        require(maxExpandedHeightDp in 80..1800)
        require(minimumTouchTargetDp in 20..112)
    }
}
