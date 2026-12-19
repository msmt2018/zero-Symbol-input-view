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

import com.zerostudio.idea.widget.drawer.action.SymbolActionRegistry
import com.zerostudio.idea.widget.drawer.action.SymbolTextDocument

/**
 * JVM-visible compatibility facade.
 *
 * The implementation lives in the editor-neutral drawer.action API. Keeping
 * this object preserves the historical JVM class and static entry points
 * while Kotlin callers can migrate to the public package.
 */
object GenericSymbolTextActions {
    @JvmStatic
    fun createRegistry(): SymbolActionRegistry<SymbolTextDocument> =
        com.zerostudio.idea.widget.drawer.action.GenericSymbolTextActions.createRegistry()

    @JvmStatic
    fun supportedCommandIds(): Set<String> =
        com.zerostudio.idea.widget.drawer.action.GenericSymbolTextActions.supportedCommandIds()
}
