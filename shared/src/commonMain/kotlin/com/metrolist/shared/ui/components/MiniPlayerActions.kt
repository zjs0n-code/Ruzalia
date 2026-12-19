@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.mini_player_subscribe_artist
import com.metrolist.shared.generated.resources.mini_player_unsubscribe_artist
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

@Composable
fun MiniPlayerActions(
    isLiked: Boolean,
    isArtistSubscribed: Boolean,
    onAddToPlaylist: (() -> Unit)?,
    onLike: (() -> Unit)?,
    onSubscribeToggle: (() -> Unit)?,
    @Suppress("UNUSED_PARAMETER") borderColor: Color,
    @Suppress("UNUSED_PARAMETER") contentColor: Color,
) {
    val settings = Settings.shared
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (settings.showMiniPlayerPlaylistButton && onAddToPlaylist != null) {
            MiniPlayerActionButton(
                icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                label = stringResource(Res.string.add_to_playlist),
                onClick = onAddToPlaylist,
                isActive = false,
            )
        }
        if (settings.showMiniPlayerSubscribeButton && onSubscribeToggle != null) {
            MiniPlayerActionButton(
                icon = if (isArtistSubscribed) MetrolistIcons.Filled.PersonRemove else MetrolistIcons.Filled.PersonAdd,
                label =
                    stringResource(
                        if (isArtistSubscribed) Res.string.mini_player_unsubscribe_artist else Res.string.mini_player_subscribe_artist,
                    ),
                onClick = onSubscribeToggle,
                isActive = isArtistSubscribed,
            )
        }
        if (settings.showMiniPlayerLikeButton && onLike != null) {
            MiniPlayerActionButton(
                icon = if (isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                label = stringResource(if (isLiked) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                onClick = onLike,
                isActive = isLiked,
                activeColor = MaterialTheme.colorScheme.primaryContainer,
                activeContentColor = NuclearTheme.colors.accents.red,
            )
        }
    }
}

@Composable
private fun MiniPlayerActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isActive: Boolean,
    activeColor: Color = MaterialTheme.colorScheme.primaryContainer,
    activeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    NuclearIconButton(
        onClick = onClick,
        variant = if (isActive) NuclearButtonVariant.Primary else NuclearButtonVariant.Tertiary,
        size = 40.dp,
        shape = NuclearShapes.medium,
        color = if (isActive) activeColor else NuclearTheme.colors.backgroundSecondary,
        contentColor = if (isActive) activeContentColor else NuclearTheme.colors.foreground,
        modifier = Modifier.tvFocusHighlight(NuclearShapes.medium, scale = 1.05f, borderWidth = 3.dp),
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
    }
}
