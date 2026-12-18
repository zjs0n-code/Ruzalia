/**
 * Ruzalia - Nuclear design language for Metrolist.
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:Suppress("UNUSED_PARAMETER")

package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: CardColors? = null,
    elevation: CardElevation? = null,
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) = NuclearCardImpl(
    onClick = null,
    modifier = modifier,
    shape = shape,
    color = colors?.containerColor,
    contentColor = colors?.contentColor,
    content = content,
)

@Composable
fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: CardColors? = null,
    elevation: CardElevation? = null,
    border: BorderStroke? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) = NuclearCardImpl(
    onClick = onClick,
    enabled = enabled,
    modifier = modifier,
    shape = shape,
    color = colors?.containerColor,
    contentColor = colors?.contentColor,
    content = content,
)

@Composable
fun ElevatedCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: CardColors? = null,
    elevation: CardElevation? = null,
    content: @Composable ColumnScope.() -> Unit,
) = NuclearCardImpl(
    onClick = null,
    modifier = modifier,
    shape = shape,
    color = colors?.containerColor,
    contentColor = colors?.contentColor,
    content = content,
)

@Composable
private fun NuclearCardImpl(
    onClick: (() -> Unit)?,
    modifier: Modifier,
    shape: Shape,
    color: Color?,
    contentColor: Color?,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val fill = color?.takeIf { it != Color.Unspecified } ?: NuclearTheme.colors.backgroundSecondary
    NuclearSurface(
        modifier = modifier,
        shape = shape,
        color = fill,
        contentColor =
            contentColor?.takeIf { it != Color.Unspecified }
                ?: NuclearTheme.colors.contentColorOn(fill),
        enabled = enabled,
        onClick = onClick,
    ) {
        Column(content = content)
    }
}
