package com.metrolist.android.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.utils.CustomArtworkOriginals
import com.metrolist.android.utils.launchSafely
import com.metrolist.android.utils.readPlaylistCover
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album_cover
import com.metrolist.shared.generated.resources.camera_unavailable
import com.metrolist.shared.generated.resources.song_cover
import com.metrolist.shared.ui.components.CollectionCoverDialog
import com.metrolist.shared.utils.CUSTOM_ARTWORK_DIRECTORY
import com.metrolist.shared.utils.isCustomArtwork
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.io.File

internal fun persistCustomArtworkBytes(
    context: android.content.Context,
    prefix: String,
    bytes: ByteArray,
): String? =
    runCatching {
        val dir = File(context.filesDir, CUSTOM_ARTWORK_DIRECTORY).apply { mkdirs() }
        val safePrefix = prefix.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val dest = File(dir, "${safePrefix}_${System.currentTimeMillis()}.jpg")
        dest.writeBytes(bytes)
        dest.absolutePath
    }.getOrNull()

internal fun deleteCustomArtworkFile(
    context: android.content.Context,
    url: String?,
) {
    if (!url.isCustomArtwork()) return
    val value = url ?: return
    val dir = File(context.filesDir, CUSTOM_ARTWORK_DIRECTORY)
    val direct = File(value)
    if (direct.parentFile == dir && direct.exists()) {
        runCatching { direct.delete() }
        return
    }
    val name = value.substringAfterLast('/').substringBefore('?')
    if (name.isNotBlank()) {
        runCatching { File(dir, name).takeIf(File::exists)?.delete() }
    }
}

