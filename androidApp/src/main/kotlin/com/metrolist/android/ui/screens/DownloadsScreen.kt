@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.playback.DownloadFailureCode
import com.metrolist.android.playback.DownloadQueueState
import com.metrolist.android.playback.DownloadRequest
import com.metrolist.android.playback.PendingDownloadRestoreStore
import com.metrolist.android.playback.SongDownloadManager
import com.metrolist.android.playback.isRunnable
import com.metrolist.android.ui.screens.settings.SettingsSubScreen
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.toSongItem
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.continue_action
import com.metrolist.shared.generated.resources.dismiss
import com.metrolist.shared.generated.resources.download_cancel_all
import com.metrolist.shared.generated.resources.download_cancel_all_confirmation
import com.metrolist.shared.generated.resources.download_error_generic
import com.metrolist.shared.generated.resources.download_error_incomplete
import com.metrolist.shared.generated.resources.download_error_network
import com.metrolist.shared.generated.resources.download_error_storage_access
import com.metrolist.shared.generated.resources.download_error_storage_full
import com.metrolist.shared.generated.resources.download_pause_all
import com.metrolist.shared.generated.resources.download_paused
import com.metrolist.shared.generated.resources.download_queue_pending
import com.metrolist.shared.generated.resources.download_resume_all
import com.metrolist.shared.generated.resources.downloading
import com.metrolist.shared.generated.resources.downloads
import com.metrolist.shared.generated.resources.downloads_empty
import com.metrolist.shared.generated.resources.downloads_empty_hint
import com.metrolist.shared.generated.resources.downloads_failed_banner
import com.metrolist.shared.generated.resources.downloads_restore_action
import com.metrolist.shared.generated.resources.downloads_restore_banner
import com.metrolist.shared.generated.resources.downloads_restore_dismiss
import com.metrolist.shared.generated.resources.error
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.queued
import com.metrolist.shared.generated.resources.remove
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.generated.resources.see_all
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.settings.StorageConfirmationDialog
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun DownloadsScreen(
    onNavigateBack: () -> Unit,
    requestCancelAllConfirmation: Boolean = false,
    onCancelAllConfirmationShown: () -> Unit = {},
) {
    val manager: SongDownloadManager = koinInject()
    val requests by manager.requests.collectAsStateWithLifecycle()
    val visible = remember(requests) { requests.pendingDownloads() }
    var showCancelAllDialog by remember { mutableStateOf(false) }
    LaunchedEffect(requestCancelAllConfirmation) {
        if (requestCancelAllConfirmation) {
            showCancelAllDialog = true
            onCancelAllConfirmationShown()
        }
    }
    SettingsSubScreen(
        title = stringResource(Res.string.downloads),
        onNavigateBack = onNavigateBack,
        contentScrollable = false,
        actions = {
            if (visible.any { it.state.isRunnable }) {
                NuclearIconButton(
                    onClick = manager::pauseAll,
                    variant = NuclearButtonVariant.Tertiary,
                    size = 40.dp,
                    shape = NuclearShapes.medium,
                ) {
                    Icon(MetrolistIcons.Filled.Pause, stringResource(Res.string.download_pause_all), modifier = Modifier.size(20.dp))
                }
            }
            if (visible.any { it.state == DownloadQueueState.PAUSED }) {
                NuclearIconButton(
                    onClick = manager::resumeAll,
                    variant = NuclearButtonVariant.Tertiary,
                    size = 40.dp,
                    shape = NuclearShapes.medium,
                ) {
                    Icon(MetrolistIcons.Filled.PlayArrow, stringResource(Res.string.download_resume_all), modifier = Modifier.size(20.dp))
                }
            }
            if (visible.isNotEmpty()) {
                NuclearIconButton(
                    onClick = { showCancelAllDialog = true },
                    variant = NuclearButtonVariant.Tertiary,
                    size = 40.dp,
                    shape = NuclearShapes.medium,
                ) {
                    Icon(MetrolistIcons.Default.Close, stringResource(Res.string.download_cancel_all), modifier = Modifier.size(20.dp))
                }
            }
        },
    ) {
        val pendingRestoreIds by PendingDownloadRestoreStore.pendingSongIds.collectAsStateWithLifecycle()
        val database: MusicDatabase = koinInject()
        if (visible.isEmpty() && pendingRestoreIds.isEmpty()) {
            DownloadsEmptyState()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    androidx.compose.foundation.layout
                        .PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (pendingRestoreIds.isNotEmpty()) {
                    item(key = "restore_downloads_banner") {
                        RestoreDownloadsBanner(
                            pendingIds = pendingRestoreIds,
                            database = database,
                            manager = manager,
                        )
                    }
                }
                items(visible, key = { it.song.id }) { request ->
                    DownloadQueueRow(request, manager, Modifier.animateItem())
                }
            }
        }
    }

    PopupVisibility(visible = showCancelAllDialog) {
        StorageConfirmationDialog(
            title = stringResource(Res.string.download_cancel_all),
            message = stringResource(Res.string.download_cancel_all_confirmation),
            confirmLabel = stringResource(Res.string.download_cancel_all),
            onDismiss = { showCancelAllDialog = false },
            onConfirm = {
                showCancelAllDialog = false
                manager.cancelAll()
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DownloadsEmptyState(modifier: Modifier = Modifier) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.85f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>(),
        label = "downloadsEmptyScale",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>(),
        label = "downloadsEmptyAlpha",
    )
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = contentAlpha
                },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        ) {
            NuclearSurface(
                color = NuclearTheme.colors.backgroundSecondary,
                contentColor = NuclearTheme.colors.foreground,
                borderColor = NuclearTheme.colors.border,
                borderWidth = NuclearTheme.metrics.borderWidth,
                shape = NuclearShapes.large,
                shadow = true,
                modifier = Modifier.size(112.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    MetrolistIcons.Outlined.Download,
                    contentDescription = null,
                    tint = NuclearTheme.colors.foreground,
                    modifier = Modifier.size(52.dp),
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(Res.string.downloads_empty),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NuclearTheme.colors.foreground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.downloads_empty_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = NuclearTheme.colors.foregroundSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp),
            )
        }
    }
}

