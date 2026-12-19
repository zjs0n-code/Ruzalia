@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.explicit
import com.metrolist.shared.generated.resources.show_less
import com.metrolist.shared.generated.resources.show_more
import com.metrolist.shared.ui.components.AutoPlaylistThumbnail
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.ExpandableText
import com.metrolist.shared.ui.components.MenuBottomSheet
import com.metrolist.shared.ui.components.ModalSheetState
import com.metrolist.shared.ui.components.PlayerMenuActionGroup
import com.metrolist.shared.ui.components.PlayerMenuActionPair
import com.metrolist.shared.ui.components.PlayerMenuPrimaryActions
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.isAutoPlaylistIcon
import com.metrolist.shared.ui.components.playbackMarquee
import com.metrolist.shared.ui.components.rememberModalSheetState
import com.metrolist.shared.ui.components.squareArtworkSlot
import com.metrolist.shared.ui.icons.SongStatusIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.nuclearOutlineOverlay
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.utils.artistArtworkShape
import org.jetbrains.compose.resources.stringResource

/** A media item's menu in a modal bottom sheet. */
@Composable
fun MediaMenuSheet(
    model: MediaMenuModel,
    onDismiss: () -> Unit,
    sheetState: ModalSheetState = rememberModalSheetState(),
) {
    MenuBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        MediaMenuSheetContent(model)
    }
}

@Composable
fun MediaMenuSheetContent(model: MediaMenuModel) {
    NuclearSurface(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
        shape = NuclearShapes.medium,
        color = NuclearTheme.colors.backgroundSecondary,
        shadow = true,
        contentPadding = PaddingValues(10.dp),
    ) {
        ExpressiveMediaMenuHeader(
            title = model.title,
            subtitle = model.subtitle,
            subtitleLinks = model.subtitleLinks,
            thumbnail = model.thumbnail,
            thumbnailAspectRatio = model.thumbnailAspectRatio,
            fallbackIcon = model.fallbackIcon,
            isExplicit = model.isExplicit,
            artistId = model.artistId,
            actions =
                model.headerActions.map { action ->
                    MediaMenuHeaderAction(
                        icon = action.icon,
                        contentDescription = action.title,
                        onClick = action.onClick,
                        isPrimary = action.prominent,
                        isToggle = action.selected != null,
                        isChecked = action.selected == true,
                        isLoading = action.isLoading,
                    )
                },
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        thickness = 1.dp,
        color = NuclearTheme.colors.border,
    )
    model.description?.takeIf(String::isNotBlank)?.let { description ->
        ExpandableText(
            text = description,
            showMoreText = stringResource(Res.string.show_more),
            showLessText = stringResource(Res.string.show_less),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
    // More than four tiles cannot fit their labels on a phone, so the rest lead the list instead.
    val tiles = model.primaryActions.take(MAX_SHEET_TILES)
    val spilledTiles = model.primaryActions.drop(MAX_SHEET_TILES)
    if (tiles.isEmpty()) {
        Spacer(Modifier.height(12.dp))
    }
    PlayerMenuPrimaryActions(
        actions = tiles,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
    )
    (listOf(spilledTiles) + model.actionGroups).filter { it.isNotEmpty() }.forEach { actions ->
        val groupModifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        if (actions.size == 2 && actions.all { it.description == null }) {
            PlayerMenuActionPair(actions = actions, modifier = groupModifier)
        } else {
            PlayerMenuActionGroup(actions = actions, modifier = groupModifier)
        }
    }
}

private const val MAX_SHEET_TILES = 4

@Composable
fun ExpressiveMediaMenuHeader(
    title: String,
    subtitle: String?,
    thumbnail: String?,
    modifier: Modifier = Modifier,
    thumbnailAspectRatio: Float = 1f,
    fallbackIcon: ImageVector? = null,
    isExplicit: Boolean = false,
    artistId: String? = null,
    actions: List<MediaMenuHeaderAction> = emptyList(),
    subtitleLinks: AnnotatedString? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (thumbnail.isAutoPlaylistIcon()) {
            AutoPlaylistThumbnail(
                thumbnail,
                Modifier
                    .size(
                        56.dp,
                    ).nuclearOutlineOverlay(NuclearShapes.small, NuclearTheme.colors.border, NuclearTheme.metrics.borderWidth),
                NuclearShapes.small,
            )
        } else if (thumbnail != null) {
            val thumbShape = if (artistId != null) artistArtworkShape(artistId) else NuclearShapes.small
            AsyncImage(
                url = thumbnail,
                contentDescription = null,
                modifier =
                    Modifier
                        .squareArtworkSlot(if (artistId != null) 72.dp else 56.dp, thumbnailAspectRatio)
                        .clip(thumbShape)
                        .nuclearOutlineOverlay(thumbShape, NuclearTheme.colors.border, NuclearTheme.metrics.borderWidth),
                contentScale = ContentScale.Crop,
            )
        } else if (fallbackIcon != null) {
            Box(
                modifier =
                    Modifier
                        .size(64.dp)
                        .clip(NuclearShapes.medium)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isExplicit && subtitle.isNullOrBlank()) {
                    MediaMenuExplicitBadge()
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = title,
                    style = if (artistId != null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        Modifier
                            .weight(
                                1f,
                                fill = false,
                            ).playbackMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp),
                )
            }
            subtitle?.takeIf { it.isNotBlank() }?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isExplicit) {
                        MediaMenuExplicitBadge()
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = subtitleLinks ?: AnnotatedString(it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier
                                .weight(1f, fill = false)
                                .then(
                                    if (subtitleLinks == null) {
                                        Modifier.playbackMarquee(iterations = 1, initialDelayMillis = 3000, velocity = 30.dp)
                                    } else {
                                        Modifier
                                    },
                                ),
                    )
                }
            }
        }

        if (actions.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                actions.forEach { action ->
                    val variant =
                        if (action.isPrimary) {
                            NuclearButtonVariant.Primary
                        } else {
                            NuclearButtonVariant.Tertiary
                        }
                    val iconTint =
                        when {
                            action.isToggle && action.isChecked -> NuclearTheme.colors.accents.red
                            action.tint != null -> action.tint
                            action.isPrimary -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> NuclearTheme.colors.foreground
                        }
                    NuclearIconButton(
                        onClick = action.onClick,
                        variant = variant,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        color =
                            if (action.isPrimary) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                NuclearTheme.colors.backgroundSecondary
                            },
                        contentColor = iconTint,
                        modifier = Modifier.tvFocusHighlight(NuclearShapes.medium),
                    ) {
                        if (action.isLoading) {
                            ContainedLoadingIndicator(Modifier.size(24.dp), label = action.contentDescription)
                        } else {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.contentDescription,
                                tint = iconTint,
                                modifier = Modifier.size(if (action.isPrimary) 26.dp else 22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MediaMenuExplicitBadge() {
    Icon(
        imageVector = SongStatusIcons.Explicit,
        contentDescription = stringResource(Res.string.explicit),
        tint = Color.Unspecified,
        modifier = Modifier.size(16.dp),
    )
}

data class MediaMenuHeaderAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val tint: Color? = null,
    val isPrimary: Boolean = false,
    val isToggle: Boolean = false,
    val isChecked: Boolean = false,
    val isLoading: Boolean = false,
)
