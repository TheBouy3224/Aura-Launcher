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

package com.movtery.zalithlauncher.ui.screens.content.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.bridge.CursorShape
import com.movtery.zalithlauncher.context.copyLocalFile
import com.movtery.zalithlauncher.contract.MediaPickerContract
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.setting.ControlSettings
import com.movtery.zalithlauncher.setting.enums.GestureActionType
import com.movtery.zalithlauncher.setting.enums.MouseControlMode
import com.movtery.zalithlauncher.setting.enums.MouseTouchBlockMode
import com.movtery.zalithlauncher.setting.unit.ParcelableSettingUnit
import com.movtery.zalithlauncher.setting.unit.floatRange
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.LittleTextLabel
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.TitleAndSummary
import com.movtery.zalithlauncher.ui.components.TooltipIconButton
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.infiniteShimmer
import com.movtery.zalithlauncher.ui.components.rememberLocalImageModel
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.control.gyroscope.isGyroscopeAvailable
import com.movtery.zalithlauncher.ui.control.mouse.CursorHotspot
import com.movtery.zalithlauncher.ui.control.mouse.MouseHotspotEditorDialog
import com.movtery.zalithlauncher.ui.control.mouse.MousePointer
import com.movtery.zalithlauncher.ui.control.mouse.arrowPointerFile
import com.movtery.zalithlauncher.ui.control.mouse.crossHairPointerFile
import com.movtery.zalithlauncher.ui.control.mouse.iBeamPointerFile
import com.movtery.zalithlauncher.ui.control.mouse.linkPointerFile
import com.movtery.zalithlauncher.ui.control.mouse.notAllowedPointerFile
import com.movtery.zalithlauncher.ui.control.mouse.resizeAllPointerFile
import com.movtery.zalithlauncher.ui.control.mouse.resizeEWPointerFile
import com.movtery.zalithlauncher.ui.control.mouse.resizeNSPointerFile
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.IntSliderSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.ListSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCardColumn
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsPillButton
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsSectionTitle
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.roundToInt
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.utils.formatKeyCode
import com.movtery.zalithlauncher.ui.components.LocalFileRevisions
import com.movtery.zalithlauncher.utils.image.isImageFile
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import kotlinx.coroutines.Dispatchers
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.filterIsInstance
import org.apache.commons.io.FileUtils
import java.io.File

