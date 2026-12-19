/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Typefaces are Bricolage Grotesque, DM Sans and Space Mono, the three
 * families nuclear names in --font-family-heading / --font-family /
 * --font-family-mono. All three are SIL Open Font License; see
 * composeResources/files/licenses/nuclear-fonts/.
 */

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.bricolage_grotesque
import com.metrolist.shared.generated.resources.dm_sans
import com.metrolist.shared.generated.resources.space_mono_regular
import com.metrolist.shared.ui.theme.currentAppLocaleList
import org.jetbrains.compose.resources.Font

@Composable
fun rememberNuclearDMSans(): FontFamily {
    val regular = Font(Res.font.dm_sans, FontWeight(400), variationSettings = FontVariation.Settings(FontVariation.weight(400)))
    val medium = Font(Res.font.dm_sans, FontWeight(500), variationSettings = FontVariation.Settings(FontVariation.weight(500)))
    val bold = Font(Res.font.dm_sans, FontWeight(700), variationSettings = FontVariation.Settings(FontVariation.weight(700)))
    return remember(regular, medium, bold) { FontFamily(regular, medium, bold) }
}

@Composable
fun rememberNuclearBricolageGrotesque(): FontFamily {
    val bold = Font(Res.font.bricolage_grotesque, FontWeight(700), variationSettings = FontVariation.Settings(FontVariation.weight(700)))
    val extraBold =
        Font(
            Res.font.bricolage_grotesque,
            FontWeight(800),
            variationSettings = FontVariation.Settings(FontVariation.weight(800)),
        )
    return remember(bold, extraBold) { FontFamily(bold, extraBold) }
}

@Composable
fun rememberNuclearSpaceMono(): FontFamily {
    val regular = Font(Res.font.space_mono_regular, FontWeight.Normal)
    return remember(regular) { FontFamily(regular) }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun nuclearTypography(localeList: LocaleList = currentAppLocaleList()): Typography {
    val bricolage = rememberNuclearBricolageGrotesque()
    val dmSans = rememberNuclearDMSans()
    return remember(bricolage, dmSans, localeList) {
        val displayLarge =
            TextStyle(
                fontFamily = bricolage,
                fontWeight = FontWeight(800),
                fontSize = 57.sp,
                lineHeight = 64.sp,
                letterSpacing = (-1.0).sp,
                localeList = localeList,
            )
        val displayMedium =
            TextStyle(
                fontFamily = bricolage,
                fontWeight = FontWeight(800),
                fontSize = 45.sp,
                lineHeight = 52.sp,
                letterSpacing = (-0.75).sp,
                localeList = localeList,
            )
        val displaySmall =
            TextStyle(
                fontFamily = bricolage,
                fontWeight = FontWeight(800),
                fontSize = 36.sp,
                lineHeight = 44.sp,
                letterSpacing = (-0.5).sp,
                localeList = localeList,
            )
        val headlineLarge =
            TextStyle(
                fontFamily = bricolage,
                fontWeight = FontWeight(800),
                fontSize = 32.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.5).sp,
                localeList = localeList,
            )
        val headlineMedium =
            TextStyle(
                fontFamily = bricolage,
                fontWeight = FontWeight(800),
                fontSize = 28.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.4).sp,
                localeList = localeList,
            )
        val headlineSmall =
            TextStyle(
                fontFamily = bricolage,
                fontWeight = FontWeight(700),
                fontSize = 24.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.25).sp,
                localeList = localeList,
            )
        val titleLarge =
            TextStyle(
                fontFamily = bricolage,
                fontWeight = FontWeight(700),
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.25).sp,
                localeList = localeList,
            )
        val titleMedium =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(700),
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.15.sp,
                localeList = localeList,
            )
        val titleSmall =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(700),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp,
                localeList = localeList,
            )
        val bodyLarge =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(400),
                fontSize = 16.sp,
                lineHeight = 24.sp,
                letterSpacing = 0.5.sp,
                localeList = localeList,
            )
        val bodyMedium =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(400),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.25.sp,
                localeList = localeList,
            )
        val bodySmall =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(400),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.4.sp,
                localeList = localeList,
            )
        val labelLarge =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(700),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.1.sp,
                localeList = localeList,
            )
        val labelMedium =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(700),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.5.sp,
                localeList = localeList,
            )
        val labelSmall =
            TextStyle(
                fontFamily = dmSans,
                fontWeight = FontWeight(500),
                fontSize = 11.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.5.sp,
                localeList = localeList,
            )
        Typography(
            fontFamily = dmSans,
            displayLarge = displayLarge,
            displayMedium = displayMedium,
            displaySmall = displaySmall,
            headlineLarge = headlineLarge,
            headlineMedium = headlineMedium,
            headlineSmall = headlineSmall,
            titleLarge = titleLarge,
            titleMedium = titleMedium,
            titleSmall = titleSmall,
            bodyLarge = bodyLarge,
            bodyMedium = bodyMedium,
            bodySmall = bodySmall,
            labelLarge = labelLarge,
            labelMedium = labelMedium,
            labelSmall = labelSmall,
            displayLargeEmphasized = displayLarge,
            displayMediumEmphasized = displayMedium,
            displaySmallEmphasized = displaySmall,
            headlineLargeEmphasized = headlineLarge,
            headlineMediumEmphasized = headlineMedium,
            headlineSmallEmphasized = headlineSmall.copy(fontWeight = FontWeight(800)),
            titleLargeEmphasized = titleLarge.copy(fontWeight = FontWeight(800)),
            titleMediumEmphasized = titleMedium,
            titleSmallEmphasized = titleSmall,
            bodyLargeEmphasized = bodyLarge.copy(fontWeight = FontWeight(700)),
            bodyMediumEmphasized = bodyMedium.copy(fontWeight = FontWeight(700)),
            bodySmallEmphasized = bodySmall.copy(fontWeight = FontWeight(700)),
            labelLargeEmphasized = labelLarge,
            labelMediumEmphasized = labelMedium,
            labelSmallEmphasized = labelSmall.copy(fontWeight = FontWeight(700)),
        )
    }
}
