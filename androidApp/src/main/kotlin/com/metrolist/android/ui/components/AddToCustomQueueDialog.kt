/**
 * Ruzalia - Dialog to add songs or albums to a saved custom queue.
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_saved_queue
import com.metrolist.shared.generated.resources.added_n_songs_to_queue_named
import com.metrolist.shared.generated.resources.added_to_queue_named
import com.metrolist.shared.generated.resources.already_in_queue_named
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.create_queue
import com.metrolist.shared.generated.resources.new_queue
import com.metrolist.shared.generated.resources.queue_empty_title
import com.metrolist.shared.generated.resources.queue_name
import com.metrolist.shared.generated.resources.song_count
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.CustomQueue
import com.metrolist.shared.settings.CustomQueues
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.nuclearBorder
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun rememberCustomQueueAdder(): (List<SongItem>) -> Unit {
    var pendingSongs by remember { mutableStateOf<List<SongItem>?>(null) }
    val adder =
        remember {
            { songs: List<SongItem> ->
                if (songs.isNotEmpty()) pendingSongs = songs
            }
        }
    pendingSongs?.let { songs ->
        AddToCustomQueueDialog(
            songs = songs,
            onDismiss = { pendingSongs = null },
        )
    }
    return adder
}

@Composable
fun AddToCustomQueueDialog(
    songs: List<SongItem>,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val rawQueues by CustomQueues.queues.collectAsStateWithLifecycle()
    val queues =
        remember(rawQueues) {
            rawQueues.sortedWith(
                compareByDescending<CustomQueue> { it.isFavorite }
                    .thenBy { it.isSearchQueue }
                    .thenByDescending { it.updatedAt },
            )
        }
    var creatingNew by remember { mutableStateOf(false) }
    val newNameState = rememberTextFieldState()
    val addedOneTemplate = stringResource(Res.string.added_to_queue_named)
    val addedManyTemplate = stringResource(Res.string.added_n_songs_to_queue_named)
    val alreadyTemplate = stringResource(Res.string.already_in_queue_named)

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        outlineActions = false,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(Res.string.add_to_saved_queue),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NuclearTheme.colors.foreground,
                )
                Text(
                    text = pluralStringResource(Res.plurals.song_count, songs.size, songs.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = NuclearTheme.colors.foregroundSecondary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (creatingNew) {
                    OutlinedTextField(
                        state = newNameState,
                        label = { Text(stringResource(Res.string.queue_name)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NuclearButton(
                            onClick = {
                                creatingNew = false
                                newNameState.clearText()
                            },
                            variant = NuclearButtonVariant.Secondary,
                            size = NuclearButtonSize.Small,
                            shape = NuclearShapes.medium,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(Res.string.cancel), maxLines = 1)
                        }
                        NuclearButton(
                            onClick = {
                                val created = CustomQueues.createQueue(newNameState.text.toString(), songs = songs)
                                val msg =
                                    if (songs.size == 1) {
                                        addedOneTemplate.replace("%1\$s", created.name)
                                    } else {
                                        addedManyTemplate
                                            .replace("%1\$d", created.songs.size.toString())
                                            .replace("%2\$s", created.name)
                                    }
                                showToast(msg)
                                newNameState.clearText()
                                onDismiss()
                            },
                            enabled = newNameState.text.isNotBlank(),
                            variant = NuclearButtonVariant.Primary,
                            size = NuclearButtonSize.Small,
                            shape = NuclearShapes.medium,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(Res.string.create_queue), maxLines = 1)
                        }
                    }
                } else {
                    NuclearButton(
                        onClick = { creatingNew = true },
                        variant = NuclearButtonVariant.Primary,
                        size = NuclearButtonSize.Small,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            MetrolistIcons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(stringResource(Res.string.new_queue), maxLines = 1)
                    }
                }

                if (queues.isEmpty()) {
                    NuclearSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NuclearShapes.medium,
                        color = NuclearTheme.colors.background,
                        pressable = false,
                        shadow = false,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.queue_empty_title),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuclearTheme.colors.foregroundSecondary,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(queues, key = { it.id }) { queue ->
                            CustomQueuePickerRow(
                                queue = queue,
                                onClick = {
                                    val added = CustomQueues.addSongs(queue.id, songs)
                                    val message =
                                        when {
                                            added == 0 -> {
                                                alreadyTemplate.replace("%1\$s", queue.name)
                                            }

                                            added == 1 -> {
                                                addedOneTemplate.replace("%1\$s", queue.name)
                                            }

                                            else -> {
                                                addedManyTemplate
                                                    .replace("%1\$d", added.toString())
                                                    .replace("%2\$s", queue.name)
                                            }
                                        }
                                    showToast(message)
                                    onDismiss()
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            NuclearButton(
                onClick = onDismiss,
                variant = NuclearButtonVariant.Secondary,
                size = NuclearButtonSize.Small,
                shape = NuclearShapes.medium,
            ) {
                Text(stringResource(Res.string.cancel), maxLines = 1)
            }
        },
    )
}

@Composable
private fun CustomQueuePickerRow(
    queue: CustomQueue,
    onClick: () -> Unit,
) {
    val thumb = queue.songs.firstOrNull()?.thumbnail
    NuclearSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = NuclearShapes.medium,
        color = NuclearTheme.colors.background,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(NuclearShapes.small)
                        .background(NuclearTheme.colors.backgroundSecondary)
                        .nuclearBorder(NuclearShapes.small, NuclearTheme.colors.border, NuclearTheme.metrics.borderWidth),
                contentAlignment = Alignment.Center,
            ) {
                if (!thumb.isNullOrBlank()) {
                    AsyncImage(
                        url = thumb,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(40.dp),
                    )
                } else {
                    Icon(
                        imageVector =
                            if (queue.isSearchQueue) {
                                MetrolistIcons.Outlined.Search
                            } else {
                                MetrolistIcons.AutoMirrored.Outlined.QueueMusic
                            },
                        contentDescription = null,
                        tint = NuclearTheme.colors.foreground,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = queue.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NuclearTheme.colors.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle =
                    buildString {
                        append(pluralStringResource(Res.plurals.song_count, queue.songs.size, queue.songs.size))
                        queue.searchQuery?.let { query ->
                            append(" • \"")
                            append(query)
                            append('"')
                        }
                    }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = NuclearTheme.colors.foregroundSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (queue.isFavorite) {
                Icon(
                    imageVector = MetrolistIcons.Filled.Star,
                    contentDescription = null,
                    tint = NuclearTheme.colors.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
