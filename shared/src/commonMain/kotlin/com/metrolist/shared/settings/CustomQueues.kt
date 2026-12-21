/**
 * Ruzalia - Custom saved queues and automatic search history queues.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.settings

import androidx.compose.runtime.Immutable
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.utils.MetrolistClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private const val MAX_SEARCH_HISTORY_QUEUES = 25

@Immutable
@Serializable
data class CustomQueue(
    val id: String,
    val name: String,
    val songs: List<SongItem> = emptyList(),
    val searchQuery: String? = null,
    val isSearchHistory: Boolean = false,
    val isFavorite: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val lastSyncedAt: Long? = null,
) {
    val isSearchQueue: Boolean
        get() = isSearchHistory || !searchQuery.isNullOrBlank()
}

class CustomQueueStore(
    private val read: () -> String,
    private val write: (String) -> Unit,
    private val readDismissed: () -> String = { "[]" },
    private val writeDismissed: (String) -> Unit = {},
    private val nowMs: () -> Long = { MetrolistClock.nowMs() },
    private val idGenerator: () -> String = ::defaultQueueId,
) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun all(): List<CustomQueue> = decode().sortedByPinnedAndRecent()

    fun findById(id: String): CustomQueue? = decode().firstOrNull { it.id == id }

    fun createQueue(
        name: String,
        songs: List<SongItem> = emptyList(),
        isFavorite: Boolean = false,
    ): CustomQueue {
        val cleanName = name.trim().ifEmpty { "Queue" }
        val now = nowMs()
        val dedupedSongs = songs.distinctBy(SongItem::id)
        val queue =
            CustomQueue(
                id = idGenerator(),
                name = cleanName,
                songs = dedupedSongs,
                isSearchHistory = false,
                isFavorite = isFavorite,
                createdAt = now,
                updatedAt = now,
            )
        save(decode() + queue)
        return queue
    }

    fun recordSearchQueue(
        query: String,
        songs: List<SongItem>,
    ): CustomQueue? {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return null
        val lower = cleanQuery.lowercase()
        val dismissed = decodeDismissed()
        if (lower in dismissed) {
            saveDismissed(dismissed - lower)
        }
        val now = nowMs()
        val dedupedSongs = songs.distinctBy(SongItem::id)
        val list = decode().toMutableList()
        val idx = list.indexOfFirst { it.searchQuery?.equals(cleanQuery, ignoreCase = true) == true }
        val result =
            if (idx >= 0) {
                val existing = list[idx]
                val nextSongs = if (dedupedSongs.isNotEmpty()) dedupedSongs else existing.songs
                val updated =
                    existing.copy(
                        songs = nextSongs,
                        searchQuery = existing.searchQuery ?: cleanQuery,
                        isSearchHistory = true,
                        updatedAt = now,
                        lastSyncedAt = if (dedupedSongs.isNotEmpty()) now else existing.lastSyncedAt,
                    )
                list[idx] = updated
                updated
            } else {
                val created =
                    CustomQueue(
                        id = idGenerator(),
                        name = cleanQuery,
                        songs = dedupedSongs,
                        searchQuery = cleanQuery,
                        isSearchHistory = true,
                        isFavorite = false,
                        createdAt = now,
                        updatedAt = now,
                        lastSyncedAt = now.takeIf { dedupedSongs.isNotEmpty() },
                    )
                list.add(created)
                created
            }
        save(trimOldSearchQueues(list))
        return result
    }

    fun syncSearchHistoryQueries(queries: List<String>): Int {
        if (queries.isEmpty()) return 0
        val list = decode().toMutableList()
        val existingKeys =
            list
                .mapNotNull { it.searchQuery?.trim()?.lowercase() }
                .toMutableSet()
        val dismissed = decodeDismissed()
        val baseNow =
            list
                .filter { it.isSearchQueue }
                .minOfOrNull { it.updatedAt }
                ?.minus(1L)
                ?: nowMs()
        var added = 0
        queries.forEachIndexed { index, raw ->
            val clean = raw.trim()
            val key = clean.lowercase()
            if (clean.isEmpty() || key in existingKeys || key in dismissed) return@forEachIndexed
            existingKeys.add(key)
            // Keep imported history entries older than already-recorded searches while preserving recency order.
            val stamp = baseNow - index
            list.add(
                CustomQueue(
                    id = idGenerator(),
                    name = clean,
                    songs = emptyList(),
                    searchQuery = clean,
                    isSearchHistory = true,
                    isFavorite = false,
                    createdAt = stamp,
                    updatedAt = stamp,
                ),
            )
            added++
        }
        if (added > 0) save(trimOldSearchQueues(list))
        return added
    }

    fun renameQueue(
        id: String,
        newName: String,
    ): CustomQueue? {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return null
        val list = decode()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val updated = list[idx].copy(name = cleanName, updatedAt = nowMs())
        save(list.toMutableList().apply { set(idx, updated) })
        return updated
    }

    fun toggleFavorite(id: String): CustomQueue? {
        val list = decode()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val current = list[idx]
        val updated = current.copy(isFavorite = !current.isFavorite, updatedAt = nowMs())
        save(list.toMutableList().apply { set(idx, updated) })
        return updated
    }

    fun deleteQueue(id: String): Boolean {
        val list = decode()
        val target = list.firstOrNull { it.id == id } ?: return false
        val filtered = list.filterNot { it.id == id }
        target.searchQuery?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { queryKey ->
            saveDismissed(decodeDismissed() + queryKey)
        }
        save(filtered)
        return true
    }

    fun addSongs(
        id: String,
        songs: List<SongItem>,
    ): Int {
        if (songs.isEmpty()) return 0
        val list = decode()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return 0
        val current = list[idx]
        val existingIds = current.songs.mapTo(mutableSetOf(), SongItem::id)
        val toAdd = mutableListOf<SongItem>()
        for (song in songs) {
            if (existingIds.add(song.id)) {
                toAdd.add(song)
            }
        }
        if (toAdd.isEmpty()) return 0
        val updated =
            current.copy(
                songs = current.songs + toAdd,
                updatedAt = nowMs(),
            )
        save(list.toMutableList().apply { set(idx, updated) })
        return toAdd.size
    }

    fun removeSong(
        id: String,
        index: Int,
    ): CustomQueue? {
        val list = decode()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val current = list[idx]
        if (index !in current.songs.indices) return null
        val updatedSongs = current.songs.toMutableList().apply { removeAt(index) }
        val updated = current.copy(songs = updatedSongs, updatedAt = nowMs())
        save(list.toMutableList().apply { set(idx, updated) })
        return updated
    }

    fun moveSong(
        id: String,
        fromIndex: Int,
        toIndex: Int,
    ): CustomQueue? {
        val list = decode()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val current = list[idx]
        if (fromIndex !in current.songs.indices || toIndex !in current.songs.indices || fromIndex == toIndex) {
            return null
        }
        val updatedSongs = current.songs.toMutableList()
        val item = updatedSongs.removeAt(fromIndex)
        updatedSongs.add(toIndex, item)
        val updated = current.copy(songs = updatedSongs, updatedAt = nowMs())
        save(list.toMutableList().apply { set(idx, updated) })
        return updated
    }

    fun replaceSongs(
        id: String,
        songs: List<SongItem>,
        syncedAt: Long? = null,
    ): CustomQueue? {
        val list = decode()
        val idx = list.indexOfFirst { it.id == id }
        if (idx < 0) return null
        val now = nowMs()
        val updated =
            list[idx].copy(
                songs = songs.distinctBy(SongItem::id),
                updatedAt = now,
                lastSyncedAt = syncedAt ?: now,
            )
        save(list.toMutableList().apply { set(idx, updated) })
        return updated
    }

    private fun trimOldSearchQueues(queues: List<CustomQueue>): List<CustomQueue> {
        val nonFavoriteSearchIds =
            queues
                .filter { !it.isFavorite && it.isSearchQueue }
                .sortedWith(compareByDescending<CustomQueue> { it.updatedAt }.thenByDescending { it.createdAt })
                .drop(MAX_SEARCH_HISTORY_QUEUES)
                .mapTo(mutableSetOf(), CustomQueue::id)
        return if (nonFavoriteSearchIds.isEmpty()) queues else queues.filterNot { it.id in nonFavoriteSearchIds }
    }

    private fun decode(): List<CustomQueue> {
        val raw = read()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            json.decodeFromString<List<CustomQueue>>(raw)
        }.getOrDefault(emptyList())
    }

    private fun save(queues: List<CustomQueue>) {
        write(json.encodeToString(queues.sortedByPinnedAndRecent()))
    }

    private fun decodeDismissed(): Set<String> {
        val raw = readDismissed()
        if (raw.isBlank()) return emptySet()
        return runCatching {
            json.decodeFromString<List<String>>(raw).map { it.lowercase() }.toSet()
        }.getOrDefault(emptySet())
    }

    private fun saveDismissed(dismissed: Set<String>) {
        writeDismissed(json.encodeToString(dismissed.toList()))
    }
}

private fun List<CustomQueue>.sortedByPinnedAndRecent(): List<CustomQueue> =
    sortedWith(
        compareByDescending<CustomQueue> { it.isFavorite }
            .thenByDescending { it.updatedAt }
            .thenByDescending { it.createdAt },
    )

@OptIn(ExperimentalUuidApi::class)
private fun defaultQueueId(): String {
    val suffix =
        Uuid
            .random()
            .toString()
            .replace("-", "")
            .take(8)
    return "cq_${MetrolistClock.nowMs()}_$suffix"
}

object CustomQueues {
    private val store =
        CustomQueueStore(
            read = { Settings.shared.customQueuesJson },
            write = { Settings.shared.customQueuesJson = it },
            readDismissed = { Settings.shared.dismissedSearchQueuesJson },
            writeDismissed = { Settings.shared.dismissedSearchQueuesJson = it },
        )

    private val _queues: MutableStateFlow<List<CustomQueue>> by lazy {
        MutableStateFlow(store.all())
    }
    val queues: StateFlow<List<CustomQueue>>
        get() = _queues.asStateFlow()

    private val _activeQueueId = MutableStateFlow<String?>(null)
    val activeQueueId: StateFlow<String?> = _activeQueueId.asStateFlow()

    fun all(): List<CustomQueue> = store.all()

    fun findById(id: String): CustomQueue? = store.findById(id)

    fun setActiveQueue(id: String?) {
        _activeQueueId.value = id
    }

    fun refreshFromStorage() {
        val loaded = store.all()
        _queues.value = loaded
        val active = _activeQueueId.value
        if (active != null && loaded.none { it.id == active }) {
            _activeQueueId.value = null
        }
    }

    fun createQueue(
        name: String,
        songs: List<SongItem> = emptyList(),
        isFavorite: Boolean = false,
    ): CustomQueue {
        val created = store.createQueue(name, songs, isFavorite)
        _queues.value = store.all()
        return created
    }

    fun recordSearchQueue(
        query: String,
        songs: List<SongItem>,
    ): CustomQueue? {
        val updated = store.recordSearchQueue(query, songs)
        if (updated != null) _queues.value = store.all()
        return updated
    }

    fun syncSearchHistoryQueries(queries: List<String>): Int {
        val added = store.syncSearchHistoryQueries(queries)
        if (added > 0) _queues.value = store.all()
        return added
    }

    fun renameQueue(
        id: String,
        newName: String,
    ): CustomQueue? {
        val updated = store.renameQueue(id, newName)
        if (updated != null) _queues.value = store.all()
        return updated
    }

    fun toggleFavorite(id: String): CustomQueue? {
        val updated = store.toggleFavorite(id)
        if (updated != null) _queues.value = store.all()
        return updated
    }

    fun deleteQueue(id: String): Boolean {
        val deleted = store.deleteQueue(id)
        if (deleted) {
            if (_activeQueueId.value == id) _activeQueueId.value = null
            _queues.value = store.all()
        }
        return deleted
    }

    fun addSongs(
        id: String,
        songs: List<SongItem>,
    ): Int {
        val added = store.addSongs(id, songs)
        if (added > 0) _queues.value = store.all()
        return added
    }

    fun removeSong(
        id: String,
        index: Int,
    ): CustomQueue? {
        val updated = store.removeSong(id, index)
        if (updated != null) _queues.value = store.all()
        return updated
    }

    fun moveSong(
        id: String,
        fromIndex: Int,
        toIndex: Int,
    ): CustomQueue? {
        val updated = store.moveSong(id, fromIndex, toIndex)
        if (updated != null) _queues.value = store.all()
        return updated
    }

    fun replaceSongs(
        id: String,
        songs: List<SongItem>,
        syncedAt: Long? = null,
    ): CustomQueue? {
        val updated = store.replaceSongs(id, songs, syncedAt)
        if (updated != null) _queues.value = store.all()
        return updated
    }
}
