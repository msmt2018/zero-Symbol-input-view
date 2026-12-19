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
package com.zerostudio.idea.widget.editor.symbolinput.v2.settings

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class JsonDocumentIOTest {
    @Test
    fun readsUtf8AndStripsOptionalBom() {
        val json = """{"label":"符号 👨‍👩‍👧‍👦"}"""
        val bytes = ("\uFEFF" + json).toByteArray(Charsets.UTF_8)
        assertEquals(json, JsonDocumentIO.readUtf8Json(ByteArrayInputStream(bytes)))
    }

    @Test
    fun acceptsDocumentExactlyAtByteLimit() {
        val json = "x".repeat(32)
        assertEquals(json, JsonDocumentIO.readUtf8Json(ByteArrayInputStream(json.toByteArray()), 32))
    }

    @Test
    fun rejectsDocumentOneByteOverLimit() {
        val input = ByteArrayInputStream(ByteArray(33) { 'x'.code.toByte() })
        assertThrows(IllegalArgumentException::class.java) {
            JsonDocumentIO.readUtf8Json(input, 32)
        }
    }

    @Test
    fun rejectsNegativeByteLimit() {
        assertThrows(IllegalArgumentException::class.java) {
            JsonDocumentIO.readUtf8Json(ByteArrayInputStream(byteArrayOf()), -1)
        }
    }

    @Test
    fun writesUtf8WithoutClosingOutputStream() {
        val json = """{"message":"你好 🌍"}"""
        val output = ByteArrayOutputStream()
        JsonDocumentIO.writeUtf8Json(output, json)
        assertEquals(json, output.toString(Charsets.UTF_8.name()))
        output.write('!'.code)
        assertEquals(json + "!", output.toString(Charsets.UTF_8.name()))
    }

    @Test
    fun decodesMalformedUtf8UsingJvmReplacementBehavior() {
        val input = ByteArrayInputStream(byteArrayOf(0xC3.toByte(), 0x28))
        assertEquals("�(", JsonDocumentIO.readUtf8Json(input))
    }
}
