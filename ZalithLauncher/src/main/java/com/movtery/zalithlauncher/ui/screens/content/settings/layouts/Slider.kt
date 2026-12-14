/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.settings.layouts

import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.unit.IntSettingUnit
import com.movtery.zalithlauncher.setting.unit.NullableIntSettingUnit
import com.movtery.zalithlauncher.setting.unit.min
import com.movtery.zalithlauncher.ui.components.IndicatorSlider
import com.movtery.zalithlauncher.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import java.text.DecimalFormat
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.movtery.zalithlauncher.ui.components.SliderValueEditDialog
import com.movtery.zalithlauncher.ui.components.TitleAndSummary
import com.movtery.zalithlauncher.ui.screens.content.elements.DisabledAlpha

@Composable
fun IntSliderSettingsCard(
    value: Int,
    title: String,
    position: CardPosition,
    modifier: Modifier = Modifier,
    outerShape: Dp = 14.dp,
    innerShape: Dp = 2.dp,
    summary: String? = null,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    suffix: String? = null,
    onValueChange: (Int) -> Unit = {},
    onValueChangeFinished: () -> Unit = {},
    enabled: Boolean = true,
    disabledReason: String? = null,
    shorter: Boolean = true,
    fineTuningControl: Boolean = false,
    valueText: ((Float) -> String)? = null,
    editable: Boolean = true, // false: tapping the value does not open the type-a-number box
    titleStyle: TextStyle = MaterialTheme.typography.titleSmall,
    summaryStyle: TextStyle = MaterialTheme.typography.labelSmall,
    appendContent: @Composable () -> Unit = {},
    previewContent: @Composable ColumnScope.() -> Unit = {}
) {
    SettingsCard(
        modifier = modifier,
        position = position,
        outerShape = outerShape,
        innerShape = innerShape
    ) {
        var showValueEditDialog by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(
                modifier = Modifier.alpha(alpha = if (enabled) 1f else DisabledAlpha)
            ) {
                TitleAndSummary(
                    title = title,
                    summary = summary,
                    titleStyle = titleStyle,
                    summaryStyle = summaryStyle
                )
            }
            SettingsDisabledReason(disabledReason, enabled)
            // Aura: − slider + and a plain value (settings.html); tap the value to type a number
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val tapStep = remember(valueRange, steps, suffix) { auraSliderStep(valueRange, steps, suffix) }
                val latest by rememberUpdatedState(value) // hold-repeat runs in a coroutine, needs the newest value
                fun nudge(dir: Int) {
                    val v = (latest + dir * tapStep).coerceIn(valueRange.start.toInt(), valueRange.endInclusive.toInt())
                    if (v != latest) onValueChange(v)
                }
                AuraRoundStepButton(text = "−", enabled = enabled, onStep = { nudge(-1) }, onRelease = onValueChangeFinished)
                IndicatorSlider(
                    modifier = Modifier.weight(1f),
                    value = value.toFloat(),
                    enabled = enabled,
                    onValueChange = { onValueChange(it.toInt()) },
                    onValueChangeFinished = { onValueChangeFinished() },
                    valueRange = valueRange,
                    steps = steps
                )
                AuraRoundStepButton(text = "+", enabled = enabled, onStep = { nudge(1) }, onRelease = onValueChangeFinished)
                Text(
                    modifier = Modifier
                        .widthIn(min = 84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = enabled && editable) { showValueEditDialog = true }
                        .padding(vertical = 10.dp)
                        .alpha(if (enabled) 1f else DisabledAlpha),
                    text = valueText?.invoke(value.toFloat()) ?: auraUnitText(value, suffix),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                appendContent()
            }
            previewContent()
        }

        if (showValueEditDialog) {
            SliderValueEditDialog(
                onDismissRequest = { showValueEditDialog = false },
                title = title,
                valueRange = valueRange,
                value = value.toFloat(),
                onValueChange = { onValueChange(it.toInt()) },
                onValueChangeFinished = onValueChangeFinished,
                intCheck = true
            )
        }
    }
}

