// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Lazy-list counterpart of [SegmentedColumn]: emits one card per item, each following the
 * segmented shape grammar (full radius on the outer edges, [ConnectionRadius] inside) and the
 * [SegmentedGap] seam, so a filtered list of rows reads as one spliced group.
 */
fun <T> LazyListScope.lazySegmentedItems(
    items: List<T>,
    key: (T) -> Any,
    itemContent: @Composable (T) -> Unit,
) {
    itemsIndexed(
        items = items,
        key = { _, item -> key(item) },
    ) { index, item ->
        val targetTop = if (index == 0) CornerRadius else ConnectionRadius
        val targetBottom = if (index == items.lastIndex) CornerRadius else ConnectionRadius
        val top by animateDpAsState(
            targetValue = targetTop,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 800f),
            label = "segmentedTopRadius",
        )
        val bottom by animateDpAsState(
            targetValue = targetBottom,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 800f),
            label = "segmentedBottomRadius",
        )
        val shape = RoundedCornerShape(
            topStart = top,
            topEnd = top,
            bottomStart = bottom,
            bottomEnd = bottom,
        )
        val cardColor = MiuixTheme.colorScheme.surfaceContainer

        Box(
            Modifier
                .animateItem()
                .padding(top = if (index == 0) 0.dp else SegmentedGap),
        ) {
            CompositionLocalProvider(
                LocalSegmentedItemShape provides shape,
                LocalSegmentedItemContainerColor provides cardColor,
            ) {
                itemContent(item)
            }
        }
    }
}
