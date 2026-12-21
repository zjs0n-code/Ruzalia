package com.metrolist.shared.settings

import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.SongItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CustomQueueStoreTest {
    private fun song(
        id: String,
        title: String = "Song $id",
    ) = SongItem(
        id = id,
        title = title,
        thumbnail = null,
        artists = listOf(ArtistTiny(name = "Artist $id", id = "a_$id")),
        album = null,
    )

    private fun newStore(
        initial: String = "",
        clock: () -> Long,
    ): Pair<CustomQueueStore, () -> String> {
        var backing = initial
        var counter = 0
        val store =
            CustomQueueStore(
                read = { backing },
                write = { backing = it },
                nowMs = clock,
                idGenerator = { "q_${++counter}" },
            )
        return store to { backing }
    }

    @Test
    fun createCustomAndSearchQueuesDeduplicatesAndTrims() {
        var now = 100L
        val (store, _) = newStore { now++ }

        val custom =
            store.createQueue(
                name = "  Late Night  ",
                songs = listOf(song("1"), song("2"), song("1")),
            )
        assertEquals("Late Night", custom.name)
        assertEquals(listOf("1", "2"), custom.songs.map { it.id })
        assertNull(custom.searchQuery)
        assertNull(custom.lastSyncedAt)

        val search =
            store.createQueue(
                name = "  Chill Jazz  ",
                songs = listOf(song("3")),
                searchQuery = "  chill jazz  ",
                isFavorite = true,
            )
        assertEquals("chill jazz", search.searchQuery)
        assertTrue(search.isFavorite)
        assertNotNull(search.lastSyncedAt)
    }

    @Test
    fun favoritesAreAlwaysPinnedFirst() {
        var now = 10L
        val (store, _) = newStore { now++ }

        val first = store.createQueue("First")
        val second = store.createQueue("Second")
        val third = store.createQueue("Third")

        assertEquals(listOf(third.id, second.id, first.id), store.all().map { it.id })

        store.toggleFavorite(first.id)
        assertEquals(listOf(first.id, third.id, second.id), store.all().map { it.id })

        store.toggleFavorite(second.id)
        assertEquals(listOf(second.id, first.id, third.id), store.all().map { it.id })

        val unpinned = store.toggleFavorite(first.id)
        assertNotNull(unpinned)
        assertFalse(unpinned.isFavorite)
        assertEquals(listOf(second.id, first.id, third.id), store.all().map { it.id })
    }

    @Test
    fun renameAndUpdateQueuePersistChanges() {
        var now = 10L
        val (store, _) = newStore { now++ }
        val q = store.createQueue("Old Name", searchQuery = "old query")

        assertNull(store.renameQueue(q.id, "   "))
        val renamed = store.renameQueue(q.id, "New Name")
        assertEquals("New Name", renamed?.name)
        assertEquals("old query", renamed?.searchQuery)

        val updated = store.updateQueue(q.id, "Renamed Again", "new query")
        assertEquals("Renamed Again", updated?.name)
        assertEquals("new query", updated?.searchQuery)

        val cleared = store.updateQueue(q.id, "Static Now", "  ")
        assertNull(cleared?.searchQuery)
    }

    @Test
    fun addRemoveMoveReplaceSongsWorkAndDeduplicate() {
        var now = 10L
        val (store, _) = newStore { now++ }
        val q = store.createQueue("Mix", songs = listOf(song("1"), song("2")))

        assertEquals(2, store.addSongs(q.id, listOf(song("2"), song("3"), song("4"), song("3"))))
        assertEquals(0, store.addSongs(q.id, listOf(song("1"), song("4"))))
        assertEquals(listOf("1", "2", "3", "4"), store.findById(q.id)?.songs?.map { it.id })

        val moved = store.moveSong(q.id, 3, 1)
        assertEquals(listOf("1", "4", "2", "3"), moved?.songs?.map { it.id })

        val removed = store.removeSong(q.id, 2)
        assertEquals(listOf("1", "4", "3"), removed?.songs?.map { it.id })

        val replaced = store.replaceSongs(q.id, listOf(song("9"), song("8"), song("9")), syncedAt = 500L)
        assertEquals(listOf("9", "8"), replaced?.songs?.map { it.id })
        assertEquals(500L, replaced?.lastSyncedAt)
    }

    @Test
    fun deleteAndCorruptJsonAreHandledGracefully() {
        var now = 10L
        val (store, _) = newStore { now++ }
        val q = store.createQueue("Temp")
        assertTrue(store.deleteQueue(q.id))
        assertFalse(store.deleteQueue(q.id))
        assertTrue(store.all().isEmpty())

        val (corruptStore, _) = newStore(initial = "{not valid json") { 1L }
        assertTrue(corruptStore.all().isEmpty())
    }
}
