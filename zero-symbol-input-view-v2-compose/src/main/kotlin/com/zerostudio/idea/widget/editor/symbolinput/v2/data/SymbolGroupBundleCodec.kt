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

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.zerostudio.idea.widget.editor.symbolinput.v2.action.SymbolActionJsonCodec
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.*

/** Versioned typed-action import/export codec shared by backups and V2 local persistence. */
object SymbolGroupBundleCodec {
    const val CURRENT_VERSION = 1
    const val MAX_GROUPS = 500
    const val MAX_SYMBOLS_PER_GROUP = 5_000
    const val MAX_TOTAL_SYMBOLS = 50_000
    const val MAX_BUNDLE_CHARS = 16 * 1024 * 1024
    const val MAX_ACTION_TEXT_CHARS = 1024 * 1024

    fun encode(groups: List<SymbolGroup>): String {
        validateGroups(groups)
        // Backups are a lossless interchange format, unlike the compact V1
        // runtime storage format. Always use the typed envelope so group IDs,
        // symbol IDs, icons, V2 actions and legacy action metadata survive.
        val envelope = JsonObject().apply {
            addProperty("format", "zero-symbol-drawer")
            addProperty("version", CURRENT_VERSION)
            add("groups", JsonArray().also { array ->
                groups.forEach { group ->
                    array.add(JsonObject().apply {
                        addProperty("id", group.id)
                        addProperty("title", group.title)
                        add("symbols", JsonArray().also { symbols ->
                            group.symbols.forEach { symbol ->
                                symbols.add(JsonObject().apply {
                                    addProperty("id", symbol.id)
                                    addProperty("label", symbol.label)
                                    add("shortAction", SymbolActionJsonCodec.encode(symbol.shortAction))
                                    symbol.longAction?.let {
                                        add("longAction", SymbolActionJsonCodec.encode(it))
                                    }
                                    symbol.icon?.let { addProperty("icon", it) }
                                    symbol.legacyShortActionId?.let { addProperty("legacyShortActionId", it) }
                                    symbol.legacyShortText?.let { addProperty("legacyShortText", it) }
                                    symbol.legacyLongActionId?.let { addProperty("legacyLongActionId", it) }
                                    symbol.legacyLongText?.let { addProperty("legacyLongText", it) }
                                })
                            }
                        })
                    })
                }
            })
        }
        return envelope.toString().also {
            require(it.length <= MAX_BUNDLE_CHARS) { "Backup is too large" }
        }
    }

    fun decode(json: String): List<SymbolGroup> {
        require(json.length <= MAX_BUNDLE_CHARS) { "Backup is too large" }
        val root = JsonParser.parseString(json)
        if (root.isJsonArray) {
            val array = root.asJsonArray
            if (array.size() == 0 || array[0].asJsonObject.has("n") || array[0].asJsonObject.has("d")) {
                return LegacySymbolDataCodec.decode(json)
            }
            return SymbolGroupStorageCodec.decode(json)
        }
        require(root.isJsonObject) { "Symbol group backup must be an object or V1 group array" }
        val envelope = root.asJsonObject
        require(envelope.keySet() == setOf("format", "version", "groups")) {
            "Symbol group backup fields do not match the supported envelope"
        }
        require(envelope.get("format").isJsonPrimitive &&
            envelope.get("format").asString == "zero-symbol-drawer") {
            "Not a supported symbol drawer backup"
        }
        require(envelope.get("version").isJsonPrimitive &&
            envelope.get("version").asJsonPrimitive.isNumber &&
            envelope.get("version").asInt.toDouble() == envelope.get("version").asDouble) {
            "Invalid backup version"
        }
        val version = envelope.get("version").asInt
        require(version == CURRENT_VERSION) { "Unsupported backup version: $version" }
        val groupElement = envelope.get("groups")
        require(groupElement.isJsonArray) { "Missing or invalid groups array" }
        val groupArray = groupElement.asJsonArray
        require(groupArray.size() <= MAX_GROUPS) { "Too many groups in backup" }
        val result = groupArray.map { groupElement ->
            require(groupElement.isJsonObject) { "Group entry must be an object" }
            val group = groupElement.asJsonObject
            require(group.keySet() == setOf("id", "title", "symbols")) {
                "Group entry does not match the supported schema"
            }
            require(group.get("id").isJsonPrimitive && group.get("id").asJsonPrimitive.isString &&
                group.get("title").isJsonPrimitive && group.get("title").asJsonPrimitive.isString &&
                group.get("symbols").isJsonArray) { "Group ID, title or symbols are invalid" }
            val symbols = group.getAsJsonArray("symbols")
            require(symbols.size() <= MAX_SYMBOLS_PER_GROUP) { "Too many symbols in group" }
            SymbolGroup(
                id = group.get("id")?.asString ?: error("Group ID is missing"),
                title = group.get("title")?.asString ?: error("Group title is missing"),
                symbols = symbols.map { element ->
                    require(element.isJsonObject) { "Symbol entry must be an object" }
                    val symbol = element.asJsonObject
                    require(symbol.keySet().containsAll(setOf("id", "label", "shortAction")) &&
                        symbol.keySet().all { it in setOf(
                            "id", "label", "shortAction", "longAction", "icon",
                            "legacyShortActionId", "legacyShortText",
                            "legacyLongActionId", "legacyLongText"
                        ) }) {
                        "Symbol entry does not match the supported schema"
                    }
                    require(symbol.get("id").isJsonPrimitive && symbol.get("id").asJsonPrimitive.isNumber &&
                        symbol.get("label").isJsonPrimitive && symbol.get("label").asJsonPrimitive.isString &&
                        symbol.get("shortAction").isJsonObject) { "Symbol ID, label or short action is invalid" }
                    val short = symbol.getAsJsonObject("shortAction")
                    val long = symbol.get("longAction")?.takeUnless { it.isJsonNull }?.asJsonObject
                        ?.let(SymbolActionJsonCodec::decode)
                    SymbolEntry(
                        id = symbol.get("id")?.asLong ?: error("Symbol ID is missing"),
                        label = symbol.get("label")?.asString ?: error("Symbol label is missing"),
                        shortAction = SymbolActionJsonCodec.decode(short),
                        longAction = long,
                        icon = symbol.get("icon")?.takeUnless { it.isJsonNull }?.asString,
                        legacyShortActionId = symbol.get("legacyShortActionId")?.takeUnless { it.isJsonNull }?.asInt,
                        legacyShortText = symbol.get("legacyShortText")?.takeUnless { it.isJsonNull }?.asString,
                        legacyLongActionId = symbol.get("legacyLongActionId")?.takeUnless { it.isJsonNull }?.asInt,
                        legacyLongText = symbol.get("legacyLongText")?.takeUnless { it.isJsonNull }?.asString
                    )
                }
            )
        }
        validateGroups(result)
        return result
    }

