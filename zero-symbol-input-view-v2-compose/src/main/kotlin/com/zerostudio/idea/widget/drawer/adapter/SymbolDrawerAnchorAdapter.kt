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
package com.zerostudio.idea.widget.drawer.adapter

import com.zerostudio.idea.widget.drawer.core.DrawerAnchorResolver
import com.zerostudio.idea.widget.drawer.core.DrawerAnchorStrategies
import com.zerostudio.idea.widget.drawer.core.DrawerAnchorInput
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.DrawerConfig
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolGroup
import com.zerostudio.idea.widget.editor.symbolinput.v2.state.DrawerGeometry

/**
 * Bridges the symbol drawer's established grid measurements to the generic
 * Drawer anchor API. No dimensions are reinterpreted or rounded a second time.
 *
 * The symbol toolbar historically measures its collapsed/expanded grid in
 * pixels, then adds the group-indicator height only to the expanded position.
 * Keep that exact contract here so adopting the generic anchor resolver cannot
 * introduce a one-row, density-rounding, or indicator-height regression.
 */
data class SymbolDrawerAnchors(
    val collapsedHeightPx: Int,
    val expandedGridHeightPx: Int,
    val expandedHeightPx: Int
)

object SymbolDrawerAnchorAdapter {
    @JvmStatic
    fun resolve(
        groups: List<SymbolGroup>,
        config: DrawerConfig,
        density: Float
    ): SymbolDrawerAnchors {
        require(density.isFinite() && density > 0f) { "density must be finite and positive" }

        val collapsed = DrawerGeometry.collapsedHeightPx(config, density)
        val expandedGrid = DrawerGeometry.expandedHeightPx(groups, config, density)
        val indicator = (config.indicatorHeightDp * density).let { kotlin.math.round(it).toInt() }
        // Keep the legacy geometry while preventing Int overflow at extreme, finite densities.
        val expanded = (maxOf(collapsed, expandedGrid).toLong() + indicator.toLong())
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()

        val anchors = DrawerAnchorResolver.resolve(
            DrawerAnchorStrategies.existingHeight(),
            DrawerAnchorInput(
                minHeightPx = collapsed,
                maxHeightPx = expanded,
                viewportHeightPx = expanded,
                contentHeightPx = expanded,
                existingExpandedHeightPx = expanded,
                density = density
            )
        )
        return SymbolDrawerAnchors(
            collapsedHeightPx = anchors.first().heightPx,
            expandedGridHeightPx = expandedGrid,
            expandedHeightPx = anchors.last().heightPx
        )
    }
}
