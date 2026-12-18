package com.metrolist.android.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.metrolist.android.utils.launchSafely
import com.metrolist.android.utils.readPlaylistCover
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.camera_unavailable
import com.metrolist.shared.playlist.storeCollectionCover
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.CollectionCoverDialog
import com.metrolist.shared.utils.CUSTOM_ARTWORK_DIRECTORY
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import java.io.File

@Composable
fun CollectionCoverEditor(
    type: String,
    onDismiss: () -> Unit,
    title: String? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember(type) { mutableStateOf(false) }
    var failed by remember(type) { mutableStateOf(false) }
    var pendingPhoto by remember(type) { mutableStateOf<Pair<Uri, File>?>(null) }
    val directory = remember { File(context.filesDir, CUSTOM_ARTWORK_DIRECTORY) }

    suspend fun save(read: (() -> ByteArray)?) {
        busy = true
        failed = false
        try {
            storeCollectionCover(type, directory, read)
            onDismiss()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            failed = true
        } finally {
            busy = false
        }
    }

    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                scope.launch { save { requireNotNull(context.contentResolver.openInputStream(uri)).use(::readPlaylistCover) } }
            }
        }
    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
            val captured = pendingPhoto
            pendingPhoto = null
            if (saved && captured != null) {
                scope.launch {
                    try {
                        save { requireNotNull(context.contentResolver.openInputStream(captured.first)).use(::readPlaylistCover) }
                    } finally {
                        captured.second.delete()
                    }
                }
            } else {
                captured?.second?.delete()
            }
        }

    fun launchCamera() {
        val shot = File(context.cacheDir, "collection_cover_${System.currentTimeMillis()}.jpg")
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

    CollectionCoverDialog(
        hasCover = Settings.shared.collectionCovers[type] != null,
        busy = busy,
        failed = failed,
        onChoose = { picker.launchSafely(context, "image/*") },
        onRemove = { scope.launch { save(null) } },
        onDismiss = onDismiss,
        title = title,
        onTakePhoto = ::launchCamera,
    )
}
