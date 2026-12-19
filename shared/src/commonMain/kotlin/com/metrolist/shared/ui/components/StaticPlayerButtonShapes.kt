@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.player.asStaticShape
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.contentColorOn

internal fun ToggleButtonShapes.withStaticCorners(): ToggleButtonShapes =
    copy(
        shape = NuclearShapes.medium.asStaticShape(),
        pressedShape = NuclearShapes.medium.asStaticShape(),
        checkedShape = NuclearShapes.medium.asStaticShape(),
    )

@Composable
internal fun playerGroupButtonShapes(
    @Suppress("UNUSED_PARAMETER") leading: Boolean,
    @Suppress("UNUSED_PARAMETER") trailing: Boolean,
): ToggleButtonShapes =
    ButtonGroupDefaults.connectedLeadingButtonShapes(
        shape = NuclearShapes.medium,
        pressedShape = NuclearShapes.medium,
        checkedShape = NuclearShapes.medium,
    )

/** Width of an icon-only button in a player group of the given height. */
internal fun playerGroupButtonWidth(height: Dp): Dp = height + 8.dp

/**
 * One button of the player's action row (queue, lyrics, sleep timer, shuffle, repeat, etc.).
 * Unchecked: full-opacity primaryContainer fill. Checked: inverted foreground/background.
 */
@Composable
fun PlayerGroupToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    @Suppress("UNUSED_PARAMETER") leading: Boolean,
    @Suppress("UNUSED_PARAMETER") trailing: Boolean,
    height: Dp,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val colorSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val activeFill = NuclearTheme.colors.primary
    val activeContent = NuclearTheme.colors.contentColorOn(activeFill)
    val containerColor by animateColorAsState(
        targetValue = if (checked) activeFill else NuclearTheme.colors.backgroundSecondary,
        animationSpec = colorSpec,
    )
    val contentColor by animateColorAsState(
        targetValue = if (checked) activeContent else NuclearTheme.colors.foreground,
        animationSpec = colorSpec,
    )
    val shape = NuclearShapes.medium
    NuclearSurface(
        onClick = { onCheckedChange(!checked) },
        enabled = enabled,
        modifier = modifier.height(height + NuclearTheme.metrics.shadowOffset),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        shadow = true,
        interactionSource = interactionSource,
        contentPadding = contentPadding,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
