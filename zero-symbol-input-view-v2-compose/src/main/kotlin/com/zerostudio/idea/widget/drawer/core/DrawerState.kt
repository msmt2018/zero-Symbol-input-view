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


/** Runtime snapshot shared by the container and application-facing controller. */
class DrawerState(
    val currentAnchorId: String,
    val currentHeightPx: Int,
    anchors: List<DrawerAnchor>,
    val isDragging: Boolean = false,
    val isAnimating: Boolean = false,
    /** Stable destination selected for the active animation, if any. */
    val targetAnchorId: String? = null
) {
    /**
     * Immutable defensive snapshot. A caller may pass a mutable list to the
     * constructor, but subsequent mutations cannot alter this published state.
     */
    val anchors: List<DrawerAnchor> =
        java.util.Collections.unmodifiableList(ArrayList(anchors))

    init {
        require(currentAnchorId.isNotBlank())
        require(currentHeightPx >= 0)
        require(this.anchors.isNotEmpty())
        require(this.anchors.map { it.id }.distinct().size == this.anchors.size) {
            "Drawer state anchor IDs must be unique"
        }
        require(targetAnchorId == null || this.anchors.any { it.id == targetAnchorId }) {
            "Target anchor '$targetAnchorId' must exist in the state anchor list"
        }
        require(this.anchors.any { it.id == currentAnchorId }) {
            "Current anchor '$currentAnchorId' must exist in the state anchor list"
        }
    }

    val currentAnchor: DrawerAnchor?
        get() = anchors.firstOrNull { it.id == currentAnchorId }

    /** True only when the continuous height exactly matches a stable anchor. */
    val isAtStableAnchor: Boolean
        get() = !isDragging && !isAnimating && currentAnchor?.heightPx == currentHeightPx

    /** Whether the drawer is above its most-collapsed (Peek) position. */
    val isExpanded: Boolean
        get() = currentHeightPx > (anchors.minOfOrNull { it.heightPx } ?: 0)

    /** Normalized progress from the lowest to the highest resolved anchor. */
    val expansionFraction: Float
        get() {
            val minHeight = anchors.minOfOrNull { it.heightPx } ?: return 0f
            val maxHeight = anchors.maxOfOrNull { it.heightPx } ?: return 0f
            if (maxHeight <= minHeight) return 0f
            return ((currentHeightPx - minHeight).toFloat() / (maxHeight - minHeight))
                .coerceIn(0f, 1f)
        }

    val isAtPeekAnchor: Boolean
        get() = anchors.minByOrNull { it.heightPx }?.id == currentAnchorId &&
            currentAnchor?.heightPx == currentHeightPx && !isDragging && !isAnimating

    val isAtExpandedAnchor: Boolean
        get() = anchors.maxByOrNull { it.heightPx }?.id == currentAnchorId &&
            currentAnchor?.heightPx == currentHeightPx && !isDragging && !isAnimating

    /** Retains the source-level copy contract of the former data class. */
    fun copy(
        currentAnchorId: String = this.currentAnchorId,
        currentHeightPx: Int = this.currentHeightPx,
        anchors: List<DrawerAnchor> = this.anchors,
        isDragging: Boolean = this.isDragging,
        isAnimating: Boolean = this.isAnimating,
        targetAnchorId: String? = this.targetAnchorId
    ): DrawerState = DrawerState(
        currentAnchorId,
        currentHeightPx,
        anchors,
        isDragging,
        isAnimating,
        targetAnchorId
    )

    operator fun component1(): String = currentAnchorId
    operator fun component2(): Int = currentHeightPx
    operator fun component3(): List<DrawerAnchor> = anchors
    operator fun component4(): Boolean = isDragging
    operator fun component5(): Boolean = isAnimating
    operator fun component6(): String? = targetAnchorId

    override fun equals(other: Any?): Boolean =
        this === other || (
            other is DrawerState &&
                currentAnchorId == other.currentAnchorId &&
                currentHeightPx == other.currentHeightPx &&
                anchors == other.anchors &&
                isDragging == other.isDragging &&
                isAnimating == other.isAnimating &&
                targetAnchorId == other.targetAnchorId
            )

    override fun hashCode(): Int {
        var result = currentAnchorId.hashCode()
        result = 31 * result + currentHeightPx
        result = 31 * result + anchors.hashCode()
        result = 31 * result + isDragging.hashCode()
        result = 31 * result + isAnimating.hashCode()
        result = 31 * result + (targetAnchorId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String =
        "DrawerState(currentAnchorId=$currentAnchorId, currentHeightPx=$currentHeightPx, " +
            "anchors=$anchors, isDragging=$isDragging, isAnimating=$isAnimating, " +
            "targetAnchorId=$targetAnchorId)"
}
