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
package com.zerostudio.idea.widget.editor.symbolinput.v2.action

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.*

/**
 * Versioned, bounded action codec. Missing schemaVersion is accepted as V1 for
 * compatibility with early V2 snapshots; all newly written actions declare V1.
 * Encoding and decoding enforce independent depth, node-count, composite-size,
 * and text-size limits so cyclic or oversized action trees cannot exhaust the
 * stack or memory before execution validation.
 */
object SymbolActionJsonCodec {
    fun encode(action: SymbolAction): JsonObject =
        encodeInternal(action, depth = 0, budget = EncodeBudget())

    private fun encodeInternal(
        action: SymbolAction,
        depth: Int,
        budget: EncodeBudget
    ): JsonObject {
        require(depth in 0..MAX_NESTING_DEPTH) { "Action JSON nesting limit exceeded" }
        budget.consumeNode()
        val json = JsonObject().apply { addProperty("schemaVersion", CURRENT_SCHEMA_VERSION) }
        when (action) {
            is SymbolAction.InsertText -> {
                requireBoundedText(action.template, "template")
                json.addProperty("kind", "insertText")
                json.addProperty("template", action.template)
            }
            is SymbolAction.ReplaceSelection -> {
                requireBoundedText(action.text, "text")
                json.addProperty("kind", "replaceSelection")
                json.addProperty("text", action.text)
            }
            is SymbolAction.SurroundSelection -> {
                requireBoundedText(action.prefix, "prefix")
                requireBoundedText(action.suffix, "suffix")
                require(action.prefix.length.toLong() + action.suffix.length <= MAX_TEXT_LENGTH) {
                    "Surround template exceeds the size limit"
                }
                json.addProperty("kind", "surroundSelection")
                json.addProperty("prefix", action.prefix)
                json.addProperty("suffix", action.suffix)
            }
            is SymbolAction.MoveCursor -> { json.addProperty("kind", "moveCursor"); json.addProperty("target", action.target.name) }
            is SymbolAction.Delete -> { json.addProperty("kind", "delete"); json.addProperty("deleteKind", action.kind.name) }
            is SymbolAction.TransformSelection -> { json.addProperty("kind", "transformSelection"); json.addProperty("transform", action.transform.name) }
            is SymbolAction.EditorCommand -> {
                require(COMMAND_ID.matches(action.commandId)) { "Invalid editor command ID" }
                action.payload?.let { requireBoundedText(it, "payload") }
                json.addProperty("kind", "editorCommand")
                json.addProperty("commandId", action.commandId)
                action.payload?.let { json.addProperty("payload", it) }
            }
            is SymbolAction.Clipboard -> { json.addProperty("kind", "clipboard"); json.addProperty("operation", action.operation.name) }
            SymbolAction.OpenManager -> json.addProperty("kind", "openManager")
            is SymbolAction.Composite -> {
                require(action.actions.size in 1..64) { "Invalid composite action size" }
                json.addProperty("kind", "composite")
                json.add("actions", JsonArray().also { array ->
                    action.actions.forEach { array.add(encodeInternal(it, depth + 1, budget)) }
                })
            }
            is SymbolAction.Extension -> {
                require(EXTENSION_ID.matches(action.extensionId)) { "Invalid extension ID" }
                action.payload?.let { requireBoundedText(it, "payload") }
                json.addProperty("kind", "extension")
                json.addProperty("extensionId", action.extensionId)
                action.payload?.let { json.addProperty("payload", it) }
            }
        }
        return json
    }

    private fun requireBoundedText(value: String, field: String) {
        require(value.length <= MAX_TEXT_LENGTH) { "Action field $field exceeds the size limit" }
    }

    private class EncodeBudget(var nodesRemaining: Int = MAX_ACTION_NODES) {
        fun consumeNode() {
            nodesRemaining--
            require(nodesRemaining >= 0) { "Action JSON contains too many nested actions" }
        }
    }

    fun decode(json: JsonObject, depth: Int = 0): SymbolAction {
        require(depth in 0..MAX_NESTING_DEPTH) { "Action JSON nesting limit exceeded" }
        return decodeInternal(json, depth, DecodeBudget())
    }

