// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2025-2026 InstallerX Revived contributors
package dev.ujhhgtg.wekit.ui.content.miuix

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

@Composable
fun IntNumberPickerWidget(
    icon: ImageVector? = null,
    iconPlaceholder: Boolean = false,
    title: String,
    description: String? = null,
    enabled: Boolean = true,
    value: Int,
    startInt: Int,
    endInt: Int,
    stepSize: Int = 0, // 0 for continuous dragging, > 0 for discrete snap steps
    showTooltip: Boolean = true, // Toggle for the floating tooltip
    valueSuffix: String = "",
    subduedValue: Boolean = false,
    onValueClick: (() -> Unit)? = null,
    onValueChange: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var lastIntValue by remember(value) { mutableIntStateOf(value) }
    // miuix's Slider reports a drag through its value callbacks; there is no thumb slot to host
    // the tooltip, so it is overlaid on the track and keyed off these signals.
    var isDragging by remember { mutableStateOf(false) }
    var trackWidth by remember { mutableIntStateOf(0) }
    // miuix draws the thumb as a circle inscribed in the track height.
    val thumbRadiusPx = with(density) { (SliderDefaults.MinHeight / 2).roundToPx() }

    val colorScheme = MiuixTheme.colorScheme

    // Calculate steps. 0 means continuous dragging without snap points.
    val stepsCount = if (stepSize > 0) {
        maxOf(0, (endInt - startInt) / stepSize - 1)
    } else {
        0
    }

    val handleValueChange: (Float) -> Unit = { raw ->
        isDragging = true
        val intValue = raw.roundToInt()
        if (intValue != lastIntValue) {
            if (stepSize == 0) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            else haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
            lastIntValue = intValue
            onValueChange(intValue)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariantActions,
                )
            } else if (iconPlaceholder) {
                Spacer(modifier = Modifier.size(24.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colorScheme.onSurfaceContainer,
                    style = MiuixTheme.textStyles.headline1.copy(fontWeight = FontWeight.Medium)
                )
                if (description != null) {
                    Text(
                        text = description,
                        color = colorScheme.onSurfaceVariantSummary,
                        style = MiuixTheme.textStyles.body2
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                start = if (icon != null || iconPlaceholder) 56.dp else 16.dp,
                end = 36.dp,
            )
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .onSizeChanged { trackWidth = it.width }
            ) {
                Slider(
                    value = value.toFloat(),
                    onValueChange = handleValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = enabled,
                    valueRange = startInt.toFloat()..endInt.toFloat(),
                    steps = stepsCount,
                    onValueChangeFinished = { isDragging = false },
                    hapticEffect = SliderDefaults.SliderHapticEffect.None,
                )
                // The thumb travels [thumbRadius, width - thumbRadius]; the tooltip follows it.
                DragValueTooltip(
                    visible = showTooltip && isDragging && enabled,
                    currentValue = lastIntValue,
                    thumbCenterX = {
                        thumbRadiusPx + sliderFraction(value, startInt, endInt) *
                            (trackWidth - 2 * thumbRadiusPx).coerceAtLeast(0)
                    },
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            val valueModifier = Modifier
                .defaultMinSize(minWidth = 36.dp)
                .then(
                    if (onValueClick != null) Modifier.clickable(onClick = onValueClick)
                    else Modifier
                )
                .padding(horizontal = 4.dp, vertical = 8.dp)
            if (subduedValue) {
                Text(
                    text = "$value$valueSuffix",
                    modifier = valueModifier,
                    color = colorScheme.onSurfaceVariantSummary,
                    style = MiuixTheme.textStyles.body2,
                    textAlign = TextAlign.End
                )
            } else {
                Text(
                    text = "$value$valueSuffix",
                    modifier = valueModifier,
                    style = MiuixTheme.textStyles.body2,
                    textAlign = TextAlign.End
                )
            }
        }
        Spacer(modifier = Modifier.size(8.dp))
    }
}

private fun sliderFraction(value: Int, start: Int, end: Int): Float =
    if (endInt == start) 0f else ((value - start).toFloat() / (endInt - start)).coerceIn(0f, 1f)

/**
 * The floating value bubble shown above the slider thumb while dragging. Positioned from the
 * track's measured width in the layout phase so it never triggers recomposition while dragging.
 *
 * @param visible Whether the bubble is shown (driving the fade in/out).
 * @param currentValue The value to display.
 * @param thumbCenterX Returns the thumb's horizontal center in pixels within the track box.
 */
@Composable
private fun DragValueTooltip(
    visible: Boolean,
    currentValue: Int,
    thumbCenterX: () -> Float,
) {
    val density = LocalDensity.current
    var tooltipWidth by remember { mutableIntStateOf(0) }
    var tooltipHeight by remember { mutableIntStateOf(0) }
    val gapPx = with(density) { 16.dp.roundToPx() }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(150)),
        exit = fadeOut(animationSpec = tween(150)),
        modifier = Modifier
            .onSizeChanged {
                tooltipWidth = it.width
                tooltipHeight = it.height
            }
            .offset {
                IntOffset(
                    x = (thumbCenterX() - tooltipWidth / 2f).roundToInt(),
                    y = -(tooltipHeight + gapPx),
                )
            },
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = currentValue.toString(),
                color = MiuixTheme.colorScheme.surface,
                style = MiuixTheme.textStyles.footnote1
            )
        }
    }
}
