/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.settings.Settings

val NuclearDefaultSeedColor = Color(0xFFFF9CB4)

fun resolveNuclearThemeMode(raw: String): NuclearThemeMode =
    NuclearThemeMode.entries.firstOrNull { it.name == raw } ?: NuclearThemeMode.PRESET

fun resolveNuclearThemeId(raw: String): NuclearThemeId = NuclearThemeId.entries.firstOrNull { it.name == raw } ?: NuclearThemeId.Default

fun resolveNuclearPalette(
    dark: Boolean,
    modeRaw: String = Settings.shared.nuclearThemeMode,
    presetRaw: String = Settings.shared.nuclearTheme,
    seedColorArgb: Int = Settings.shared.nuclearSeedColor,
    customThemeJson: String = Settings.shared.nuclearCustomTheme,
): NuclearPalette {
    val mode = resolveNuclearThemeMode(modeRaw)
    val preset = resolveNuclearThemeId(presetRaw)
    val seedColor = if (seedColorArgb == 0) NuclearDefaultSeedColor else Color(seedColorArgb)
    return when (mode) {
        NuclearThemeMode.PRESET -> preset.palette(dark)
        NuclearThemeMode.SEED -> seedPalette(seedColor, dark)
        NuclearThemeMode.CUSTOM -> NuclearThemeFile.decodeOrNull(customThemeJson)?.palette(dark) ?: preset.palette(dark)
    }
}

@Composable
fun rememberNuclearPalette(dark: Boolean): NuclearPalette {
    val modeRaw = Settings.shared.nuclearThemeMode
    val presetRaw = Settings.shared.nuclearTheme
    val seedColorArgb = Settings.shared.nuclearSeedColor
    val customThemeJson = Settings.shared.nuclearCustomTheme
    return remember(modeRaw, presetRaw, seedColorArgb, customThemeJson, dark) {
        resolveNuclearPalette(
            dark = dark,
            modeRaw = modeRaw,
            presetRaw = presetRaw,
            seedColorArgb = seedColorArgb,
            customThemeJson = customThemeJson,
        )
    }
}

fun NuclearPalette.withPureBlack(apply: Boolean): NuclearPalette =
    if (apply) {
        copy(background = Color.Black, backgroundInput = Color.Black)
    } else {
        this
    }

fun ColorScheme.applyNuclearPureBlack(apply: Boolean): ColorScheme =
    if (apply) {
        copy(
            surface = Color.Black,
            background = Color.Black,
            surfaceContainerLow = Color.Black,
            surfaceDim = Color.Black,
            surfaceTint = Color.Black,
        )
    } else {
        this
    }
