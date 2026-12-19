@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.selection

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.deselect_all
import com.metrolist.shared.generated.resources.menu
import com.metrolist.shared.generated.resources.n_selected
import com.metrolist.shared.generated.resources.select_all
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The one selection top bar used by every screen: close (X), "N selected", a select-all
 * checkbox and the three-dots button that opens the screen's selection menu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionTopBar(
    count: Int,
    allSelected: Boolean,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
    moreEnabled: Boolean = count > 0,
    showSelectAll: Boolean = true,
    showClose: Boolean = true,
) {
    val selectedLabel = pluralStringResource(Res.plurals.n_selected, count, count)
    val selectAllChecked = allSelected && count > 0
    val selectAllLabel = stringResource(if (selectAllChecked) Res.string.deselect_all else Res.string.select_all)
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = selectedLabel,
                fontWeight = FontWeight.Bold,
                color = NuclearTheme.colors.foreground,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
        navigationIcon =
            if (showClose) {
                {
                    NuclearIconButton(
                        onClick = onClose,
                        variant = NuclearButtonVariant.Tertiary,
                        size = 44.dp,
                        shape = NuclearShapes.medium,
                        modifier = Modifier.padding(start = 6.dp),
                    ) {
                        Icon(
                            MetrolistIcons.Filled.Close,
                            contentDescription = stringResource(Res.string.cancel),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                {}
            },
        actions = {
            if (showSelectAll) {
                Checkbox(
                    modifier =
                        Modifier.semantics(mergeDescendants = true) {
                            contentDescription = selectAllLabel
                        },
                    checked = selectAllChecked,
                    onCheckedChange = { onSelectAll() },
                )
                Spacer(Modifier.width(4.dp))
            }
            NuclearIconButton(
                modifier = Modifier.padding(end = 6.dp).navigationPopupSource(),
                onClick = onMore,
                enabled = moreEnabled,
                variant = NuclearButtonVariant.Tertiary,
                size = 44.dp,
                shape = NuclearShapes.medium,
            ) {
                Icon(
                    MetrolistIcons.Default.MoreVert,
                    contentDescription = stringResource(Res.string.menu),
                    modifier = Modifier.size(20.dp),
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = NuclearTheme.colors.background,
                scrolledContainerColor = NuclearTheme.colors.background,
            ),
    )
}
