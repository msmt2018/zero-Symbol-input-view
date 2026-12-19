/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
