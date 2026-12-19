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

/** Shared responsive content metrics for settings, manager and reusable V2 surfaces. */
data class AdaptiveContentLayoutSpec(
    val maxContentWidthDp: Float,
    val horizontalPaddingDp: Float,
    val verticalSpacingDp: Float,
    val cardColumns: Int,
    val dialogWidthFraction: Float
) {
    init {
        require(maxContentWidthDp > 0f)
        require(horizontalPaddingDp >= 0f && verticalSpacingDp >= 0f)
        require(cardColumns >= 1)
        require(dialogWidthFraction in 0.5f..1f)
    }
}

data class AdaptiveContentLayoutPolicy(
    val compactMaxWidthDp: Float = 560f,
    val mediumMaxWidthDp: Float = 840f,
    val expandedMaxWidthDp: Float = 1040f,
    val compactPaddingDp: Float = 12f,
    val mediumPaddingDp: Float = 24f,
    val expandedPaddingDp: Float = 32f,
    val compactDialogFraction: Float = 0.96f,
    val mediumDialogFraction: Float = 0.88f,
    val expandedDialogFraction: Float = 0.72f,
    val twoColumnBreakpointDp: Float = 840f
) {
    init {
        require(compactMaxWidthDp > 0f && mediumMaxWidthDp >= compactMaxWidthDp)
        require(expandedMaxWidthDp >= mediumMaxWidthDp)
        require(compactPaddingDp >= 0f && mediumPaddingDp >= 0f && expandedPaddingDp >= 0f)
        require(compactDialogFraction in 0.5f..1f)
        require(mediumDialogFraction in 0.5f..1f)
        require(expandedDialogFraction in 0.5f..1f)
        require(twoColumnBreakpointDp > 0f)
    }
}

object AdaptiveContentLayoutResolver {
    fun resolve(
        window: WindowAdaptiveInfo,
        policy: AdaptiveContentLayoutPolicy = AdaptiveContentLayoutPolicy()
    ): AdaptiveContentLayoutSpec = when (window.sizeClass) {
        WindowSizeClass.COMPACT -> AdaptiveContentLayoutSpec(
            policy.compactMaxWidthDp, policy.compactPaddingDp, 8f, 1,
            policy.compactDialogFraction
        )
        WindowSizeClass.MEDIUM -> AdaptiveContentLayoutSpec(
            policy.mediumMaxWidthDp, policy.mediumPaddingDp, 12f, 1,
            policy.mediumDialogFraction
        )
        WindowSizeClass.EXPANDED -> AdaptiveContentLayoutSpec(
            policy.expandedMaxWidthDp, policy.expandedPaddingDp, 16f,
            if (window.availableWidthDp >= policy.twoColumnBreakpointDp) 2 else 1,
            policy.expandedDialogFraction
        )
    }

    fun resolveDialogWidthPx(
        windowWidthPx: Int,
        density: Float,
        window: WindowAdaptiveInfo,
        policy: AdaptiveContentLayoutPolicy = AdaptiveContentLayoutPolicy()
    ): Int {
        require(windowWidthPx >= 0 && density > 0f)
        val spec = resolve(window, policy)
        val availablePx = (window.availableWidthDp * density).toInt().coerceAtLeast(0)
        val fractionWidth = (availablePx * spec.dialogWidthFraction).toInt()
        val maxWidth = (spec.maxContentWidthDp * density).toInt()
        return minOf(windowWidthPx, fractionWidth, maxWidth).coerceAtLeast(0)
    }
}