@Composable
fun ControlSettingsScreen(
    key: NestedNavKey.Settings,
    settingsScreenKey: TitledNavKey?,
    mainScreenKey: TitledNavKey?,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    BaseScreen(
        Triple(key, mainScreenKey, false),
        Triple(NormalNavKey.Settings.Control, settingsScreenKey, false)
    ) { isVisible ->
        AnimatedColumn(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScrollWithBar(state = rememberScrollState())
                .padding(all = 12.dp),
            isVisible = isVisible
        ) {
            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    SettingsSectionTitle(stringResource(R.string.aura_sec_mouse))
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = ControlSettings.physicalMouseMode,
                        title = stringResource(R.string.settings_control_mouse_physical_mouse_mode_title),
                        summary = stringResource(R.string.settings_control_mouse_physical_mouse_mode_summary),
                        trailingIcon = {
                            TooltipIconButton(
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .padding(horizontal = 8.dp),
                                tooltipTitle = stringResource(R.string.generic_warning),
                                tooltipMessage = stringResource(R.string.settings_control_mouse_physical_mouse_warning)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_warning_filled),
                                    contentDescription = stringResource(R.string.generic_warning),
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                )
                            }
                        }
                    )

                    var operation by remember { mutableStateOf<PhysicalKeyOperation>(PhysicalKeyOperation.None) }
                    SettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        onClick = { operation = PhysicalKeyOperation.Bind }
                    ) {
                        PhysicalKeyImeTrigger(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(all = 16.dp),
                            operation = operation,
                            changeOperation = { operation = it },
                            eventViewModel = eventViewModel
                        )
                    }
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    val mouseSize = ControlSettings.mouseSize.state
                    SettingsSectionTitle(stringResource(R.string.aura_sec_cursor))
                    Text(
                        text = stringResource(R.string.aura_cursor_intro),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp)
                    )
                    AuraMouseSetImportButton(submitError = submitError)
                    // Aura: 8 cursor shapes as a 4-column grid of tiles instead of 8 long rows (settings.html)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        maxItemsInEachRow = 4,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        var arrowMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Top,
                            title = stringResource(R.string.aura_cur_arrow),
                            summary = stringResource(R.string.settings_control_mouse_pointer_arrow_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = arrowPointerFile,
                            cursorShape = CursorShape.Arrow,
                            hotspot = ControlSettings.arrowMouseHotspot,
                            mouseOperation = arrowMouseOperation,
                            changeOperation = { arrowMouseOperation = it },
                            submitError = submitError
                        )

                        var linkMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.aura_cur_link),
                            summary = stringResource(R.string.settings_control_mouse_pointer_link_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = linkPointerFile,
                            cursorShape = CursorShape.Hand,
                            hotspot = ControlSettings.linkMouseHotspot,
                            mouseOperation = linkMouseOperation,
                            changeOperation = { linkMouseOperation = it },
                            submitError = submitError
                        )

                        var ibeamMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.aura_cur_ibeam),
                            summary = stringResource(R.string.settings_control_mouse_pointer_ibeam_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = iBeamPointerFile,
                            cursorShape = CursorShape.IBeam,
                            hotspot = ControlSettings.iBeamMouseHotspot,
                            mouseOperation = ibeamMouseOperation,
                            changeOperation = { ibeamMouseOperation = it },
                            submitError = submitError
                        )

                        var crosshairMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.aura_cur_crosshair),
                            summary = stringResource(R.string.settings_control_mouse_pointer_common_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = crossHairPointerFile,
                            cursorShape = CursorShape.CrossHair,
                            hotspot = ControlSettings.crossHairMouseHotspot,
                            mouseOperation = crosshairMouseOperation,
                            changeOperation = { crosshairMouseOperation = it },
                            submitError = submitError
                        )

                        var resizeNSMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.aura_cur_resize_ns),
                            summary = stringResource(R.string.settings_control_mouse_pointer_resize_ns_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = resizeNSPointerFile,
                            cursorShape = CursorShape.ResizeNS,
                            hotspot = ControlSettings.resizeNSMouseHotspot,
                            mouseOperation = resizeNSMouseOperation,
                            changeOperation = { resizeNSMouseOperation = it },
                            submitError = submitError
                        )

                        var resizeEWMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.aura_cur_resize_ew),
                            summary = stringResource(R.string.settings_control_mouse_pointer_resize_ew_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = resizeEWPointerFile,
                            cursorShape = CursorShape.ResizeEW,
                            hotspot = ControlSettings.resizeEWMouseHotspot,
                            mouseOperation = resizeEWMouseOperation,
                            changeOperation = { resizeEWMouseOperation = it },
                            submitError = submitError
                        )

                        var resizeAllMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.aura_cur_resize_all),
                            summary = stringResource(R.string.settings_control_mouse_pointer_common_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = resizeAllPointerFile,
                            cursorShape = CursorShape.ResizeAll,
                            hotspot = ControlSettings.resizeAllMouseHotspot,
                            mouseOperation = resizeAllMouseOperation,
                            changeOperation = { resizeAllMouseOperation = it },
                            submitError = submitError
                        )

                        var notAllowedMouseOperation by remember { mutableStateOf<MousePointerOperation>(MousePointerOperation.None) }
                        MousePointerCard(
                            modifier = Modifier.weight(1f),
                            position = CardPosition.Middle,
                            title = stringResource(R.string.aura_cur_not_allowed),
                            summary = stringResource(R.string.settings_control_mouse_pointer_not_allowed_summary),
                            mouseSize = mouseSize,
                            mousePointerFile = notAllowedPointerFile,
                            cursorShape = CursorShape.NotAllowed,
                            hotspot = ControlSettings.notAllowedMouseHotspot,
                            mouseOperation = notAllowedMouseOperation,
                            changeOperation = { notAllowedMouseOperation = it },
                            submitError = submitError
                        )

                    }

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Single,
                        unit = ControlSettings.mouseSize,
                        title = stringResource(R.string.settings_control_mouse_size_title),
                        valueRange = ControlSettings.mouseSize.floatRange,
                        suffix = "Dp",
                        fineTuningControl = true
                    )
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    SettingsSectionTitle(stringResource(R.string.aura_sec_touch))
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = ControlSettings.hideMouse,
                        title = stringResource(R.string.settings_control_mouse_hide_title),
                        summary = stringResource(R.string.settings_control_mouse_hide_summary),
                        enabled = ControlSettings.mouseControlMode.state == MouseControlMode.CLICK, //仅点击模式下可更改设置
                        disabledReason = stringResource(R.string.aura_why_hide_mouse)
                    )

                    SwitchSettingsCard(
                        unit = ControlSettings.enableMouseClick,
                        position = CardPosition.Middle,
                        title = stringResource(R.string.settings_control_mouse_enable_click_title),
                        summary = stringResource(R.string.settings_control_mouse_enable_click_summary),
                        enabled = ControlSettings.mouseControlMode.state == MouseControlMode.SLIDE, //仅滑动模式下可更改设置
                        disabledReason = stringResource(R.string.aura_why_mouse_click)
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.mouseControlMode,
                        items = MouseControlMode.entries,
                        title = stringResource(R.string.settings_control_mouse_control_mode_title),
                        summary = stringResource(R.string.settings_control_mouse_control_mode_summary),
                        getItemText = { stringResource(it.nameRes) }
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.mouseTouchBlockMode,
                        items = MouseTouchBlockMode.entries,
                        title = stringResource(R.string.settings_control_mouse_block_touch_title),
                        summary = stringResource(R.string.settings_control_mouse_block_touch_summary),
                        getItemText = { stringResource(it.nameRes) }
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.cursorSensitivity,
                        title = stringResource(R.string.settings_control_mouse_sensitivity_title),
                        summary = stringResource(R.string.settings_control_mouse_sensitivity_summary),
                        valueRange = ControlSettings.cursorSensitivity.floatRange,
                        suffix = "%",
                        fineTuningControl = true
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.mouseCaptureSensitivity,
                        title = stringResource(R.string.settings_control_mouse_capture_sensitivity_title),
                        summary = stringResource(R.string.settings_control_mouse_capture_sensitivity_summary),
                        valueRange = ControlSettings.mouseCaptureSensitivity.floatRange,
                        suffix = "%",
                        fineTuningControl = true
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = ControlSettings.mouseLongPressDelay,
                        title = stringResource(R.string.settings_control_mouse_long_press_delay_title),
                        summary = stringResource(R.string.settings_control_mouse_long_press_delay_summary),
                        valueRange = ControlSettings.mouseLongPressDelay.floatRange,
                        suffix = "ms",
                        fineTuningControl = true
                    )
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    SettingsSectionTitle(stringResource(R.string.aura_sec_gesture))
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = ControlSettings.gestureControl,
                        title = stringResource(R.string.settings_control_gesture_control_title),
                        summary = stringResource(R.string.settings_control_gesture_control_summary)
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.gestureTapMouseAction,
                        items = GestureActionType.entries,
                        title = stringResource(R.string.settings_control_gesture_tap_action_title),
                        summary = stringResource(R.string.settings_control_gesture_tap_action_summary),
                        getItemText = { stringResource(it.nameRes) },
                        enabled = ControlSettings.gestureControl.state,
                        disabledReason = stringResource(R.string.aura_why_gesture)
                    )

                    ListSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.gestureLongPressMouseAction,
                        items = GestureActionType.entries,
                        title = stringResource(R.string.settings_control_gesture_long_press_action_title),
                        summary = stringResource(R.string.settings_control_gesture_long_press_action_summary),
                        getItemText = { stringResource(it.nameRes) },
                        enabled = ControlSettings.gestureControl.state,
                        disabledReason = stringResource(R.string.aura_why_gesture)
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = ControlSettings.gestureLongPressDelay,
                        title = stringResource(R.string.settings_control_gesture_long_press_delay_title),
                        summary = stringResource(R.string.settings_control_mouse_long_press_delay_summary),
                        valueRange = ControlSettings.gestureLongPressDelay.floatRange,
                        suffix = "ms",
                        enabled = ControlSettings.gestureControl.state,
                        disabledReason = stringResource(R.string.aura_why_gesture),
                        fineTuningControl = true
                    )
                }
            }

            AnimatedItem { ctx ->
                SettingsCardColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animated(ctx)
                ) {
                    SettingsSectionTitle(stringResource(R.string.aura_sec_gyro))
                    //检查陀螺仪是否可用
                    val context = LocalContext.current
                    val isGyroscopeAvailable = remember(context) {
                        isGyroscopeAvailable(context = context)
                    }
                    val gyroWhy = if (!isGyroscopeAvailable) stringResource(R.string.settings_control_gyroscope_unsupported)
                        else stringResource(R.string.aura_why_gyro)

                    val perSecond = stringResource(R.string.aura_unit_per_second)
                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Top,
                        unit = ControlSettings.gyroscopeControl,
                        title = stringResource(R.string.settings_control_gyroscope_title),
                        summary = stringResource(R.string.settings_control_gyroscope_summary),
                        enabled = isGyroscopeAvailable,
                        trailingIcon = if (!isGyroscopeAvailable) {
                            @Composable {
                                TooltipIconButton(
                                    modifier = Modifier
                                        .align(Alignment.CenterVertically)
                                        .padding(horizontal = 8.dp),
                                    tooltipTitle = stringResource(R.string.generic_warning),
                                    tooltipMessage = stringResource(R.string.settings_control_gyroscope_unsupported)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_warning_filled),
                                        contentDescription = stringResource(R.string.generic_warning),
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        } else null
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.gyroscopeSensitivity,
                        title = stringResource(R.string.settings_control_gyroscope_sensitivity_title),
                        valueRange = ControlSettings.gyroscopeSensitivity.floatRange,
                        suffix = "%",
                        enabled = isGyroscopeAvailable && ControlSettings.gyroscopeControl.state,
                        disabledReason = gyroWhy,
                        fineTuningControl = true
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.gyroscopeSampleRate,
                        title = stringResource(R.string.settings_control_gyroscope_sample_rate_title),
                        summary = stringResource(R.string.settings_control_gyroscope_sample_rate_summary),
                        valueRange = ControlSettings.gyroscopeSampleRate.floatRange,
                        suffix = "ms",
                        valueText = { ms -> "${(1000f / ms.coerceAtLeast(1f)).roundToInt()} " + perSecond },
                        enabled = isGyroscopeAvailable && ControlSettings.gyroscopeControl.state,
                        disabledReason = gyroWhy,
                        fineTuningControl = true
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.gyroscopeSmoothing,
                        title = stringResource(R.string.settings_control_gyroscope_smoothing_title),
                        summary = stringResource(R.string.settings_control_gyroscope_smoothing_summary),
                        enabled = isGyroscopeAvailable && ControlSettings.gyroscopeControl.state,
                        disabledReason = gyroWhy
                    )

                    IntSliderSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.gyroscopeSmoothingWindow,
                        title = stringResource(R.string.settings_control_gyroscope_smoothing_window_title),
                        summary = stringResource(R.string.settings_control_gyroscope_smoothing_window_summary),
                        valueRange = ControlSettings.gyroscopeSmoothingWindow.floatRange,
                        enabled = isGyroscopeAvailable && ControlSettings.gyroscopeControl.state && ControlSettings.gyroscopeSmoothing.state,
                        disabledReason = if (isGyroscopeAvailable && ControlSettings.gyroscopeControl.state) stringResource(R.string.aura_why_gyro_smooth) else gyroWhy
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Middle,
                        unit = ControlSettings.gyroscopeInvertX,
                        title = stringResource(R.string.settings_control_gyroscope_invert_x_title),
                        summary = stringResource(R.string.settings_control_gyroscope_invert_x_summary),
                        enabled = isGyroscopeAvailable && ControlSettings.gyroscopeControl.state,
                        disabledReason = gyroWhy
                    )

                    SwitchSettingsCard(
                        modifier = Modifier.fillMaxWidth(),
                        position = CardPosition.Bottom,
                        unit = ControlSettings.gyroscopeInvertY,
                        title = stringResource(R.string.settings_control_gyroscope_invert_y_title),
                        summary = stringResource(R.string.settings_control_gyroscope_invert_y_summary),
                        enabled = isGyroscopeAvailable && ControlSettings.gyroscopeControl.state,
                        disabledReason = gyroWhy
                    )
                }
            }
        }
    }
}

