/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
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
