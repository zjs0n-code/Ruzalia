package com.metrolist.shared.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.components.DropdownMenuPopup
import com.metrolist.shared.ui.components.Scrollbar
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.tv.RequestTvFocus
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.utils.verticalScrollWithDrag

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> BoxScope.ExpressiveSelectionMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    optionLabel: @Composable (T) -> String,
    anchorOffset: IntOffset = IntOffset.Zero,
    optionIcon: (@Composable (T) -> Unit)? = null,
    optionSupportingText: (@Composable (T) -> String?)? = null,
    optionEnabled: (T) -> Boolean = { true },
) {
    val haptic = rememberMetrolistHaptics()
    Box(
        Modifier.matchParentSize().layout { measurable, constraints ->
            val placeable = measurable.measure(Constraints())
            layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(anchorOffset.x, anchorOffset.y) }
        },
    ) {
        DropdownMenuPopup(expanded = expanded, onDismissRequest = onDismissRequest) {
            val scrollState = rememberScrollState()
            val menuShape = NuclearShapes.medium
            Box(Modifier.padding(end = NuclearTheme.metrics.shadowOffset, bottom = NuclearTheme.metrics.shadowOffset)) {
                NuclearSurface(
                    shape = menuShape,
                    color = NuclearTheme.colors.backgroundSecondary,
                    contentColor = NuclearTheme.colors.foreground,
                    borderColor = NuclearTheme.colors.border,
                    borderWidth = NuclearTheme.metrics.borderWidth,
                    shadow = true,
                    modifier = Modifier.widthIn(min = 180.dp, max = 320.dp),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .heightIn(max = 460.dp)
                                .verticalScrollWithDrag(scrollState)
                                .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        options.forEachIndexed { index, option ->
                            val isSelected = selectedOption != null && option == selectedOption
                            val enabled = optionEnabled(option)
                            val onClick = {
                                haptic.perform(HapticEvent.PRESS)
                                onOptionSelected(option)
                                onDismissRequest()
                            }
                            val focusRequester = remember { FocusRequester() }
                            val initiallyFocused = if (selectedOption == null) index == 0 else isSelected
                            if (initiallyFocused) RequestTvFocus(focusRequester)
                            val itemBg =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    NuclearTheme.colors.backgroundSecondary
                                }
                            val itemFg =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    NuclearTheme.colors.foreground
                                }
                            val itemSub =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                } else {
                                    NuclearTheme.colors.foregroundSecondary
                                }
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                        .clip(NuclearShapes.small)
                                        .background(itemBg)
                                        .tvFocusHighlight(shape = NuclearShapes.small, scale = 1f)
                                        .alpha(if (enabled) 1f else 0.5f)
                                        .clickable(enabled = enabled, onClick = onClick)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CompositionLocalProvider(LocalContentColor provides itemFg) {
                                    if (isSelected) {
                                        Icon(
                                            MetrolistIcons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                    } else if (optionIcon != null) {
                                        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                                            optionIcon(option)
                                        }
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Column(Modifier.weight(1f, fill = false)) {
                                        Text(
                                            text = optionLabel(option),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = itemFg,
                                        )
                                        val supporting = optionSupportingText?.invoke(option)
                                        if (!supporting.isNullOrBlank()) {
                                            Text(
                                                text = supporting,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = itemSub,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (scrollState.maxValue in 1 until Int.MAX_VALUE) {
                    Box(Modifier.matchParentSize()) {
                        Scrollbar(
                            state = scrollState,
                            modifier = Modifier.align(Alignment.CenterEnd).padding(vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

fun Modifier.trackPressPosition(onPress: (Offset) -> Unit): Modifier =
    composed {
        val currentOnPress by rememberUpdatedState(onPress)
        navigationPopupSource().pointerInput(Unit) {
            awaitEachGesture {
                currentOnPress(awaitFirstDown(requireUnconsumed = false).position)
            }
        }
    }
