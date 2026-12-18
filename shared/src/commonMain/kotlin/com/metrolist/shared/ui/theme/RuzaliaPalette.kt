/**
 * Ruzalia - Nuclear design language for Metrolist.
 *
 * Single source of truth for the kawai-cartoonish skin.
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import com.metrolist.shared.ui.theme.nuclear.FilterChip
import com.metrolist.shared.ui.theme.nuclear.NuclearAccents
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearMetrics
import com.metrolist.shared.ui.theme.nuclear.NuclearPalette
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.contentColorOn

val RuzaliaPalette: NuclearPalette
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors

val RuzaliaBackground: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.background

val RuzaliaSurface: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.backgroundSecondary

val RuzaliaInput: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.backgroundInput

val RuzaliaForeground: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.foreground

val RuzaliaForegroundSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.foregroundSecondary

val RuzaliaPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.primary

val RuzaliaBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.border

val RuzaliaShadow: Color
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.shadow

val RuzaliaAccents: NuclearAccents
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.colors.accents

val RuzaliaMetrics: NuclearMetrics
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.metrics

val RuzaliaBorderWidth: Dp
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.metrics.borderWidth

val RuzaliaShadowOffset: Dp
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.metrics.shadowOffset

val RuzaliaRadiusSmall: Dp
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.metrics.radiusSmall

val RuzaliaRadiusMedium: Dp
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.metrics.radiusMedium

val RuzaliaRadiusLarge: Dp
    @Composable
    @ReadOnlyComposable
    get() = NuclearTheme.metrics.radiusLarge

val RuzaliaShapes: Shapes = NuclearShapes

val RuzaliaShapeSmall: Shape
    @Composable
    @ReadOnlyComposable
    get() = NuclearShapes.small

val RuzaliaShapeMedium: Shape
    @Composable
    @ReadOnlyComposable
    get() = NuclearShapes.medium

val RuzaliaShapeLarge: Shape
    @Composable
    @ReadOnlyComposable
    get() = NuclearShapes.large

val RuzaliaButtonPrimary = NuclearButtonVariant.Primary
val RuzaliaButtonSecondary = NuclearButtonVariant.Secondary
val RuzaliaButtonTertiary = NuclearButtonVariant.Tertiary
val RuzaliaButtonFlat = NuclearButtonVariant.Flat
val RuzaliaButtonText = NuclearButtonVariant.Text
val RuzaliaButtonGhost = NuclearButtonVariant.Ghost
val RuzaliaButtonDanger = NuclearButtonVariant.Danger

val RuzaliaButtonSizeDefault = NuclearButtonSize.Default
val RuzaliaButtonSizeSmall = NuclearButtonSize.Small
val RuzaliaButtonSizeExtraSmall = NuclearButtonSize.ExtraSmall
val RuzaliaButtonSizeLarge = NuclearButtonSize.Large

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
    interactionSource: MutableInteractionSource? = null,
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
    interactionSource: MutableInteractionSource? = null,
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
    interactionSource: MutableInteractionSource? = null,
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
    interactionSource: MutableInteractionSource? = null,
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

@Composable
@ReadOnlyComposable
fun RuzaliaBorderStroke(color: Color = RuzaliaBorder): BorderStroke = BorderStroke(RuzaliaBorderWidth, color)
