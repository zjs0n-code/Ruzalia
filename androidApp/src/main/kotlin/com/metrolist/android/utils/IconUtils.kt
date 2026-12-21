/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import com.metrolist.android.R
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.app_icon_aurum_dark
import com.metrolist.shared.generated.resources.app_icon_aurum_light
import com.metrolist.shared.generated.resources.app_icon_gradient_dark
import com.metrolist.shared.generated.resources.app_icon_gradient_light
import com.metrolist.shared.generated.resources.app_icon_haze_dark
import com.metrolist.shared.generated.resources.app_icon_haze_light
import com.metrolist.shared.generated.resources.app_icon_leap_dark
import com.metrolist.shared.generated.resources.app_icon_leap_light
import com.metrolist.shared.generated.resources.app_icon_metromallow
import com.metrolist.shared.generated.resources.app_icon_neural_aero
import com.metrolist.shared.generated.resources.app_icon_neural_synth
import com.metrolist.shared.generated.resources.app_icon_original
import com.metrolist.shared.generated.resources.app_icon_rainbow_aurora
import com.metrolist.shared.generated.resources.app_icon_rainbow_spectrum
import com.metrolist.shared.generated.resources.app_icon_ruzalia_aurora
import com.metrolist.shared.generated.resources.app_icon_ruzalia_cherry
import com.metrolist.shared.generated.resources.app_icon_ruzalia_ember
import com.metrolist.shared.generated.resources.app_icon_ruzalia_lagoon
import com.metrolist.shared.generated.resources.app_icon_ruzalia_midnight_pink
import com.metrolist.shared.generated.resources.app_icon_ruzalia_moss
import com.metrolist.shared.generated.resources.app_icon_static
import com.metrolist.shared.generated.resources.app_icon_train_black
import com.metrolist.shared.generated.resources.app_icon_train_white
import com.metrolist.shared.generated.resources.app_icon_zenith_dark
import com.metrolist.shared.generated.resources.app_icon_zenith_light
import com.metrolist.shared.settings.Settings
import org.jetbrains.compose.resources.StringResource

private const val MANIFEST_PACKAGE = "com.metrolist.android"
private val LEGACY_ALIAS_NAMES = listOf("MainActivityDefault", "MainActivityDynamic", "MainActivityDynamicBg")