@Composable
internal fun DownloadQueuePanel(
    manager: SongDownloadManager,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val requests by manager.requests.collectAsStateWithLifecycle()
    val pending = remember(requests) { requests.pendingDownloads() }
    if (pending.isEmpty()) return
    val failedCount = pending.count { it.state == DownloadQueueState.FAILED }
    val waitingCount = pending.size - failedCount
    NuclearSurface(
        color = NuclearTheme.colors.backgroundSecondary,
        contentColor = NuclearTheme.colors.foreground,
        borderColor = NuclearTheme.colors.border,
        borderWidth = NuclearTheme.metrics.borderWidth,
        shape = NuclearShapes.medium,
        shadow = true,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (waitingCount > 0) {
                        Text(
                            pluralStringResource(Res.plurals.download_queue_pending, waitingCount, waitingCount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NuclearTheme.colors.foreground,
                        )
                    }
                    if (failedCount > 0) {
                        Text(
                            pluralStringResource(Res.plurals.downloads_failed_banner, failedCount, failedCount),
                            style = if (waitingCount > 0) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall,
                            color = NuclearTheme.colors.accents.red,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                NuclearButton(
                    onClick = onSeeAll,
                    variant = NuclearButtonVariant.Tertiary,
                    size = NuclearButtonSize.ExtraSmall,
                    shape = NuclearShapes.small,
                ) { Text(stringResource(Res.string.see_all), fontWeight = FontWeight.Bold) }
            }
            pending.take(PANEL_ROWS).forEach { DownloadQueueRow(it, manager) }
            Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (failedCount > 0) {
                    NuclearButton(
                        onClick = manager::dismissFailed,
                        variant = NuclearButtonVariant.Tertiary,
                        size = NuclearButtonSize.ExtraSmall,
                        shape = NuclearShapes.small,
                    ) { Text(stringResource(Res.string.dismiss), fontWeight = FontWeight.Bold) }
                    NuclearButton(
                        onClick = manager::retryFailed,
                        variant = NuclearButtonVariant.Primary,
                        size = NuclearButtonSize.ExtraSmall,
                        shape = NuclearShapes.small,
                    ) { Text(stringResource(Res.string.retry), fontWeight = FontWeight.Bold) }
                }
                when {
                    pending.any { it.state.isRunnable } -> {
                        NuclearButton(
                            onClick = manager::pauseAll,
                            variant = NuclearButtonVariant.Tertiary,
                            size = NuclearButtonSize.ExtraSmall,
                            shape = NuclearShapes.small,
                        ) { Text(stringResource(Res.string.download_pause_all), fontWeight = FontWeight.Bold) }
                    }

                    pending.any { it.state == DownloadQueueState.PAUSED } -> {
                        NuclearButton(
                            onClick = manager::resumeAll,
                            variant = NuclearButtonVariant.Primary,
                            size = NuclearButtonSize.ExtraSmall,
                            shape = NuclearShapes.small,
                        ) { Text(stringResource(Res.string.download_resume_all), fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadQueueRow(
    request: DownloadRequest,
    manager: SongDownloadManager,
    modifier: Modifier = Modifier,
) {
    val songId = request.song.id
    NuclearSurface(
        modifier = modifier.fillMaxWidth(),
        shape = NuclearShapes.medium,
        color = NuclearTheme.colors.backgroundSecondary,
        contentColor = NuclearTheme.colors.foreground,
        borderColor = NuclearTheme.colors.border,
        borderWidth = NuclearTheme.metrics.borderWidth,
        shadow = true,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    request.song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = NuclearTheme.colors.foreground,
                    maxLines = if (Settings.shared.multilineSongTitles) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val progress = request.totalBytes?.takeIf { it > 0 }?.let { (request.downloadedBytes.toFloat() / it).coerceIn(0f, 1f) }
                val status =
                    when (request.state) {
                        DownloadQueueState.RUNNING -> {
                            stringResource(Res.string.downloading)
                        }

                        DownloadQueueState.QUEUED -> {
                            stringResource(Res.string.queued)
                        }

                        DownloadQueueState.PAUSED -> {
                            stringResource(Res.string.download_paused)
                        }

                        else -> {
                            stringResource(
                                when (request.lastError) {
                                    DownloadFailureCode.STORAGE_FULL.name -> Res.string.download_error_storage_full
                                    DownloadFailureCode.STORAGE_ACCESS.name -> Res.string.download_error_storage_access
                                    DownloadFailureCode.NETWORK.name -> Res.string.download_error_network
                                    DownloadFailureCode.INCOMPLETE.name -> Res.string.download_error_incomplete
                                    else -> Res.string.download_error_generic
                                },
                            )
                        }
                    }
                Text(
                    status,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        if (request.state == DownloadQueueState.FAILED) {
                            NuclearTheme.colors.accents.red
                        } else {
                            NuclearTheme.colors.foregroundSecondary
                        },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (request.state == DownloadQueueState.RUNNING) {
                    if (progress == null) {
                        LinearWavyProgressIndicator(Modifier.fillMaxWidth())
                    } else {
                        LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            when (request.state) {
                DownloadQueueState.RUNNING, DownloadQueueState.QUEUED -> {
                    NuclearIconButton(
                        onClick = { manager.pause(songId) },
                        variant = NuclearButtonVariant.Tertiary,
                        size = 36.dp,
                        shape = NuclearShapes.small,
                    ) {
                        Icon(MetrolistIcons.Filled.Pause, stringResource(Res.string.pause), modifier = Modifier.size(18.dp))
                    }
                }

                DownloadQueueState.PAUSED -> {
                    NuclearIconButton(
                        onClick = { manager.resume(songId) },
                        variant = NuclearButtonVariant.Primary,
                        size = 36.dp,
                        shape = NuclearShapes.small,
                    ) {
                        Icon(MetrolistIcons.Filled.PlayArrow, stringResource(Res.string.continue_action), modifier = Modifier.size(18.dp))
                    }
                }

                else -> {
                    NuclearIconButton(
                        onClick = { manager.retryFailed(songId) },
                        variant = NuclearButtonVariant.Primary,
                        size = 36.dp,
                        shape = NuclearShapes.small,
                    ) {
                        Icon(MetrolistIcons.Filled.Refresh, stringResource(Res.string.retry), modifier = Modifier.size(18.dp))
                    }
                }
            }
            NuclearIconButton(
                onClick = { manager.cancel(request.song) },
                variant = NuclearButtonVariant.Tertiary,
                size = 36.dp,
                shape = NuclearShapes.small,
            ) {
                Icon(MetrolistIcons.Default.Close, stringResource(Res.string.remove), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
internal fun RestoreDownloadsBanner(
    pendingIds: List<String>,
    database: MusicDatabase,
    manager: SongDownloadManager,
    modifier: Modifier = Modifier,
) {
    if (pendingIds.isEmpty()) return
    val scope = rememberCoroutineScope()
    var restoring by remember { mutableStateOf(false) }
    NuclearSurface(
        modifier = modifier.fillMaxWidth(),
        shape = NuclearShapes.medium,
        color = NuclearTheme.colors.backgroundSecondary,
        contentColor = NuclearTheme.colors.foreground,
        borderColor = NuclearTheme.colors.border,
        borderWidth = NuclearTheme.metrics.borderWidth,
        shadow = true,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = pluralStringResource(Res.plurals.downloads_restore_banner, pendingIds.size, pendingIds.size),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NuclearTheme.colors.foreground,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NuclearButton(
                    onClick = { PendingDownloadRestoreStore.clear() },
                    enabled = !restoring,
                    variant = NuclearButtonVariant.Tertiary,
                    size = NuclearButtonSize.ExtraSmall,
                    shape = NuclearShapes.small,
                ) {
                    Text(stringResource(Res.string.downloads_restore_dismiss), fontWeight = FontWeight.Bold)
                }
                NuclearButton(
                    onClick = {
                        restoring = true
                        scope.launch(Dispatchers.IO) {
                            try {
                                val songs =
                                    pendingIds.mapNotNull { id ->
                                        runCatching {
                                            database
                                                .dao()
                                                .song(id)
                                                .first()
                                                ?.toSongItem()
                                        }.getOrNull()
                                    }
                                if (songs.isNotEmpty()) {
                                    manager.downloadAll(songs)
                                }
                                PendingDownloadRestoreStore.clear()
                            } finally {
                                restoring = false
                            }
                        }
                    },
                    enabled = !restoring,
                    variant = NuclearButtonVariant.Primary,
                    size = NuclearButtonSize.ExtraSmall,
                    shape = NuclearShapes.small,
                ) {
                    Text(stringResource(Res.string.downloads_restore_action), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private const val PANEL_ROWS = 3

private fun List<DownloadRequest>.pendingDownloads(): List<DownloadRequest> =
    filter { it.isPending }
        .sortedWith(compareBy({ it.state != DownloadQueueState.RUNNING }, { it.state.ordinal }, { it.enqueuedAt }))
