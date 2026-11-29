// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import dev.ujhhgtg.wekit.ui.utils.theme.MiuixModuleTheme
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Shared list scaffold of the module's MiUIX settings pages: a HyperOS large-title
 * [TopAppBar] that collapses on scroll (and may be dragged), blurred over the list when the
 * platform supports it, an optional navigation icon, and a scroll-through-blur [LazyColumn].
 *
 * Wraps everything in [MiuixModuleTheme], so any page using it is themed consistently.
 *
 * @param title The page title.
 * @param modifier The [Modifier] to be applied to the scaffold.
 * @param navigationIcon Optional leading composable, e.g. an [ExpressiveBackButton].
 * @param actions Trailing action icons.
 * @param bottomContent Content pinned under the title area (e.g. a tab row), sharing the bar's
 * blur surface.
 * @param scrollBehavior The collapse behavior of the title; pass a pinned one to keep the large
 * title fixed.
 * @param content The list items.
 */
@Composable
fun MiuixListScaffold(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
    scrollBehavior: ScrollBehavior = MiuixScrollBehavior(),
    content: LazyListScope.() -> Unit,
) {
    MiuixModuleTheme {
        val barBackdrop = rememberMiuixBlurBackdrop()
        val state = scrollBehavior.state

        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MiuixTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    title = title,
                    modifier = Modifier
                        .miuixAppBarBlur(barBackdrop)
                        // Dragging the bar itself collapses/expands it, like its Material 3
                        // counterpart; the fling is handed to the scroll behavior to settle.
                        .draggable(
                            state = rememberDraggableState { delta -> state.heightOffset += delta },
                            orientation = Orientation.Vertical,
                            enabled = !scrollBehavior.isPinned,
                            onDragStopped = { velocity ->
                                scrollBehavior.nestedScrollConnection.onPostFling(
                                    consumed = Velocity.Zero,
                                    available = Velocity(0f, velocity),
                                )
                            },
                        ),
                    color = barBackdrop.miuixAppBarColor(),
                    navigationIcon = { navigationIcon?.invoke() },
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                    bottomContent = bottomContent,
                )
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .miuixBackdropLayer(barBackdrop),
                contentPadding = innerPadding,
                content = content,
            )
        }
    }
}
