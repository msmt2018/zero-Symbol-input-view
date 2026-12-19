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

/**
 * Platform-neutral identity and display metadata for one drawer page.
 *
 * This type deliberately contains no Composable, Android, View, or lifecycle
 * references. Compose content is associated with the descriptor by the
 * presentation adapter, not by the navigation state engine.
 */
data class DrawerPageDescriptor(
    val id: String,
    val title: String
) {
    init {
        require(id.isNotBlank()) { "Page id must not be blank" }
        require(title.isNotBlank()) { "Page title must not be blank" }
    }
}

/** Immutable state published by the platform-neutral navigation engine. */
data class DrawerNavigationSnapshot(
    val selectedPageId: String?,
    val pageIds: List<String>
)
