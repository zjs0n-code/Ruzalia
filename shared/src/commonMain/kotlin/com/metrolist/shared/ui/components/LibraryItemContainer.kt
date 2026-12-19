package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.onSecondaryClick
import com.metrolist.shared.ui.theme.gridCellInset
import com.metrolist.shared.ui.theme.gridCellShape
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun LibraryItemContainer(
    isGridView: Boolean,
    onMenuClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (isGridView) {
        Box(
            Modifier
                .clip(gridCellShape())
                .onSecondaryClick(onMenuClick)
                .then(modifier)
                .fillMaxWidth()
                .padding(gridCellInset()),
        ) {
            content()
        }
    } else {
        NuclearSurface(
            modifier =
                modifier
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                    .fillMaxWidth()
                    .onSecondaryClick(onMenuClick),
            shape = NuclearShapes.medium,
            color = NuclearTheme.colors.backgroundSecondary,
            shadow = true,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    CompositionLocalProvider(LocalInsideNuclearRowCard provides true) {
                        content()
                    }
                }
                if (onMenuClick != null) {
                    Spacer(Modifier.width(8.dp))
                    NuclearIconButton(
                        onClick = onMenuClick,
                        variant = NuclearButtonVariant.Tertiary,
                        size = 40.dp,
                        shape = NuclearShapes.medium,
                    ) {
                        Icon(MetrolistIcons.Default.MoreVert, contentDescription = stringResource(Res.string.more_options))
                    }
                }
            }
        }
    }
}
