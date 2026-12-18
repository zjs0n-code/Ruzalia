/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)
@file:Suppress("UNUSED_PARAMETER")

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    shapes: ButtonShapes? = null,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = NuclearButton(
    onClick = onClick,
    modifier = modifier,
    variant = NuclearButtonVariant.Tertiary,
    shape = shape,
    enabled = enabled,
    color = colors?.containerColor,
    contentColor = colors?.contentColor,
    interactionSource = interactionSource,
    content = content,
)

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    shapes: ButtonShapes? = null,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = NuclearButton(
    onClick = onClick,
    modifier = modifier,
    variant = NuclearButtonVariant.Primary,
    shape = shape,
    enabled = enabled,
    color = colors?.containerColor,
    contentColor = colors?.contentColor,
    interactionSource = interactionSource,
    content = content,
)

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    shapes: ButtonShapes? = null,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = NuclearButton(
    onClick = onClick,
    modifier = modifier,
    variant = NuclearButtonVariant.Tertiary,
    shape = shape,
    enabled = enabled,
    color = colors?.containerColor,
    contentColor = colors?.contentColor,
    interactionSource = interactionSource,
    content = content,
)

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    shapes: ButtonShapes? = null,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = NuclearButton(
    onClick = onClick,
    modifier = modifier,
    variant = NuclearButtonVariant.Secondary,
    shape = shape,
    enabled = enabled,
    color = colors?.containerColor,
    contentColor = colors?.contentColor,
    interactionSource = interactionSource,
    content = content,
)
