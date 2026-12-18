/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.constants.ThumbnailCornerRadius
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.nuclear.NuclearShapes

val MetrolistShapes: Shapes = NuclearShapes

private val NuclearSmallThumbnailShape = RoundedCornerShape(4.dp)
private val NuclearThumbnailShape = RoundedCornerShape(6.dp)
private val NuclearAlbumArtShape = RoundedCornerShape(8.dp)
private val NuclearGridCellShape = RoundedCornerShape(minOf(ThumbnailCornerRadius, 8.dp))

object ComponentShapes {
    val CardShape = RoundedCornerShape(8.dp)
    val BottomSheetShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    val SmallThumbnailShape get() = NuclearSmallThumbnailShape
    val ThumbnailShape get() = NuclearThumbnailShape
    val AlbumArtShape get() = NuclearAlbumArtShape
    val MenuExteriorShape = RoundedCornerShape(12.dp)
    val MenuGroupShape = RoundedCornerShape(8.dp)
    val MenuItemShape = RoundedCornerShape(4.dp)
    val SearchExteriorCornerRadius = 12.dp
    val SearchItemCornerRadius = 4.dp
}

fun <T> uiEnhanced(
    legacy: T,
    enhanced: T,
): T = if (Settings.shared.uiEnhancements) enhanced else legacy

fun gridCellShape(): RoundedCornerShape = NuclearGridCellShape

fun gridCellInset(): Dp = 4.dp
