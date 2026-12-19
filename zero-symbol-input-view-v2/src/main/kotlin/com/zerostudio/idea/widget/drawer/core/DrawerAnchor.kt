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

/** Semantic identity of a resolved drawer anchor. */
enum class DrawerAnchorState {
    PEEK,
    HALF_EXPANDED,
    EXPANDED,
    CUSTOM
}

/** A stable, pixel-resolved vertical position for the drawer's top edge. */
data class DrawerAnchor(
    val id: String,
    val heightPx: Int,
    val state: DrawerAnchorState
) {
    init {
        require(id.isNotBlank()) { "Anchor id must not be blank" }
        require(heightPx >= 0) { "Anchor height cannot be negative" }
    }
}

/** Inputs are supplied by the host layout engine; strategies remain UI-independent. */
data class DrawerAnchorInput(
    val minHeightPx: Int,
    val maxHeightPx: Int,
    val viewportHeightPx: Int,
    val contentHeightPx: Int,
    val existingExpandedHeightPx: Int = maxHeightPx,
    val density: Float = 1f,
    val viewportWidthPx: Int = 0
) {
    init {
        require(minHeightPx >= 0)
        require(maxHeightPx >= minHeightPx)
        require(viewportHeightPx >= 0)
        require(contentHeightPx >= 0)
        require(existingExpandedHeightPx >= 0)
        require(density.isFinite() && density > 0f)
        require(viewportWidthPx >= 0)
    }
}
