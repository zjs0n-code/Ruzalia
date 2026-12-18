/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.material3.dynamicColorScheme

@Composable
fun nuclearColorScheme(
    palette: NuclearPalette,
    accentOverride: Color? = null,
): ColorScheme {
    val fill = accentOverride ?: palette.primary
    val ink = remember(fill, palette) { fill.readableOn(palette.background, palette.isDark) }
    val muted = remember(palette) { palette.mutedText() }
    val seeded =
        remember(fill, palette.isDark) {
            dynamicColorScheme(
                seedColor = fill,
                isDark = palette.isDark,
                style = PaletteStyle.Fidelity,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
            )
        }
    val onFill = palette.contentColorOn(fill)
    val accents = palette.accents

    return remember(seeded, palette, fill, ink, muted, onFill) {
        seeded.copy(
            primary = ink,
            onPrimary = palette.contentColorOn(ink),
            primaryContainer = fill,
            onPrimaryContainer = onFill,
            secondary = muted,
            onSecondary = palette.contentColorOn(muted),
            secondaryContainer = fill,
            onSecondaryContainer = onFill,
            tertiary = accents.purple,
            onTertiary = palette.contentColorOn(accents.purple),
            tertiaryContainer = accents.purple,
            onTertiaryContainer = palette.contentColorOn(accents.purple),
            background = palette.background,
            onBackground = palette.foreground,
            surface = palette.background,
            onSurface = palette.foreground,
            surfaceVariant = palette.backgroundSecondary,
            onSurfaceVariant = muted,
            surfaceContainerLowest = palette.backgroundInput,
            surfaceContainerLow = palette.background,
            surfaceContainer = palette.backgroundSecondary,
            surfaceContainerHigh = palette.backgroundSecondary,
            surfaceContainerHighest = palette.backgroundSecondary,
            surfaceBright = palette.backgroundSecondary,
            surfaceDim = palette.background,
            surfaceTint = palette.background,
            outline = palette.border,
            outlineVariant = palette.border,
            error = accents.red,
            onError = palette.contentColorOn(accents.red),
            errorContainer = accents.red,
            onErrorContainer = palette.contentColorOn(accents.red),
            inverseSurface = palette.foreground,
            inverseOnSurface = palette.background,
            scrim = Color.Black,
        )
    }
}

private fun contrastRatio(
    a: Color,
    b: Color,
): Float {
    val la = a.luminance() + 0.05f
    val lb = b.luminance() + 0.05f
    return if (la > lb) la / lb else lb / la
}

internal fun Color.readableOn(
    background: Color,
    isDark: Boolean,
    minimum: Float = 4.5f,
): Color {
    val target = if (isDark) Color.White else Color.Black
    var step = 0f
    var candidate = this
    while (step < 1f && contrastRatio(candidate, background) < minimum) {
        step += 0.05f
        candidate = lerp(this, target, step)
    }
    return candidate
}

internal fun NuclearPalette.mutedText(): Color {
    val ceiling = maxOf(4.5f, contrastRatio(foreground, background) * 0.42f)
    var step = 0f
    var candidate = foregroundSecondary
    while (step < 1f && contrastRatio(candidate, background) > ceiling) {
        step += 0.03f
        candidate = lerp(foregroundSecondary, background, step)
    }
    return candidate
}

private val NuclearPalette.paper: Color
    get() = if (isDark) foreground else Color.White

fun NuclearPalette.contentColorOn(background: Color): Color {
    val bg = background.luminance() + 0.05f
    val inkContrast = bg / 0.05f
    val paperContrast = (paper.luminance() + 0.05f) / bg
    return if (inkContrast >= paperContrast) Color.Black else paper
}
