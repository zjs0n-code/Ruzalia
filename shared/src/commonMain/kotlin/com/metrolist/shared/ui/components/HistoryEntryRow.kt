@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.delete
import com.metrolist.shared.generated.resources.edit
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.groupedMenuItemShapes
import com.metrolist.shared.ui.menu.onSecondaryClick
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.nuclearBorder
import org.jetbrains.compose.resources.stringResource

enum class HistoryEntryGroupPosition {
    SINGLE,
    FIRST,
    MIDDLE,
    LAST,
}

@Composable
fun HistoryEntryRow(
    title: String,
    artists: String,
    album: String?,
    thumbnailUrl: String?,
    relativeTimeText: String?,
    isSelected: Boolean,
    isSelectMode: Boolean,
    onPlay: () -> Unit,
    onToggleSelection: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: () -> Unit,
    onSongMenu: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    groupPosition: HistoryEntryGroupPosition = HistoryEntryGroupPosition.SINGLE,
    showInlineMenu: Boolean = true,
    editText: String = stringResource(Res.string.edit),
    deleteText: String = stringResource(Res.string.delete),
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val cardColor =
        when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> NuclearTheme.colors.backgroundSecondary
        }
    val titleColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else NuclearTheme.colors.foreground
    val subtitleColor =
        if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        } else {
            NuclearTheme.colors.foregroundSecondary
        }

    NuclearSurface(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .onSecondaryClick(onSongMenu)
                .semantics {
                    if (isSelectMode) this.selected = isSelected
                },
        shape = NuclearShapes.medium,
        color = cardColor,
        contentColor = titleColor,
        borderColor = NuclearTheme.colors.border,
        borderWidth = NuclearTheme.metrics.borderWidth,
        shadow = true,
        onClick = { if (isSelectMode) onToggleSelection() else onPlay() },
        onLongClick = onLongClick ?: onSongMenu,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                url = thumbnailUrl ?: "",
                modifier =
                    Modifier
                        .size(52.dp)
                        .clip(NuclearShapes.small)
                        .nuclearBorder(NuclearShapes.small),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = if (Settings.shared.multilineSongTitles) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${artists}${if (album != null) " ·\u00a0$album" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (relativeTimeText != null) {
                    Text(
                        relativeTimeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = subtitleColor,
                    )
                }
            }
            if (isSelectMode) {
                Spacer(Modifier.width(8.dp))
                Checkbox(checked = isSelected, onCheckedChange = null)
            }
            Spacer(Modifier.width(6.dp))
            if (showInlineMenu && !isSelectMode) {
                Box {
                    NuclearIconButton(
                        modifier = Modifier.navigationPopupSource(),
                        onClick = { menuExpanded = true },
                        variant = NuclearButtonVariant.Tertiary,
                        size = 36.dp,
                        shape = NuclearShapes.small,
                    ) {
                        Icon(
                            MetrolistIcons.Outlined.MoreVert,
                            contentDescription = stringResource(Res.string.more_options),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    DropdownMenuPopup(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        val menuItemCount = listOfNotNull(onEdit, onSongMenu).size + 1
                        DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                            if (onEdit != null) {
                                DropdownMenuItem(
                                    text = { Text(editText) },
                                    shape = groupedMenuItemShapes(0, menuItemCount).shape,
                                    onClick = {
                                        menuExpanded = false
                                        onEdit()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            MetrolistIcons.Outlined.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                )
                            }
                            if (onSongMenu != null) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(Res.string.more_options)) },
                                    shape = groupedMenuItemShapes(if (onEdit == null) 0 else 1, menuItemCount).shape,
                                    onClick = {
                                        menuExpanded = false
                                        onSongMenu()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            MetrolistIcons.Outlined.MoreVert,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(deleteText) },
                                shape = groupedMenuItemShapes(menuItemCount - 1, menuItemCount).shape,
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                },
                                leadingIcon = {
                                    Icon(
                                        MetrolistIcons.Outlined.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                            )
                        }
                    }
                }
            }
            onSongMenu?.takeUnless { isSelectMode || showInlineMenu }?.let { open ->
                NuclearIconButton(
                    modifier = Modifier.navigationPopupSource(),
                    onClick = open,
                    variant = NuclearButtonVariant.Tertiary,
                    size = 36.dp,
                    shape = NuclearShapes.small,
                ) {
                    Icon(
                        MetrolistIcons.Default.MoreVert,
                        stringResource(Res.string.more_options),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
