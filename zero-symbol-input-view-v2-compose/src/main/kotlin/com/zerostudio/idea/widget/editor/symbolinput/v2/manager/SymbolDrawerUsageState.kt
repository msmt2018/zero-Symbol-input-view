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
package com.zerostudio.idea.widget.editor.symbolinput.v2.manager

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolEntry
import java.util.concurrent.CopyOnWriteArrayList

/** Manager filters are domain state and do not depend on Compose or Android. */
enum class SymbolManagerFilter { ALL, FAVORITES, RECENT }

data class SymbolUsageSnapshot(
    val favorites: Set<Long> = emptySet(),
    /** Most-recent-first, unique IDs. */
    val recent: List<Long> = emptyList()
)

interface SymbolUsageRepository {
    fun load(): SymbolUsageSnapshot
    fun save(snapshot: SymbolUsageSnapshot)
}

/**
 * Platform-neutral manager usage state. It owns favorite/recent semantics;
 * Android persistence is supplied by an adapter and Compose only observes
 * immutable snapshots.
 */
class SymbolDrawerUsageState(
    private val repository: SymbolUsageRepository? = null,
    private val recentLimit: Int = 30
) {
    init { require(recentLimit > 0) }

    private var current = normalize(repository?.load() ?: SymbolUsageSnapshot())
    private var revisionCounter = 0L
    private val listeners = CopyOnWriteArrayList<(SymbolUsageSnapshot) -> Unit>()

    /** Observes immutable snapshots; the returned handle detaches the listener. */
    @Synchronized fun observe(listener: (SymbolUsageSnapshot) -> Unit): AutoCloseable {
        listeners += listener
        runCatching { listener(snapshot()) }
        return AutoCloseable { listeners.remove(listener) }
    }

    @Synchronized fun revision(): Long = revisionCounter

    @Synchronized fun snapshot(): SymbolUsageSnapshot = current.copy(
        favorites = current.favorites.toSet(),
        recent = current.recent.toList()
    )

    @Synchronized fun toggleFavorite(symbolId: Long): SymbolUsageSnapshot {
        require(symbolId != 0L)
        val favorites = current.favorites.toMutableSet()
        if (!favorites.add(symbolId)) favorites.remove(symbolId)
        return commit(current.copy(favorites = favorites))
    }

    @Synchronized fun recordRecentlyUsed(symbolId: Long): SymbolUsageSnapshot {
        require(symbolId != 0L)
        val recent = buildList {
            add(symbolId)
            current.recent.forEach { if (it != symbolId && size < recentLimit) add(it) }
        }
        return commit(current.copy(recent = recent))
    }

    @Synchronized fun prune(validSymbolIds: Set<Long>): SymbolUsageSnapshot {
        val next = SymbolUsageSnapshot(
            favorites = current.favorites.filterTo(linkedSetOf()) { it in validSymbolIds },
            recent = current.recent.filter { it in validSymbolIds }.take(recentLimit)
        )
        return commit(next)
    }

    @Synchronized fun restore(snapshot: SymbolUsageSnapshot): SymbolUsageSnapshot = commit(normalize(snapshot))

    @Synchronized fun filter(
        symbols: List<SymbolEntry>,
        query: String,
        filter: SymbolManagerFilter,
        includeActionPayload: Boolean = true
    ): List<SymbolEntry> {
        val normalizedQuery = query.trim()
        val matches = symbols.filter { symbol ->
            val queryMatches = normalizedQuery.isEmpty() ||
                symbol.label.contains(normalizedQuery, ignoreCase = true) ||
                (includeActionPayload && (
                    symbol.shortAction.toString().contains(normalizedQuery, ignoreCase = true) ||
                        symbol.longAction?.toString()?.contains(normalizedQuery, ignoreCase = true) == true
                    ))
            val filterMatches = when (filter) {
                SymbolManagerFilter.ALL -> true
                SymbolManagerFilter.FAVORITES -> symbol.id in current.favorites
                SymbolManagerFilter.RECENT -> symbol.id in current.recent
            }
            queryMatches && filterMatches
        }
        if (filter != SymbolManagerFilter.RECENT) return matches
        val order = current.recent.withIndex().associate { it.value to it.index }
        return matches.sortedBy { order[it.id] ?: Int.MAX_VALUE }
    }

    @Synchronized private fun commit(value: SymbolUsageSnapshot): SymbolUsageSnapshot {
        val next = normalize(value)
        if (next != current) {
            repository?.save(next)
            current = next
            revisionCounter++
            val published = snapshot()
            listeners.forEach { listener -> runCatching { listener(published) } }
        }
        return snapshot()
    }

    @Synchronized private fun normalize(value: SymbolUsageSnapshot): SymbolUsageSnapshot {
        val recent = LinkedHashSet<Long>()
        value.recent.forEach { id ->
            if (id != 0L && recent.size < recentLimit) recent += id
        }
        return SymbolUsageSnapshot(
            favorites = value.favorites.filterTo(linkedSetOf()) { it != 0L },
            recent = recent.toList()
        )
    }
}
