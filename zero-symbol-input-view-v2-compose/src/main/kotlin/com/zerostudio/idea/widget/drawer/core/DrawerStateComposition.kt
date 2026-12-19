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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Bridges the platform-neutral drawer state engine into a Composition.
 *
 * The state holder itself owns no Compose state, Android View, or lifecycle
 * object. This adapter subscribes while the calling Composition is active and
 * releases the listener when that effect leaves its Composition.
 */
@Composable
fun rememberDrawerStateSnapshot(holder: DrawerStateHolder): DrawerState {
    var snapshot by remember(holder) { mutableStateOf(holder.snapshot) }
    DisposableEffect(holder) {
        val listener: (DrawerState) -> Unit = { snapshot = it }
        holder.addStateListener(listener)
        onDispose { holder.removeStateListener(listener) }
    }
    return snapshot
}