    internal fun validateGroups(groups: List<SymbolGroup>) {
        require(groups.size <= MAX_GROUPS) { "Too many groups" }
        var totalSymbols = 0
        require(groups.all { it.id.isNotBlank() && it.id.length <= 256 && it.title.isNotBlank() && it.title.length <= 4096 }) {
            "Group IDs and titles must be non-blank and within size limits"
        }
        require(groups.map { it.id }.distinct().size == groups.size) { "Duplicate group IDs" }
        groups.forEach { group ->
            require(group.symbols.size <= MAX_SYMBOLS_PER_GROUP) { "Too many symbols in group ${group.id}" }
            totalSymbols += group.symbols.size
            require(group.symbols.all {
                it.id != 0L && it.label.isNotEmpty() && it.label.length <= 4096 &&
                    (it.icon?.length ?: 0) <= 256 &&
                    (it.legacyShortText?.length ?: 0) <= MAX_ACTION_TEXT_CHARS &&
                    (it.legacyLongText?.length ?: 0) <= MAX_ACTION_TEXT_CHARS
            }) {
                "Symbol IDs, labels or icons are invalid in group ${group.id}"
            }
            require(group.symbols.map { it.id }.distinct().size == group.symbols.size) { "Duplicate symbol IDs in group ${group.id}" }
            group.symbols.forEach { symbol ->
                validateAction(symbol.shortAction, 0, ActionBudget())
                symbol.longAction?.let { validateAction(it, 0, ActionBudget()) }
            }
        }
        require(totalSymbols <= MAX_TOTAL_SYMBOLS) { "Too many symbols in backup" }
    }

    private class ActionBudget(private var remaining: Int = SymbolActionJsonCodec.MAX_ACTION_NODES) {
        fun consume() {
            remaining--
            require(remaining >= 0) { "Action tree contains too many nested actions" }
        }
    }

    private fun validateAction(action: SymbolAction, depth: Int, budget: ActionBudget) {
        require(depth <= 8) { "Action nesting limit exceeded" }
        budget.consume()
        when (action) {
            is SymbolAction.InsertText -> require(action.template.length <= MAX_ACTION_TEXT_CHARS) { "Insert action is too large" }
            is SymbolAction.ReplaceSelection -> require(action.text.length <= MAX_ACTION_TEXT_CHARS) { "Replace action is too large" }
            is SymbolAction.SurroundSelection -> require(action.prefix.length.toLong() + action.suffix.length <= MAX_ACTION_TEXT_CHARS) { "Surround action is too large" }
            is SymbolAction.EditorCommand -> {
                require(Regex("[a-zA-Z][a-zA-Z0-9_.-]{0,127}").matches(action.commandId)) { "Invalid editor command ID" }
                require((action.payload?.length ?: 0) <= MAX_ACTION_TEXT_CHARS) { "Editor command payload is too large" }
            }
            is SymbolAction.Extension -> {
                require(Regex("[a-zA-Z0-9][a-zA-Z0-9_.:/-]{0,255}").matches(action.extensionId)) { "Invalid extension ID" }
                require((action.payload?.length ?: 0) <= MAX_ACTION_TEXT_CHARS) { "Extension payload is too large" }
            }
            is SymbolAction.Composite -> {
                require(action.actions.size in 1..64) { "Invalid composite action size" }
                action.actions.forEach { validateAction(it, depth + 1, budget) }
            }
            is SymbolAction.MoveCursor, is SymbolAction.Delete, is SymbolAction.TransformSelection,
            is SymbolAction.Clipboard, SymbolAction.OpenManager -> Unit
        }
    }
}
