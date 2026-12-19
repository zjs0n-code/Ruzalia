package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearSurface
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.contentColorOn

internal val LocalInsideNuclearRowCard = compositionLocalOf { false }

@Composable
fun GroupedListItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isCurrent: Boolean = false,
    content: @Composable () -> Unit,
) {
    val shape = NuclearShapes.medium
    val fill =
        when {
            isSelected -> NuclearTheme.colors.accents.blue
            isCurrent -> MaterialTheme.colorScheme.secondaryContainer
            else -> NuclearTheme.colors.backgroundSecondary
        }
    val contentColor = NuclearTheme.colors.contentColorOn(fill)

    Box(modifier.padding(horizontal = 8.dp).padding(bottom = if (index < count - 1) 6.dp else 0.dp)) {
        NuclearSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = fill,
            contentColor = contentColor,
            shadow = true,
        ) {
            CompositionLocalProvider(LocalInsideNuclearRowCard provides true) {
                content()
            }
        }
    }
}
