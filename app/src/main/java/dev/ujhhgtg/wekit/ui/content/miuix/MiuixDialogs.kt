// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 WeKit contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * The paired action row of a MiUIX dialog: dismiss on the left, confirm on the right, each
 * weighted equally with a gap between — one row, never one button per line.
 *
 * @param confirmLabel Label of the confirm action; null hides the confirm button.
 * @param onConfirm Invoked by the confirm button.
 * @param dismissLabel Label of the dismiss action; null hides the dismiss button.
 * @param onDismiss Invoked by the dismiss button.
 * @param destructive Tints the confirm action with the error color.
 * @param loading Swaps the confirm label for a progress spinner and disables both buttons.
 */
@Composable
fun DialogActionButtons(
    confirmLabel: String?,
    onConfirm: () -> Unit,
    dismissLabel: String?,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    loading: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dismissLabel != null) {
            TextButton(
                text = dismissLabel,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                enabled = !loading,
            )
        }
        if (confirmLabel != null) {
            if (dismissLabel != null) Spacer(Modifier.width(20.dp))
            TextButton(
                text = confirmLabel,
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                enabled = !loading,
                colors = if (destructive) {
                    ButtonDefaults.textButtonColorsPrimary(textColor = MiuixTheme.colorScheme.error)
                } else {
                    ButtonDefaults.textButtonColorsPrimary()
                },
            )
        }
    }
}

/**
 * A window-level MiUIX dialog with a title, a message and a paired action row, for the standard
 * cancel/confirm flow. Rendered at window level, so it needs no MiUIX `Scaffold` ancestor.
 *
 * @param show Whether the dialog is shown.
 * @param title The dialog title.
 * @param message The dialog body text.
 * @param confirmLabel Label of the confirm action; null hides the confirm button.
 * @param onConfirm Invoked by the confirm button.
 * @param dismissLabel Label of the dismiss action; null hides the dismiss button.
 * @param onDismiss Invoked by the dismiss button, by tapping outside or by the back gesture.
 * @param destructive Tints the confirm action with the error color.
 * @param loading Swaps the confirm label for a progress spinner and disables both buttons.
 */
@Composable
fun MiuixMessageDialog(
    show: Boolean,
    title: String,
    message: String,
    confirmLabel: String?,
    onConfirm: () -> Unit,
    dismissLabel: String?,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    loading: Boolean = false,
) {
    WindowDialog(
        show = show,
        title = title,
        summary = message,
        onDismissRequest = onDismiss,
    ) {
        if (loading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                )
            }
        } else {
            DialogActionButtons(
                confirmLabel = confirmLabel,
                onConfirm = onConfirm,
                dismissLabel = dismissLabel,
                onDismiss = onDismiss,
                destructive = destructive,
                loading = loading,
            )
        }
    }
}
