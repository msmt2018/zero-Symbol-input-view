/*
 * This file is part of zero-Symbol-input-view-V2.
 * Copyright (C) 2026 android_zero
 * SPDX-License-Identifier: AGPL-3.0-only
 * Author: android_zero
 */
package com.zerostudio.idea.widget.drawer.style

/** Resolves explicit drawer color overrides over a Compose host palette snapshot. */
object DrawerThemeResolver {
    @JvmStatic
    fun resolve(
        style: DrawerStyle = DrawerStyle(),
        hostColors: DrawerColors = DrawerColors()
    ): DrawerColors = hostColors.overlay(style.colors)
}