@Composable
private fun CoverPickerHost(
    key: String,
    title: String,
    hasCover: Boolean,
    open: Boolean,
    onDismiss: () -> Unit,
    onSaveBytes: suspend (ByteArray) -> Unit,
    onRemove: suspend () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember(key) { mutableStateOf(false) }
    var failed by remember(key) { mutableStateOf(false) }
    var pendingPhoto by remember(key) { mutableStateOf<Pair<Uri, File>?>(null) }

    suspend fun runSave(read: () -> ByteArray) {
        busy = true
        failed = false
        try {
            val bytes = withContext(Dispatchers.IO) { read() }
            require(bytes.isNotEmpty())
            onSaveBytes(bytes)
            onDismiss()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            failed = true
        } finally {
            busy = false
        }
    }

    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    runSave { requireNotNull(context.contentResolver.openInputStream(uri)).use(::readPlaylistCover) }
                }
            }
        }

    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
            val captured = pendingPhoto
            pendingPhoto = null
            if (saved && captured != null) {
                scope.launch {
                    try {
                        runSave { requireNotNull(context.contentResolver.openInputStream(captured.first)).use(::readPlaylistCover) }
                    } finally {
                        captured.second.delete()
                    }
                }
            } else {
                captured?.second?.delete()
            }
        }

    fun launchCamera() {
        val shot = File(context.cacheDir, "artwork_shot_${System.currentTimeMillis()}.jpg")
        val uri =
            runCatching {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", shot)
            }.getOrNull()
        if (uri == null) {
            shot.delete()
            scope.launch {
                Toast.makeText(context, getString(Res.string.camera_unavailable), Toast.LENGTH_SHORT).show()
            }
            return
        }
        pendingPhoto = uri to shot
        runCatching { cameraLauncher.launch(uri) }.onFailure {
            pendingPhoto = null
            shot.delete()
            scope.launch {
                Toast.makeText(context, getString(Res.string.camera_unavailable), Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (open) {
        CollectionCoverDialog(
            hasCover = hasCover,
            busy = busy,
            failed = failed,
            onChoose = { galleryLauncher.launchSafely(context, arrayOf("image/*")) },
            onTakePhoto = ::launchCamera,
            onRemove = {
                scope.launch {
                    busy = true
                    failed = false
                    try {
                        onRemove()
                        onDismiss()
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        failed = true
                    } finally {
                        busy = false
                    }
                }
            },
            onDismiss = onDismiss,
            title = title,
        )
    }
}

/**
 * Shared song cover picker and storage helper used by both [SongMenu] and [PlayerMenu].
 */
@Composable
fun rememberSongCoverEditor(songId: String): () -> Unit {
    val context = LocalContext.current
    val database: MusicDatabase = koinInject()
    val playerConnection = LocalPlayerConnection.current
    val song by remember(database, songId) { database.dao().song(songId) }.collectAsState(initial = null)
    var open by rememberSaveable(songId) { mutableStateOf(false) }

    CoverPickerHost(
        key = "song:$songId",
        title = stringResource(Res.string.song_cover),
        hasCover = song?.song?.thumbnailUrl.isCustomArtwork(),
        open = open,
        onDismiss = { open = false },
        onSaveBytes = { bytes ->
            val current = withContext(Dispatchers.IO) { database.dao().getSongById(songId) } ?: return@CoverPickerHost
            val previous = current.song.thumbnailUrl
            val savedPath =
                withContext(Dispatchers.IO) {
                    val path = requireNotNull(persistCustomArtworkBytes(context, "song_$songId", bytes))
                    CustomArtworkOriginals.rememberSong(context, current.song.id, previous)
                    database.dao().upsertSongEntity(current.song.copy(thumbnailUrl = path))
                    if (previous.isCustomArtwork()) deleteCustomArtworkFile(context, previous)
                    path
                }
            playerConnection?.refreshSongArtwork(songId, savedPath)
        },
        onRemove = {
            val current = withContext(Dispatchers.IO) { database.dao().getSongById(songId) } ?: return@CoverPickerHost
            val previous = current.song.thumbnailUrl
            val restored =
                withContext(Dispatchers.IO) {
                    val original =
                        CustomArtworkOriginals.takeSong(context, current.song.id)
                            ?: "https://i.ytimg.com/vi/${current.song.id}/hqdefault.jpg"
                    database.dao().upsertSongEntity(current.song.copy(thumbnailUrl = original))
                    deleteCustomArtworkFile(context, previous)
                    original
                }
            playerConnection?.refreshSongArtwork(songId, restored)
        },
    )

    return remember(songId) { { open = true } }
}

/**
 * Shared album cover picker and storage helper used by [AlbumScreen] and [AlbumMenu].
 */
@Composable
fun rememberAlbumCoverEditor(albumId: String): () -> Unit {
    val context = LocalContext.current
    val database: MusicDatabase = koinInject()
    val album by remember(database, albumId) { database.dao().album(albumId) }.collectAsState(initial = null)
    var open by rememberSaveable(albumId) { mutableStateOf(false) }

    CoverPickerHost(
        key = "album:$albumId",
        title = stringResource(Res.string.album_cover),
        hasCover = album?.album?.thumbnailUrl.isCustomArtwork(),
        open = open,
        onDismiss = { open = false },
        onSaveBytes = { bytes ->
            val current =
                withContext(Dispatchers.IO) { database.dao().albumEntitiesByIds(listOf(albumId)).firstOrNull() }
                    ?: return@CoverPickerHost
            val previous = current.thumbnailUrl
            withContext(Dispatchers.IO) {
                val path = requireNotNull(persistCustomArtworkBytes(context, "album_$albumId", bytes))
                CustomArtworkOriginals.rememberAlbum(context, current.id, previous)
                database.dao().upsert(current.copy(thumbnailUrl = path))
                if (previous.isCustomArtwork()) deleteCustomArtworkFile(context, previous)
            }
        },
        onRemove = {
            val current =
                withContext(Dispatchers.IO) { database.dao().albumEntitiesByIds(listOf(albumId)).firstOrNull() }
                    ?: return@CoverPickerHost
            val previous = current.thumbnailUrl
            withContext(Dispatchers.IO) {
                val original = CustomArtworkOriginals.takeAlbum(context, current.id)
                database.dao().upsert(current.copy(thumbnailUrl = original))
                deleteCustomArtworkFile(context, previous)
            }
        },
    )

    return remember(albumId) { { open = true } }
}
