/**
 * Ruzalia - Nuclear design language for Metrolist.
 *
 * Single source of truth for the kawai-cartoonish skin. Everything added to
 * the app should route through these tokens so new UI keeps the same corner
 * radii, press feedback, border weight and colour pairing as the rest of the
 * screen.
 *
 * Values mirror ui/theme/nuclear/ and are intentionally not duplicated where
 * they already exist - this file re-exports and names them so call sites read
 * like a style guide rather than hunting through Compose locals.
 */

package com.metrolist.music.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.music.ui.theme.nuclear.FilterChip
import com.metrolist.music.ui.theme.nuclear.NuclearAccents
import com.metrolist.music.ui.theme.nuclear.NuclearButton
import com.metrolist.music.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.music.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.music.ui.theme.nuclear.NuclearIconButton
import com.metrolist.music.ui.theme.nuclear.NuclearMetrics
import com.metrolist.music.ui.theme.nuclear.NuclearPalette
import com.metrolist.music.ui.theme.nuclear.NuclearShapes
import com.metrolist.music.ui.theme.nuclear.NuclearSurface
import com.metrolist.music.ui.theme.nuclear.NuclearTheme
import com.metrolist.music.ui.theme.nuclear.NuclearTypography
import com.metrolist.music.ui.theme.nuclear.contentColorOn

// ┌─────────────────────────────────────────────────────────────────────────┐
// │ COLOURS                                                                 │
// └─────────────────────────────────────────────────────────────────────────┘

/** Resolved nuclear palette for the current theme + light/dark mode. */
val RuzaliaPalette: NuclearPalette
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors

/** Background (the page). Light: #FFFADADF, dark: #261519 (DEFAULT preset). */
val RuzaliaBackground: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.background

/** Raised card / panel fill. Light: #FFFFFF, dark: #351F24 (DEFAULT preset). */
val RuzaliaSurface: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.backgroundSecondary

/** Recessed input fill. Light/Dark: #FFFFFF / #12080A-ish per preset. */
val RuzaliaInput: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.backgroundInput

/** Primary text colour. Light: #000000, dark: #E3DCDD (DEFAULT preset). */
val RuzaliaForeground: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.foreground

/** Secondary / muted text colour (DEFAULT preset). */
val RuzaliaForegroundSecondary: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.foregroundSecondary

/** Primary brand colour (candy pink #FF9CB4 light, #92495B dark). */
val RuzaliaPrimary: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.primary

/** Drawn outline colour. Light: #000000, dark: #72545A (DEFAULT preset). */
val RuzaliaBorder: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.border

/** Hard offset shadow colour (auto-picked per luminance separation). */
val RuzaliaShadow: Color
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.shadow

/** Seven fixed accent hues. */
val RuzaliaAccents: NuclearAccents
    @Composable @ReadOnlyComposable get() = NuclearTheme.colors.accents

// ┌─────────────────────────────────────────────────────────────────────────┐
// │ GEOMETRY                                                                │
// └─────────────────────────────────────────────────────────────────────────┘

/** Resolved nuclear metrics for the current theme. */
val RuzaliaMetrics: NuclearMetrics
    @Composable @ReadOnlyComposable get() = NuclearTheme.metrics

/** Drawn border weight on every panel. 2.dp. */
val RuzaliaBorderWidth: Dp
    @Composable @ReadOnlyComposable get() = NuclearTheme.metrics.borderWidth

/** Hard shadow offset down-and-right. 2.dp. */
val RuzaliaShadowOffset: Dp
    @Composable @ReadOnlyComposable get() = NuclearTheme.metrics.shadowOffset

/** Small corner radius. 4.dp. */
val RuzaliaRadiusSmall: Dp
    @Composable @ReadOnlyComposable get() = NuclearTheme.metrics.radiusSmall

/** Medium corner radius (default card/button). 8.dp. */
val RuzaliaRadiusMedium: Dp
    @Composable @ReadOnlyComposable get() = NuclearTheme.metrics.radiusMedium

/** Large corner radius. 12.dp. */
val RuzaliaRadiusLarge: Dp
    @Composable @ReadOnlyComposable get() = NuclearTheme.metrics.radiusLarge

/** Material 3 shapes carrying the nuclear radii. */
val RuzaliaShapes: Shapes
    get() = NuclearShapes

/** RoundedCornerShape at the small radius. */
val RuzaliaShapeSmall: Shape
    get() = NuclearShapes.small

/** RoundedCornerShape at the medium radius. */
val RuzaliaShapeMedium: Shape
    get() = NuclearShapes.medium

/** RoundedCornerShape at the large radius. */
val RuzaliaShapeLarge: Shape
    get() = NuclearShapes.large

// ┌─────────────────────────────────────────────────────────────────────────┐
// │ BUTTONS                                                                 │
// └─────────────────────────────────────────────────────────────────────────┘

