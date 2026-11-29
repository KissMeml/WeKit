// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2023-2026 iamr0s, InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * A base widget component designed for setting items and list entries, built on miuix
 * [BasicComponent]. It supports icons, headlines, supporting text, and custom trailing content,
 * with the same slots and interaction model as its Material 3 counterpart.
 *
 * @param modifier The [Modifier] to be applied to the widget.
 * @param icon The [ImageVector] to be displayed at the start of the widget.
 * @param iconColor The color applied to the [icon].
 * @param iconPlaceholder If true, maintains a consistent leading space even when [icon] is null.
 * @param title The primary headline text of the widget.
 * @param titleStyle The [TextStyle] applied to the [title]. Defaults to the miuix row title style.
 * @param description Optional supporting text displayed below the title.
 * @param descriptionStyle The [TextStyle] applied to the [description].
 * @param descriptionColor Optional color applied to the [description] text.
 * If null, an adaptive color derived from the selection state is used.
 * @param enabled Controls the enabled state of the widget.
 * This also controls clickability for [onClick] and [onTrailingClick] when those callbacks are provided.
 * @param isError If true, applies the error color to the description text.
 * @param selected If true, highlights the widget: title, description and icon take the primary color.
 * @param onClick Callback to be invoked when the main/left area is clicked. If null, the main area is not clickable.
 * @param onTrailingClick Callback to be invoked when the trailing/right area is clicked.
 * @param clickHaptic The type of haptic feedback to perform on click. Set to null to disable.
 * @param trailingDivider If true, displays a vertical divider before [trailingContent].
 * @param headlineTrailingContent A composable slot displayed inline after the headline text.
 * @param foreContent A composable slot for content displayed alongside/over the headline.
 * @param trailingContent A composable slot for trailing content, e.g. switches, checkboxes, or arrows.
 * It receives the interaction source shared with the row (or the trailing area's own one when the
 * trailing area clicks independently), for synchronized visual feedback.
 */
@Composable
fun BaseWidget(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    iconPlaceholder: Boolean = false,
    title: String,
    titleStyle: TextStyle = MiuixTheme.textStyles.headline1,
    description: String? = null,
    descriptionStyle: TextStyle = MiuixTheme.textStyles.body2,
    descriptionColor: Color? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onTrailingClick: (() -> Unit)? = null,
    clickHaptic: HapticFeedbackType? = HapticFeedbackType.VirtualKey,
    trailingDivider: Boolean = false,
    headlineTrailingContent: @Composable RowScope.() -> Unit = {},
    foreContent: @Composable BoxScope.() -> Unit = {},
    trailingContent: @Composable BoxScope.(interactionSource: MutableInteractionSource) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val alpha = if (enabled) 1f else 0.38f

    val interactionSource = remember { MutableInteractionSource() }
    val trailingInteractionSource = remember { MutableInteractionSource() }
    val trailingContentInteractionSource =
        if (onTrailingClick != null || trailingDivider) trailingInteractionSource else interactionSource

    val handleTrailingClick = onTrailingClick?.let { callback ->
        {
            clickHaptic?.let { haptic.performHapticFeedback(it) }
            callback()
        }
    }

    val density = LocalDensity.current
    val dynamicInternalPadding = (4 * density.fontScale).dp

    val baseShape = LocalSegmentedItemShape.current
    val colorScheme = MiuixTheme.colorScheme

    // Rows draw their title at medium weight, like miuix's own BasicComponent; a caller-supplied
    // style is used verbatim.
    val defaultTitleStyle = MiuixTheme.textStyles.headline1
    val resolvedTitleStyle =
        if (titleStyle == defaultTitleStyle) defaultTitleStyle.copy(fontWeight = FontWeight.Medium) else titleStyle

    val contentColor = if (selected) colorScheme.primary else colorScheme.onSurfaceContainer
    val resolvedIconColor = iconColor ?: if (selected) contentColor else colorScheme.onSurfaceVariantActions
    val finalDescriptionColor = when {
        isError -> colorScheme.error
        descriptionColor != null -> descriptionColor
        selected -> contentColor
        else -> colorScheme.onSurfaceVariantSummary
    }

    /*
     * Disabled colors intentionally keep their original alpha here.
     *
     * We apply disabled opacity with Modifier.alpha(alpha) around each slot instead, so that
     * clickable and non-clickable rows share exactly the same disabled look.
     */

    val leadingContent: (@Composable () -> Unit)? =
        if (icon != null || iconPlaceholder) {
            {
                // BasicComponent gaps the start slot and the text by 8dp; the extra 8dp here
                // restores the 16dp leading gap of the Material 3 row.
                Box(modifier = Modifier.padding(end = 8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .alpha(alpha),
                        contentAlignment = Alignment.Center
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = resolvedIconColor
                            )
                        } else {
                            Spacer(modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        } else {
            null
        }

    val trailing: @Composable RowScope.() -> Unit = {
        Row(
            modifier = Modifier.alpha(alpha),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (trailingDivider) VerticalDivider(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .then(
                        if (handleTrailingClick != null) {
                            Modifier.clickable(
                                enabled = enabled,
                                interactionSource = trailingInteractionSource,
                                indication = LocalIndication.current,
                                onClick = handleTrailingClick
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(start = if (trailingDivider) 16.dp else 0.dp),
                contentAlignment = Alignment.Center
            ) {
                trailingContent(trailingContentInteractionSource)
            }
        }
    }

    val headline: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .alpha(alpha)
                .padding(
                    top = dynamicInternalPadding,
                    bottom = if (description == null) dynamicInternalPadding else 0.dp
                )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = resolvedTitleStyle,
                    color = contentColor
                )
                headlineTrailingContent()
            }

            foreContent()
        }
    }

    val itemModifier = modifier
        .fillMaxWidth()
        .clip(baseShape)
        .background(segmentedItemContainerColor())
        .then(
            if (!enabled) {
                Modifier.semantics { disabled() }
            } else {
                Modifier
            }
        )

    BasicComponent(
        modifier = itemModifier,
        startAction = leadingContent,
        endActions = trailing,
        insideMargin = BasicComponentDefaults.InsideMargin,
        onClick = onClick?.let { callback ->
            {
                clickHaptic?.let { haptic.performHapticFeedback(it) }
                callback()
            }
        },
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        headline()
        description?.let { text ->
            Text(
                text = text,
                style = descriptionStyle,
                color = finalDescriptionColor,
                modifier = Modifier
                    .alpha(alpha)
                    .padding(bottom = dynamicInternalPadding)
            )
        }
    }
}
