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

import com.zerostudio.idea.widget.drawer.core.SynchronousSnapshotPublisher


/**
 * Compatibility-facing page-content adapter and synchronous observer facade.
 * Page identity and selection are delegated to [DrawerNavigationStateEngine],
 * which is independent of Compose. This facade retains content slots only to
 * preserve the existing DrawerPage API; new state-only consumers should use
 * the engine directly.
 *
 * Threading contract: single-thread-confined and not thread-safe. Callers must
 * serialize all operations. Listener callbacks run synchronously on the
 * publishing thread; no dispatcher or lifecycle owner is retained.
 */
class DrawerNavigationController {
    fun interface Listener {
        fun onNavigationChanged(snapshot: DrawerNavigationSnapshot, selectedIndex: Int)
    }

    private val navigation = DrawerNavigationStateEngine()
    private var pageContentById: Map<String, DrawerPage> = emptyMap()
    private val publisher = SynchronousSnapshotPublisher<Pair<DrawerNavigationSnapshot, Int>>()
    // Listener registrations are keyed by reference identity, not user-defined equals/hashCode.
    private val listenerAdapters =
        java.util.IdentityHashMap<Listener, (Pair<DrawerNavigationSnapshot, Int>) -> Unit>()

    /** Latest immutable navigation snapshot. Compose callers should use rememberDrawerNavigationSnapshot. */
    val state: DrawerNavigationSnapshot get() = snapshot()

    fun submitPages(value: List<DrawerPage>, preserveSelection: Boolean = true) {
        require(value.map { it.id }.distinct().size == value.size) {
            "Drawer page IDs must be unique"
        }
        val nextPages = value.toList()
        val nextContent = nextPages.associateBy { it.id }
        pageContentById = nextContent
        navigation.submitPages(nextPages.map { DrawerPageDescriptor(it.id, it.title) }, preserveSelection)
        dispatch()
    }

    fun selectPage(id: String): Boolean {
        val previousSelection = navigation.snapshot().selectedPageId
        if (!navigation.selectPage(id)) return false
        if (navigation.snapshot().selectedPageId != previousSelection) dispatch()
        return true
    }

    fun selectPage(index: Int): Boolean {
        val descriptor = navigation.pages().getOrNull(index) ?: return false
        return selectPage(descriptor.id)
    }

    fun pages(): List<DrawerPage> =
        navigation.pages().mapNotNull { descriptor -> pageContentById[descriptor.id] }
    fun selectedPage(): DrawerPage? = navigation.snapshot().selectedPageId?.let(pageContentById::get)
    fun selectedIndex(): Int = navigation.selectedIndex()
    fun snapshot(): DrawerNavigationSnapshot = navigation.snapshot()

    fun addListener(listener: Listener) {
        val adapter = listenerAdapters.getOrPut(listener) {
            { publication: Pair<DrawerNavigationSnapshot, Int> ->
                listener.onNavigationChanged(publication.first, publication.second)
            }
        }
        try {
            publisher.addListener(adapter, currentPublication())
        } catch (failure: RuntimeException) {
            // Roll back both adapter and publisher registration if the initial
            // snapshot cannot be accepted by this observer.
            listenerAdapters.remove(listener)
            throw failure
        }
    }

    fun removeListener(listener: Listener) {
        listenerAdapters.remove(listener)?.let(publisher::removeListener)
    }

    private fun currentPublication(): Pair<DrawerNavigationSnapshot, Int> =
        snapshot() to navigation.selectedIndex()

    private fun dispatch() {
        publisher.publish(currentPublication())
    }
}
