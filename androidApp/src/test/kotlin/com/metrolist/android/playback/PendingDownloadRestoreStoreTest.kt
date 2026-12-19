/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PendingDownloadRestoreStoreTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun addsDeduplicatesPersistsAndRemovesSongIds() {
        val file = tempFolder.newFile("pending-restore-downloads.json").also { it.delete() }
        PendingDownloadRestoreStore.init(file)

        assertEquals(emptyList<String>(), PendingDownloadRestoreStore.pendingSongIds.value)

        PendingDownloadRestoreStore.addAll(listOf("song-a", "song-b", "song-a", "  ", ""))
        assertEquals(listOf("song-a", "song-b"), PendingDownloadRestoreStore.pendingSongIds.value)
        assertTrue(file.isFile)

        // Simulate app restart reading the persisted file.
        PendingDownloadRestoreStore.init(file)
        assertEquals(listOf("song-a", "song-b"), PendingDownloadRestoreStore.pendingSongIds.value)

        // Completing a download removes it.
        PendingDownloadRestoreStore.remove("song-a")
        assertEquals(listOf("song-b"), PendingDownloadRestoreStore.pendingSongIds.value)

        // Re-initializing still reflects the removal.
        PendingDownloadRestoreStore.init(file)
        assertEquals(listOf("song-b"), PendingDownloadRestoreStore.pendingSongIds.value)

        // Clearing removes all entries and deletes the file.
        PendingDownloadRestoreStore.clear()
        assertEquals(emptyList<String>(), PendingDownloadRestoreStore.pendingSongIds.value)
        assertFalse(file.exists())
    }
}
