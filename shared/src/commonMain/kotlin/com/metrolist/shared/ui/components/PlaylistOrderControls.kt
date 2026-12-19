@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.metrolist.shared.model.PlaylistSongSort
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.model.allowsReordering
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.ExpressiveSelectionMenu
import com.metrolist.shared.ui.menu.trackPressPosition
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.tv.tvFocusHighlight

data class PlaylistOrderControlsText(
    val sortLabels: Map<PlaylistSongSort, String>,
    val sortOptions: String,
    val ascending: String,
    val descending: String,
    val reorder: String,
    val lock: String = reorder,
)

@Composable
fun PlaylistOrderControls(
    text: PlaylistOrderControlsText,
    sort: PlaylistSongSort,
    sortDirection: SortDirection,
    reorderMode: Boolean,
    canReorder: Boolean,
    onSortChange: (PlaylistSongSort) -> Unit,
    onSortDirectionChange: (SortDirection) -> Unit,
    onReorderModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuOffset by remember { mutableStateOf(IntOffset.Zero) }
    val leadingFocusRequester = remember { FocusRequester() }
    val trailingFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val borderColor = NuclearTheme.colors.border
    val borderWidth = NuclearTheme.metrics.borderWidth
    val canToggleDirection = !reorderMode && sort != PlaylistSongSort.ORIGINAL
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.weight(1f).trackPressPosition { sortMenuOffset = it.round() }) {
            NuclearSurface(
                shape = NuclearShapes.medium,
                color = NuclearTheme.colors.backgroundSecondary,
                shadow = true,
                pressable = !reorderMode,
                enabled = !reorderMode,
                modifier = Modifier.fillMaxWidth().height(44.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .focusRequester(leadingFocusRequester)
                                .tvFocusHighlight(NuclearShapes.medium)
                                .menuAnchorSemantics(sortMenuExpanded)
                                .semantics { contentDescription = text.sortOptions }
                                .clickable(enabled = !reorderMode, role = Role.Button) {
                                    if (!leadingFocusRequester.requestFocus()) focusManager.clearFocus()
                                    sortMenuExpanded = true
                                }.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = text.sortLabels.getValue(sort),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NuclearTheme.colors.foreground,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier =
                            Modifier
                                .width(borderWidth)
                                .fillMaxHeight()
                                .background(borderColor),
                    )
                    Box(
                        modifier =
                            Modifier
                                .width(44.dp)
                                .fillMaxHeight()
                                .alpha(if (canToggleDirection) 1f else 0.4f)
                                .focusRequester(trailingFocusRequester)
                                .tvFocusHighlight(NuclearShapes.medium)
                                .clickable(enabled = canToggleDirection, role = Role.Button) {
                                    if (!trailingFocusRequester.requestFocus()) focusManager.clearFocus()
                                    onSortDirectionChange(
                                        if (sortDirection == SortDirection.ASCENDING) {
                                            SortDirection.DESCENDING
                                        } else {
                                            SortDirection.ASCENDING
                                        },
                                    )
                                },
                        contentAlignment = Alignment.Center,
                    ) {
                        val rotation by animateFloatAsState(
                            targetValue = if (sortDirection == SortDirection.ASCENDING) 180f else 0f,
                            label = "Playlist sort direction icon rotation",
                        )
                        Icon(
                            imageVector = MetrolistIcons.Outlined.KeyboardArrowDown,
                            contentDescription = if (sortDirection == SortDirection.ASCENDING) text.descending else text.ascending,
                            tint = NuclearTheme.colors.foreground,
                            modifier =
                                Modifier
                                    .size(20.dp)
                                    .graphicsLayer { rotationZ = rotation },
                        )
                    }
                }
            }
            ExpressiveSelectionMenu(
                expanded = sortMenuExpanded,
                onDismissRequest = { sortMenuExpanded = false },
                anchorOffset = sortMenuOffset,
                options = text.sortLabels.keys.toList(),
                selectedOption = sort,
                optionLabel = { text.sortLabels.getValue(it) },
                onOptionSelected = { option -> onSortChange(option) },
            )
        }
        if (canReorder) {
            NuclearButton(
                onClick = { onReorderModeChange(!reorderMode) },
                enabled = reorderMode || sort.allowsReordering(),
                variant = if (reorderMode) NuclearButtonVariant.Primary else NuclearButtonVariant.Tertiary,
                size = NuclearButtonSize.Small,
                shape = NuclearShapes.medium,
                modifier = Modifier.height(44.dp).tvFocusHighlight(NuclearShapes.medium).semantics { selected = reorderMode },
            ) {
                Text(
                    if (reorderMode) text.lock else text.reorder,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
