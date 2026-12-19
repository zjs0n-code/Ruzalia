@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.listentogether

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.back
import com.metrolist.shared.ui.components.CollapsingTopAppBar
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.nuclear.NuclearButtonVariant
import com.metrolist.shared.ui.theme.nuclear.NuclearIconButton
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.utils.verticalScrollWithDrag
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSubScreen(
    title: String,
    onNavigateBack: (() -> Unit)?,
    bottomInset: Dp = 0.dp,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = NuclearTheme.colors.background,
        topBar = {
            CollapsingTopAppBar(
                title = title,
                navigationIcon = {
                    if (onNavigateBack != null) {
                        NuclearIconButton(
                            onClick = onNavigateBack,
                            variant = NuclearButtonVariant.Tertiary,
                            size = 44.dp,
                            shape = NuclearShapes.medium,
                            modifier = Modifier.padding(start = 6.dp),
                        ) {
                            Icon(
                                MetrolistIcons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.back),
                            )
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = NuclearTheme.colors.background,
                        scrolledContainerColor = NuclearTheme.colors.background,
                    ),
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            Box(Modifier.padding(bottom = bottomInset)) {
                floatingActionButton()
            }
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScrollWithDrag(rememberScrollState())
                    .focusGroup()
                    .padding(top = 16.dp, bottom = 16.dp + bottomInset),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            content()
        }
    }
}

@Composable
internal fun SettingsSubScreenGroup(
    title: String? = null,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth().focusGroup()) {
        title?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = NuclearTheme.colors.foreground,
                modifier = Modifier.padding(start = 16.dp, end = 32.dp, top = 20.dp, bottom = 10.dp),
            )
        }
        content()
    }
}

@Composable
internal fun SettingsSubScreenGroup(
    title: String? = null,
    items: List<SettingsSubScreenItem>,
    horizontalPadding: Dp = 16.dp,
) {
    SettingsSubScreenGroup(title) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { item ->
                SettingsSubScreenItemRow(
                    item = item,
                    horizontalPadding = horizontalPadding,
                )
            }
        }
    }
}

@Composable
private fun SettingsSubScreenItemRow(
    item: SettingsSubScreenItem,
    horizontalPadding: Dp = 16.dp,
) {
    val shape = NuclearShapes.medium
    NuclearSurface(
        onClick = item.onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding).focusOutline(shape),
        shape = shape,
        color = NuclearTheme.colors.backgroundSecondary,
        contentColor = NuclearTheme.colors.foreground,
        shadow = true,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item.leadingContent?.let {
                it()
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NuclearTheme.colors.foreground,
                )
                item.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = NuclearTheme.colors.foregroundSecondary,
                    )
                }
            }
            item.trailingContent?.let {
                Spacer(Modifier.width(8.dp))
                it()
            }
        }
    }
}

internal data class SettingsSubScreenItem(
    val title: String,
    val description: String? = null,
    val leadingContent: (@Composable () -> Unit)? = null,
    val trailingContent: (@Composable () -> Unit)? = null,
    val onClick: (() -> Unit)? = null,
)
