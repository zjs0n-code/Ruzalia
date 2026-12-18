/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)
@file:Suppress("UNUSED_PARAMETER")

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors? = null,
    shapes: IconButtonShapes? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    NuclearIconButton(
        onClick = onClick,
        modifier = modifier,
        variant = NuclearButtonVariant.Tertiary,
        size = 48.dp,
        enabled = enabled,
        color = colors?.containerColor?.takeIf { it != Color.Unspecified && it != Color.Transparent },
        contentColor = colors?.contentColor?.takeIf { it != Color.Unspecified },
        interactionSource = interactionSource,
    ) {
        content()
    }
}
