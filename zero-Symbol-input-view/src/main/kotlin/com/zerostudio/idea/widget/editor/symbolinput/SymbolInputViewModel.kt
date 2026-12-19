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

import androidx.lifecycle.ViewModel
import io.github.rosemoe.sora.widget.CodeEditor

/**
 * 符号输入页共享状态模型。
 *
 * 用于在 Fragment/Activity 间共享编辑器引用、回调与分组数据。
 *
 * @author android_zero
 * @github msmt2018/zero-Symbol-input-view
 */
class SymbolInputViewModel : ViewModel() {
    var editor: CodeEditor? = null
    var onOpenManagerListener: (() -> Unit)? = null
    var groups: List<SymbolGroup> = emptyList()
}
