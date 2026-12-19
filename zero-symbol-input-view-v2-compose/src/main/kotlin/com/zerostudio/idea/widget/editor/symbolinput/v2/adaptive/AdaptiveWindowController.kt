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
package com.zerostudio.idea.widget.editor.symbolinput.v2.adaptive

/**
 * Optional platform-neutral adaptive-window snapshot publisher.
 *
 * Android/Compose hosts supply immutable measurements; this model never
 * observes a View or owns window/listener lifecycle. Thread-safe publication
 * and observer delivery are delegated to [ConcurrentSnapshotPublisher].
 */
class AdaptiveWindowController(initialSnapshot: WindowAdaptiveInfo) {
    private val publisher = ConcurrentSnapshotPublisher(initialSnapshot)

    /** Latest immutable snapshot; Composables should use rememberAdaptiveWindowSnapshot. */
    val snapshot: WindowAdaptiveInfo
        get() = publisher.snapshot

    fun latest(): WindowAdaptiveInfo = publisher.snapshot

    fun addListener(
        emitCurrent: Boolean = true,
        listener: (WindowAdaptiveInfo) -> Unit
    ): AutoCloseable = publisher.addListener(emitCurrent, listener)

    fun update(value: WindowAdaptiveInfo) {
        publisher.publish(value)
    }

    /** Re-emits the current snapshot after host policy changes. */
    fun refresh() {
        publisher.refresh()
    }
}
