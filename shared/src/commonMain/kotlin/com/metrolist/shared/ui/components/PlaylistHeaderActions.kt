@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButton
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonSize
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaylistHeaderActions(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    showPlayback: Boolean,
    isFavorite: Boolean,
    onFavorite: (() -> Unit)?,
    buttonHeight: Dp,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showPlayback) {
            HeaderPlaybackButtons(onPlayAll, onShuffle, playLabel, shuffleLabel, buttonHeight, Modifier.weight(1f))
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (onFavorite != null) {
            NuclearIconButton(
                onClick = onFavorite,
                variant = if (isFavorite) NuclearButtonVariant.Danger else NuclearButtonVariant.Secondary,
                size = buttonHeight,
                shape = NuclearShapes.medium,
                modifier = Modifier.tvFocusHighlight(NuclearShapes.medium),
            ) {
                Icon(
                    if (isFavorite) MetrolistIcons.Filled.Favorite else MetrolistIcons.Default.FavoriteBorder,
                    stringResource(if (isFavorite) Res.string.remove_from_favorites else Res.string.add_to_favorites),
                    Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
internal fun HeaderPlaybackButtons(
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit,
    playLabel: String,
    shuffleLabel: String,
    buttonHeight: Dp,
    modifier: Modifier = Modifier,
    playFirst: Boolean = false,
    @Suppress("UNUSED_PARAMETER") tonalShuffle: Boolean = false,
    enabled: Boolean = true,
) {
    val labels = if (playFirst) listOf(playLabel, shuffleLabel) else listOf(shuffleLabel, playLabel)
    val icons =
        if (playFirst) {
            listOf(
                MetrolistIcons.Default.PlayArrow,
                MetrolistIcons.Rounded.Shuffle,
            )
        } else {
            listOf(MetrolistIcons.Rounded.Shuffle, MetrolistIcons.Default.PlayArrow)
        }
    val callbacks = if (playFirst) listOf(onPlayAll, onShuffle) else listOf(onShuffle, onPlayAll)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            val isShuffle = index == if (playFirst) 1 else 0
            NuclearButton(
                onClick = callbacks[index],
                enabled = enabled,
                variant = if (isShuffle) NuclearButtonVariant.Secondary else NuclearButtonVariant.Primary,
                size = NuclearButtonSize.Default,
                shape = NuclearShapes.medium,
                modifier = Modifier.weight(1f).height(buttonHeight).tvFocusHighlight(NuclearShapes.medium),
            ) {
                Icon(icons[index], null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
