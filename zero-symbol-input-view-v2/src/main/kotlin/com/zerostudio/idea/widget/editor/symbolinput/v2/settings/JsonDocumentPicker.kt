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

import android.content.Context
import com.zerostudio.idea.widget.editor.symbolinput.v2.R
import android.content.ContextWrapper
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.util.concurrent.atomic.AtomicInteger

/**
 * Lifecycle-bound Storage Access Framework picker for JSON import/export.
 * The host Activity remains in control of document access; no storage
 * permission or direct filesystem path is required.
 */
internal class JsonDocumentPicker(
    context: Context,
    private val onImported: (String) -> Unit,
    private val onError: (Throwable) -> Unit
) {
    private val appContext = context.applicationContext
    private val activity = context.findComponentActivity()
    private var pendingExport: String? = null
    private val openLauncher: ActivityResultLauncher<Array<String>>?
    private val saveLauncher: ActivityResultLauncher<String>?

    init {
        val host = activity
        if (host == null) {
            openLauncher = null
            saveLauncher = null
        } else {
            val suffix = nextId.incrementAndGet()
            val registry = host.activityResultRegistry
            // Use the registry overload without a LifecycleOwner: settings
            // dialogs are commonly opened after the Activity is already
            // RESUMED, when lifecycle-bound registration is no longer legal.
            openLauncher = registry.register(
                "zero-symbol-json-open-$suffix",
                ActivityResultContracts.OpenDocument()
            ) { uri -> if (uri != null) read(uri) }
            saveLauncher = registry.register(
                "zero-symbol-json-save-$suffix",
                ActivityResultContracts.CreateDocument("application/json")
            ) { uri -> if (uri != null) write(uri) }
            host.lifecycle.addObserver(object : LifecycleEventObserver {
                override fun onStateChanged(source: androidx.lifecycle.LifecycleOwner, event: Lifecycle.Event) {
                    if (event == Lifecycle.Event.ON_DESTROY) {
                        openLauncher?.unregister()
                        saveLauncher?.unregister()
                        source.lifecycle.removeObserver(this)
                    }
                }
            })
        }
    }

    fun openJson() {
        runCatching {
            val launcher = openLauncher
                ?: error(appContext.getString(R.string.symbol_data_json_picker_host_required))
            // Document providers often label JSON as application/octet-stream.
            // Select broadly, then validate the actual contents with the JSON codecs.
            launcher.launch(arrayOf("*/*"))
        }.onFailure { error -> runCatching { onError(error) } }
    }

    fun saveJson(fileName: String, json: String) {
        val launcher = saveLauncher
        if (launcher == null) {
            runCatching { onError(IllegalStateException(appContext.getString(R.string.symbol_data_json_picker_host_required))) }
            return
        }
        pendingExport = json
        runCatching { launcher.launch(fileName) }.onFailure { error ->
            pendingExport = null
            runCatching { onError(error) }
        }
    }

    private fun read(uri: Uri) {
        // Include decoding AND the import callback in the same failure boundary.
        // Schema errors (including unsupported legacy action IDs) must be reported
        // to the settings UI rather than escaping through ActivityResult delivery.
        runCatching {
            val input = activity?.contentResolver?.openInputStream(uri)
                ?: error(appContext.getString(R.string.symbol_data_json_open_failed))
            input.use { stream ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8 * 1024)
                var total = 0
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= MAX_IMPORT_BYTES) { appContext.getString(R.string.symbol_data_json_import_limit_exceeded) }
                    output.write(buffer, 0, count)
                }
                output.toString(Charsets.UTF_8.name()).removePrefix("\uFEFF")
            }.also(onImported)
        }.onFailure { error -> runCatching { onError(error) } }
    }

    private fun write(uri: Uri) {
        runCatching {
            val payload = pendingExport ?: error(appContext.getString(R.string.symbol_data_json_export_pending))
            val output = activity?.contentResolver?.openOutputStream(uri, "wt")
                ?: error(appContext.getString(R.string.symbol_data_json_create_failed))
            output.bufferedWriter(Charsets.UTF_8).use { it.write(payload) }
            pendingExport = null
        }.onSuccess { }.onFailure { error -> runCatching { onError(error) } }
    }

    private fun Context.findComponentActivity(): ComponentActivity? {
        var current: Context? = this
        while (current is ContextWrapper) {
            if (current is ComponentActivity) return current
            current = current.baseContext
        }
        return current as? ComponentActivity
    }

    private companion object {
        const val MAX_IMPORT_BYTES = 16 * 1024 * 1024
        val nextId = AtomicInteger()
    }
}
