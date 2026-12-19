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
package com.zerostudio.idea.widget.drawer.action;

/**
 * Compile-only fixture proving that Java consumers can use the public action
 * identity, handler and registry as real JVM declarations (not Kotlin aliases).
 */
final class JavaActionRegistryCompileFixture {
    static AutoCloseable registerJavaHandler() {
        SymbolActionRegistry<String> registry = new SymbolActionRegistry<>();
        SymbolActionId id = SymbolActionId.extension("com.example/editor:paste");
        AutoCloseable extension = registry.register(id, (context, payload) ->
                "editor".equals(context) && "clipboard".equals(payload));
        AutoCloseable legacy = registry.register(54, (context, payload) ->
                "editor".equals(context) && payload == null);
        return () -> {
            extension.close();
            legacy.close();
            registry.clear();
        };
    }
}
