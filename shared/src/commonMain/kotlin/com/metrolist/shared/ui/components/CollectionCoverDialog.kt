package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.choose_from_library
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.edit_playlist_cover
import com.metrolist.shared.generated.resources.edit_playlist_cover_note
import com.metrolist.shared.generated.resources.playlist_cover_local
import com.metrolist.shared.generated.resources.playlist_cover_local_description
import com.metrolist.shared.generated.resources.playlist_cover_update_failed
import com.metrolist.shared.generated.resources.playlist_cover_youtube
import com.metrolist.shared.generated.resources.remove_custom_image
import com.metrolist.shared.generated.resources.take_a_photo
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistCoverMethodDialog(
    onDismiss: () -> Unit,
    onSelect: (uploadToYouTube: Boolean) -> Unit,
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        NuclearSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = NuclearShapes.large,
            contentPadding =
                androidx.compose.foundation.layout
                    .PaddingValues(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(Res.string.edit_playlist_cover),
                    style = MaterialTheme.typography.titleLarge,
                )
                NuclearButton(
                    onClick = { onSelect(false) },
                    modifier = Modifier.fillMaxWidth(),
                    variant = NuclearButtonVariant.Primary,
                ) {
                    Text(stringResource(Res.string.playlist_cover_local))
                }
                Text(
                    text = stringResource(Res.string.playlist_cover_local_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                NuclearButton(
                    onClick = { onSelect(true) },
                    modifier = Modifier.fillMaxWidth(),
                    variant = NuclearButtonVariant.Tertiary,
                ) {
                    Text(stringResource(Res.string.playlist_cover_youtube))
                }
                Text(
                    text = stringResource(Res.string.edit_playlist_cover_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                NuclearButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    variant = NuclearButtonVariant.Secondary,
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionCoverDialog(
    hasCover: Boolean,
    busy: Boolean,
    failed: Boolean,
    onChoose: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
    title: String? = null,
    onTakePhoto: (() -> Unit)? = null,
) {
    BasicAlertDialog(onDismissRequest = { if (!busy) onDismiss() }) {
        NuclearSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = NuclearShapes.large,
            contentPadding =
                androidx.compose.foundation.layout
                    .PaddingValues(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = title ?: stringResource(Res.string.edit_playlist_cover),
                    style = MaterialTheme.typography.titleLarge,
                )
                NuclearButton(
                    onClick = onChoose,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    variant = NuclearButtonVariant.Primary,
                ) {
                    Text(stringResource(Res.string.choose_from_library))
                }
                if (onTakePhoto != null) {
                    NuclearButton(
                        onClick = onTakePhoto,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                        variant = NuclearButtonVariant.Tertiary,
                    ) {
                        Text(stringResource(Res.string.take_a_photo))
                    }
                }
                if (hasCover) {
                    NuclearButton(
                        onClick = onRemove,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                        variant = NuclearButtonVariant.Danger,
                    ) {
                        Text(stringResource(Res.string.remove_custom_image))
                    }
                }
                if (failed) {
                    Text(
                        stringResource(Res.string.playlist_cover_update_failed),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                NuclearButton(
                    onClick = onDismiss,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                    variant = NuclearButtonVariant.Secondary,
                ) {
                    Text(stringResource(Res.string.close))
                }
            }
        }
    }
}
