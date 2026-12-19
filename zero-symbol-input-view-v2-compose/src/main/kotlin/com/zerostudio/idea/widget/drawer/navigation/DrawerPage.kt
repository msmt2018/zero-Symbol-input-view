/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.drawer.navigation

import androidx.compose.runtime.Composable
import com.zerostudio.idea.widget.drawer.panel.DrawerPanelContent

/** Generic declarative page contract; no symbol-group model is involved. */
data class DrawerPage(
    val id: String,
    val title: String,
    val content: DrawerPanelContent,
    val icon: (@Composable () -> Unit)? = null
) {
    init {
        require(id.isNotBlank()) { "Page id must not be blank" }
        require(title.isNotBlank()) { "Page title must not be blank" }
    }
}