@Composable
fun IntSliderSettingsCard(
    unit: IntSettingUnit,
    onValueChange: (Int) -> Unit = {},
    title: String,
    position: CardPosition,
    modifier: Modifier = Modifier,
    outerShape: Dp = 14.dp,
    innerShape: Dp = 2.dp,
    summary: String? = null,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    suffix: String? = null,
    enabled: Boolean = true,
    disabledReason: String? = null,
    shorter: Boolean = true,
    fineTuningControl: Boolean = false,
    valueText: ((Float) -> String)? = null,
    editable: Boolean = true, // false: tapping the value does not open the type-a-number box
    titleStyle: TextStyle = MaterialTheme.typography.titleSmall,
    summaryStyle: TextStyle = MaterialTheme.typography.labelSmall,
    appendContent: @Composable () -> Unit = {},
    previewContent: @Composable ColumnScope.() -> Unit = {}
) {
    IntSliderSettingsCard(
        value = unit.state,
        title = title,
        position = position,
        modifier = modifier,
        outerShape = outerShape,
        innerShape = innerShape,
        summary = summary,
        valueRange = valueRange,
        steps = steps,
        suffix = suffix,
        onValueChange = {
            unit.updateState(it)
            onValueChange(it)
        },
        onValueChangeFinished = { unit.save(unit.flow.value) },
        enabled = enabled,
        disabledReason = disabledReason,
        shorter = shorter,
        fineTuningControl = fineTuningControl,
        valueText = valueText,
        editable = editable,
        titleStyle = titleStyle,
        summaryStyle = summaryStyle,
        appendContent = appendContent,
        previewContent = previewContent
    )
}

@Composable
fun IntSliderSettingsCard(
    unit: NullableIntSettingUnit,
    onValueChange: (Int) -> Unit = {},
    title: String,
    position: CardPosition,
    modifier: Modifier = Modifier,
    outerShape: Dp = 14.dp,
    innerShape: Dp = 2.dp,
    summary: String? = null,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    suffix: String? = null,
    enabled: Boolean = true,
    disabledReason: String? = null,
    shorter: Boolean = true,
    fineTuningControl: Boolean = false,
    valueText: ((Float) -> String)? = null,
    editable: Boolean = true, // false: tapping the value does not open the type-a-number box
    titleStyle: TextStyle = MaterialTheme.typography.titleSmall,
    summaryStyle: TextStyle = MaterialTheme.typography.labelSmall,
    appendContent: @Composable () -> Unit = {},
    previewContent: @Composable ColumnScope.() -> Unit = {}
) {
    IntSliderSettingsCard(
        value = unit.state ?: unit.min,
        title = title,
        position = position,
        modifier = modifier,
        outerShape = outerShape,
        innerShape = innerShape,
        summary = summary,
        valueRange = valueRange,
        steps = steps,
        suffix = suffix,
        onValueChange = {
            unit.updateState(it)
            onValueChange(it)
        },
        onValueChangeFinished = { unit.save(unit.flow.value) },
        enabled = enabled,
        disabledReason = disabledReason,
        shorter = shorter,
        fineTuningControl = fineTuningControl,
        valueText = valueText,
        editable = editable,
        titleStyle = titleStyle,
        summaryStyle = summaryStyle,
        appendContent = appendContent,
        previewContent = previewContent
    )
}
/** Aura: size of one −/+ tap — the slider's own step, 64 MB for RAM, else 1 (hold the button to go faster) */
internal fun auraSliderStep(range: ClosedFloatingPointRange<Float>, steps: Int, suffix: String?): Int {
    if (steps > 0) return ((range.endInclusive - range.start) / (steps + 1)).toInt().coerceAtLeast(1)
    return if (suffix == "MB") 64 else 1
}

/** Aura: plain-Thai value text — MB as GB, ms as seconds, Sp/Dp as a bare number */
@Composable
internal fun auraUnitText(value: Int, suffix: String?): String = when (suffix) {
    "MB" -> if (value >= 1024) DecimalFormat("#0.#").format(value / 1024f) + " GB" else "$value MB"
    "ms" -> DecimalFormat("#0.##").format(value / 1000f) + " " + stringResource(R.string.aura_unit_second)
    "Sp", "Dp", null -> "$value"
    "%" -> "$value%"
    else -> "$value $suffix"
}

@Composable
private fun AuraRoundStepButton(text: String, enabled: Boolean, onStep: () -> Unit, onRelease: () -> Unit) {
    val scope = rememberCoroutineScope()
    val step by rememberUpdatedState(onStep)
    val release by rememberUpdatedState(onRelease)
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else DisabledAlpha)
            .clip(CircleShape)
            .background(if (pressed) auraTint(0xFF3A1A20) else Color(0xFF1B1B20))
            .border(1.dp, if (pressed) auraTint(0xFFE11D48) else Color(0xFF2E2E35), CircleShape)
            .semantics { role = Role.Button; if (enabled) onClick { step(); release(); true } }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                // tap = one step; hold = repeat, starting slow and speeding up; save once on release
                detectTapGestures(onPress = {
                    pressed = true
                    val job = scope.launch {
                        step()
                        delay(400)
                        var gap = 120L
                        var n = 0
                        while (isActive) {
                            step()
                            delay(gap)
                            if (++n % 8 == 0 && gap > 20) gap = gap * 2 / 3
                        }
                    }
                    tryAwaitRelease()
                    job.cancel()
                    pressed = false
                    release()
                })
            },
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
