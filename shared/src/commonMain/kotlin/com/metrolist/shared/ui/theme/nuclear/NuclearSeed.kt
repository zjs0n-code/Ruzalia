/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.ui.graphics.Color

/**
 * Builds a full palette from a single colour.
 *
 * nuclear's five presets are one structure at five hues: every slot sits at a
 * fixed lightness and chroma and only the hue moves. Default is hue 5, Aurora
 * 305, Ember 30, Lagoon 205, Arctic Moss 175 - and the lightness of, say, the
 * dark page colour is the same 0.20-0.22 in all of them. Generating a custom
 * theme the same way is what makes a picked colour produce something that sits
 * beside the built-in five rather than looking pasted in.
 *
 * The seven semantic accents are deliberately *not* rotated with the seed.
 * They carry meaning - red is error, green is downloaded - and nuclear keys
 * them to light/dark rather than to the selected theme. Spinning them with the
 * hue would turn "error" green.
 */
fun seedPalette(
    seed: Color,
    dark: Boolean,
): NuclearPalette {
    val picked = seed.toOklch()
    val hue = picked.hue

    val chroma = picked.chroma.coerceIn(0.05f, 0.20f)

    fun tone(
        lightness: Float,
        chromaScale: Float,
    ) = Oklch(lightness, chroma * chromaScale, hue).toColor()

    return if (dark) {
        NuclearPalette(
            background = tone(0.21f, 0.30f),
            backgroundSecondary = tone(0.26f, 0.35f),
            backgroundInput = tone(0.14f, 0.25f),
            foreground = tone(0.90f, 0.08f),
            foregroundSecondary = tone(0.79f, 0.72f),
            primary = tone(0.55f, 0.78f),
            border = tone(0.47f, 0.28f),
            accents = darkAccents,
            isDark = true,
        )
    } else {
        NuclearPalette(
            background = tone(0.94f, 0.25f),
            backgroundSecondary = Color(0xFFFFFFFF),
            backgroundInput = Color(0xFFFFFFFF),
            foreground = Color(0xFF000000),
            foregroundSecondary = tone(0.44f, 0.75f),
            primary = tone(0.75f, 0.90f),
            border = Color(0xFF000000),
            accents = lightAccents,
            isDark = false,
        )
    }
}
