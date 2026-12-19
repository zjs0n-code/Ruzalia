package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.utils.carouselScroll
import com.metrolist.shared.ui.utils.rememberGalleryFlingBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun VideoShelf(
    items: List<YTItem>,
    onItemClick: (YTItem) -> Unit,
    onItemLongClick: ((YTItem) -> Unit)?,
    modifier: Modifier = Modifier,
    menuActionLabel: String = stringResource(Res.string.more_options),
    isWide: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = if (isWide) 24.dp else 16.dp),
    currentSongId: State<String?> = remember { mutableStateOf(null) },
    isPlaying: State<Boolean> = remember { mutableStateOf(false) },
    isItemEnabled: (YTItem) -> Boolean = { true },
    onArtistClick: ((String) -> Unit)? = null,
    onAlbumClick: ((String) -> Unit)? = null,
    onItemsVisible: ((List<YTItem>) -> Unit)? = null,
    continuationContent: (@Composable () -> Unit)? = null,
    showDurationBadge: Boolean = false,
    state: LazyListState = rememberLazyListState(),
) {
    val flingBehavior = rememberGalleryFlingBehavior()
    val cardWidth = if (isWide) 320.dp else 264.dp
    LazyRow(
        state = state,
        flingBehavior = flingBehavior,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = contentPadding,
        modifier = modifier.fillMaxWidth().carouselScroll(state, flingBehavior),
    ) {
        items(items.size, key = { index -> "${items[index].id}_$index" }) { index ->
            val item = items[index]
            val enabled = isItemEnabled(item)
            val playback by rememberItemPlayback(item.id, currentSongId, isPlaying)
            if (onItemsVisible != null) {
                LaunchedEffect(item.id, (item as? SongItem)?.duration) { onItemsVisible(listOf(item)) }
            }
            Box(Modifier.width(cardWidth)) {
                YTGridItem(
                    item = item,
                    showDurationBadge = showDurationBadge,
                    onClick = { onItemClick(item) },
                    onLongClick = onItemLongClick?.let { callback -> { callback(item) } },
                    menuActionLabel = menuActionLabel,
                    onArtistClick = onArtistClick.takeIf { enabled },
                    onAlbumClick = onAlbumClick.takeIf { enabled },
                    fillWidth = true,
                    artworkAspectRatio = 16f / 9f,
                    artworkModifier = Modifier,
                    carouselItemDrawInfo = null,
                    isCurrent = playback.isCurrent,
                    isPlaying = playback.isPlaying,
                    enabled = enabled,
                    largeText = isWide,
                    clickableMetadata = isWide && !LocalIsTv.current,
                )
            }
        }
        if (continuationContent != null) {
            item(key = "video_shelf_continuation") {
                Box(Modifier.width(cardWidth).height(160.dp), contentAlignment = Alignment.Center) {
                    continuationContent.invoke()
                }
            }
        }
    }
}