/** Filled call-to-action, casts shadow, presses into it. */
val RuzaliaButtonPrimary = NuclearButtonVariant.Primary

/** Page-coloured fill, quieter but weighted. */
val RuzaliaButtonSecondary = NuclearButtonVariant.Secondary

/** Card-coloured fill, sits directly on the page. */
val RuzaliaButtonTertiary = NuclearButtonVariant.Tertiary

/** Primary fill without shadow, for inside an already-raised panel. */
val RuzaliaButtonFlat = NuclearButtonVariant.Flat

/** No fill, no outline - a link that happens to be a button. */
val RuzaliaButtonText = NuclearButtonVariant.Text

/** Outline only, inherits surrounding content colour. */
val RuzaliaButtonGhost = NuclearButtonVariant.Ghost

/** Destructive, filled with accent red. */
val RuzaliaButtonDanger = NuclearButtonVariant.Danger

/** Default 40×16dp. */
val RuzaliaButtonSizeDefault = NuclearButtonSize.Default

/** Small 36×12dp. */
val RuzaliaButtonSizeSmall = NuclearButtonSize.Small

/** ExtraSmall 32×8dp. */
val RuzaliaButtonSizeExtraSmall = NuclearButtonSize.ExtraSmall

/** Large 44×32dp. */
val RuzaliaButtonSizeLarge = NuclearButtonSize.Large

// ┌─────────────────────────────────────────────────────────────────────────┐
// │ PRESS FEEDBACK                                                          │
// └─────────────────────────────────────────────────────────────────────────┘

/** How long a tap stays pressed on screen after the finger lifts. 90ms. */
val RuzaliaMinPressMillis = 90L

/** How long the face takes to slide back off its shadow. 110ms. */
val RuzaliaPressReleaseMillis = 110

// ┌─────────────────────────────────────────────────────────────────────────┐
// │ COMPOSABLE RECIPES                                                      │
// └─────────────────────────────────────────────────────────────────────────┘

/** Panel with drawn outline, hard shadow and press-into-shadow feedback. */
@Composable
fun RuzaliaSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = RuzaliaSurface,
    contentColor: Color = NuclearTheme.colors.contentColorOn(color),
    borderColor: Color = RuzaliaBorder,
    borderWidth: Dp = RuzaliaBorderWidth,
    shadow: Boolean = true,
    shadowColor: Color = RuzaliaShadow,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.TopStart,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    NuclearSurface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        shadow = shadow,
        shadowColor = shadowColor,
        enabled = enabled,
        onClick = onClick,
        onLongClick = onLongClick,
        contentPadding = contentPadding,
        contentAlignment = contentAlignment,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Button with nuclear fill, border, shadow and press feedback. */
@Composable
fun RuzaliaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NuclearButtonVariant = RuzaliaButtonPrimary,
    size: NuclearButtonSize = RuzaliaButtonSizeDefault,
    shape: Shape = MaterialTheme.shapes.medium,
    enabled: Boolean = true,
    color: Color? = null,
    contentColor: Color? = null,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    NuclearButton(
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size,
        shape = shape,
        enabled = enabled,
        color = color,
        contentColor = contentColor,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Square icon button with nuclear weight and press feedback. */
@Composable
fun RuzaliaIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NuclearButtonVariant = NuclearButtonVariant.Tertiary,
    size: Dp = 48.dp,
    shape: Shape = MaterialTheme.shapes.medium,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    color: Color? = null,
    contentColor: Color? = null,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    NuclearIconButton(
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size,
        shape = shape,
        enabled = enabled,
        onLongClick = onLongClick,
        color = color,
        contentColor = contentColor,
        interactionSource = interactionSource,
        content = content,
    )
}

/** Card wearing nuclear's panel (outline + hard shadow, no blur). */
@Composable
fun RuzaliaCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color? = null,
    contentColor: Color? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedColor = color ?: RuzaliaSurface
    NuclearSurface(
        modifier = modifier,
        shape = shape,
        color = resolvedColor,
        contentColor = contentColor ?: NuclearTheme.colors.contentColorOn(resolvedColor),
        enabled = enabled,
        onClick = onClick,
    ) {
        Column(content = content)
    }
}

/** Small selectable chip using nuclear's Primary / Tertiary pairing. */
@Composable
fun RuzaliaFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = shape,
        interactionSource = interactionSource,
    )
}

/** Stroke width for a BorderStroke drawn at nuclear's border weight. */
@Composable
@ReadOnlyComposable
fun RuzaliaBorderStroke(color: Color = RuzaliaBorder): BorderStroke =
    BorderStroke(RuzaliaBorderWidth, color)

// ┌─────────────────────────────────────────────────────────────────────────┐
// │ TYPOGRAPHY                                                              │
// └─────────────────────────────────────────────────────────────────────────┘

/** Nuclear typography (Bricolage Grotesque headings, DM Sans body). */
val RuzaliaTypography = NuclearTypography
