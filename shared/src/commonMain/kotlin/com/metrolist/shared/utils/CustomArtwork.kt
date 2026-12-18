/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.utils

const val CUSTOM_ARTWORK_DIRECTORY = "playlist_covers"

fun String?.isCustomArtwork(): Boolean = this?.contains("/$CUSTOM_ARTWORK_DIRECTORY/") == true

/**
 * The thumbnail to keep after a refresh from YouTube: a cover the user chose
 * beats whatever came back.
 */
fun keepCustomArtwork(
    current: String?,
    incoming: String?,
): String? = if (current.isCustomArtwork()) current else incoming
