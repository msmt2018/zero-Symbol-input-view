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
package com.zerostudio.idea.widget.editor.symbolinput

/**
 * 默认符号数据提供器。
 *
 * 用于在首次启动或数据损坏时构建可用的回退分组集合。
 *
 * @author android_zero
 * @github msmt2018/zero-Symbol-input-view
 */
object SymbolDefaults {

    /**
     * 创建内置默认分组。
     */
    fun createFallbackGroups(): MutableList<SymbolGroup> {
        return mutableListOf(
            SymbolGroup(
                "commonlyUsed", mutableListOf(
                    SymbolItem(18, "←", null, 16, null),
                    SymbolItem(20, "↑", null, 23, null),
                    SymbolItem(19, "→", null, 17, null),
                    SymbolItem(0, "\"", "\""),
                    SymbolItem(0, "'", "'"),
                    SymbolItem(0, ".", "."),
                    SymbolItem(0, ",", ","),
                    SymbolItem(0, "/", "/"),
                    SymbolItem(0, "//", "//"),
                    SymbolItem(0, ":", ":"),
                    SymbolItem(0, ";", ";"),
                    SymbolItem(21, "↓", null, 24, null),
                    SymbolItem(0, "#", "#"),
                    SymbolItem(0, "+", "+"),
                    SymbolItem(0, "-", "-"),
                    SymbolItem(0, "*", "*"),
                    SymbolItem(0, "=", "="),
                    SymbolItem(0, "|", "|"),
                    SymbolItem(0, "~", "~"),
                    SymbolItem(0, "(", "("),
                    SymbolItem(0, ")", ")"),
                    SymbolItem(0, "(\"", "(\""),
                    SymbolItem(0, "\")", "\")"),
                    SymbolItem(0, "{", "{"),
                    SymbolItem(0, "}", "}"),
                    SymbolItem(0, "()", "()", 0, "()"),
                    SymbolItem(0, "[]", "[]", 0, "[]"),
                    SymbolItem(0, "{}", "{}", 0, "{}"),
                    SymbolItem(0, "<", "<"),
                    SymbolItem(0, ">", ">"),
                    SymbolItem(0, "\\", "\\"),
                    SymbolItem(0, "$", "$"),
                    SymbolItem(0, "&", "&"),
                    SymbolItem(0, "/*", "/**"),
                    SymbolItem(0, "*/", "*/"),
                    SymbolItem(0, "\n", "\n"),
                    SymbolItem(0, "\t", "\t"),
                    SymbolItem(0, "\\", "\\"),
                    SymbolItem(22, "settings")
                )
            )
        )
    }

    /**
     * 对分组数据执行深拷贝，避免引用共享带来的副作用。
     */
    fun deepCopy(groups: List<SymbolGroup>): MutableList<SymbolGroup> {
        return groups.map { group ->
            SymbolGroup(
                group.name,
                group.items.map { item ->
                    SymbolItem(item.shortAction, item.display, item.shortText, item.longAction, item.longText)
                }.toMutableList()
            )
        }.toMutableList()
    }
}
