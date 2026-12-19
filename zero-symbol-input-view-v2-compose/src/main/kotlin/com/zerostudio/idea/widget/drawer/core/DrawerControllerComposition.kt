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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/**
 * Creates one drawer state engine for the lifetime of the calling Composition.
 *
 * The constructor arguments are initial values: subsequent geometry changes
 * must be delivered through [DrawerStateHolder.updateGeometry], and strategy
 * changes through [DrawerStateHolder.setAnchorStrategy]. This prevents
 * recomposition from silently replacing an active drag or animation.
 *
 * No Activity, Fragment, LifecycleOwner, View, or external coroutine scope is
 * retained by the returned state holder.
 */
@Composable
fun rememberDrawerStateHolder(
    initialInput: DrawerAnchorInput,
    initialStrategy: DrawerAnchorStrategy = ExistingHeightAnchorStrategy(),
    initialAnchorId: String? = null
): DrawerStateHolder = remember {
    DrawerStateHolder(
        initialInput = initialInput,
        initialStrategy = initialStrategy,
        initialAnchorId = initialAnchorId
    )
}

/**
 * Remembers the default controller and its single backing state engine.
 *
 * The latest geometry provider is observed without recreating the controller.
 * Calling [DefaultDrawerController.refreshAnchors] therefore always reads the
 * latest host measurements while preserving the controller's identity and
 * in-flight state.
 */
@Composable
fun rememberDefaultDrawerController(
    initialInput: DrawerAnchorInput,
    anchorInputProvider: () -> DrawerAnchorInput,
    initialStrategy: DrawerAnchorStrategy = ExistingHeightAnchorStrategy(),
    initialAnchorId: String? = null
): DefaultDrawerController {
    val stateHolder = rememberDrawerStateHolder(
        initialInput = initialInput,
        initialStrategy = initialStrategy,
        initialAnchorId = initialAnchorId
    )
    val currentInputProvider by rememberUpdatedState(anchorInputProvider)
    return remember(stateHolder) {
        DefaultDrawerController(stateHolder) { currentInputProvider() }
    }
}
