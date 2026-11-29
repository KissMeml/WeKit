package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Corner radius of a grouped settings card. Matches [top.yukonga.miuix.kmp.basic.CardDefaults.CornerRadius]. */
val CornerRadius = 16.dp

/** Vertical gap between standalone segmented cards that are not inside one [SegmentedColumn]. */
val SegmentedGap = 2.dp

/**
 * Background of a card-like widget ([BaseItemContainer], [BaseWidget]). Inside a
 * [SegmentedColumn] the group card already paints the surface, so items there resolve to
 * [Color.Transparent]; standalone widgets fall back to the MiUIX `surfaceContainer`.
 */
val LocalSegmentedItemContainerColor = compositionLocalOf<Color> { Color.Unspecified }

/** Resolves [LocalSegmentedItemContainerColor] against the MiUIX surface container color. */
@Composable
fun segmentedItemContainerColor(): Color =
    LocalSegmentedItemContainerColor.current.takeOrElse { MiuixTheme.colorScheme.surfaceContainer }
