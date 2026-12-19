@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.ui.screens.settings.SettingsSubScreen
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.toSongItem
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.clear
import com.metrolist.shared.generated.resources.clear_recognition_history_description
import com.metrolist.shared.generated.resources.clear_recognition_history_question
import com.metrolist.shared.generated.resources.recognition_history
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.utils.containsNormalized
import com.metrolist.shared.utils.normalizeForSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun RecognitionHistoryScreen(onNavigateBack: () -> Unit) {
    val database: MusicDatabase = koinInject()
    val playerConnection = LocalPlayerConnection.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var confirmClearHistory by remember { mutableStateOf(false) }
    val allHistory by remember(database) { database.dao().recognitionHistory() }.collectAsState(initial = emptyList())
    val history =
        remember(allHistory, query) {
            val normalized = query.trim().normalizeForSearch()
            if (normalized.isEmpty()) {
                allHistory
            } else {
                allHistory.filter {
                    it.title.containsNormalized(normalized) || it.artist.containsNormalized(normalized)
                }
            }
        }

    SettingsSubScreen(
        title = stringResource(Res.string.recognition_history),
        onNavigateBack = onNavigateBack,
        actions = {
            NuclearIconButton(
                onClick = { confirmClearHistory = true },
                enabled = history.isNotEmpty(),
                variant = NuclearButtonVariant.Tertiary,
                size = 40.dp,
                shape = NuclearShapes.medium,
            ) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Delete,
                    contentDescription = stringResource(Res.string.clear),
                    modifier = Modifier.size(20.dp),
                )
            }
        },
        contentScrollable = false,
    ) {
        RecognitionHistoryContent(
            history = history,
            query = query,
            onQueryChange = { query = it },
            onPlay = { entry ->
                entry.toSongItem()?.let { playerConnection?.playSong(it, "") }
            },
            onDelete = { entry ->
                scope.launch(Dispatchers.IO) {
                    database.dao().deleteRecognitionHistoryById(entry.id)
                }
            },
        )
    }

    PopupVisibility(visible = confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            title = { Text(stringResource(Res.string.clear_recognition_history_question)) },
            text = { Text(stringResource(Res.string.clear_recognition_history_description)) },
            confirmButton = {
                NuclearButton(
                    onClick = {
                        confirmClearHistory = false
                        scope.launch(Dispatchers.IO) { database.dao().clearRecognitionHistory() }
                    },
                    variant = NuclearButtonVariant.Danger,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                ) {
                    Text(stringResource(Res.string.clear), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                NuclearButton(
                    onClick = { confirmClearHistory = false },
                    variant = NuclearButtonVariant.Tertiary,
                    size = NuclearButtonSize.Small,
                    shape = NuclearShapes.medium,
                ) {
                    Text(stringResource(Res.string.cancel), fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}
