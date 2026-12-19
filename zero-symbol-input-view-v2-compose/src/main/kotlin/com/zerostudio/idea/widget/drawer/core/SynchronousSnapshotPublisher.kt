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

/**
 * Synchronous, reentrancy-safe publication of immutable snapshots.
 *
 * This primitive is deliberately independent of Android, Compose and
 * coroutine dispatchers. The owner serializes calls on one thread. Listener
 * callbacks execute on the publishing thread; reentrant publications are
 * queued until every listener has received the current snapshot.
 */
internal class SynchronousSnapshotPublisher<T> {
    // Subscription identity is the listener object supplied by the caller.
    // Function adapters can implement structural equality inconsistently.
    private val listeners = mutableListOf<(T) -> Unit>()
    private val pendingSnapshots = java.util.ArrayDeque<T>()
    private var dispatching = false

    /**
     * Registers [listener] and immediately supplies [initialSnapshot].
     * A listener that rejects its initial state is rolled back.
     */
    fun addListener(listener: (T) -> Unit, initialSnapshot: T) {
        if (listeners.any { it === listener }) return
        listeners += listener
        try {
            listener(initialSnapshot)
        } catch (failure: RuntimeException) {
            removeListener(listener)
            throw failure
        }
    }

    fun removeListener(listener: (T) -> Unit) {
        val index = listeners.indexOfFirst { it === listener }
        if (index >= 0) listeners.removeAt(index)
    }

    fun publish(snapshot: T) {
        pendingSnapshots.addLast(snapshot)
        if (dispatching) return

        dispatching = true
        var dispatchFailure: RuntimeException? = null
        try {
            while (pendingSnapshots.isNotEmpty()) {
                val current = pendingSnapshots.removeFirst()
                listeners.toList().forEach { listener ->
                    try {
                        listener(current)
                    } catch (failure: RuntimeException) {
                        val firstFailure = dispatchFailure
                        if (firstFailure == null) dispatchFailure = failure
                        else firstFailure.addSuppressed(failure)
                    }
                }
            }
        } finally {
            dispatching = false
        }

        // Deliver every queued snapshot before reporting observer failures.
        dispatchFailure?.let { throw it }
    }
}
