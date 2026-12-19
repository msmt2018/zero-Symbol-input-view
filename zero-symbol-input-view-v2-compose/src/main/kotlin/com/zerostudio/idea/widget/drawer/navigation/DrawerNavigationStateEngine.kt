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
 * Pure Kotlin page identity and selection engine.
 *
 * The engine owns only immutable page descriptors and the selected page ID.
 * It has no Compose Runtime, Android UI, View, callback, or lifecycle
 * dependency. It is single-thread-confined; callers serialize access.
 */
class DrawerNavigationStateEngine {
    private var pageDescriptors: List<DrawerPageDescriptor> = emptyList()
    private var selectedPageId: String? = null

    fun submitPages(
        pages: List<DrawerPageDescriptor>,
        preserveSelection: Boolean = true
    ) {
        require(pages.map { it.id }.distinct().size == pages.size) {
            "Drawer page IDs must be unique"
        }
        val nextPages = pages.toList()
        val previousSelection = selectedPageId
        pageDescriptors = nextPages
        selectedPageId = if (
            preserveSelection &&
            previousSelection != null &&
            nextPages.any { it.id == previousSelection }
        ) {
            previousSelection
        } else {
            nextPages.firstOrNull()?.id
        }
    }

    fun selectPage(id: String): Boolean {
        if (pageDescriptors.none { it.id == id }) return false
        selectedPageId = id
        return true
    }

    fun selectPage(index: Int): Boolean {
        val page = pageDescriptors.getOrNull(index) ?: return false
        selectedPageId = page.id
        return true
    }

    fun pages(): List<DrawerPageDescriptor> = pageDescriptors.toList()

    fun selectedPage(): DrawerPageDescriptor? =
        pageDescriptors.firstOrNull { it.id == selectedPageId }

    fun selectedIndex(): Int = pageDescriptors.indexOfFirst { it.id == selectedPageId }

    fun snapshot(): DrawerNavigationSnapshot = DrawerNavigationSnapshot(
        selectedPageId = selectedPageId,
        pageIds = java.util.Collections.unmodifiableList(pageDescriptors.map { it.id })
    )
}
