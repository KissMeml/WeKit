// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2023-2026 iamr0s, InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.popup.WindowDropdownPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class DropdownOption<T>(val value: T, val label: String)

/**
 * An option list anchored to its parent layout, for compact fixed choices. Selection applies
 * instantly through [onValueChange].
 */
@Composable
fun <T> ExpressiveOptionDropdown(
    expanded: Boolean,
    value: T,
    options: List<DropdownOption<T>>,
    onDismissRequest: () -> Unit,
    onValueChange: (T) -> Unit,
) {
    val entry = remember(options, value, onValueChange) {
        DropdownEntry(
            options.map { option ->
                DropdownItem(
                    text = option.label,
                    selected = option.value == value,
                    onClick = { onValueChange(option.value) },
                )
            },
        )
    }
    WindowDropdownPopup(
        entry = entry,
        show = expanded,
        onDismiss = onDismissRequest,
        onDismissFinished = {},
        maxHeight = null,
        dropdownColors = DropdownDefaults.dropdownColors(),
    )
}

/**
 * A standard clickable row showing the current choice that opens a HyperOS-style dropdown list.
 *
 * @param icon Optional leading icon.
 * @param iconPlaceholder If true, keeps the leading space when [icon] is null.
 * @param title The row headline.
 * @param description Supporting text; the selected option's label when null.
 * @param value The current value.
 * @param options The fixed set of choices.
 * @param enabled Whether the row opens the dropdown.
 * @param onValueChange Invoked with the chosen value; applies instantly.
 */
@Composable
fun <T> DropDownMenuWidget(
    icon: ImageVector? = null,
    iconPlaceholder: Boolean = false,
    title: String,
    description: String?,
    value: T,
    options: List<DropdownOption<T>>,
    enabled: Boolean = true,
    onValueChange: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = options.first { it.value == value }
    val entry = remember(options, value, onValueChange) {
        DropdownEntry(
            options.map { option ->
                DropdownItem(
                    text = option.label,
                    selected = option.value == value,
                    onClick = { onValueChange(option.value) },
                )
            },
        )
    }
    val actionColor = if (enabled) {
        MiuixTheme.colorScheme.onSurfaceVariantActions
    } else {
        MiuixTheme.colorScheme.disabledOnSecondaryVariant
    }

    BaseWidget(
        icon = icon,
        iconPlaceholder = iconPlaceholder,
        title = title,
        description = description ?: selected.label,
        enabled = enabled,
        onClick = if (enabled) ({ expanded = true }) else null,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DropdownArrowEndAction(actionColor = actionColor)
            WindowDropdownPopup(
                entry = entry,
                show = expanded,
                onDismiss = { expanded = false },
                onDismissFinished = {},
                maxHeight = null,
                dropdownColors = DropdownDefaults.dropdownColors(),
            )
        }
    }
}
