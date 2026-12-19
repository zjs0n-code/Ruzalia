/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.model.RepeatMode
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

data class VintagePlayerControlsText(
    val previous: String,
    val play: String,
    val pause: String,
    val next: String,
)

/**
 * Vintage player controls inspired by Navidrome/Navic player UI.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VintagePlayerControls(
    text: VintagePlayerControlsText,
    isPlaying: Boolean,
    isLoading: Boolean,
    onSkipPrevious: (() -> Unit)?,
    onTogglePlay: () -> Unit,
    onSkipNext: (() -> Unit)?,
    onLongSkipPrevious: (() -> Unit)? = null,
    onLongSkipNext: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    sideButtonColor: Color = MaterialTheme.colorScheme.onSurface,
    buttonSize: Dp = 80.dp,
    iconSize: Dp = 64.dp,
    playButtonSize: Dp = buttonSize,
    playIconSize: Dp = iconSize,
    spacing: Dp = 28.dp,
    showLoadingIndicator: Boolean = true,
    isShuffled: Boolean = false,
    onShuffleClick: (() -> Unit)? = null,
    repeatMode: RepeatMode = RepeatMode.OFF,
    onRepeatClick: (() -> Unit)? = null,
    playPauseFocusRequester: FocusRequester? = null,
) {
    val hasSecondaryControls = onShuffleClick != null || onRepeatClick != null
    val haptic = rememberMetrolistHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isPressed) {
        if (!isPressed) {
            if (scale.value != 1f) {
                scale.animateTo(
                    targetValue = 1.2f,
                    animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
                )
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                )
            }
        } else {
            scale.animateTo(0.95f)
        }
    }

    val hapticType =
        if (!isPlaying) {
            HapticEvent.TOGGLE_ON
        } else {
            HapticEvent.TOGGLE_OFF
        }

    Column(
        modifier =
            modifier
                .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val monochrome = Settings.shared.monochromePlayerControls
        val darkBackdrop =
            if (LocalPlayerAdaptiveBackdrop.current) adaptiveBackdropIsDark() else LocalPlayerDarkBackdrop.current
        val playFill =
            if (monochrome) (if (darkBackdrop) Color.White else Color.Black) else MaterialTheme.colorScheme.primaryContainer
        val playInk =
            if (monochrome) (if (darkBackdrop) Color.Black else Color.White) else MaterialTheme.colorScheme.onPrimaryContainer
        val sideFill =
            if (monochrome) {
                if (darkBackdrop) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.14f)
            } else {
                NuclearTheme.colors.backgroundSecondary
            }
        val sideInk =
            if (monochrome) (if (darkBackdrop) Color.White else Color.Black) else NuclearTheme.colors.foreground

        Row(
            modifier =
                Modifier
                    .then(if (hasSecondaryControls) Modifier.widthIn(max = 600.dp).fillMaxWidth() else Modifier)
                    .padding(horizontal = 8.dp),
            horizontalArrangement = if (hasSecondaryControls) Arrangement.SpaceBetween else Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onShuffleClick != null) {
                NuclearIconButton(
                    onClick = onShuffleClick,
                    enabled = enabled,
                    variant = if (isShuffled) NuclearButtonVariant.Primary else NuclearButtonVariant.Tertiary,
                    color = if (isShuffled) playFill else sideFill,
                    contentColor = if (isShuffled) playInk else sideInk,
                    size = 44.dp,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.tvFocusHighlight(NuclearShapes.medium),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Rounded.Shuffle,
                        contentDescription = stringResource(Res.string.shuffle),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            NuclearIconButton(
                onClick = { onSkipPrevious?.invoke() },
                enabled = enabled && onSkipPrevious != null,
                variant = NuclearButtonVariant.Tertiary,
                color = sideFill,
                contentColor = sideInk,
                size = buttonSize.coerceAtMost(56.dp),
                shape = NuclearShapes.medium,
                modifier =
                    Modifier
                        .tvFocusHighlight(NuclearShapes.medium)
                        .episodeLongPress(enabled && onSkipPrevious != null, forward = false, action = onLongSkipPrevious),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.SkipPrevious,
                    contentDescription = text.previous,
                    modifier = Modifier.size(iconSize.coerceAtMost(32.dp)),
                )
            }

            NuclearIconButton(
                onClick = {
                    haptic.perform(hapticType)
                    onTogglePlay()
                },
                enabled = enabled,
                variant = NuclearButtonVariant.Primary,
                color = playFill,
                contentColor = playInk,
                size = playButtonSize.coerceAtMost(72.dp),
                shape = NuclearShapes.large,
                interactionSource = interactionSource,
                modifier =
                    Modifier
                        .scale(scale.value)
                        .tvFocusHighlight(NuclearShapes.large)
                        .then(
                            if (playPauseFocusRequester != null) Modifier.focusRequester(playPauseFocusRequester) else Modifier,
                        ),
            ) {
                if (isLoading && showLoadingIndicator) {
                    val loadingText = stringResource(Res.string.loading)
                    LoadingIndicator(
                        modifier =
                            Modifier
                                .size((playIconSize * 0.6f).coerceIn(20.dp, 36.dp))
                                .semantics { contentDescription = loadingText },
                        color = playInk,
                    )
                } else {
                    Icon(
                        imageVector = if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) text.pause else text.play,
                        modifier = Modifier.size(playIconSize.coerceAtMost(40.dp)),
                    )
                }
            }

            NuclearIconButton(
                onClick = { onSkipNext?.invoke() },
                enabled = enabled && onSkipNext != null,
                variant = NuclearButtonVariant.Tertiary,
                color = sideFill,
                contentColor = sideInk,
                size = buttonSize.coerceAtMost(56.dp),
                shape = NuclearShapes.medium,
                modifier =
                    Modifier
                        .tvFocusHighlight(NuclearShapes.medium)
                        .episodeLongPress(enabled && onSkipNext != null, forward = true, action = onLongSkipNext),
            ) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.SkipNext,
                    contentDescription = text.next,
                    modifier = Modifier.size(iconSize.coerceAtMost(32.dp)),
                )
            }

            if (onRepeatClick != null) {
                val repeatDescription = repeatContentDescription(repeatMode)
                val active = repeatMode != RepeatMode.OFF
                NuclearIconButton(
                    onClick = onRepeatClick,
                    enabled = enabled,
                    variant = if (active) NuclearButtonVariant.Primary else NuclearButtonVariant.Tertiary,
                    color = if (active) playFill else sideFill,
                    contentColor = if (active) playInk else sideInk,
                    size = 44.dp,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.tvFocusHighlight(NuclearShapes.medium).semantics { stateDescription = repeatDescription },
                ) {
                    Icon(
                        imageVector =
                            if (repeatMode == RepeatMode.ONE) MetrolistIcons.Rounded.RepeatOne else MetrolistIcons.Rounded.Repeat,
                        contentDescription = stringResource(Res.string.repeat),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}
