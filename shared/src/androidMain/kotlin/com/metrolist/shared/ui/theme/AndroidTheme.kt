/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import android.app.LocaleManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.palette.graphics.Palette
import com.materialkolor.score.Score
import android.os.LocaleList as AndroidLocaleList

@Composable
internal actual fun systemLocaleList(): LocaleList {
    val context = LocalContext.current
    val androidLocales =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context
                .getSystemService(LocaleManager::class.java)
                ?.systemLocales
                ?.takeUnless(AndroidLocaleList::isEmpty)
        } else {
            null
        } ?: Resources.getSystem().configuration.locales
    val tags =
        (0 until androidLocales.size())
            .map { androidLocales[it].toLanguageTag() }
            .filter { it.isNotBlank() && it != "und" }
    return if (tags.isEmpty()) LocalLocaleList.current else LocaleList(tags.map(::Locale))
}

@Composable
actual fun localeAwareSystemFontFamily(languageTag: String): FontFamily = FontFamily.Default

@Suppress("SameReturnValue")
actual class ThemeColorExtractor {
    actual fun extractSeedColor(image: Any): Color {
        val bitmap = image as? Bitmap ?: return Color.Unspecified
        val source =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && bitmap.config == Bitmap.Config.HARDWARE) {
                bitmap.copy(Bitmap.Config.ARGB_8888, false) ?: return Color.Unspecified
            } else {
                bitmap
            }
        try {
            val palette = Palette.from(source).maximumColorCount(8).generate()
            val swatches = palette.swatches.associate { it.rgb to it.population }
            if (swatches.isEmpty()) return Color.Unspecified
            val top = Score.score(swatches, 1, NO_ARTWORK_ACCENT, true).firstOrNull() ?: NO_ARTWORK_ACCENT
            return if (top == NO_ARTWORK_ACCENT) Color.Unspecified else Color(top)
        } finally {
            if (source !== bitmap) source.recycle()
        }
    }

    actual fun isArtworkBright(image: Any): Boolean = false
}

private const val NO_ARTWORK_ACCENT = 0x00000000

@Composable
internal actual fun rememberReducedMotion(): Boolean = false
