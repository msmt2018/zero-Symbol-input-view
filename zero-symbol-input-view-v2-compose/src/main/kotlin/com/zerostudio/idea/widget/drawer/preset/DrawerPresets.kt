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
package com.zerostudio.idea.widget.drawer.preset

import com.zerostudio.idea.widget.drawer.config.DrawerConfig
import com.zerostudio.idea.widget.drawer.config.DrawerPresentationMode
import com.zerostudio.idea.widget.drawer.core.DrawerAnchorStrategies
import com.zerostudio.idea.widget.drawer.style.DrawerDimensions
import com.zerostudio.idea.widget.drawer.style.DrawerShape
import com.zerostudio.idea.widget.drawer.style.DrawerStyle

/** Named baseline layouts. Every preset remains overridable through DrawerConfig.Builder. */
enum class DrawerPreset { STANDARD, COMPACT, FULL_SCREEN, SPLIT_PANEL }

object DrawerPresets {
    @JvmStatic
    fun config(preset: DrawerPreset): DrawerConfig {
        val builder = DrawerConfig.builder()
        when (preset) {
            DrawerPreset.STANDARD -> builder
                .setAnchorStrategy(DrawerAnchorStrategies.existingHeight())
                .setStyle(DrawerStyle())
            DrawerPreset.COMPACT -> builder
                .setAnchorStrategy(DrawerAnchorStrategies.contentBased())
                .setStyle(DrawerStyle(
                    dimensions = DrawerDimensions(
                        peekHeightDp = 48f,
                        expandedMaxHeightDp = 420f,
                        cornerRadiusDp = 20f,
                        horizontalPaddingDp = 12f,
                        verticalPaddingDp = 8f,
                        panelSpacingDp = 6f
                    ),
                    shape = DrawerShape(20f, 20f)
                ))
            DrawerPreset.FULL_SCREEN -> builder
                .setPresentationMode(DrawerPresentationMode.FULL_SCREEN)
                .setAnchorStrategy(DrawerAnchorStrategies.threeStage(0.5f, true))
                .setStyle(DrawerStyle(
                    dimensions = DrawerDimensions(
                        peekHeightDp = 64f,
                        expandedMaxHeightDp = 1000f,
                        cornerRadiusDp = 0f,
                        horizontalPaddingDp = 16f,
                        verticalPaddingDp = 12f
                    ),
                    shape = DrawerShape(0f, 0f),
                    drawScrim = false,
                    clipContentToShape = false,
                    elevationDp = 0f
                ))
            DrawerPreset.SPLIT_PANEL -> builder
                .setAnchorStrategy(DrawerAnchorStrategies.threeStage())
                .setStyle(DrawerStyle(
                    dimensions = DrawerDimensions(
                        peekHeightDp = 56f,
                        expandedMaxHeightDp = 720f,
                        cornerRadiusDp = 24f,
                        horizontalPaddingDp = 16f,
                        verticalPaddingDp = 12f,
                        panelSpacingDp = 12f
                    )
                ))
        }
        return builder.build()
    }
}
