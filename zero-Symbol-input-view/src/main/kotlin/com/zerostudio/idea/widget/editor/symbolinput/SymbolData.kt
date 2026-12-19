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

import com.google.gson.annotations.SerializedName


// 符号分组数据模型
/**
 * 符号分组模型。
 *
 * @author android_zero
 * @github msmt2018/zero-Symbol-input-view
 */
data class SymbolGroup(
    @SerializedName("n") var name: String = "",
    @SerializedName("d") var items: MutableList<SymbolItem> = mutableListOf()
)

// 具体符号属性数据模型
/**
 * 符号项模型。
 *
 * @author android_zero
 * @github msmt2018/zero-Symbol-input-view
 */
data class SymbolItem(
    @SerializedName("a") var shortAction: Int = 0,
    @SerializedName("b") var display: String = "",
    @SerializedName("c") var shortText: String? = null,
    @SerializedName("d") var longAction: Int? = null,
    @SerializedName("e") var longText: String? = null
)

/**
 * 符号输入 UI 配置模型。
 *
 * @author android_zero
 * @github msmt2018/zero-Symbol-input-view
 */
data class SymbolUiSettings(
    val collapsedRows: Int = 2,
    val symbolsPerRow: Int = 10,
    val indicatorStyle: Int = 0,
    val rememberExpanded: Boolean = false,
    val uniformGroupHeight: Boolean = true,
    val symbolTextSizeSp: Int = 8,
    val showDragHandle: Boolean = true,
    val enableAdvancedActions: Boolean = true,
    val rememberLastPage: Boolean = true
)
