package com.metrolist.shared.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider
import com.metrolist.shared.ui.theme.nuclear.DefaultNuclearMetrics
import com.metrolist.shared.ui.theme.nuclear.LocalNuclearMetrics
import com.metrolist.shared.ui.theme.nuclear.LocalNuclearPalette
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearThemeId
import com.metrolist.shared.ui.theme.nuclear.nuclearColorScheme
import com.metrolist.shared.ui.theme.nuclear.nuclearTypography

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = remember(useDarkTheme) { NuclearThemeId.Default.palette(dark = useDarkTheme) }
    val colors = nuclearColorScheme(palette)
    val motionScheme = remember { MotionScheme.expressive() }
    CompositionLocalProvider(
        LocalNuclearPalette provides palette,
        LocalNuclearMetrics provides DefaultNuclearMetrics,
    ) {
        MaterialExpressiveTheme(
            colorScheme = animateColorScheme(colors, motionScheme),
            motionScheme = motionScheme,
            typography = nuclearTypography(),
            shapes = NuclearShapes,
            content = { MetrolistHapticsProvider(content) },
        )
    }
}
