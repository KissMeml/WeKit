// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.ujhhgtg.wekit.R
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet

/** Bottom padding so scrollable content clears the system nav bar comfortably. */
val SETTINGS_CONTENT_BOTTOM_INSET = 32.dp

/**
 * Shared settings scaffold: collapsing blurred HyperOS title bar with an optional back button +
 * a scroll-through-blur [LazyColumn], mirroring [MiuixListScaffold] with back and action
 * callbacks. Themed through [MiuixModuleTheme].
 */
@Composable
fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)?,
    actions: @Composable RowScope.() -> Unit = {},
    content: LazyListScope.() -> Unit,
) {
    MiuixListScaffold(
        title = title,
        navigationIcon = if (onBack != null) {
            { ExpressiveBackButton(onClick = onBack) }
        } else {
            null
        },
        actions = actions,
        content = content,
    )
}

/**
 * Full-viewport empty state for a settings list: centered title, optional message,
 * and optional filled action button.
 */
@Composable
fun LazyItemScope.SettingsEmptyState(
    title: String,
    message: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillParentMaxSize().padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.title3,
                color = MiuixTheme.colorScheme.onBackground,
            )
            if (message != null) {
                Text(
                    text = message,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    modifier = Modifier.padding(top = 24.dp),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(text = actionLabel, style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/**
 * Two-button confirmation dialog; [destructive] tints the confirm action with the error color.
 * Rendered at window level, so it works on any page regardless of its scaffold.
 */
@Composable
fun SettingsConfirmDialog(
    show: Boolean,
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    destructive: Boolean = false,
    loading: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!show) return
    MiuixMessageDialog(
        show = true,
        title = title,
        message = message,
        confirmLabel = confirmLabel,
        onConfirm = onConfirm,
        dismissLabel = dismissLabel,
        onDismiss = onDismiss,
        destructive = destructive,
        loading = loading,
    )
}

/**
 * Back guard shared by the detail screens' creation mode: while [guardActive] (a savable but
 * unsaved draft), every back attempt — scaffold back button or system gesture — opens a
 * confirm-discard dialog instead of leaving; otherwise back passes straight through. Returns the
 * guarded callback to hand to [SettingsScaffold]'s onBack. Dialog copy defaults to the
 * creation wording; override the labels for other guard kinds (e.g. discarding edits).
 */
@Composable
fun rememberCreationBackGuard(
    guardActive: Boolean,
    onBack: () -> Unit,
    dialogTitle: String = stringResource(R.string.agent_discard_creation_title),
    dialogMessage: String = stringResource(R.string.agent_discard_creation_message),
    confirmLabel: String = stringResource(R.string.agent_discard_creation_confirm),
): () -> Unit {
    var showDiscard by remember { mutableStateOf(false) }
    BackHandler(enabled = guardActive) { showDiscard = true }
    SettingsConfirmDialog(
        show = showDiscard,
        title = dialogTitle,
        message = dialogMessage,
        confirmLabel = confirmLabel,
        dismissLabel = stringResource(R.string.dialog_cancel),
        destructive = true,
        onConfirm = {
            showDiscard = false
            onBack()
        },
        onDismiss = { showDiscard = false },
    )
    return { if (guardActive) showDiscard = true else onBack() }
}

/** Compact list action button with a leading icon that swaps to a progress spinner while loading. */
@Composable
fun SettingsListActionButton(
    label: String,
    icon: ImageVector,
    loading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.size(8.dp))
        Text(text = label, style = MiuixTheme.textStyles.button)
    }
}

/** Horizontal wrapper for paired list actions, applying content padding and the bottom inset. */
@Composable
fun SettingsActionRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = SETTINGS_CONTENT_BOTTOM_INSET),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/** Full-height editor sheet: scrolling body content plus a fixed bottom action bar. */
@Composable
fun SettingsEditorSheet(
    show: Boolean,
    title: String,
    onDismiss: () -> Unit,
    bottomBar: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!show) return
    WindowBottomSheet(
        show = true,
        title = title,
        onDismissRequest = onDismiss,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                content = content,
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 8.dp),
            ) {
                bottomBar()
            }
        }
    }
}
