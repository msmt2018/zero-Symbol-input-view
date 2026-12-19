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
package com.zerostudio.idea.widget.drawer.navigation

import android.graphics.drawable.Drawable
import com.zerostudio.idea.widget.drawer.panel.DrawerPanelContent

/** Generic page contract; no symbol-group model is involved. */
data class DrawerPage(
    val id: String,
    val title: CharSequence,
    val content: DrawerPanelContent,
    val icon: Drawable? = null
) {
    init {
        require(id.isNotBlank()) { "Page id must not be blank" }
        require(title.isNotEmpty()) { "Page title must not be empty" }
    }
}

data class DrawerNavigationSnapshot(
    val selectedPageId: String?,
    val pageIds: List<String>
)