enum class AppIcon(
    val aliasName: String,
    val labelRes: StringResource,
    @DrawableRes val previewRes: Int,
    @DrawableRes val previewBackgroundRes: Int? = null,
    val enabledByDefault: Boolean = false,
) {
    ORIGINAL(
        aliasName = "MainActivityOriginal",
        labelRes = Res.string.app_icon_original,
        previewRes = R.drawable.ic_launcher_foreground,
        previewBackgroundRes = R.drawable.app_icon_original_background,
        enabledByDefault = true,
    ),
    RUZALIA_MIDNIGHT_PINK(
        aliasName = "MainActivityRuzaliaMidnightPink",
        labelRes = Res.string.app_icon_ruzalia_midnight_pink,
        previewRes = R.drawable.app_icon_ruzalia_midnight_pink_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_ruzalia_midnight_pink_background,
    ),
    RUZALIA_AURORA(
        aliasName = "MainActivityRuzaliaAurora",
        labelRes = Res.string.app_icon_ruzalia_aurora,
        previewRes = R.drawable.app_icon_ruzalia_aurora_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_ruzalia_aurora_background,
    ),
    RUZALIA_EMBER(
        aliasName = "MainActivityRuzaliaEmber",
        labelRes = Res.string.app_icon_ruzalia_ember,
        previewRes = R.drawable.app_icon_ruzalia_ember_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_ruzalia_ember_background,
    ),
    RUZALIA_LAGOON(
        aliasName = "MainActivityRuzaliaLagoon",
        labelRes = Res.string.app_icon_ruzalia_lagoon,
        previewRes = R.drawable.app_icon_ruzalia_lagoon_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_ruzalia_lagoon_background,
    ),
    RUZALIA_MOSS(
        aliasName = "MainActivityRuzaliaMoss",
        labelRes = Res.string.app_icon_ruzalia_moss,
        previewRes = R.drawable.app_icon_ruzalia_moss_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_ruzalia_moss_background,
    ),
    RUZALIA_CHERRY(
        aliasName = "MainActivityRuzaliaCherry",
        labelRes = Res.string.app_icon_ruzalia_cherry,
        previewRes = R.drawable.app_icon_ruzalia_cherry_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_ruzalia_cherry_background,
    ),
    AURUM_DARK(
        aliasName = "MainActivityAurumDark",
        labelRes = Res.string.app_icon_aurum_dark,
        previewRes = R.drawable.app_icon_aurum_dark_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_aurum_dark_background,
    ),
    AURUM_LIGHT(
        aliasName = "MainActivityAurumLight",
        labelRes = Res.string.app_icon_aurum_light,
        previewRes = R.drawable.app_icon_aurum_light_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_aurum_light_background,
    ),
    HAZE_DARK(
        aliasName = "MainActivityHazeDark",
        labelRes = Res.string.app_icon_haze_dark,
        previewRes = R.drawable.app_icon_haze_dark_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_haze_dark_background,
    ),
    ARCTIC_HAZE(
        aliasName = "MainActivityArcticHaze",
        labelRes = Res.string.app_icon_haze_light,
        previewRes = R.drawable.app_icon_arctic_haze_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_arctic_haze_background,
    ),
    LEAP_DARK(
        aliasName = "MainActivityLeapDark",
        labelRes = Res.string.app_icon_leap_dark,
        previewRes = R.drawable.app_icon_leap_dark_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_leap_dark_background,
    ),
    LAVENDER_LEAP(
        aliasName = "MainActivityLavenderLeap",
        labelRes = Res.string.app_icon_leap_light,
        previewRes = R.drawable.app_icon_lavender_leap_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_lavender_leap_background,
    ),
    METROMALLOW(
        aliasName = "MainActivityMetromallow",
        labelRes = Res.string.app_icon_metromallow,
        previewRes = R.drawable.app_icon_metromallow_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_metromallow_background,
    ),
    NEURAL_AERO(
        aliasName = "MainActivityNeuralAero",
        labelRes = Res.string.app_icon_neural_aero,
        previewRes = R.drawable.app_icon_neural_aero_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_neural_aero_background,
    ),
    NEURAL_SYNTH(
        aliasName = "MainActivityNeuralSynth",
        labelRes = Res.string.app_icon_neural_synth,
        previewRes = R.drawable.app_icon_neural_synth_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_neural_synth_background,
    ),
    PRIDE_SPECIAL(
        aliasName = "MainActivityPrideSpecial",
        labelRes = Res.string.app_icon_rainbow_aurora,
        previewRes = R.drawable.app_icon_pride_special_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_pride_special_background,
    ),
    PRIDE_SPECTRUM(
        aliasName = "MainActivityPrideSpectrum",
        labelRes = Res.string.app_icon_rainbow_spectrum,
        previewRes = R.drawable.app_icon_pride_spectrum_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_pride_spectrum_background,
    ),
    STATIC(
        aliasName = "MainActivityKayeStatic",
        labelRes = Res.string.app_icon_static,
        previewRes = R.drawable.app_icon_static_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_static_background,
    ),
    ZENITH_WHITE(
        aliasName = "MainActivityZenithWhite",
        labelRes = Res.string.app_icon_zenith_dark,
        previewRes = R.drawable.app_icon_zenith_white_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_zenith_white_background,
    ),
    ZENITH_BLACK(
        aliasName = "MainActivityZenithBlack",
        labelRes = Res.string.app_icon_zenith_light,
        previewRes = R.drawable.app_icon_zenith_black_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_zenith_black_background,
    ),
    GRADIENT(
        aliasName = "MainActivityGradient",
        labelRes = Res.string.app_icon_gradient_dark,
        previewRes = R.drawable.app_icon_gradient_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_gradient_background,
    ),
    GRADIENT_LIGHT(
        aliasName = "MainActivityGradientLight",
        labelRes = Res.string.app_icon_gradient_light,
        previewRes = R.drawable.app_icon_gradient_light_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_gradient_light_background,
    ),
    TRAIN_BLACK(
        aliasName = "MainActivityTrainBlack",
        labelRes = Res.string.app_icon_train_black,
        previewRes = R.drawable.app_icon_train_black_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_train_black_background,
    ),
    TRAIN_WHITE(
        aliasName = "MainActivityTrainWhite",
        labelRes = Res.string.app_icon_train_white,
        previewRes = R.drawable.app_icon_train_white_adaptive_foreground,
        previewBackgroundRes = R.drawable.app_icon_train_white_background,
    ),
    ;

    companion object {
        fun fromPreference(value: String): AppIcon = entries.firstOrNull { it.name == value } ?: ORIGINAL
    }
}

object IconUtils {
    @Synchronized
    fun syncWithPreference(context: Context) = setIcon(context, AppIcon.fromPreference(Settings.shared.appIcon))

    @Synchronized
    fun setIcon(
        context: Context,
        icon: AppIcon,
    ) {
        val pm = context.packageManager
        val selectedComponent = icon.componentName(context)

        if (!pm.isEnabled(selectedComponent, icon.enabledByDefault)) {
            pm.setComponentEnabledSetting(
                selectedComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
        }

        AppIcon.entries.filterNot { it == icon }.forEach { other ->
            val component = other.componentName(context)
            if (pm.isEnabled(component, other.enabledByDefault)) {
                pm.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }

        LEGACY_ALIAS_NAMES.forEach { aliasName ->
            val component = ComponentName(context, "$MANIFEST_PACKAGE.$aliasName")
            if (pm.getComponentEnabledSetting(component) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    component,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    private fun AppIcon.componentName(context: Context) = ComponentName(context, "$MANIFEST_PACKAGE.$aliasName")

    private fun PackageManager.isEnabled(
        component: ComponentName,
        enabledByDefault: Boolean,
    ): Boolean =
        when (getComponentEnabledSetting(component)) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> enabledByDefault
            else -> false
        }
}
