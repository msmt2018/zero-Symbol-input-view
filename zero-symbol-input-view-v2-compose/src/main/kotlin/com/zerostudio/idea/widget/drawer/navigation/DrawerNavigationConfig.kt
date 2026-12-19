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
package com.zerostudio.idea.widget.drawer.navigation

/** Placement is independent of the page host and may be changed by a consumer. */
enum class DrawerNavigationPlacement { TOP, BOTTOM, HIDDEN }

/** Visual indicator contract for TabLayout-like navigation widgets. */
enum class DrawerIndicatorShape { LINE, PILL, NONE }

data class DrawerIndicatorStyle(
    val shape: DrawerIndicatorShape = DrawerIndicatorShape.LINE,
    val heightDp: Float = 3f,
    val widthFraction: Float = 0.72f,
    val cornerRadiusDp: Float = 3f,
    val color: Int? = null,
    val animate: Boolean = true
) {
    init {
        require(heightDp.isFinite() && heightDp >= 0f)
        require(widthFraction.isFinite() && widthFraction in 0f..1f)
        require(cornerRadiusDp.isFinite() && cornerRadiusDp >= 0f)
    }
}

/** Configuration for optional page/group navigation; no dependency on SymbolGroup. */
data class DrawerNavigationConfig(
    val enabled: Boolean = true,
    val placement: DrawerNavigationPlacement = DrawerNavigationPlacement.TOP,
    val indicator: DrawerIndicatorStyle = DrawerIndicatorStyle(),
    val scrollable: Boolean = true,
    val showTitles: Boolean = true,
    val showIcons: Boolean = false,
    val itemMinWidthDp: Float = 64f,
    val itemHorizontalPaddingDp: Float = 12f,
    val itemVerticalPaddingDp: Float = 10f,
    val titleTextSizeSp: Float = 14f,
    val selectedTitleTextSizeSp: Float = 14f,
    val selectedTitleBold: Boolean = false,
    val keepSelectedPageVisible: Boolean = true,
    val showInPeekPanel: Boolean = false
) {
    init {
        require(itemMinWidthDp.isFinite() && itemMinWidthDp >= 0f)
        require(itemHorizontalPaddingDp.isFinite() && itemVerticalPaddingDp.isFinite())
        require(itemHorizontalPaddingDp >= 0f && itemVerticalPaddingDp >= 0f)
        require(titleTextSizeSp.isFinite() && selectedTitleTextSizeSp.isFinite())
        require(titleTextSizeSp > 0f && selectedTitleTextSizeSp > 0f)
    }
}
