/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.drawer.panel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Compose host for a panel slot. Composition owns all child state and effects.
 */
@Composable
fun DrawerPanelHost(
    content: DrawerPanelContent?,
    modifier: Modifier = Modifier,
    slot: DrawerPanelSlot
) {
    Column(modifier = modifier.fillMaxSize()) {
        content?.content?.invoke(this)
    }
}
