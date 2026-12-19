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

import com.zerostudio.idea.widget.drawer.config.DrawerConfig
import com.zerostudio.idea.widget.drawer.config.DrawerPresentationMode
import com.zerostudio.idea.widget.drawer.navigation.DrawerNavigationConfig
import com.zerostudio.idea.widget.drawer.panel.DrawerPanelContent
import com.zerostudio.idea.widget.drawer.navigation.DrawerPage
import com.zerostudio.idea.widget.drawer.style.DrawerColors
import com.zerostudio.idea.widget.drawer.style.DrawerDimensions
import com.zerostudio.idea.widget.drawer.style.DrawerMotion
import com.zerostudio.idea.widget.drawer.style.DrawerShape
import com.zerostudio.idea.widget.drawer.style.DrawerStyle
import com.zerostudio.idea.widget.drawer.style.DrawerThemeMode
import com.zerostudio.idea.widget.drawer.style.DrawerTypography

/**
 * Optional host-facing control contract for a Compose drawer state holder.
 * Implementations expose semantic commands and immutable state snapshots only;
 * they do not create Views or require callers to manage UI lifecycle callbacks.
 */
interface DrawerController {
    fun expand(animated: Boolean = true)
    fun collapse(animated: Boolean = true)
    fun moveToAnchor(anchorId: String, animated: Boolean = true)

    /** Re-measure panel content and resolve anchors after asynchronous content-size changes. */
    fun refreshAnchors()

    /** Replace the active strategy and recalculate anchors against current measurements. */
    fun setAnchorStrategy(strategy: DrawerAnchorStrategy)
    fun setPresentationMode(mode: DrawerPresentationMode)

    /** Apply a complete immutable configuration atomically. */
    fun applyConfig(config: DrawerConfig)

    /** Runtime visual/style setters. Null color roles continue to inherit host theme values. */
    fun setStyle(style: DrawerStyle)
    fun setThemeMode(mode: DrawerThemeMode)
    fun setColors(colors: DrawerColors)
    fun setDimensions(dimensions: DrawerDimensions)
    fun setTypography(typography: DrawerTypography)
    fun setMotion(motion: DrawerMotion)
    fun setShape(shape: DrawerShape)

    /** Independently replace either panel; passing null removes that panel. */
    fun setPeekContent(content: DrawerPanelContent?)
    fun setExpandedContent(content: DrawerPanelContent?)

    /** Generic page navigation appearance; the navigation widget itself is optional. */
    fun setTitle(title: CharSequence?)
    fun setPages(pages: List<DrawerPage>, preserveSelection: Boolean = true)
    fun selectPage(pageId: String): Boolean
    fun setNavigationConfig(config: DrawerNavigationConfig)

    fun setDragEnabled(enabled: Boolean)
    fun setNestedScrollEnabled(enabled: Boolean)
    fun setEdgeToEdgeEnabled(enabled: Boolean)
    fun setDismissOnScrimTap(enabled: Boolean)
    fun setDismissOnBack(enabled: Boolean)
    fun setDragHandleEnabled(enabled: Boolean)
    fun setAccessibilityEnabled(enabled: Boolean)

    fun currentState(): DrawerState?

    /** Generation token for the active animation; capture it before awaiting completion. */
    fun activeAnimationGeneration(): Long?
    fun addStateListener(listener: (DrawerState) -> Unit)
    fun removeStateListener(listener: (DrawerState) -> Unit)
}
