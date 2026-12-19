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
package com.zerostudio.idea.widget.drawer.extension;

import android.content.Context;
import com.zerostudio.idea.widget.editor.symbolinput.v2.settings.SymbolDrawerSettings;

/**
 * Compile-time fixture proving that the public theme extension API exposes
 * real JVM types consumable from Java (not Kotlin typealias declarations).
 */
final class JavaThemeExtensionCompileFixture implements SymbolDrawerThemeExtension {
    @Override
    public String getId() {
        return "sample.java.theme";
    }

    @Override
    public String getTitle() {
        return "Java theme";
    }

    @Override
    public int getPriority() {
        return 10;
    }

    @Override
    public SymbolDrawerTheme resolve(Context context, SymbolDrawerSettings settings) {
        return new SymbolDrawerTheme(
            0xFF6750A4,
            0xFFFFFFFF,
            0xFFFFFBFE,
            0xFF1C1B1F,
            0xFF49454F,
            0xFF79747E,
            0xFFFFFBFE,
            0xFFEADDFF
        );
    }
}