    private fun decodeInternal(
        json: JsonObject,
        depth: Int,
        budget: DecodeBudget
    ): SymbolAction {
        require(depth <= MAX_NESTING_DEPTH) { "Action JSON nesting limit exceeded" }
        budget.consumeNode()
        val version = json.get("schemaVersion")?.let { raw ->
            require(raw.isJsonPrimitive && raw.asJsonPrimitive.isNumber) {
                "Invalid action schemaVersion"
            }
            raw.asInt.also {
                require(raw.asDouble == it.toDouble()) { "Action schemaVersion must be an integer" }
            }
        } ?: LEGACY_SCHEMA_VERSION
        require(version == CURRENT_SCHEMA_VERSION) {
            "Unsupported action schema version: $version"
        }
        fun required(name: String): String {
            val value = json.get(name)
                ?: throw IllegalArgumentException("Missing action field: $name")
            require(value.isJsonPrimitive && value.asJsonPrimitive.isString) {
                "Invalid action field: $name must be a string"
            }
            return value.asString
        }
        fun optional(name: String): String? {
            val value = json.get(name) ?: return null
            if (value.isJsonNull) return null
            require(value.isJsonPrimitive && value.asJsonPrimitive.isString) {
                "Invalid action field: $name must be a string"
            }
            return value.asString
        }
        fun bounded(name: String): String = required(name).also {
            require(it.length <= MAX_TEXT_LENGTH) { "Action field $name exceeds the size limit" }
        }
        fun boundedOptional(name: String): String? = optional(name)?.also {
            require(it.length <= MAX_TEXT_LENGTH) { "Action field $name exceeds the size limit" }
        }
        fun <T : Enum<T>> enumValueOf(name: String, values: Array<T>): T =
            values.firstOrNull { it.name == required(name) }
                ?: throw IllegalArgumentException("Invalid action enum: $name")

        return when (required("kind")) {
            "insertText" -> SymbolAction.InsertText(bounded("template"))
            "replaceSelection" -> SymbolAction.ReplaceSelection(bounded("text"))
            "surroundSelection" -> {
                val prefix = bounded("prefix")
                val suffix = bounded("suffix")
                require(prefix.length.toLong() + suffix.length <= MAX_TEXT_LENGTH) {
                    "Surround template exceeds the size limit"
                }
                SymbolAction.SurroundSelection(prefix, suffix)
            }
            "moveCursor" -> SymbolAction.MoveCursor(enumValueOf("target", CursorTarget.values()))
            "delete" -> SymbolAction.Delete(enumValueOf("deleteKind", DeleteKind.values()))
            "transformSelection" -> SymbolAction.TransformSelection(enumValueOf("transform", SelectionTransform.values()))
            "editorCommand" -> {
                val id = required("commandId")
                require(COMMAND_ID.matches(id)) { "Invalid editor command ID" }
                SymbolAction.EditorCommand(id, boundedOptional("payload"))
            }
            "clipboard" -> SymbolAction.Clipboard(enumValueOf("operation", ClipboardOperation.values()))
            "openManager" -> SymbolAction.OpenManager
            "composite" -> {
                val array = json.getAsJsonArray("actions")
                    ?: throw IllegalArgumentException("Composite action has no actions")
                require(array.size() in 1..64) { "Invalid composite action size" }
                SymbolAction.Composite(array.map { element ->
                    require(element.isJsonObject) { "Composite action entries must be objects" }
                    decodeInternal(element.asJsonObject, depth + 1, budget)
                })
            }
            "extension" -> {
                val id = required("extensionId")
                require(EXTENSION_ID.matches(id)) { "Invalid extension ID" }
                SymbolAction.Extension(id, boundedOptional("payload"))
            }
            else -> throw IllegalArgumentException("Unknown action kind")
        }
    }

    private class DecodeBudget(var nodesRemaining: Int = MAX_ACTION_NODES) {
        fun consumeNode() {
            nodesRemaining--
            require(nodesRemaining >= 0) { "Action JSON contains too many nested actions" }
        }
    }

    private const val CURRENT_SCHEMA_VERSION = 1
    private const val LEGACY_SCHEMA_VERSION = 1
    private const val MAX_NESTING_DEPTH = 8
    internal const val MAX_ACTION_NODES = 256
    private const val MAX_TEXT_LENGTH = 1_048_576
    private val COMMAND_ID = Regex("[a-zA-Z][a-zA-Z0-9_.-]{0,127}")
    private val EXTENSION_ID = Regex("[a-zA-Z0-9][a-zA-Z0-9_.:/-]{0,255}")
}
