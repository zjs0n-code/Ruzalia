/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.settings

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.done
import com.metrolist.shared.generated.resources.nuclear_pick_color
import com.metrolist.shared.generated.resources.nuclear_pick_color_desc
import com.metrolist.shared.generated.resources.nuclear_theme_custom
import com.metrolist.shared.generated.resources.nuclear_themes
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearColorPicker
import com.metrolist.shared.ui.theme.nuclear.NuclearDefaultSeedColor
import com.metrolist.shared.ui.theme.nuclear.NuclearPalette
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.NuclearThemeId
import com.metrolist.shared.ui.theme.nuclear.NuclearThemeMode
import com.metrolist.shared.ui.theme.nuclear.resolveNuclearThemeId
import com.metrolist.shared.ui.theme.nuclear.resolveNuclearThemeMode
import com.metrolist.shared.ui.theme.nuclear.seedPalette
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NuclearThemeSetting(modifier: Modifier = Modifier) {
    val settings = Settings.shared
    val themeMode = resolveNuclearThemeMode(settings.nuclearThemeMode)
    val selectedPreset = resolveNuclearThemeId(settings.nuclearTheme)
    val seedColor =
        if (settings.nuclearSeedColor == 0) NuclearDefaultSeedColor else Color(settings.nuclearSeedColor)
    val previewDark = settings.getCurrentThemeIsDark()
    var pickingSeed by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.nuclear_themes),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) {
            items(NuclearThemeId.entries) { theme ->
                val name = stringResource(theme.labelRes)
                NuclearThemeSwatch(
                    name = name,
                    palette = theme.palette(dark = previewDark),
                    isSelected = themeMode == NuclearThemeMode.PRESET && theme == selectedPreset,
                    onClick = {
                        settings.nuclearTheme = theme.name
                        settings.nuclearThemeMode = NuclearThemeMode.PRESET.name
                    },
                )
            }

            item {
                NuclearThemeSwatch(
                    name = stringResource(Res.string.nuclear_theme_custom),
                    palette = seedPalette(seedColor, previewDark),
                    isSelected = themeMode == NuclearThemeMode.SEED,
                    onClick = {
                        if (settings.nuclearSeedColor == 0) {
                            settings.nuclearSeedColor = seedColor.toArgb()
                        }
                        settings.nuclearThemeMode = NuclearThemeMode.SEED.name
                        pickingSeed = true
                    },
                )
            }
        }
    }

    if (pickingSeed) {
        BasicAlertDialog(onDismissRequest = { pickingSeed = false }) {
            NuclearSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = NuclearShapes.large,
                contentPadding = PaddingValues(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(Res.string.nuclear_pick_color),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(Res.string.nuclear_pick_color_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    NuclearColorPicker(
                        color = seedColor,
                        onColorChange = { picked ->
                            settings.nuclearSeedColor = picked.toArgb()
                            settings.nuclearThemeMode = NuclearThemeMode.SEED.name
                        },
                    )
                    Spacer(Modifier.height(4.dp))
                    NuclearButton(
                        onClick = { pickingSeed = false },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(Res.string.done))
                    }
                }
            }
        }
    }
}

@Composable
private fun NuclearThemeSwatch(
    name: String,
    palette: NuclearPalette,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "nuclearSwatchScale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier =
            Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        NuclearSurface(
            modifier = Modifier.size(64.dp).semantics { contentDescription = name },
            color = palette.background,
            borderColor = palette.border,
            shadowColor = palette.border,
            onClick = onClick,
            contentPadding = PaddingValues(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(MaterialTheme.shapes.small)
                        .background(palette.primary)
                        .border(NuclearTheme.metrics.borderWidth, palette.border, MaterialTheme.shapes.small),
            )
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isSelected) FontWeight(800) else FontWeight.Normal,
        )
    }
}
