/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.nuclearHardShadow

private val FloatingBarElementSize = 44.dp

/** Modifier that makes any top-bar action match nuclear's framed square button. */
@Composable
fun Modifier.floatingBarCircle(): Modifier =
    this
        .size(FloatingBarElementSize)
        .nuclearHardShadow(NuclearShapes.medium, NuclearTheme.colors.shadow, NuclearTheme.metrics.shadowOffset)
        .background(NuclearTheme.colors.backgroundSecondary, NuclearShapes.medium)
        .border(NuclearTheme.metrics.borderWidth, NuclearTheme.colors.border, NuclearShapes.medium)

/**
 * Icon button used by the top bar. Always renders as a nuclear framed push button
 * matching Ruzália's original top bar chrome.
 */
@Composable
fun TopBarIconButton(
    onClick: () -> Unit,
    @Suppress("UNUSED_PARAMETER") floating: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    NuclearIconButton(
        onClick = onClick,
        variant = NuclearButtonVariant.Tertiary,
        size = FloatingBarElementSize,
        shape = NuclearShapes.medium,
        modifier = modifier,
    ) {
        content()
    }
}

/**
 * Floating top bar: a framed nuclear title card followed by separate square action buttons.
 */
@Composable
fun FloatingTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets.exclude(WindowInsets.captionBar))
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NuclearSurface(
            modifier = Modifier.weight(1f).height(46.dp),
            shape = NuclearShapes.medium,
            color = NuclearTheme.colors.backgroundSecondary,
            contentColor = NuclearTheme.colors.foreground,
            shadow = true,
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                title()
                CompositionLocalProvider(LocalContentColor provides NuclearTheme.colors.foregroundSecondary) {
                    Row(modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)) { subtitle() }
                }
            }
        }
        actions()
    }
}
