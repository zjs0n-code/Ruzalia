@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.shared.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.clear_search
import com.metrolist.shared.generated.resources.playlist_direction_ascending
import com.metrolist.shared.generated.resources.playlist_direction_descending
import com.metrolist.shared.model.HistorySortMode
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.ExpressiveSelectionMenu
import com.metrolist.shared.ui.menu.trackPressPosition
import com.metrolist.shared.ui.theme.MdSpacing
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

data class HistoryFilterBarText(
    val searchLabel: String,
    val sortLabels: Map<HistorySortMode, String>,
    val sortOptions: String,
)

@Composable
fun HistoryFilterBar(
    text: HistoryFilterBarText,
    query: String,
    onQueryChange: (String) -> Unit,
    sort: HistorySortMode,
    onSortChange: (HistorySortMode) -> Unit,
    sortDirection: SortDirection,
    onSortDirectionChange: (SortDirection) -> Unit,
    selectionActions: (@Composable () -> Unit)? = null,
    showSearch: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var sortExpanded by remember { mutableStateOf(false) }
    var sortMenuOffset by remember { mutableStateOf(IntOffset.Zero) }
    val textFieldState = rememberTextFieldState(initialText = query)
    val focusManager = LocalFocusManager.current
    val searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded)
    val latestQuery by rememberUpdatedState(query)
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .collect { text ->
                if (text != latestQuery) {
                    latestOnQueryChange(text)
                }
            }
    }

    val searchBarColors =
        SearchBarDefaults.colors(
            containerColor = Color.Transparent,
        )

    Column(
        modifier = modifier.fillMaxWidth().padding(end = NuclearTheme.metrics.shadowOffset),
        verticalArrangement = Arrangement.spacedBy(MdSpacing.xs),
    ) {
        if (showSearch) {
            NuclearSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = NuclearShapes.medium,
                color = NuclearTheme.colors.backgroundInput,
                borderColor = NuclearTheme.colors.border,
                borderWidth = NuclearTheme.metrics.borderWidth,
                shadow = false,
            ) {
                SearchBarDefaults.InputField(
                    textFieldState = textFieldState,
                    searchBarState = searchBarState,
                    onSearch = { focusManager.clearFocus() },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text.searchLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = MetrolistIcons.Default.Search,
                            contentDescription = null,
                            tint = NuclearTheme.colors.foreground,
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }, shapes = IconButtonDefaults.shapes()) {
                                Icon(
                                    imageVector = MetrolistIcons.Default.Clear,
                                    contentDescription = stringResource(Res.string.clear_search),
                                    tint = NuclearTheme.colors.foreground,
                                )
                            }
                        }
                    },
                    colors = searchBarColors.inputFieldColors,
                )
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.trackPressPosition { sortMenuOffset = it.round() }) {
                    NuclearSurface(
                        shape = NuclearShapes.medium,
                        color = NuclearTheme.colors.backgroundSecondary,
                        borderColor = NuclearTheme.colors.border,
                        borderWidth = NuclearTheme.metrics.borderWidth,
                        shadow = true,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.height(42.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .clickable { sortExpanded = true }
                                        .tvFocusHighlight(NuclearShapes.medium)
                                        .menuAnchorSemantics(sortExpanded)
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = text.sortLabels.getValue(sort),
                                    color = NuclearTheme.colors.foreground,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .width(NuclearTheme.metrics.borderWidth)
                                        .height(42.dp)
                                        .background(NuclearTheme.colors.border),
                            )
                            val rotation by animateFloatAsState(
                                targetValue = if (sortDirection == SortDirection.ASCENDING) 180f else 0f,
                                label = "History sort arrow",
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .clickable {
                                            onSortDirectionChange(
                                                if (sortDirection == SortDirection.ASCENDING) {
                                                    SortDirection.DESCENDING
                                                } else {
                                                    SortDirection.ASCENDING
                                                },
                                            )
                                        }.tvFocusHighlight(NuclearShapes.medium)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = MetrolistIcons.Outlined.KeyboardArrowDown,
                                    contentDescription =
                                        stringResource(
                                            if (sortDirection == SortDirection.ASCENDING) {
                                                Res.string.playlist_direction_descending
                                            } else {
                                                Res.string.playlist_direction_ascending
                                            },
                                        ),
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
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false },
                        anchorOffset = sortMenuOffset,
                        options = HistorySortMode.entries,
                        selectedOption = sort,
                        optionLabel = { text.sortLabels.getValue(it) },
                        onOptionSelected = { option -> onSortChange(option) },
                    )
                }
                selectionActions?.invoke()
            }
        }
    }
}
