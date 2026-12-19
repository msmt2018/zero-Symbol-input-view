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
package com.zerostudio.idea.widget.editor.symbolinput.v2.manager

import com.zerostudio.idea.widget.editor.symbolinput.v2.model.ClipboardOperation
import com.zerostudio.idea.widget.editor.symbolinput.v2.model.SymbolAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LegacyActionPickerResolverTest {

    @Test fun historicalClipboardIdsStayInThePreserveCurrentPath() {
        assertNull(
            LegacyActionPickerResolver.legacyActionIndex(
                SymbolAction.Clipboard(ClipboardOperation.COPY),
                1,
                null
            )
        )
        assertNull(
            LegacyActionPickerResolver.legacyActionIndex(
                SymbolAction.Clipboard(ClipboardOperation.CUT),
                2,
                null
            )
        )
    }

    @Test fun matchingLegacyInsertPayloadResolvesToItsPickerEntry() {
        assertEquals(
            0,
            LegacyActionPickerResolver.legacyActionIndex(
                SymbolAction.InsertText("old"),
                0,
                "old"
            )
        )
    }

    @Test fun staleLegacyInsertPayloadCannotReplaceNewTypedAction() {
        assertNull(
            LegacyActionPickerResolver.legacyActionIndex(
                SymbolAction.InsertText("new"),
                0,
                "old"
            )
        )
    }

    @Test fun staleLegacyReplaceLinePayloadCannotReplaceNewTypedAction() {
        assertNull(
            LegacyActionPickerResolver.legacyActionIndex(
                SymbolAction.EditorCommand("line.replace", "new"),
                36,
                "old"
            )
        )
    }

    @Test fun v2InsertActionWithoutLegacyMetadataCanStillUseV1InsertEntry() {
        assertEquals(
            0,
            LegacyActionPickerResolver.legacyActionIndex(
                SymbolAction.InsertText("typed"),
                null,
                null
            )
        )
    }

    @Test fun historicalClipboardAndFunctionKeyIdsStayOutOfPicker() {
        assertNull(LegacyActionPickerResolver.legacyActionIndex(
            SymbolAction.Clipboard(com.zerostudio.idea.widget.editor.symbolinput.v2.model.ClipboardOperation.COPY),
            1,
            null
        ))
        assertNull(LegacyActionPickerResolver.legacyActionIndex(
            SymbolAction.InsertText("<F1>"),
            40,
            null
        ))
    }
}
