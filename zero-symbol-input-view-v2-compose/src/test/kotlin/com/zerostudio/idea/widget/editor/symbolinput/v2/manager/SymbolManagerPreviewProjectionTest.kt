/*
 * This file is part of zero-Symbol-input-view-V2.
 *
 * Copyright (C) 2026 android_zero
 *
 * SPDX-License-Identifier: AGPL-3.0-only AND GPL-3.0-only AND Apache-2.0
 */

package com.zerostudio.idea.widget.editor.symbolinput.v2.manager

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolEntry
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

class SymbolManagerPreviewProjectionTest {
    private fun symbol(id: Long) =
        SymbolEntry(id, "symbol-$id", SymbolAction.InsertText("symbol-$id"))

    @Test
    fun activeDragProjectsWorkingOrderIntoOnlyTheOriginatingGroup() {
        val first = SymbolGroup("first", "First", listOf(symbol(1), symbol(2), symbol(3)))
        val second = SymbolGroup("second", "Second", listOf(symbol(4), symbol(5)))
        val groups = listOf(first, second)
        val workingOrder = listOf(symbol(3), symbol(1), symbol(2))

        val preview = projectSymbolManagerPreviewGroups(groups, "first", workingOrder)

        assertEquals(listOf(3L, 1L, 2L), preview[0].symbols.map { it.id })
        assertEquals(second, preview[1])
        assertEquals(listOf(1L, 2L, 3L), groups[0].symbols.map { it.id })
        assertNotSame(first, preview[0])
    }

    @Test
    fun missingWorkingGroupLeavesPreviewUnchanged() {
        val groups = listOf(SymbolGroup("first", "First", listOf(symbol(1))))

        assertSame(groups, projectSymbolManagerPreviewGroups(groups, null, listOf(symbol(2))))
        assertEquals(groups, projectSymbolManagerPreviewGroups(groups, "missing", listOf(symbol(2))))
    }

    @Test
    fun absentWorkingOrderLeavesPreviewUnchanged() {
        val groups = listOf(SymbolGroup("first", "First", listOf(symbol(1))))

        assertSame(groups, projectSymbolManagerPreviewGroups(groups, "first", null))
    }
}
