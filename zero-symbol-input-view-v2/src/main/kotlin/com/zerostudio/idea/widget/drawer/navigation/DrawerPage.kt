/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
