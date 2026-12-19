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

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream

/** Platform-neutral UTF-8 JSON stream codec. The caller owns and closes streams. */
object JsonDocumentIO {
    const val DEFAULT_MAX_IMPORT_BYTES: Int = 16 * 1024 * 1024

    /** Reads a bounded UTF-8 document, stripping one optional UTF-8 BOM. */
    fun readUtf8Json(
        input: InputStream,
        maxBytes: Int = DEFAULT_MAX_IMPORT_BYTES
    ): String = readUtf8Json(input, maxBytes) { size ->
        "Selected JSON file exceeds the " + size + "-byte import limit"
    }

    /**
     * Reads a bounded document while allowing the host UI to localize size-limit errors.
     * The original overload remains available for context-free API callers.
     */
    fun readUtf8Json(
        input: InputStream,
        maxBytes: Int,
        sizeLimitMessage: (Int) -> String
    ): String {
        require(maxBytes >= 0) { "Maximum import size must not be negative" }
        val output = ByteArrayOutputStream(minOf(maxBytes, BUFFER_SIZE))
        val buffer = ByteArray(BUFFER_SIZE)
        var total = 0L

        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (count == 0) {
                val single = input.read()
                if (single < 0) break
                total += 1
                require(total <= maxBytes.toLong()) {
                    sizeLimitMessage(maxBytes)
                }
                output.write(single)
                continue
            }
            total += count.toLong()
            require(total <= maxBytes.toLong()) {
                "Selected JSON file exceeds the " + maxBytes + "-byte import limit"
            }
            output.write(buffer, 0, count)
        }
        return output.toString(Charsets.UTF_8.name()).removePrefix("\uFEFF")
    }

    /** Writes UTF-8 JSON bytes and flushes without closing the caller's stream. */
    fun writeUtf8Json(output: OutputStream, json: String) {
        output.write(json.toByteArray(Charsets.UTF_8))
        output.flush()
    }

    private const val BUFFER_SIZE = 8 * 1024
}
