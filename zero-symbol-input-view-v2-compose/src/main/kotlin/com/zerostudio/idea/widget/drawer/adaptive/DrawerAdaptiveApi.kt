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
package com.zerostudio.idea.widget.drawer.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.AdaptiveWindowObserver as InternalAdaptiveWindowObserver
import com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.rememberAdaptiveWindowController as rememberInternalAdaptiveWindowController

typealias AdaptiveWindowController = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.AdaptiveWindowController
typealias AdaptiveContentLayoutSpec = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.AdaptiveContentLayoutSpec
typealias AdaptiveContentLayoutPolicy = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.AdaptiveContentLayoutPolicy
typealias AdaptiveContentLayoutResolver = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.AdaptiveContentLayoutResolver
typealias WindowAdaptiveInfo = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.WindowAdaptiveInfo
typealias WindowInsetsDp = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.WindowInsetsDp
typealias FoldingFeatureInfo = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.FoldingFeatureInfo
typealias WindowSizeClass = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.WindowSizeClass
typealias WindowPosture = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.WindowPosture
typealias WindowInsetsMode = com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.WindowInsetsMode

/** Public composition-native adaptive window observer. */
@Composable
fun AdaptiveWindowObserver(
    modifier: Modifier = Modifier,
    foldingFeature: FoldingFeatureInfo = FoldingFeatureInfo(),
    insetsMode: WindowInsetsMode = WindowInsetsMode.SUBTRACT_SYSTEM_INSETS,
    content: @Composable (WindowAdaptiveInfo) -> Unit
) {
    InternalAdaptiveWindowObserver(
        modifier = modifier,
        foldingFeature = foldingFeature,
        insetsMode = insetsMode,
        content = content
    )
}

/** Creates a controller whose observable snapshot is owned by Composition. */
@Composable
fun rememberAdaptiveWindowController(
    initialSnapshot: WindowAdaptiveInfo
): AdaptiveWindowController = rememberInternalAdaptiveWindowController(initialSnapshot)


/** Subscribes the current Composition to adaptive-window snapshot updates. */
@Composable
fun rememberAdaptiveWindowSnapshot(
    controller: AdaptiveWindowController
): WindowAdaptiveInfo =
    com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive.rememberAdaptiveWindowSnapshot(controller)
