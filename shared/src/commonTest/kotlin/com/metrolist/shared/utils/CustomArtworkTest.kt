package com.metrolist.shared.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CustomArtworkTest {
    private val custom = "content://com.ruzalia.music.FileProvider/playlist_covers/cover_1.jpg"
    private val youtube = "https://yt3.googleusercontent.com/abc=w1080-h1080-p-l90-rj"
    private val refreshed = "https://yt3.googleusercontent.com/def=w1080-h1080-p-l90-rj"

    @Test
    fun aChosenCoverSurvivesARefreshFromYouTube() {
        assertEquals(custom, keepCustomArtwork(custom, refreshed))
    }

    @Test
    fun aCustomCoverIsKeptEvenWhenYouTubeReturnsNothing() {
        assertEquals(custom, keepCustomArtwork(custom, null))
    }

    @Test
    fun ordinaryArtworkStillTakesTheRefreshedValue() {
        assertEquals(refreshed, keepCustomArtwork(youtube, refreshed))
    }

    @Test
    fun missingArtworkIsFilledInByTheRefresh() {
        assertEquals(refreshed, keepCustomArtwork(null, refreshed))
        assertNull(keepCustomArtwork(null, null))
    }

    @Test
    fun onlyAppOwnedCoverPathsCountAsCustom() {
        assertTrue(custom.isCustomArtwork())
        assertFalse(youtube.isCustomArtwork())
        assertFalse("content://media/external/images/1".isCustomArtwork())
        assertFalse((null as String?).isCustomArtwork())
    }
}