private sealed interface PhysicalKeyOperation {
    data object None: PhysicalKeyOperation
    data object Bind: PhysicalKeyOperation
}

@Composable
private fun PhysicalKeyImeTrigger(
    modifier: Modifier = Modifier,
    operation: PhysicalKeyOperation,
    changeOperation: (PhysicalKeyOperation) -> Unit,
    eventViewModel: EventViewModel
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .animateContentSize()
        ) {
            TitleAndSummary(
                title = stringResource(R.string.settings_control_physical_key_bind_ime_title),
                summary = stringResource(R.string.settings_control_physical_key_bind_ime_summary)
            )
            when (operation) {
                PhysicalKeyOperation.None -> {}
                PhysicalKeyOperation.Bind -> {
                    LaunchedEffect(Unit) {
                        eventViewModel.sendEvent(EventViewModel.Event.Key.StartKeyCapture)
                        //接收Activity发送的按键事件
                        eventViewModel.events
                            .filterIsInstance<EventViewModel.Event.Key.OnKeyDown>()
                            .collect { event ->
                                changeOperation(PhysicalKeyOperation.None)
                                ControlSettings.physicalKeyImeCode.save(event.key.keyCode)
                            }
                    }

                    DisposableEffect(Unit) {
                        onDispose {
                            eventViewModel.sendEvent(EventViewModel.Event.Key.StopKeyCapture)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LittleTextLabel(text = stringResource(R.string.control_keyboard_bind_title))
                        MarqueeText(
                            modifier = Modifier
                                .weight(1f)
                                .infiniteShimmer(
                                    initialValue = 0.5f,
                                    targetValue = 1f
                                ),
                            text = stringResource(R.string.control_keyboard_bind_summary),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.padding(start = 8.dp)
        ) {
            val code = ControlSettings.physicalKeyImeCode.state
            when {
                code == null -> {
                    // Aura: a real button instead of plain "not set" text
                    SettingsPillButton(
                        text = stringResource(R.string.settings_control_physical_key_bind_ime_un_bind) + " · " + stringResource(R.string.aura_set_key),
                        onClick = { changeOperation(PhysicalKeyOperation.Bind) }
                    )
                }
                else -> {
                    IconTextButton(
                        onClick = { ControlSettings.physicalKeyImeCode.save(null) },
                        painter = painterResource(R.drawable.ic_restart_alt),
                        contentDescription = stringResource(R.string.generic_reset),
                        text = stringResource(
                            R.string.settings_control_physical_key_bind_ime_bound,
                            formatKeyCode(code)
                        )
                    )
                }
            }
        }
    }
}

private sealed interface MousePointerOperation {
    data object None: MousePointerOperation
    /** 重置鼠标指针前的提醒 */
    data object PreReset: MousePointerOperation
    /** 重置鼠标指针 */
    data object Reset: MousePointerOperation
    /** 变更鼠标热点 */
    data object Hotspot: MousePointerOperation
}

@Composable
private fun MousePointerCard(
    modifier: Modifier = Modifier,
    position: CardPosition,
    title: String,
    summary: String,
    mouseSize: Int,
    mousePointerFile: File,
    cursorShape: CursorShape,
    hotspot: ParcelableSettingUnit<CursorHotspot>,
    mouseOperation: MousePointerOperation,
    changeOperation: (MousePointerOperation) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val context = LocalContext.current
    val pointerModel = rememberLocalImageModel(mousePointerFile)
    val fileExists = pointerModel != null

    MousePointerOperation(
        operation = mouseOperation,
        changeOperation = changeOperation,
        mousePointerFile = mousePointerFile,
        hotspot = hotspot,
        cursorShape = cursorShape
    )

    val filePicker = rememberLauncherForActivityResult(
        contract = MediaPickerContract(
            allowImages = true,
            allowVideos = false,
            allowMultiple = false
        )
    ) { result ->
        if (result != null) {
            TaskSystem.submitTask(
                Task.runTask(
                    dispatcher = Dispatchers.IO,
                    task = {
                        context.copyLocalFile(result[0], mousePointerFile)
                        if (!mousePointerFile.isImageFile()) error("The selected file is not an image!")
                        changeOperation(MousePointerOperation.None)
                    },
                    onError = { th ->
                        FileUtils.deleteQuietly(mousePointerFile)
                        LocalFileRevisions.notifyChanged(mousePointerFile)
                        submitError(
                            ErrorViewModel.ThrowableMessage(
                                title = androidText(R.string.error_import_image),
                                message = androidText(th.getMessageOrToString())
                            )
                        )
                    }
                )
            )
        }
    }

    // Aura: grid tile — tap the picture to choose an image, buttons underneath (settings.html)
    SettingsCard(
        modifier = modifier,
        position = CardPosition.Single
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Aura: picture box (+ badge when the user's own image is set), title, version note, big red "change" button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F0F13))
                    .clickable { filePicker.launch(Unit) },
                contentAlignment = Alignment.Center
            ) {
                // Aura: fixed preview size so the picture always fits the tile (not tied to the in-game size slider)
                MousePointer(
                    mouseSize = 56.dp,
                    cursorShape = cursorShape,
                    mouseFile = mousePointerFile,
                    centerIcon = true,
                    crossfade = true
                )
                if (fileExists) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1B0B10))
                            .border(1.dp, Color(0xFF5A1A26), CircleShape)
                            .clickable(role = androidx.compose.ui.semantics.Role.Button) {
                                if (mouseOperation == MousePointerOperation.None) {
                                    changeOperation(MousePointerOperation.PreReset)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_restart_alt),
                            contentDescription = stringResource(R.string.generic_reset),
                            tint = Color(0xFFFF8A9B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.aura_cursor_custom_badge),
                        color = Color(0xFFFFD0D7),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(Color(0xFF3A1219), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                text = stringResource(if (cursorShape == CursorShape.Arrow) R.string.aura_cursor_ver_all else R.string.aura_cursor_ver_note),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.heightIn(min = 16.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE0243F))
                    .clickable(role = androidx.compose.ui.semantics.Role.Button) { filePicker.launch(Unit) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(painter = painterResource(R.drawable.ic_upload), contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text(
                    text = stringResource(R.string.aura_cursor_change),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            SettingsPillButton(
                modifier = Modifier.fillMaxWidth(),
                startPadding = 0.dp,
                text = stringResource(R.string.settings_control_mouse_pointer_hotspot),
                iconRes = R.drawable.ic_highlight_mouse_cursor,
                onClick = {
                    if (mouseOperation == MousePointerOperation.None) {
                        changeOperation(MousePointerOperation.Hotspot)
                    }
                }
            )
        }
    }
}

@Composable
private fun MousePointerOperation(
    operation: MousePointerOperation,
    changeOperation: (MousePointerOperation) -> Unit,
    mousePointerFile: File,
    hotspot: ParcelableSettingUnit<CursorHotspot>,
    cursorShape: CursorShape
) {
    when (operation) {
        is MousePointerOperation.None -> {}
        is MousePointerOperation.PreReset -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_reset),
                text = stringResource(R.string.settings_control_mouse_pointer_reset_message),
                onConfirm = {
                    //正式开始重置鼠标指针
                    changeOperation(MousePointerOperation.Reset)
                },
                onDismiss = {
                    changeOperation(MousePointerOperation.None)
                }
            )
        }
        is MousePointerOperation.Reset -> {
            LaunchedEffect(Unit) {
                FileUtils.deleteQuietly(mousePointerFile)
                LocalFileRevisions.notifyChanged(mousePointerFile)
                changeOperation(MousePointerOperation.None)
            }
        }
        is MousePointerOperation.Hotspot -> {
            MouseHotspotEditorDialog(
                hotspot = hotspot,
                cursorShape = cursorShape,
                onClose = {
                    changeOperation(MousePointerOperation.None)
                }
            )
        }
    }
}

/** Aura: one button = import a whole Windows cursor set (.zip of Normal.ani, Link.ani ...) into the 8 slots */
@Composable
private fun AuraMouseSetImportButton(submitError: (ErrorViewModel.ThrowableMessage) -> Unit) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            val result = runCatching { com.movtery.zalithlauncher.ui.control.mouse.MouseSetImporter.import(context, uri) }
            withContext(Dispatchers.Main) {
                result.onSuccess { n ->
                    val msg = if (n > 0) context.getString(R.string.aura_cursor_import_done, n) else context.getString(R.string.aura_cursor_import_none)
                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                }.onFailure { th ->
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(R.string.aura_cursor_import_fail),
                            message = androidText(th.getMessageOrToString())
                        )
                    )
                }
            }
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF141418))
            .clickable(role = androidx.compose.ui.semantics.Role.Button) { picker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(painter = painterResource(R.drawable.ic_folder_zip_filled), contentDescription = null, tint = Color(0xFFFF8A9B), modifier = Modifier.size(26.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.aura_cursor_import_zip), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = stringResource(R.string.aura_cursor_import_zip_sum),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
