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
package com.zerostudio.idea.widget.drawer.action

import com.zerostudio.idea.widget.drawer.action.core.ActionExecutionEngine
import com.zerostudio.idea.widget.drawer.action.core.ActionExecutionPlan
import com.zerostudio.idea.widget.drawer.action.core.ActionExecutionResult
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.ClipboardOperation
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.CursorTarget
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.DeleteKind
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SelectionTransform
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction

/**
 * Domain adapter implemented by the application/editor integration. Methods are
 * invoked synchronously on the caller thread; UI/editor hosts should call execute
 * from their required thread and report unavailable capabilities with false.
 */
interface SymbolActionHost {
    fun insertText(template: String): Boolean
    fun replaceSelection(text: String): Boolean
    fun surroundSelection(prefix: String, suffix: String): Boolean
    fun moveCursor(target: CursorTarget): Boolean
    fun delete(kind: DeleteKind): Boolean
    fun transformSelection(transform: SelectionTransform): Boolean
    fun executeEditorCommand(commandId: String, payload: String?): Boolean
    fun performClipboard(operation: ClipboardOperation): Boolean
    fun openManager(): Boolean
    fun executeExtension(extensionId: String, payload: String?): Boolean
}

/** Cooperative cancellation checked between action steps; host calls remain synchronous. */
fun interface SymbolActionCancellation {
    fun isCancelled(): Boolean

    companion object {
        val NEVER = SymbolActionCancellation { false }
    }
}

sealed interface SymbolActionResult {
    data object Executed : SymbolActionResult
    data class Cancelled(val completedActions: Int) : SymbolActionResult
    data class Unsupported(val action: SymbolAction) : SymbolActionResult
    data class Invalid(val reason: String) : SymbolActionResult
    data class Failed(val cause: Throwable) : SymbolActionResult
    data class PartialFailure(val completedActions: Int, val cause: SymbolActionResult) : SymbolActionResult
}

/**
 * Public symbol-domain facade. Tree traversal, resource limits, cancellation
 * and partial-failure accounting live in the lower-level generic engine.
 */
class SymbolActionExecutor(
    private val maxCompositeActions: Int = 64,
    private val maxNestingDepth: Int = 8,
    private val maxTextLength: Int = 1_048_576,
    private val maxTotalActions: Int = 256
) {
    init {
        require(maxCompositeActions in 1..256)
        require(maxNestingDepth in 1..16)
        require(maxTextLength in 1..4_194_304)
        require(maxTotalActions in 1..4_096)
    }

    private val engine = ActionExecutionEngine<SymbolAction>(
        maxCompositeActions = maxCompositeActions,
        maxNestingDepth = maxNestingDepth,
        maxTotalActions = maxTotalActions
    )

    fun execute(
        action: SymbolAction,
        host: SymbolActionHost,
        cancellation: SymbolActionCancellation = SymbolActionCancellation.NEVER
    ): SymbolActionResult {
        val plan = action.toExecutionPlan()
        val result = engine.execute(
            plan = plan,
            executeLeaf = { leaf -> dispatch(leaf, host) },
            validateLeaf = ::validateLeaf,
            isCancelled = cancellation::isCancelled
        )
        return result.toSymbolActionResult()
    }

    private fun SymbolAction.toExecutionPlan(): ActionExecutionPlan<SymbolAction> =
        when (this) {
            is SymbolAction.Composite -> {
                // Keep the source list live: hosts may mutate it during execution.
                // The engine validates a snapshot first, then rechecks the execution
                // budget against the current tree as the legacy contract requires.
                val sourceActions = actions
                val mappedActions = object : AbstractList<ActionExecutionPlan<SymbolAction>>() {
                    override val size: Int
                        get() = sourceActions.size

                    override fun get(index: Int): ActionExecutionPlan<SymbolAction> =
                        sourceActions[index].toExecutionPlan()
                }
                ActionExecutionPlan.Composite(mappedActions)
            }
            else -> ActionExecutionPlan.Leaf(this)
        }

    private fun validateLeaf(action: SymbolAction): String? = when (action) {
        is SymbolAction.InsertText ->
            if (action.template.length > maxTextLength) "Insert template is too large" else null
        is SymbolAction.ReplaceSelection ->
            if (action.text.length > maxTextLength) "Replacement text is too large" else null
        is SymbolAction.SurroundSelection ->
            if (action.prefix.length.toLong() + action.suffix.length > maxTextLength) {
                "Surround template is too large"
            } else null
        is SymbolAction.EditorCommand -> when {
            !COMMAND_ID.matches(action.commandId) -> "Invalid editor command ID"
            (action.payload?.length ?: 0) > maxTextLength -> "Editor command payload is too large"
            else -> null
        }
        is SymbolAction.Extension -> when {
            !EXTENSION_ID.matches(action.extensionId) -> "Invalid extension ID"
            (action.payload?.length ?: 0) > maxTextLength -> "Extension payload is too large"
            else -> null
        }
        else -> null
    }

    private fun dispatch(action: SymbolAction, host: SymbolActionHost): Boolean = when (action) {
        is SymbolAction.InsertText -> host.insertText(action.template)
        is SymbolAction.ReplaceSelection -> host.replaceSelection(action.text)
        is SymbolAction.SurroundSelection -> host.surroundSelection(action.prefix, action.suffix)
        is SymbolAction.MoveCursor -> host.moveCursor(action.target)
        is SymbolAction.Delete -> host.delete(action.kind)
        is SymbolAction.TransformSelection -> host.transformSelection(action.transform)
        is SymbolAction.EditorCommand -> host.executeEditorCommand(action.commandId, action.payload)
        is SymbolAction.Clipboard -> host.performClipboard(action.operation)
        SymbolAction.OpenManager -> host.openManager()
        is SymbolAction.Extension -> host.executeExtension(action.extensionId, action.payload)
        is SymbolAction.Composite -> error("Composite actions must be expanded into execution plans")
    }

    private fun ActionExecutionResult<SymbolAction>.toSymbolActionResult(): SymbolActionResult =
        when (this) {
            ActionExecutionResult.Executed -> SymbolActionResult.Executed
            is ActionExecutionResult.Cancelled -> SymbolActionResult.Cancelled(completedActions)
            is ActionExecutionResult.Unsupported -> SymbolActionResult.Unsupported(action)
            is ActionExecutionResult.Invalid -> SymbolActionResult.Invalid(reason)
            is ActionExecutionResult.Failed -> SymbolActionResult.Failed(cause)
            is ActionExecutionResult.PartialFailure -> SymbolActionResult.PartialFailure(
                completedActions = completedActions,
                cause = cause.toSymbolActionResult()
            )
        }

    private companion object {
        val COMMAND_ID = Regex("[a-zA-Z][a-zA-Z0-9_.-]{0,127}")
        val EXTENSION_ID = Regex("[a-zA-Z0-9][a-zA-Z0-9_.:/-]{0,255}")
    }
}
