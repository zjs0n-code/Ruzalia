package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes
import com.metrolist.shared.ui.theme.nuclear.NuclearTheme
import com.metrolist.shared.ui.theme.nuclear.nuclearBorder

@Composable
fun GroupedListItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isCurrent: Boolean = false,
    content: @Composable () -> Unit,
) {
    val shape = if (isCurrent || isSelected) NuclearShapes.medium else NuclearShapes.small
    val colors =
        animateCurrentSongColors(
            isCurrent = isCurrent,
            container = if (isSelected) MaterialTheme.colorScheme.primaryContainer else NuclearTheme.colors.backgroundSecondary,
        )
    val borderColor =
        if (isCurrent || isSelected) {
            NuclearTheme.colors.border
        } else {
            Color.Transparent
        }

    Box(modifier.padding(bottom = if (index < count - 1) 6.dp else 0.dp)) {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .nuclearBorder(shape, borderColor, NuclearTheme.metrics.borderWidth),
            shape = shape,
            color = colors.container,
            content = content,
        )
    }
}
