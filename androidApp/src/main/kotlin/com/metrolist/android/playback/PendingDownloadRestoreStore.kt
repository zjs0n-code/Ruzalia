/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.playback

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Tracks song IDs that were previously marked as downloaded (e.g. from a restored backup or
 * an upgrade where the audio files are missing on disk) so the user can re-download them
 * in one tap — along with offline lyrics — without losing their downloaded collection.
 */
object PendingDownloadRestoreStore {
    internal const val STORE_FILENAME = "pending-restore-downloads.json"

    private val lock = Any()
    private val json = Json { ignoreUnknownKeys = true }
    private var storeFile: File? = null
    private val _pendingSongIds = MutableStateFlow<List<String>>(emptyList())
    val pendingSongIds: StateFlow<List<String>> = _pendingSongIds.asStateFlow()

    fun init(context: Context) {
        init(File(context.filesDir, STORE_FILENAME))
    }

    internal fun init(file: File) {
        synchronized(lock) {
            storeFile = file
            _pendingSongIds.value = readFromDisk(file)
        }
    }

    fun addAll(ids: Collection<String>) {
        val cleaned = ids.map(String::trim).filter(String::isNotEmpty)
        if (cleaned.isEmpty()) return
        synchronized(lock) {
            val current = _pendingSongIds.value
            val updated = (current + cleaned).distinct()
            if (updated != current) {
                _pendingSongIds.value = updated
                writeToDisk(updated)
            }
        }
    }

    fun remove(songId: String) {
        if (songId.isBlank()) return
        removeAll(listOf(songId))
    }

    fun removeAll(ids: Collection<String>) {
        if (ids.isEmpty()) return
        val drop = ids.toSet()
        synchronized(lock) {
            val current = _pendingSongIds.value
            val updated = current.filterNot { it in drop }
            if (updated.size != current.size) {
                _pendingSongIds.value = updated
                writeToDisk(updated)
            }
        }
    }

    fun clear() {
        synchronized(lock) {
            if (_pendingSongIds.value.isNotEmpty() || storeFile?.exists() == true) {
                _pendingSongIds.value = emptyList()
                storeFile?.delete()
            }
        }
    }

    private fun readFromDisk(file: File): List<String> =
        if (!file.isFile) {
            emptyList()
        } else {
            runCatching {
                json.decodeFromString<List<String>>(file.readText()).filter(String::isNotBlank).distinct()
            }.getOrDefault(emptyList())
        }

    private fun writeToDisk(ids: List<String>) {
        val file = storeFile ?: return
        val _ =
            runCatching {
                file.parentFile?.mkdirs()
                if (ids.isEmpty()) {
                    file.delete()
                } else {
                    file.writeText(json.encodeToString(ids))
                }
            }
    }
}
