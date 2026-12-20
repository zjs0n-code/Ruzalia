/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.palette.graphics.Palette
import coil3.ImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.score.Score
import com.metrolist.shared.utils.artworkColorSourceUrl
import com.metrolist.shared.utils.artworkColors
import com.metrolist.shared.viewmodels.PlayerArtworkColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object PlayerColorExtractor {
    private val paletteMutex = Mutex()
    private val colorsCache = linkedMapOf<String, PlayerArtworkColors>()

    suspend fun extractColors(
        context: Context,
        imageLoader: ImageLoader,
        artworkUrl: String,
        fallbackColor: Color,
    ): PlayerArtworkColors? {
        val key = artworkColorSourceUrl(artworkUrl)
        return paletteMutex.withLock {
            colorsCache.remove(key)?.also { colorsCache[key] = it } ?: run {
                val request =
                    ImageRequest
                        .Builder(context)
                        .artworkColors(artworkUrl)
                        .allowHardware(false)
                        .build()
                val result = imageLoader.execute(request) as? SuccessResult ?: return@withLock null
                extractFromBitmap(result.image.toBitmap(), fallbackColor).also { colors ->
                    colorsCache[key] = colors
                    while (colorsCache.size > 32) colorsCache.remove(colorsCache.keys.first())
                }
            }
        }
    }

    private suspend fun extractFromBitmap(
        bitmap: Bitmap,
        fallbackColor: Color,
    ): PlayerArtworkColors =
        withContext(Dispatchers.Default) {
            val palette = Palette.from(bitmap).maximumColorCount(8).generate()
            val swatches = palette.swatches.associate { it.rgb to it.population }
            val fallbackArgb = fallbackColor.toArgb()
            val primaryColor =
                if (swatches.isEmpty()) {
                    fallbackColor
                } else {
                    Color(Score.score(swatches, 1, fallbackArgb, true).firstOrNull() ?: fallbackArgb)
                }
            val dominant = palette.dominantSwatch?.rgb?.let(::Color) ?: primaryColor
            gradientColors(dominant, primaryColor)
        }

    internal fun extractColors(
        pixels: IntArray,
        fallbackColor: Color,
    ): PlayerArtworkColors {
        val opaque = IntArray(pixels.size)
        var count = 0
        for (pixel in pixels) {
            if (pixel ushr 24 >= 128) opaque[count++] = pixel or 0xFF000000.toInt()
        }
        val accepted = if (count == opaque.size) opaque else opaque.copyOf(count)
        val colors = if (accepted.isEmpty()) emptyMap() else QuantizerCelebi.quantize(accepted, 8)
        val fallbackArgb = fallbackColor.toArgb()
        val primaryColor =
            if (colors.isEmpty()) {
                fallbackColor
            } else {
                Color(Score.score(colors, 1, fallbackArgb, true).firstOrNull() ?: fallbackArgb)
            }
        val dominant = colors.maxByOrNull { it.value }?.key?.let(::Color) ?: primaryColor
        return gradientColors(dominant, primaryColor)
    }

    private fun gradientColors(
        dominant: Color,
        primaryColor: Color,
    ): PlayerArtworkColors =
        PlayerArtworkColors(
            dominant = dominant,
            gradient =
                listOf(
                    primaryColor,
                    primaryColor.copy(
                        red = primaryColor.red * 0.6f,
                        green = primaryColor.green * 0.6f,
                        blue = primaryColor.blue * 0.6f,
                    ),
                    Color.Black,
                ),
        )
}
