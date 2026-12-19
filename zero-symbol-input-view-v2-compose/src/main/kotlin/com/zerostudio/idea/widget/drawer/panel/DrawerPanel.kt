/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.drawer.panel

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable

/**
 * Declarative panel slot. Content is composed only while its host is in the
 * composition; there is no View factory or attach/detach lifecycle contract.
 */
data class DrawerPanelContent(
    val content: @Composable ColumnScope.() -> Unit
)

/** Distinguishes compact content from expanded content. */
enum class DrawerPanelSlot {
    PEEK,
    EXPANDED
}

/** Convenience factory for a composable panel slot. */
fun drawerPanelContent(
    content: @Composable ColumnScope.() -> Unit
): DrawerPanelContent = DrawerPanelContent(content)
