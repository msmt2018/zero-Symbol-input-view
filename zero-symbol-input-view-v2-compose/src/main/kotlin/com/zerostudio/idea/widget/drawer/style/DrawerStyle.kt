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
package com.zerostudio.idea.widget.drawer.style

import androidx.compose.ui.text.font.FontWeight

/** Theme behavior of a drawer; actual palette resolution follows the active Material 3 theme. */
enum class DrawerThemeMode { FOLLOW_HOST, LIGHT, DARK }

/** Optional semantic names for host theme roles; no resource IDs are retained. */
data class DrawerColorAttributes(
    val surfaceAttr: String = "colorSurface",
    val primaryTextAttr: String = "colorOnSurface",
    val secondaryTextAttr: String = "colorOnSurfaceVariant",
    val accentAttr: String = "colorPrimary"
)

data class DrawerColors(
    val surface: Int? = null,
    val primaryText: Int? = null,
    val secondaryText: Int? = null,
    val accent: Int? = null,
    val outline: Int? = null,
    val scrim: Int? = null
) {
    fun overlay(override: DrawerColors): DrawerColors = DrawerColors(
        surface = override.surface ?: surface,
        primaryText = override.primaryText ?: primaryText,
        secondaryText = override.secondaryText ?: secondaryText,
        accent = override.accent ?: accent,
        outline = override.outline ?: outline,
        scrim = override.scrim ?: scrim
    )
}

data class DrawerDimensions(
    val peekHeightDp: Float = 56f,
    val expandedMaxHeightDp: Float = 640f,
    val cornerRadiusDp: Float = 24f,
    val horizontalPaddingDp: Float = 16f,
    val verticalPaddingDp: Float = 12f,
    val panelSpacingDp: Float = 8f,
    val handleWidthDp: Float = 36f,
    val handleHeightDp: Float = 4f
) {
    init {
        require(peekHeightDp.isFinite() && expandedMaxHeightDp.isFinite())
        require(peekHeightDp >= 0f && expandedMaxHeightDp >= peekHeightDp)
        require(cornerRadiusDp.isFinite() && horizontalPaddingDp.isFinite())
        require(cornerRadiusDp >= 0f && horizontalPaddingDp >= 0f)
        require(verticalPaddingDp.isFinite() && panelSpacingDp.isFinite())
        require(verticalPaddingDp >= 0f && panelSpacingDp >= 0f)
        require(handleWidthDp.isFinite() && handleHeightDp.isFinite())
        require(handleWidthDp >= 0f && handleHeightDp >= 0f)
    }
}

data class DrawerTypography(
    val titleSizeSp: Float = 18f,
    val bodySizeSp: Float = 14f,
    val captionSizeSp: Float = 12f,
    val titleStyle: FontWeight = FontWeight.Bold,
    val bodyStyle: FontWeight = FontWeight.Normal,
    val fontFamily: String? = null
) {
    init {
        require(titleSizeSp.isFinite() && bodySizeSp.isFinite() && captionSizeSp.isFinite())
        require(titleSizeSp > 0f && bodySizeSp > 0f && captionSizeSp > 0f)
    }
}

data class DrawerMotion(
    val settleDurationMs: Long = 260L,
    val dragResistance: Float = 0.72f,
    val minimumFlingVelocityDp: Float = 900f,
    val maximumFlingVelocityDp: Float = 6000f,
    val enableSpring: Boolean = true
) {
    init {
        require(settleDurationMs >= 0L)
        require(dragResistance.isFinite() && dragResistance in 0.05f..1f)
        require(minimumFlingVelocityDp.isFinite() && minimumFlingVelocityDp >= 0f)
        require(maximumFlingVelocityDp.isFinite() && maximumFlingVelocityDp >= minimumFlingVelocityDp)
    }
}

data class DrawerShape(
    val topStartRadiusDp: Float = 24f,
    val topEndRadiusDp: Float = 24f,
    val bottomStartRadiusDp: Float = 0f,
    val bottomEndRadiusDp: Float = 0f,
    val outlineWidthDp: Float = 0f
) {
    init {
        require(topStartRadiusDp.isFinite() && topEndRadiusDp.isFinite())
        require(topStartRadiusDp >= 0f && topEndRadiusDp >= 0f)
        require(bottomStartRadiusDp.isFinite() && bottomEndRadiusDp.isFinite())
        require(bottomStartRadiusDp >= 0f && bottomEndRadiusDp >= 0f)
        require(outlineWidthDp.isFinite() && outlineWidthDp >= 0f)
    }
}

data class DrawerStyle(
    val themeMode: DrawerThemeMode = DrawerThemeMode.FOLLOW_HOST,
    val colorAttributes: DrawerColorAttributes = DrawerColorAttributes(),
    val colors: DrawerColors = DrawerColors(),
    val dimensions: DrawerDimensions = DrawerDimensions(),
    val typography: DrawerTypography = DrawerTypography(),
    val motion: DrawerMotion = DrawerMotion(),
    val shape: DrawerShape = DrawerShape(),
    val elevationDp: Float = 12f,
    val drawScrim: Boolean = true,
    val clipContentToShape: Boolean = true
) {
    init { require(elevationDp.isFinite() && elevationDp >= 0f) }
}
