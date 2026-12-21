/**
 * Ruzalia - Custom saved queues tab, standalone screen, and detail screen.
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class)

package com.metrolist.android.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.ui.menu.SongMenu
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_cannot_be_undone
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.create_custom_queue
import com.metrolist.shared.generated.resources.create_queue
import com.metrolist.shared.generated.resources.custom_queue_empty
import com.metrolist.shared.generated.resources.delete
import com.metrolist.shared.generated.resources.delete_queue
import com.metrolist.shared.generated.resources.delete_queue_question
import com.metrolist.shared.generated.resources.edit_queue
import com.metrolist.shared.generated.resources.follow_search_queue
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.move_down
import com.metrolist.shared.generated.resources.move_up
import com.metrolist.shared.generated.resources.new_queue
import com.metrolist.shared.generated.resources.pin_favorite_queue
import com.metrolist.shared.generated.resources.pinned_queues
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.queue_active
import com.metrolist.shared.generated.resources.queue_empty_subtitle
import com.metrolist.shared.generated.resources.queue_empty_title
import com.metrolist.shared.generated.resources.queue_name
import com.metrolist.shared.generated.resources.queue_refreshed
import com.metrolist.shared.generated.resources.queue_saved_from_current
import com.metrolist.shared.generated.resources.queue_search_no_songs
import com.metrolist.shared.generated.resources.queue_search_term
import com.metrolist.shared.generated.resources.queue_search_term_hint
import com.metrolist.shared.generated.resources.queue_switch
import com.metrolist.shared.generated.resources.queues
import com.metrolist.shared.generated.resources.refresh_queue
import com.metrolist.shared.generated.resources.refresh_songs_on_save
import com.metrolist.shared.generated.resources.remove_from_saved_queue
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.generated.resources.save_current_queue
import com.metrolist.shared.generated.resources.saved_queues
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.song_count
import com.metrolist.shared.generated.resources.start_with_current_queue
import com.metrolist.shared.generated.resources.unpin_favorite_queue
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.BlockedContent
import com.metrolist.shared.settings.CustomQueue
import com.metrolist.shared.settings.CustomQueues
import com.metrolist.shared.settings.displayNames
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.ListCard
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.contentColorOn
import com.metrolist.shared.ui.theme.nuclear.nuclearBorder
import com.metrolist.shared.ui.tv.tvFocusHighlight
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val MAX_SEARCH_QUEUE_SONGS = 30

internal suspend fun fetchSongsForSearchQueue(query: String): List<SongItem> {
    val cleanQuery = query.trim()
    if (cleanQuery.isEmpty()) return emptyList()
    val repository = GlobalYouTubeRepository.instance
    val firstPage =
        repository.searchFiltered(
            query = cleanQuery,
            filter = SearchFilter.SONG,
            recordSearchHistory = false,
            allowOfflineFallback = true,
        )
    val collected =
        firstPage.items
            .filterIsInstance<SongItem>()
            .toMutableList()
    val continuation = firstPage.continuation
    if (collected.size < 15 && continuation != null) {
        val secondPage =
            runCatching {
                repository.searchFiltered(
                    query = cleanQuery,
                    filter = SearchFilter.SONG,
                    continuation = continuation,
                    recordSearchHistory = false,
                    allowOfflineFallback = false,
                )
            }.getOrNull()
        if (secondPage != null) {
            collected.addAll(secondPage.items.filterIsInstance<SongItem>())
        }
    }
    return BlockedContent
        .filterSongs(collected)
        .distinctBy(SongItem::id)
        .take(MAX_SEARCH_QUEUE_SONGS)
}

@Composable
fun CustomQueuesScreen(
    onBackClick: () -> Unit,
    onOpenQueue: (String) -> Unit,
) {
    val miniPlayerInset = LocalMiniPlayerBottomInset.current
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = NuclearTheme.colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NuclearTheme.colors.background),
                navigationIcon = {
                    NuclearIconButton(
                        onClick = onBackClick,
                        variant = NuclearButtonVariant.Tertiary,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.padding(start = 6.dp).tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        Icon(
                            MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back),
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(Res.string.queues),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = NuclearTheme.colors.foreground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    NuclearIconButton(
                        onClick = { showCreateDialog = true },
                        variant = NuclearButtonVariant.Primary,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.padding(end = 6.dp).tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        Icon(
                            MetrolistIcons.Default.Add,
                            contentDescription = stringResource(Res.string.new_queue),
                        )
                    }
                },
            )
        },
    ) { padding ->
        CustomQueuesContent(
            onOpenQueue = onOpenQueue,
            bottomPadding = miniPlayerInset,
            modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
            externalShowCreate = showCreateDialog,
            onExternalCreateDismiss = { showCreateDialog = false },
        )
    }
}

@Composable
fun CustomQueuesContent(
    onOpenQueue: (String) -> Unit,
    bottomPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
    externalShowCreate: Boolean = false,
    onExternalCreateDismiss: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current
    val queues by CustomQueues.queues.collectAsStateWithLifecycle()
    val activeQueueId by CustomQueues.activeQueueId.collectAsStateWithLifecycle()
    val liveQueueState = playerConnection?.queueState?.collectAsStateWithLifecycle()?.value
    val liveQueueTitle = playerConnection?.queueTitle?.collectAsStateWithLifecycle()?.value
    val liveQueueSongs = remember(liveQueueState) { liveQueueState?.entries?.map { it.song }.orEmpty() }

    var createDialogInitialSearchMode by remember { mutableStateOf(false) }
    var createDialogInitialUseCurrent by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingQueue by remember { mutableStateOf<CustomQueue?>(null) }
    var deletingQueue by remember { mutableStateOf<CustomQueue?>(null) }
    var busyQueueId by remember { mutableStateOf<String?>(null) }

    val queueRefreshedText = stringResource(Res.string.queue_refreshed)
    val customQueueEmptyText = stringResource(Res.string.custom_queue_empty)
    val searchNoSongsTemplate = stringResource(Res.string.queue_search_no_songs)
    val savedFromCurrentTemplate = stringResource(Res.string.queue_saved_from_current)

    LaunchedEffect(externalShowCreate) {
        if (externalShowCreate) {
            createDialogInitialSearchMode = false
            createDialogInitialUseCurrent = false
            showCreateDialog = true
            onExternalCreateDismiss()
        }
    }

    val pinned = remember(queues) { queues.filter { it.isFavorite } }
    val others = remember(queues) { queues.filterNot { it.isFavorite } }

    fun playFromStart(queue: CustomQueue) {
        if (queue.songs.isNotEmpty()) {
            playerConnection?.playQueue(
                songs = queue.songs,
                startIndex = 0,
                queueTitle = queue.name,
                finite = true,
            )
            CustomQueues.setActiveQueue(queue.id)
            return
        }
        val query = queue.searchQuery
        if (query.isNullOrBlank()) {
            Toast.makeText(context, customQueueEmptyText, Toast.LENGTH_SHORT).show()
            return
        }
        busyQueueId = queue.id
        scope.launch {
            try {
                val fetched = fetchSongsForSearchQueue(query)
                if (fetched.isEmpty()) {
                    Toast
                        .makeText(context, searchNoSongsTemplate.replace("%1\$s", query), Toast.LENGTH_SHORT)
                        .show()
                } else {
                    CustomQueues.replaceSongs(queue.id, fetched)
                    playerConnection?.playQueue(
                        songs = fetched,
                        startIndex = 0,
                        queueTitle = queue.name,
                        finite = true,
                    )
                    CustomQueues.setActiveQueue(queue.id)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast
                    .makeText(context, searchNoSongsTemplate.replace("%1\$s", query), Toast.LENGTH_SHORT)
                    .show()
            } finally {
                if (busyQueueId == queue.id) busyQueueId = null
            }
        }
    }

    fun refreshSearchQueue(queue: CustomQueue) {
        val query = queue.searchQuery?.takeIf { it.isNotBlank() } ?: return
        busyQueueId = queue.id
        scope.launch {
            try {
                val fetched = fetchSongsForSearchQueue(query)
                if (fetched.isEmpty()) {
                    Toast
                        .makeText(context, searchNoSongsTemplate.replace("%1\$s", query), Toast.LENGTH_SHORT)
                        .show()
                } else {
                    CustomQueues.replaceSongs(queue.id, fetched)
                    Toast.makeText(context, queueRefreshedText, Toast.LENGTH_SHORT).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast
                    .makeText(context, searchNoSongsTemplate.replace("%1\$s", query), Toast.LENGTH_SHORT)
                    .show()
            } finally {
                if (busyQueueId == queue.id) busyQueueId = null
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomPadding + 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "queues_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NuclearButton(
                    onClick = {
                        createDialogInitialSearchMode = false
                        createDialogInitialUseCurrent = false
                        showCreateDialog = true
                    },
                    variant = NuclearButtonVariant.Primary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.weight(1f).tvFocusHighlight(NuclearShapes.medium),
                ) {
                    Icon(MetrolistIcons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(Res.string.new_queue), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                NuclearButton(
                    onClick = {
                        createDialogInitialSearchMode = false
                        createDialogInitialUseCurrent = true
                        showCreateDialog = true
                    },
                    enabled = liveQueueSongs.isNotEmpty(),
                    variant = NuclearButtonVariant.Secondary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.weight(1f).tvFocusHighlight(NuclearShapes.medium),
                ) {
                    Text(stringResource(Res.string.save_current_queue), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (queues.isEmpty()) {
            item(key = "queues_empty") {
                NuclearSurface(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = NuclearShapes.large,
                    color = NuclearTheme.colors.backgroundSecondary,
                    pressable = false,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(56.dp)
                                    .clip(NuclearShapes.medium)
                                    .background(NuclearTheme.colors.background)
                                    .nuclearBorder(NuclearShapes.medium, NuclearTheme.colors.border, NuclearTheme.metrics.borderWidth),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.AutoMirrored.Outlined.QueueMusic,
                                contentDescription = null,
                                tint = NuclearTheme.colors.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = stringResource(Res.string.queue_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NuclearTheme.colors.foreground,
                        )
                        Text(
                            text = stringResource(Res.string.queue_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuclearTheme.colors.foregroundSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NuclearButton(
                                onClick = {
                                    createDialogInitialSearchMode = false
                                    createDialogInitialUseCurrent = false
                                    showCreateDialog = true
                                },
                                variant = NuclearButtonVariant.Primary,
                                size = NuclearButtonSize.Small,
                                shape = NuclearShapes.medium,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(stringResource(Res.string.create_custom_queue), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            NuclearButton(
                                onClick = {
                                    createDialogInitialSearchMode = true
                                    createDialogInitialUseCurrent = false
                                    showCreateDialog = true
                                },
                                variant = NuclearButtonVariant.Secondary,
                                size = NuclearButtonSize.Small,
                                shape = NuclearShapes.medium,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(MetrolistIcons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(stringResource(Res.string.follow_search_queue), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        } else {
            if (pinned.isNotEmpty()) {
                item(key = "section_pinned") {
                    Text(
                        text = stringResource(Res.string.pinned_queues),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = NuclearTheme.colors.foregroundSecondary,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp),
                    )
                }
                items(pinned, key = { "pinned_${it.id}" }) { queue ->
                    CustomQueueCard(
                        queue = queue,
                        isActive = queue.id == activeQueueId,
                        hasOtherActive = activeQueueId != null && activeQueueId != queue.id,
                        isBusy = busyQueueId == queue.id,
                        onOpen = { onOpenQueue(queue.id) },
                        onPlay = { playFromStart(queue) },
                        onToggleFavorite = { CustomQueues.toggleFavorite(queue.id) },
                        onEdit = { editingQueue = queue },
                        onRefresh = { refreshSearchQueue(queue) },
                        onDelete = { deletingQueue = queue },
                    )
                }
                if (others.isNotEmpty()) {
                    item(key = "section_saved") {
                        Text(
                            text = stringResource(Res.string.saved_queues),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NuclearTheme.colors.foregroundSecondary,
                            modifier = Modifier.padding(top = 6.dp, start = 2.dp),
                        )
                    }
                }
            }
            items(others, key = { "saved_${it.id}" }) { queue ->
                CustomQueueCard(
                    queue = queue,
                    isActive = queue.id == activeQueueId,
                    hasOtherActive = activeQueueId != null && activeQueueId != queue.id,
                    isBusy = busyQueueId == queue.id,
                    onOpen = { onOpenQueue(queue.id) },
                    onPlay = { playFromStart(queue) },
                    onToggleFavorite = { CustomQueues.toggleFavorite(queue.id) },
                    onEdit = { editingQueue = queue },
                    onRefresh = { refreshSearchQueue(queue) },
                    onDelete = { deletingQueue = queue },
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateQueueDialog(
            initialSearchMode = createDialogInitialSearchMode,
            initialUseCurrentQueue = createDialogInitialUseCurrent,
            defaultQueueName = liveQueueTitle?.takeIf { it.isNotBlank() } ?: "",
            canSeedFromCurrentQueue = liveQueueSongs.isNotEmpty(),
            onDismiss = { showCreateDialog = false },
            onCreate = { name, searchQuery, useCurrent ->
                showCreateDialog = false
                if (!searchQuery.isNullOrBlank()) {
                    val created = CustomQueues.createQueue(name = name, searchQuery = searchQuery)
                    busyQueueId = created.id
                    scope.launch {
                        try {
                            val fetched = fetchSongsForSearchQueue(searchQuery)
                            if (fetched.isEmpty()) {
                                Toast
                                    .makeText(
                                        context,
                                        searchNoSongsTemplate.replace("%1\$s", searchQuery),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                            } else {
                                CustomQueues.replaceSongs(created.id, fetched)
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            Toast
                                .makeText(
                                    context,
                                    searchNoSongsTemplate.replace("%1\$s", searchQuery),
                                    Toast.LENGTH_SHORT,
                                ).show()
                        } finally {
                            if (busyQueueId == created.id) busyQueueId = null
                        }
                    }
                } else {
                    val seed = if (useCurrent) liveQueueSongs else emptyList()
                    val created = CustomQueues.createQueue(name = name, songs = seed)
                    if (useCurrent && seed.isNotEmpty()) {
                        CustomQueues.setActiveQueue(created.id)
                        Toast
                            .makeText(
                                context,
                                savedFromCurrentTemplate.replace("%1\$s", created.name),
                                Toast.LENGTH_SHORT,
                            ).show()
                    }
                }
            },
        )
    }

    editingQueue?.let { queue ->
        EditQueueDialog(
            queue = queue,
            onDismiss = { editingQueue = null },
            onSave = { newName, newQuery, refreshSongs ->
                editingQueue = null
                CustomQueues.updateQueue(queue.id, newName, newQuery)
                if (refreshSongs && !newQuery.isNullOrBlank()) {
                    busyQueueId = queue.id
                    scope.launch {
                        try {
                            val fetched = fetchSongsForSearchQueue(newQuery)
                            if (fetched.isEmpty()) {
                                Toast
                                    .makeText(context, searchNoSongsTemplate.replace("%1\$s", newQuery), Toast.LENGTH_SHORT)
                                    .show()
                            } else {
                                CustomQueues.replaceSongs(queue.id, fetched)
                                Toast.makeText(context, queueRefreshedText, Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            Toast
                                .makeText(context, searchNoSongsTemplate.replace("%1\$s", newQuery), Toast.LENGTH_SHORT)
                                .show()
                        } finally {
                            if (busyQueueId == queue.id) busyQueueId = null
                        }
                    }
                }
            },
        )
    }

    deletingQueue?.let { queue ->
        DeleteQueueDialog(
            queueName = queue.name,
            onDismiss = { deletingQueue = null },
            onConfirm = {
                CustomQueues.deleteQueue(queue.id)
                deletingQueue = null
            },
        )
    }
}

@Composable
private fun CustomQueueCard(
    queue: CustomQueue,
    isActive: Boolean,
    hasOtherActive: Boolean,
    isBusy: Boolean,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onRefresh: () -> Unit,
    onDelete: () -> Unit,
) {
    val thumb = queue.songs.firstOrNull()?.thumbnail
    val borderColor = if (isActive) NuclearTheme.colors.primary else NuclearTheme.colors.border
    val borderWidth = if (isActive) NuclearTheme.metrics.borderWidth + 1.dp else NuclearTheme.metrics.borderWidth

    NuclearSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = NuclearShapes.medium,
        color = NuclearTheme.colors.backgroundSecondary,
        borderColor = borderColor,
        borderWidth = borderWidth,
        pressable = false,
        contentPadding = PaddingValues(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f).clickable(onClick = onOpen),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(52.dp)
                                .clip(NuclearShapes.small)
                                .background(NuclearTheme.colors.background)
                                .nuclearBorder(NuclearShapes.small, NuclearTheme.colors.border, NuclearTheme.metrics.borderWidth),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!thumb.isNullOrBlank()) {
                            AsyncImage(
                                url = thumb,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(52.dp),
                            )
                        } else {
                            Icon(
                                imageVector =
                                    if (!queue.searchQuery.isNullOrBlank()) {
                                        MetrolistIcons.Outlined.Search
                                    } else {
                                        MetrolistIcons.AutoMirrored.Outlined.QueueMusic
                                    },
                                contentDescription = null,
                                tint = NuclearTheme.colors.foreground,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = queue.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NuclearTheme.colors.foreground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (isActive) {
                                Surface(
                                    shape = NuclearShapes.small,
                                    color = NuclearTheme.colors.primary,
                                    contentColor = NuclearTheme.colors.contentColorOn(NuclearTheme.colors.primary),
                                    modifier =
                                        Modifier.nuclearBorder(
                                            NuclearShapes.small,
                                            NuclearTheme.colors.border,
                                            NuclearTheme.metrics.borderWidth,
                                        ),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.queue_active),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        val subtitle =
                            buildString {
                                if (!queue.searchQuery.isNullOrBlank()) {
                                    append('"')
                                    append(queue.searchQuery)
                                    append("\" • ")
                                }
                                append(pluralStringResource(Res.plurals.song_count, queue.songs.size, queue.songs.size))
                            }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = NuclearTheme.colors.foregroundSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                NuclearIconButton(
                    onClick = onToggleFavorite,
                    variant = if (queue.isFavorite) NuclearButtonVariant.Primary else NuclearButtonVariant.Tertiary,
                    size = 40.dp,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.tvFocusHighlight(NuclearShapes.medium),
                ) {
                    Icon(
                        imageVector = if (queue.isFavorite) MetrolistIcons.Filled.Star else MetrolistIcons.Outlined.Star,
                        contentDescription =
                            stringResource(
                                if (queue.isFavorite) Res.string.unpin_favorite_queue else Res.string.pin_favorite_queue,
                            ),
                        modifier = Modifier.size(20.dp),
                    )
                }
                NuclearIconButton(
                    onClick = onEdit,
                    variant = NuclearButtonVariant.Tertiary,
                    size = 40.dp,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.tvFocusHighlight(NuclearShapes.medium),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Edit,
                        contentDescription = stringResource(Res.string.edit_queue),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NuclearButton(
                    onClick = onPlay,
                    enabled = !isBusy,
                    variant = NuclearButtonVariant.Primary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.weight(1f).tvFocusHighlight(NuclearShapes.medium),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(if (hasOtherActive) Res.string.queue_switch else Res.string.play),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!queue.searchQuery.isNullOrBlank()) {
                    NuclearIconButton(
                        onClick = onRefresh,
                        enabled = !isBusy,
                        variant = NuclearButtonVariant.Tertiary,
                        size = 36.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Outlined.Refresh,
                            contentDescription = stringResource(Res.string.refresh_queue),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                NuclearIconButton(
                    onClick = onDelete,
                    enabled = !isBusy,
                    variant = NuclearButtonVariant.Tertiary,
                    size = 36.dp,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.tvFocusHighlight(NuclearShapes.medium),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Delete,
                        contentDescription = stringResource(Res.string.delete_queue),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun CustomQueueDetailScreen(
    queueId: String,
    onBackClick: () -> Unit,
    onArtistClick: (String) -> Unit = {},
    onAlbumClick: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current
    val miniPlayerInset = LocalMiniPlayerBottomInset.current
    val queues by CustomQueues.queues.collectAsStateWithLifecycle()
    val currentSong by playerConnection?.currentSong?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val isPlaying by playerConnection?.isPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }

    val queue = remember(queues, queueId) { queues.firstOrNull { it.id == queueId } }
    LaunchedEffect(queue) {
        if (queue == null) onBackClick()
    }
    if (queue == null) return

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var menuSongIndex by remember { mutableStateOf<Int?>(null) }

    val queueRefreshedText = stringResource(Res.string.queue_refreshed)
    val searchNoSongsTemplate = stringResource(Res.string.queue_search_no_songs)
    val customQueueEmptyText = stringResource(Res.string.custom_queue_empty)

    fun refreshQueue(targetQuery: String) {
        isRefreshing = true
        scope.launch {
            try {
                val fetched = fetchSongsForSearchQueue(targetQuery)
                if (fetched.isEmpty()) {
                    Toast
                        .makeText(context, searchNoSongsTemplate.replace("%1\$s", targetQuery), Toast.LENGTH_SHORT)
                        .show()
                } else {
                    CustomQueues.replaceSongs(queue.id, fetched)
                    Toast.makeText(context, queueRefreshedText, Toast.LENGTH_SHORT).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast
                    .makeText(context, searchNoSongsTemplate.replace("%1\$s", targetQuery), Toast.LENGTH_SHORT)
                    .show()
            } finally {
                isRefreshing = false
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = NuclearTheme.colors.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NuclearTheme.colors.background),
                navigationIcon = {
                    NuclearIconButton(
                        onClick = onBackClick,
                        variant = NuclearButtonVariant.Tertiary,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.padding(start = 6.dp).tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        Icon(
                            MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back),
                        )
                    }
                },
                title = {
                    Text(
                        text = queue.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    NuclearIconButton(
                        onClick = { CustomQueues.toggleFavorite(queue.id) },
                        variant = if (queue.isFavorite) NuclearButtonVariant.Primary else NuclearButtonVariant.Tertiary,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.padding(end = 6.dp).tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        Icon(
                            imageVector = if (queue.isFavorite) MetrolistIcons.Filled.Star else MetrolistIcons.Outlined.Star,
                            contentDescription =
                                stringResource(
                                    if (queue.isFavorite) Res.string.unpin_favorite_queue else Res.string.pin_favorite_queue,
                                ),
                        )
                    }
                    NuclearIconButton(
                        onClick = { showEditDialog = true },
                        variant = NuclearButtonVariant.Tertiary,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.padding(end = 6.dp).tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        Icon(
                            MetrolistIcons.Outlined.Edit,
                            contentDescription = stringResource(Res.string.edit_queue),
                        )
                    }
                    if (!queue.searchQuery.isNullOrBlank()) {
                        NuclearIconButton(
                            onClick = { queue.searchQuery?.let(::refreshQueue) },
                            enabled = !isRefreshing,
                            variant = NuclearButtonVariant.Tertiary,
                            size = 44.dp,
                            shape = NuclearShapes.medium,
                            modifier = Modifier.padding(end = 6.dp).tvFocusHighlight(NuclearShapes.medium),
                        ) {
                            Icon(
                                MetrolistIcons.Outlined.Refresh,
                                contentDescription = stringResource(Res.string.refresh_queue),
                            )
                        }
                    }
                    NuclearIconButton(
                        onClick = { showDeleteDialog = true },
                        variant = NuclearButtonVariant.Tertiary,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.padding(end = 6.dp).tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        Icon(
                            MetrolistIcons.Outlined.Delete,
                            contentDescription = stringResource(Res.string.delete_queue),
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = miniPlayerInset + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item(key = "queue_header") {
                val thumb = queue.songs.firstOrNull()?.thumbnail
                NuclearSurface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = NuclearShapes.large,
                    color = NuclearTheme.colors.backgroundSecondary,
                    pressable = false,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(88.dp)
                                        .clip(NuclearShapes.medium)
                                        .background(NuclearTheme.colors.background)
                                        .nuclearBorder(
                                            NuclearShapes.medium,
                                            NuclearTheme.colors.border,
                                            NuclearTheme.metrics.borderWidth,
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!thumb.isNullOrBlank()) {
                                    AsyncImage(
                                        url = thumb,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(88.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector =
                                            if (!queue.searchQuery.isNullOrBlank()) {
                                                MetrolistIcons.Outlined.Search
                                            } else {
                                                MetrolistIcons.AutoMirrored.Outlined.QueueMusic
                                            },
                                        contentDescription = null,
                                        tint = NuclearTheme.colors.primary,
                                        modifier = Modifier.size(36.dp),
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = queue.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NuclearTheme.colors.foreground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                queue.searchQuery?.let { query ->
                                    Surface(
                                        shape = NuclearShapes.small,
                                        color = NuclearTheme.colors.background,
                                        modifier =
                                            Modifier.nuclearBorder(
                                                NuclearShapes.small,
                                                NuclearTheme.colors.border,
                                                NuclearTheme.metrics.borderWidth,
                                            ),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                MetrolistIcons.Outlined.Search,
                                                contentDescription = null,
                                                tint = NuclearTheme.colors.primary,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = query,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NuclearTheme.colors.foreground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = pluralStringResource(Res.plurals.song_count, queue.songs.size, queue.songs.size),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NuclearTheme.colors.foregroundSecondary,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NuclearButton(
                                onClick = {
                                    if (queue.songs.isNotEmpty()) {
                                        playerConnection?.playQueue(
                                            songs = queue.songs,
                                            startIndex = 0,
                                            queueTitle = queue.name,
                                            finite = true,
                                        )
                                        CustomQueues.setActiveQueue(queue.id)
                                    } else {
                                        Toast.makeText(context, customQueueEmptyText, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = queue.songs.isNotEmpty() && !isRefreshing,
                                variant = NuclearButtonVariant.Primary,
                                size = NuclearButtonSize.Small,
                                shape = NuclearShapes.medium,
                                modifier = Modifier.weight(1f).tvFocusHighlight(NuclearShapes.medium),
                            ) {
                                Icon(MetrolistIcons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(stringResource(Res.string.play), maxLines = 1)
                            }
                            NuclearButton(
                                onClick = {
                                    if (queue.songs.isNotEmpty()) {
                                        playerConnection?.shuffleQueue(
                                            songs = queue.songs,
                                            queueTitle = queue.name,
                                            finite = true,
                                        )
                                        CustomQueues.setActiveQueue(queue.id)
                                    } else {
                                        Toast.makeText(context, customQueueEmptyText, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = queue.songs.isNotEmpty() && !isRefreshing,
                                variant = NuclearButtonVariant.Secondary,
                                size = NuclearButtonSize.Small,
                                shape = NuclearShapes.medium,
                                modifier = Modifier.weight(1f).tvFocusHighlight(NuclearShapes.medium),
                            ) {
                                Icon(MetrolistIcons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(stringResource(Res.string.shuffle), maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (queue.songs.isEmpty()) {
                item(key = "queue_songs_empty") {
                    NuclearSurface(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        shape = NuclearShapes.medium,
                        color = NuclearTheme.colors.backgroundSecondary,
                        pressable = false,
                        contentPadding = PaddingValues(20.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.custom_queue_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuclearTheme.colors.foregroundSecondary,
                        )
                    }
                }
            } else {
                itemsIndexed(queue.songs, key = { index, song -> "${index}_${song.id}" }) { index, song ->
                    NuclearSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = NuclearShapes.medium,
                        color = NuclearTheme.colors.backgroundSecondary,
                        onClick = {
                            playerConnection?.playQueue(
                                songs = queue.songs,
                                startIndex = index,
                                queueTitle = queue.name,
                                finite = true,
                            )
                            CustomQueues.setActiveQueue(queue.id)
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                ListCard(
                                    title = song.title,
                                    subtitle = song.artists.displayNames(),
                                    thumbnail = song.thumbnail,
                                    icon = null,
                                    isCurrent = currentSong?.id == song.id,
                                    isPlaying = currentSong?.id == song.id && isPlaying,
                                )
                            }
                            NuclearIconButton(
                                onClick = { menuSongIndex = index },
                                variant = NuclearButtonVariant.Tertiary,
                                size = 36.dp,
                                shape = NuclearShapes.medium,
                                modifier = Modifier.padding(start = 6.dp).navigationPopupSource(),
                            ) {
                                Icon(
                                    MetrolistIcons.Default.MoreVert,
                                    contentDescription = stringResource(Res.string.more_options),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    menuSongIndex?.let { index ->
        val song = queue.songs.getOrNull(index)
        if (song != null) {
            val moveUpLabel = stringResource(Res.string.move_up)
            val moveDownLabel = stringResource(Res.string.move_down)
            val moveActions =
                buildList {
                    if (index > 0) {
                        add(
                            PlayerMenuAction(MetrolistIcons.Outlined.KeyboardArrowUp, moveUpLabel) {
                                CustomQueues.moveSong(queue.id, index, index - 1)
                                menuSongIndex = null
                            },
                        )
                    }
                    if (index < queue.songs.lastIndex) {
                        add(
                            PlayerMenuAction(MetrolistIcons.Outlined.KeyboardArrowDown, moveDownLabel) {
                                CustomQueues.moveSong(queue.id, index, index + 1)
                                menuSongIndex = null
                            },
                        )
                    }
                }
            SongMenu(
                song = song,
                isLiked = SongLikeState.isLikedAsState(song.id),
                onDismiss = { menuSongIndex = null },
                onPlay = {
                    playerConnection?.playQueue(
                        songs = queue.songs,
                        startIndex = index,
                        queueTitle = queue.name,
                        finite = true,
                    )
                    CustomQueues.setActiveQueue(queue.id)
                },
                onStartRadio = { playerConnection?.startRadio(song) },
                onPlayNext = { playerConnection?.addToQueue(song, playNext = true) },
                onAddToQueue = { playerConnection?.addToQueue(song) },
                onLike = { SongLikeState.toggleLike(song) },
                onGoToAlbum = song.album?.id?.let { albumId -> { onAlbumClick(albumId) } },
                onGoToArtist = onArtistClick,
                onRemove = { CustomQueues.removeSong(queue.id, index) },
                removeLabel = stringResource(Res.string.remove_from_saved_queue),
                entryActions = moveActions,
            )
        }
    }

    if (showEditDialog) {
        EditQueueDialog(
            queue = queue,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newQuery, refreshSongs ->
                showEditDialog = false
                CustomQueues.updateQueue(queue.id, newName, newQuery)
                if (refreshSongs && !newQuery.isNullOrBlank()) refreshQueue(newQuery)
            },
        )
    }

    if (showDeleteDialog) {
        DeleteQueueDialog(
            queueName = queue.name,
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                CustomQueues.deleteQueue(queue.id)
                showDeleteDialog = false
                onBackClick()
            },
        )
    }
}

@Composable
private fun CreateQueueDialog(
    initialSearchMode: Boolean,
    initialUseCurrentQueue: Boolean,
    defaultQueueName: String,
    canSeedFromCurrentQueue: Boolean,
    onDismiss: () -> Unit,
    onCreate: (name: String, searchQuery: String?, useCurrentQueue: Boolean) -> Unit,
) {
    var searchMode by remember { mutableStateOf(initialSearchMode) }
    var useCurrentQueue by remember { mutableStateOf(initialUseCurrentQueue && canSeedFromCurrentQueue) }
    val nameState = rememberTextFieldState(initialText = if (initialUseCurrentQueue) defaultQueueName else "")
    val queryState = rememberTextFieldState()

    val canConfirm =
        if (searchMode) {
            queryState.text.isNotBlank()
        } else {
            nameState.text.isNotBlank()
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        outlineActions = false,
        title = {
            Text(
                text = stringResource(Res.string.create_queue),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NuclearTheme.colors.foreground,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NuclearButton(
                        onClick = { searchMode = false },
                        variant = if (!searchMode) NuclearButtonVariant.Primary else NuclearButtonVariant.Secondary,
                        size = NuclearButtonSize.ExtraSmall,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Res.string.create_custom_queue), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    NuclearButton(
                        onClick = {
                            searchMode = true
                            useCurrentQueue = false
                        },
                        variant = if (searchMode) NuclearButtonVariant.Primary else NuclearButtonVariant.Secondary,
                        size = NuclearButtonSize.ExtraSmall,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(Res.string.follow_search_queue), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                OutlinedTextField(
                    state = nameState,
                    label = { Text(stringResource(Res.string.queue_name)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (searchMode) {
                    OutlinedTextField(
                        state = queryState,
                        label = { Text(stringResource(Res.string.queue_search_term)) },
                        placeholder = { Text(stringResource(Res.string.queue_search_term_hint)) },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (canSeedFromCurrentQueue) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = useCurrentQueue,
                                    role = Role.Checkbox,
                                    onValueChange = { useCurrentQueue = it },
                                ).padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Checkbox(checked = useCurrentQueue, onCheckedChange = null)
                        Text(
                            text = stringResource(Res.string.start_with_current_queue),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuclearTheme.colors.foreground,
                        )
                    }
                }
            }
        },
        confirmButton = {
            NuclearButton(
                onClick = {
                    val query =
                        queryState.text
                            .toString()
                            .trim()
                            .takeIf { searchMode && it.isNotEmpty() }
                    val resolvedName =
                        nameState.text
                            .toString()
                            .trim()
                            .ifEmpty { query.orEmpty() }
                    onCreate(resolvedName, query, useCurrentQueue && !searchMode)
                },
                enabled = canConfirm,
                variant = NuclearButtonVariant.Primary,
                size = NuclearButtonSize.Small,
                shape = NuclearShapes.medium,
            ) {
                Text(stringResource(Res.string.create_queue), maxLines = 1)
            }
        },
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
private fun EditQueueDialog(
    queue: CustomQueue,
    onDismiss: () -> Unit,
    onSave: (name: String, searchQuery: String?, refreshSongs: Boolean) -> Unit,
) {
    val nameState = rememberTextFieldState(initialText = queue.name)
    val queryState = rememberTextFieldState(initialText = queue.searchQuery.orEmpty())
    var refreshSongs by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        outlineActions = false,
        title = {
            Text(
                text = stringResource(Res.string.edit_queue),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NuclearTheme.colors.foreground,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    state = nameState,
                    label = { Text(stringResource(Res.string.queue_name)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    state = queryState,
                    label = { Text(stringResource(Res.string.queue_search_term)) },
                    placeholder = { Text(stringResource(Res.string.queue_search_term_hint)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    shape = NuclearShapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (queryState.text.isNotBlank()) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = refreshSongs,
                                    role = Role.Checkbox,
                                    onValueChange = { refreshSongs = it },
                                ).padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Checkbox(checked = refreshSongs, onCheckedChange = null)
                        Text(
                            text = stringResource(Res.string.refresh_songs_on_save),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NuclearTheme.colors.foreground,
                        )
                    }
                }
            }
        },
        confirmButton = {
            NuclearButton(
                onClick = {
                    val query =
                        queryState.text
                            .toString()
                            .trim()
                            .takeIf { it.isNotEmpty() }
                    onSave(nameState.text.toString().trim(), query, refreshSongs)
                },
                enabled = nameState.text.isNotBlank(),
                variant = NuclearButtonVariant.Primary,
                size = NuclearButtonSize.Small,
                shape = NuclearShapes.medium,
            ) {
                Text(stringResource(Res.string.save), maxLines = 1)
            }
        },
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
private fun DeleteQueueDialog(
    queueName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        outlineActions = false,
        title = {
            Text(
                text = stringResource(Res.string.delete_queue_question),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NuclearTheme.colors.foreground,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = queueName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NuclearTheme.colors.foreground,
                )
                Text(
                    text = stringResource(Res.string.action_cannot_be_undone),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NuclearTheme.colors.foregroundSecondary,
                )
            }
        },
        confirmButton = {
            NuclearButton(
                onClick = onConfirm,
                variant = NuclearButtonVariant.Danger,
                size = NuclearButtonSize.Small,
                shape = NuclearShapes.medium,
            ) {
                Text(stringResource(Res.string.delete), maxLines = 1)
            }
        },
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
