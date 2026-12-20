/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.app.UiModeManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.utils.isAndroidTv
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.FocusOutlineProvider
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider
import com.metrolist.shared.ui.theme.DefaultThemeColor
import com.metrolist.shared.ui.theme.LocalPlayerArtworkAccentColor
import com.metrolist.shared.ui.theme.LocalPlayerDarkThemeColorScheme
import com.metrolist.shared.ui.theme.MetrolistShapes
import com.metrolist.shared.ui.theme.ThemeColorExtractor
import com.metrolist.shared.ui.theme.animateColorScheme
import com.metrolist.shared.ui.theme.nuclear.DefaultNuclearMetrics
import com.metrolist.shared.ui.theme.nuclear.LocalNuclearMetrics
import com.metrolist.shared.ui.theme.nuclear.LocalNuclearPalette
import com.metrolist.shared.ui.theme.nuclear.applyNuclearPureBlack
import com.metrolist.shared.ui.theme.nuclear.nuclearColorScheme
import com.metrolist.shared.ui.theme.nuclear.rememberNuclearPalette
import com.metrolist.shared.ui.theme.nuclear.withPureBlack
import timber.log.Timber

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    themeColorFromArtwork: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val lightStatusBars = SystemBarAppearance.playerLightStatusBars ?: (!darkTheme && SystemBarAppearance.imageOwners == 0)
    SideEffect {
        context.findActivity()?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightStatusBars
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    val isTv = remember(context) { context.isAndroidTv() }
    val applyPureBlack = darkTheme && pureBlack
    val basePalette = rememberNuclearPalette(darkTheme)
    val effectivePalette = remember(basePalette, applyPureBlack) { basePalette.withPureBlack(applyPureBlack) }
    val playerDarkPalette = rememberNuclearPalette(true).withPureBlack(pureBlack)
    val accentOverride = themeColor.takeIf { themeColorFromArtwork }

    val baseColorScheme = nuclearColorScheme(effectivePalette)
    val colorScheme =
        remember(baseColorScheme, applyPureBlack) {
            baseColorScheme.applyNuclearPureBlack(applyPureBlack)
        }
    val playerDarkColorScheme =
        nuclearColorScheme(playerDarkPalette)
            .let { scheme -> remember(scheme, pureBlack) { scheme.applyNuclearPureBlack(pureBlack) } }

    val motionScheme = remember { MotionScheme.expressive() }
    val animatedColorScheme = animateColorScheme(colorScheme, motionScheme)
    val background = colorScheme.surface.toArgb()
    DisposableEffect(context, background) {
        context.findActivity()?.window?.setBackgroundDrawable(background.toDrawable())
        onDispose { }
    }

    CompositionLocalProvider(
        LocalNuclearPalette provides effectivePalette,
        LocalNuclearMetrics provides DefaultNuclearMetrics,
        LocalPlayerDarkThemeColorScheme provides playerDarkColorScheme,
        LocalPlayerArtworkAccentColor provides accentOverride,
    ) {
        MaterialExpressiveTheme(
            colorScheme = animatedColorScheme,
            typography = getAppTypography(),
            shapes = MetrolistShapes,
            motionScheme = motionScheme,
        ) {
            CompositionLocalProvider(LocalIsTv provides isTv) {
                MetrolistHapticsProvider {
                    FocusOutlineProvider(enabled = isTv, content = content)
                }
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
private fun rememberSystemContrast(context: Context): Float = 0f

@Suppress("unused")
private fun unusedThemeKeep() {
    Timber.tag("NuclearTheme")
}

fun Bitmap.extractThemeColor(): Color =
    ThemeColorExtractor().extractSeedColor(this).let { if (it == Color.Unspecified) DefaultThemeColor else it }

fun Bitmap.extractArtworkThemeColor(): Color? = ThemeColorExtractor().extractSeedColor(this).takeUnless { it == Color.Unspecified }

internal object SystemBarAppearance {
    var imageOwners by mutableIntStateOf(0)
    var playerLightStatusBars by mutableStateOf<Boolean?>(null)
}
