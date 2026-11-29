// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.RadioButtonDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A setting widget with a miuix [RadioButton] trailing content.
 *
 * @param title The primary text displayed in the widget.
 * @param modifier The [Modifier] to be applied to the widget.
 * @param description Optional supporting text displayed below the title.
 * @param descriptionStyle The [TextStyle] applied to the [description].
 * @param icon The [ImageVector] to be displayed at the start of the widget.
 * @param iconPlaceholder If true, maintains a consistent leading space even when [icon] is null.
 * @param selected Whether this option is currently selected. The selected row is highlighted the
 * miuix way: its texts and icon take the primary color.
 * @param enabled Whether the widget is enabled and interactive.
 * @param trailingDivider Whether to display a vertical divider before the radio button,
 * visually separating the main and trailing click areas.
 * @param onClick Optional callback for the main/left area. When omitted, the main area
 * selects the option for backwards compatibility.
 * @param onSelect Callback invoked when the option is selected via the radio button.
 * When omitted, selection falls back to [onClick]; provide both to give the main area a
 * separate action such as opening a detail screen.
 */
@Composable
fun RadioButtonWidget(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    descriptionStyle: TextStyle = MiuixTheme.textStyles.body2,
    icon: ImageVector? = null,
    iconPlaceholder: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    trailingDivider: Boolean = false,
    onClick: (() -> Unit)? = null,
    onSelect: (() -> Unit)? = null,
) {
    val selectAction = onSelect ?: onClick
    val separateClickAreas = (onClick != null && onSelect != null) || trailingDivider

    BaseWidget(
        // Merge semantics and define role/state for screen readers
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.RadioButton
            this.selected = selected
        },
        icon = icon,
        iconPlaceholder = iconPlaceholder,
        title = title,
        description = description,
        descriptionStyle = descriptionStyle,
        selected = selected,
        enabled = enabled,
        onClick = onClick ?: selectAction,
        trailingDivider = trailingDivider,
    ) {
        RadioButton(
            selected = selected,
            // The row click is handled by BaseWidget unless the trailing area acts
            // independently; passing null avoids double-triggering. miuix's RadioButton
            // performs its own toggle haptic when it owns the click.
            onClick = if (separateClickAreas) {
                { selectAction?.invoke() }
            } else {
                null
            },
            // Clear child semantics to avoid double reading by TalkBack
            modifier = Modifier.clearAndSetSemantics {},
            enabled = enabled,
            colors = RadioButtonDefaults.radioButtonColors(selectedColor = MiuixTheme.colorScheme.primary),
        )
    }
}
