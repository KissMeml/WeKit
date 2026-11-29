// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Arrow_back
import dev.ujhhgtg.wekit.R
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * The scaffold's back button: a circular MiUIX [IconButton] whose content color names the
 * action, matching HyperOS's flat navigation icon.
 */
@Composable
fun ExpressiveBackButton(
    modifier: Modifier = Modifier,
    icon: ImageVector = MaterialSymbols.Outlined.Arrow_back,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = MiuixTheme.colorScheme.onSurface,
    contentDescription: String = stringResource(R.string.accessibility_back),
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        backgroundColor = containerColor,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
        )
    }
}
