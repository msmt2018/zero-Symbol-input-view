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
package com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Remembers an adaptive-window publisher for the calling Composition. */
@Composable
fun rememberAdaptiveWindowController(
    initialSnapshot: WindowAdaptiveInfo
): AdaptiveWindowController = remember {
    AdaptiveWindowController(initialSnapshot)
}

/** Bridges a platform-neutral adaptive snapshot publisher into Composition. */
@Composable
fun rememberAdaptiveWindowSnapshot(
    controller: AdaptiveWindowController
): WindowAdaptiveInfo {
    var snapshot by remember(controller) { mutableStateOf(controller.snapshot) }
    DisposableEffect(controller) {
        val handle = controller.addListener { snapshot = it }
        onDispose { handle.close() }
    }
    return snapshot
}
