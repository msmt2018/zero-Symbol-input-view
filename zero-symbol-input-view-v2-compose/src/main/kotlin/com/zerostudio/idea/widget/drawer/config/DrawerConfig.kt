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
package com.zerostudio.idea.widget.drawer.config

import com.zerostudio.idea.widget.drawer.core.DrawerAnchorStrategies
import com.zerostudio.idea.widget.drawer.core.DrawerAnchorStrategy
import com.zerostudio.idea.widget.drawer.navigation.DrawerNavigationConfig
import com.zerostudio.idea.widget.drawer.panel.DrawerPanelContent
import com.zerostudio.idea.widget.drawer.style.DrawerColorAttributes
import com.zerostudio.idea.widget.drawer.style.DrawerColors
import com.zerostudio.idea.widget.drawer.style.DrawerDimensions
import com.zerostudio.idea.widget.drawer.style.DrawerMotion
import com.zerostudio.idea.widget.drawer.style.DrawerShape
import com.zerostudio.idea.widget.drawer.style.DrawerStyle
import com.zerostudio.idea.widget.drawer.style.DrawerThemeMode
import com.zerostudio.idea.widget.drawer.style.DrawerTypography

/** Declarative, feature-neutral configuration consumed by the Compose DrawerContainer. */
data class DrawerConfig(
    val anchorStrategy: DrawerAnchorStrategy = DrawerAnchorStrategies.existingHeight(),
    val style: DrawerStyle = DrawerStyle(),
    val peekContent: DrawerPanelContent? = null,
    val expandedContent: DrawerPanelContent? = null,
    val enableDrag: Boolean = true,
    val enableNestedScroll: Boolean = true,
    val enableEdgeToEdge: Boolean = false,
    val dismissOnScrimTap: Boolean = true,
    val dismissOnBack: Boolean = true,
    val dragHandleEnabled: Boolean = true,
    val accessibilityEnabled: Boolean = true,
    val navigationConfig: DrawerNavigationConfig = DrawerNavigationConfig(),
    val presentationMode: DrawerPresentationMode = DrawerPresentationMode.BOTTOM_SHEET
) {
    class Builder {
        private var anchorStrategy: DrawerAnchorStrategy = DrawerAnchorStrategies.existingHeight()
        private var style: DrawerStyle = DrawerStyle()
        private var peekContent: DrawerPanelContent? = null
        private var expandedContent: DrawerPanelContent? = null
        private var enableDrag = true
        private var enableNestedScroll = true
        private var enableEdgeToEdge = false
        private var dismissOnScrimTap = true
        private var dismissOnBack = true
        private var dragHandleEnabled = true
        private var accessibilityEnabled = true
        private var navigationConfig = DrawerNavigationConfig()
        private var presentationMode = DrawerPresentationMode.BOTTOM_SHEET

        fun setAnchorStrategy(value: DrawerAnchorStrategy) = apply { anchorStrategy = value }
        fun setPresentationMode(value: DrawerPresentationMode) = apply { presentationMode = value }
        fun setPeekContent(value: DrawerPanelContent?) = apply { peekContent = value }
        fun setExpandedContent(value: DrawerPanelContent?) = apply { expandedContent = value }
        fun setDragEnabled(value: Boolean) = apply { enableDrag = value }
        fun setNestedScrollEnabled(value: Boolean) = apply { enableNestedScroll = value }
        fun setEdgeToEdgeEnabled(value: Boolean) = apply { enableEdgeToEdge = value }
        fun setDismissOnScrimTap(value: Boolean) = apply { dismissOnScrimTap = value }
        fun setDismissOnBack(value: Boolean) = apply { dismissOnBack = value }
        fun setDragHandleEnabled(value: Boolean) = apply { dragHandleEnabled = value }
        fun setAccessibilityEnabled(value: Boolean) = apply { accessibilityEnabled = value }
        fun setNavigationConfig(value: DrawerNavigationConfig) = apply { navigationConfig = value }
        fun setNavigationEnabled(value: Boolean) = apply {
            navigationConfig = navigationConfig.copy(enabled = value)
        }
        fun setNavigationPlacement(value: com.zerostudio.idea.widget.drawer.navigation.DrawerNavigationPlacement) = apply {
            navigationConfig = navigationConfig.copy(placement = value)
        }
        fun setNavigationIndicator(value: com.zerostudio.idea.widget.drawer.navigation.DrawerIndicatorStyle) = apply {
            navigationConfig = navigationConfig.copy(indicator = value)
        }
        fun setNavigationScrollable(value: Boolean) = apply {
            navigationConfig = navigationConfig.copy(scrollable = value)
        }
        fun setNavigationShowTitles(value: Boolean) = apply {
            navigationConfig = navigationConfig.copy(showTitles = value)
        }

        fun setStyle(value: DrawerStyle) = apply { style = value }
        fun setThemeMode(value: DrawerThemeMode) = apply {
            style = style.copy(themeMode = value)
        }
        fun setFollowHostTheme() = setThemeMode(DrawerThemeMode.FOLLOW_HOST)
        fun setColors(value: DrawerColors) = apply { style = style.copy(colors = value) }
        fun setColorAttributes(value: DrawerColorAttributes) = apply {
            style = style.copy(colorAttributes = value)
        }
        fun setSurfaceColor(value: Int?) = apply {
            style = style.copy(colors = style.colors.copy(surface = value))
        }
        fun setPrimaryTextColor(value: Int?) = apply {
            style = style.copy(colors = style.colors.copy(primaryText = value))
        }
        fun setSecondaryTextColor(value: Int?) = apply {
            style = style.copy(colors = style.colors.copy(secondaryText = value))
        }
        fun setAccentColor(value: Int?) = apply {
            style = style.copy(colors = style.colors.copy(accent = value))
        }
        fun setOutlineColor(value: Int?) = apply {
            style = style.copy(colors = style.colors.copy(outline = value))
        }
        fun setScrimColor(value: Int?) = apply {
            style = style.copy(colors = style.colors.copy(scrim = value))
        }
        fun setDimensions(value: DrawerDimensions) = apply { style = style.copy(dimensions = value) }
        fun setTypography(value: DrawerTypography) = apply { style = style.copy(typography = value) }
        fun setMotion(value: DrawerMotion) = apply { style = style.copy(motion = value) }
        fun setShape(value: DrawerShape) = apply { style = style.copy(shape = value) }
        fun setElevationDp(value: Float) = apply { style = style.copy(elevationDp = value) }
        fun setScrimEnabled(value: Boolean) = apply { style = style.copy(drawScrim = value) }
        fun setClipContentToShape(value: Boolean) = apply { style = style.copy(clipContentToShape = value) }

        fun setPeekHeightDp(value: Float) = apply {
            style = style.copy(dimensions = style.dimensions.copy(peekHeightDp = value))
        }
        fun setExpandedMaxHeightDp(value: Float) = apply {
            style = style.copy(dimensions = style.dimensions.copy(expandedMaxHeightDp = value))
        }
        fun setCornerRadiusDp(value: Float) = apply {
            style = style.copy(dimensions = style.dimensions.copy(cornerRadiusDp = value),
                shape = style.shape.copy(topStartRadiusDp = value, topEndRadiusDp = value))
        }
        fun setHorizontalPaddingDp(value: Float) = apply {
            style = style.copy(dimensions = style.dimensions.copy(horizontalPaddingDp = value))
        }
        fun setVerticalPaddingDp(value: Float) = apply {
            style = style.copy(dimensions = style.dimensions.copy(verticalPaddingDp = value))
        }
        fun setPanelSpacingDp(value: Float) = apply {
            style = style.copy(dimensions = style.dimensions.copy(panelSpacingDp = value))
        }
        fun setHandleSizeDp(width: Float, height: Float) = apply {
            style = style.copy(dimensions = style.dimensions.copy(
                handleWidthDp = width, handleHeightDp = height
            ))
        }
        fun setTitleTextSizeSp(value: Float) = apply {
            style = style.copy(typography = style.typography.copy(titleSizeSp = value))
        }
        fun setBodyTextSizeSp(value: Float) = apply {
            style = style.copy(typography = style.typography.copy(bodySizeSp = value))
        }
        fun setCaptionTextSizeSp(value: Float) = apply {
            style = style.copy(typography = style.typography.copy(captionSizeSp = value))
        }
        fun setFontFamily(value: String?) = apply {
            style = style.copy(typography = style.typography.copy(fontFamily = value))
        }
        fun setCornerRadiiDp(topStart: Float, topEnd: Float, bottomStart: Float, bottomEnd: Float) = apply {
            style = style.copy(shape = style.shape.copy(
                topStartRadiusDp = topStart, topEndRadiusDp = topEnd,
                bottomStartRadiusDp = bottomStart, bottomEndRadiusDp = bottomEnd
            ))
        }
        fun setOutlineWidthDp(value: Float) = apply {
            style = style.copy(shape = style.shape.copy(outlineWidthDp = value))
        }
        fun setFlingVelocityDp(minimum: Float, maximum: Float) = apply {
            style = style.copy(motion = style.motion.copy(
                minimumFlingVelocityDp = minimum, maximumFlingVelocityDp = maximum
            ))
        }
        fun setSpringEnabled(value: Boolean) = apply {
            style = style.copy(motion = style.motion.copy(enableSpring = value))
        }
        fun setSettleDurationMs(value: Long) = apply {
            style = style.copy(motion = style.motion.copy(settleDurationMs = value))
        }
        fun setDragResistance(value: Float) = apply {
            style = style.copy(motion = style.motion.copy(dragResistance = value))
        }

        fun build(): DrawerConfig = DrawerConfig(
            anchorStrategy, style, peekContent, expandedContent, enableDrag,
            enableNestedScroll, enableEdgeToEdge, dismissOnScrimTap, dismissOnBack,
            dragHandleEnabled, accessibilityEnabled, navigationConfig, presentationMode
        )
    }

    companion object {
        @JvmStatic fun builder() = Builder()
    }
}
