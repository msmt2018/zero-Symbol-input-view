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
package com.zerostudio.idea.widget.drawer.core

/**
 * Normalizes strategy output into an ordered, bounded anchor list.
 * Duplicate pixel positions are collapsed deterministically, preferring the
 * more expanded semantic state while retaining a stable id.
 */
object DrawerAnchorResolver {
    fun resolve(
        strategy: DrawerAnchorStrategy,
        input: DrawerAnchorInput
    ): List<DrawerAnchor> {
        require(strategy.id.isNotBlank()) { "Anchor strategy ID must not be blank" }
        val resolved = strategy.resolve(input)
        require(resolved.isNotEmpty()) { "Anchor strategy returned no anchors" }
        require(resolved.map { it.id }.distinct().size == resolved.size) {
            "Anchor IDs returned by strategy '${strategy.id}' must be unique"
        }

        val normalized = resolved.map {
            it.copy(heightPx = it.heightPx.coerceIn(input.minHeightPx, input.maxHeightPx))
        }.sortedWith(
            compareBy<DrawerAnchor> { it.heightPx }
                .thenBy { rank(it.state) }
                .thenBy { it.id }
        )

        val unique = LinkedHashMap<Int, DrawerAnchor>()
        normalized.forEach { candidate ->
            val current = unique[candidate.heightPx]
            if (current == null || rank(candidate.state) >= rank(current.state)) {
                unique[candidate.heightPx] = candidate
            }
        }
        // The resolved anchors are shared by the holder, controller and
        // immutable state snapshots. Do not leak a mutable backing list through
        // Kotlin's read-only List interface.
        return java.util.Collections.unmodifiableList(ArrayList(unique.values))
    }

    /**
     * Selects the closest stable anchor. Exact midpoint ties resolve toward the
     * lower visible height (the more collapsed position), independent of input order.
     */
    fun nearestAnchor(anchors: List<DrawerAnchor>, heightPx: Int): DrawerAnchor {
        require(anchors.isNotEmpty()) { "Cannot select from an empty anchor list" }
        return anchors.minWith(
            compareBy<DrawerAnchor> { kotlin.math.abs(it.heightPx.toLong() - heightPx.toLong()) }
                .thenBy { it.heightPx }
                .thenBy { rank(it.state) }
                .thenBy { it.id }
        )
    }

    /** Resolve a fling target without allowing a single gesture to skip every stage. */
    fun flingTarget(
        anchors: List<DrawerAnchor>,
        currentHeightPx: Int,
        velocityY: Float,
        minimumFlingVelocity: Float
    ): DrawerAnchor {
        require(anchors.isNotEmpty()) { "Cannot select from an empty anchor list" }
        require(velocityY.isFinite()) { "Fling velocity must be finite" }
        require(minimumFlingVelocity.isFinite() && minimumFlingVelocity >= 0f) {
            "Minimum fling velocity must be finite and non-negative"
        }
        val ordered = anchors.sortedWith(
            compareBy<DrawerAnchor> { it.heightPx }.thenBy { rank(it.state) }.thenBy { it.id }
        )
        if (kotlin.math.abs(velocityY) <= minimumFlingVelocity) {
            return nearestAnchor(ordered, currentHeightPx)
        }

        // velocityY is expressed in visible-height coordinates: positive expands.
        // Select the first stable anchor in the fling direction from the actual
        // intermediate height, rather than stepping from the nearest anchor
        // (which can incorrectly skip a stage when released between anchors).
        return if (velocityY > 0f) {
            ordered.firstOrNull { it.heightPx > currentHeightPx } ?: ordered.last()
        } else {
            ordered.lastOrNull { it.heightPx < currentHeightPx } ?: ordered.first()
        }
    }

    private fun rank(state: DrawerAnchorState): Int = when (state) {
        DrawerAnchorState.PEEK -> 0
        DrawerAnchorState.CUSTOM -> 1
        DrawerAnchorState.HALF_EXPANDED -> 2
        DrawerAnchorState.EXPANDED -> 3
    }
}
