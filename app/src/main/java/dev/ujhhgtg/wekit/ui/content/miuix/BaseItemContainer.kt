// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip

/**
 * A card-like container that follows the segmented environment: inside a [SegmentedColumn] or a
 * [lazySegmentedItems] list it takes the group's shape, and paints its own surface only when it
 * stands alone.
 */
@Composable
fun BaseItemContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Read the dynamic shape from the SegmentedColumn environment
    val baseShape = LocalSegmentedItemShape.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(baseShape)
            .background(segmentedItemContainerColor()),
    ) {
        content()
    }
}
