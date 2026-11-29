// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import androidx.compose.runtime.Composable
import dev.ujhhgtg.wekit.ui.utils.theme.MiuixModuleTheme
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * Shared page scaffold of the module's MiUIX settings UI: a HyperOS [TopAppBar] that collapses
 * on scroll (and may be dragged), blurred over the content when the platform supports it, an
 * optional navigation icon, and free [content] that scrolls through the blur.
 *
 * Wraps everything in [MiuixModuleTheme], so any page using it is themed consistently.
 *
 * @param title The page title.
 * @param modifier The [Modifier] to be applied to the scaffold.
 * @param navigationIcon Optional leading composable, e.g. an [ExpressiveBackButton].
 * @param actions Trailing action icons.
 * @param bottomContent Content pinned under the title area (e.g. a tab row), sharing the bar's
 * blur surface.
 * @param scrollBehavior The collapse behavior of the title.
 * @param pinned Whether the title stays fixed (small title) instead of collapsing.
 * @param content The page content; receives the padding that clears the bar.
 */
@Composable
fun MiuixScaffold(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
    scrollBehavior: ScrollBehavior = MiuixScrollBehavior(),
    pinned: Boolean = false,
    content: @Composable (PaddingValues) -> Unit,
) {
    MiuixModuleTheme {
        val barBackdrop = rememberMiuixBlurBackdrop()
        val state = scrollBehavior.state

        val barModifier = Modifier
            .miuixAppBarBlur(barBackdrop)
            // Dragging the bar itself collapses/expands it, like its Material 3 counterpart; the
            // fling is handed to the scroll behavior to settle.
            .draggable(
                state = rememberDraggableState { delta -> state.heightOffset += delta },
                orientation = Orientation.Vertical,
                enabled = !scrollBehavior.isPinned && !pinned,
                onDragStopped = { velocity ->
                    scrollBehavior.nestedScrollConnection.onPostFling(
                        consumed = Velocity.Zero,
                        available = Velocity(0f, velocity),
                    )
                },
            )

        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = MiuixTheme.colorScheme.surface,
            topBar = {
                if (pinned) {
                    SmallTopAppBar(
                        title = title,
                        modifier = barModifier,
                        color = barBackdrop.miuixAppBarColor(),
                        navigationIcon = { navigationIcon?.invoke() },
                        actions = actions,
                        scrollBehavior = scrollBehavior,
                        bottomContent = bottomContent,
                    )
                } else {
                    TopAppBar(
                        title = title,
                        modifier = barModifier,
                        color = barBackdrop.miuixAppBarColor(),
                        navigationIcon = { navigationIcon?.invoke() },
                        actions = actions,
                        scrollBehavior = scrollBehavior,
                        bottomContent = bottomContent,
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .miuixBackdropLayer(barBackdrop),
            ) {
                content(innerPadding)
            }
        }
    }
}

/**
 * [MiuixScaffold] with a scroll-through-blur [LazyColumn] as its content, for the standard
 * settings list pages.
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
    MiuixScaffold(
        title = title,
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        bottomContent = bottomContent,
        scrollBehavior = scrollBehavior,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
            content = content,
        )
    }
}
