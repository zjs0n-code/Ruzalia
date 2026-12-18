/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.utils

import android.content.Context
import com.metrolist.shared.utils.isCustomArtwork

/**
 * Remembers the original YouTube/source artwork before a custom cover replaces
 * it so removing the custom cover restores the real artwork rather than an
 * earlier custom file.
 */
object CustomArtworkOriginals {
    private const val PREFERENCES = "custom_artwork_originals"

    private fun preferences(context: Context) = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun rememberSong(
        context: Context,
        songId: String,
        original: String?,
    ) = remember(context, "song:$songId", original)

    fun takeSong(
        context: Context,
        songId: String,
    ): String? = take(context, "song:$songId")

    fun rememberAlbum(
        context: Context,
        albumId: String,
        original: String?,
    ) = remember(context, "album:$albumId", original)

    fun takeAlbum(
        context: Context,
        albumId: String,
    ): String? = take(context, "album:$albumId")

    private fun remember(
        context: Context,
        key: String,
        original: String?,
    ) {
        if (original == null || original.isCustomArtwork()) return
        val prefs = preferences(context)
        if (prefs.contains(key)) return
        prefs.edit().putString(key, original).apply()
    }

    private fun take(
        context: Context,
        key: String,
    ): String? {
        val prefs = preferences(context)
        val original = prefs.getString(key, null)
        prefs.edit().remove(key).apply()
        return original
    }
}
