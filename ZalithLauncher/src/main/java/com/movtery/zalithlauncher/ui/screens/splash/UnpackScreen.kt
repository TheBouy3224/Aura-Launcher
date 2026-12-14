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

package com.movtery.zalithlauncher.ui.screens.splash

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.components.InstallableItem
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.viewmodel.SplashBackStackViewModel

@Composable
fun UnpackScreen(
    items: List<InstallableItem>,
    screenViewModel: SplashBackStackViewModel,
    onAgreeClick: () -> Unit = {}
) {
    BaseScreen(
        screenKey = SplashOperation.Unpacking,
        currentKey = screenViewModel.splashScreen.currentKey
    ) { _ ->
        AuraPrepare(items = items, onStart = onAgreeClick)
    }
}

/** Aura: step "เตรียมเครื่อง" (prototype aura-mockup/1-ใช้จริงแล้ว/setup-prepare.html). Starts by itself. */
@Composable
private fun AuraPrepare(items: List<InstallableItem>, onStart: () -> Unit) {
    val states = items.map { it.state.collectAsStateWithLifecycle().value }
    val total = items.size
    val done = states.count { it == InstallableItem.State.FINISHED }
    val failed = items.filterIndexed { i, _ -> states[i] == InstallableItem.State.FAILED }
    val running = items.filterIndexed { i, _ -> states[i] == InstallableItem.State.RUNNING }
    val allDone = total > 0 && done == total
    var showList by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { onStart() }

    val spin by rememberInfiniteTransition(label = "spin").animateFloat(
        0f, 360f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "a"
    )
    val progress by animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, label = "p")
    val red = auraTint(0xFFFF2D4A)
    val green = Color(0xFF3BE07F)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(auraTint(0xFF2A0A12), Color(0xFF0A0A0C)), radius = 900f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
                0.55f, 1f, infiniteRepeatable(tween(1100, easing = LinearEasing), androidx.compose.animation.core.RepeatMode.Reverse), label = "p"
            )
            AuraFlameLogo(110.dp, if (allDone) 1f else pulse)
            Spacer(Modifier.height(14.dp))
            Text(if (allDone) auraTr("เครื่องพร้อมแล้ว", "Your device is ready") else auraTr("กำลังเตรียมเครื่อง", "Preparing your device"), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Text(
                if (allDone) auraTr("ไปต่อกันเลย…", "Let's go…") else auraTr("แตกไฟล์ Java และส่วนประกอบที่เกมต้องใช้ ไม่ต้องใช้เน็ต", "Unpacking Java and the parts the game needs. No internet needed"),
                color = Color(0xFFA8A8B2), fontSize = 12.5.sp
            )
            Spacer(Modifier.height(18.dp))
            Box(Modifier.width(380.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0x12FFFFFF))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress).clip(RoundedCornerShape(3.dp)).background(if (allDone) green else red))
            }
            Spacer(Modifier.height(6.dp))
            if (!allDone) Text(
                (running.firstOrNull()?.let { auraTr("กำลังเตรียม ${friendlyName(it.name)} … ", "Preparing ${friendlyName(it.name)} … ") } ?: "") + "$done / $total",
                color = Color(0xFF8E8E98), fontSize = 11.sp
            )
            if (failed.isNotEmpty() && running.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(auraTint(0xFF2B1418))
                        .border(1.dp, auraTint(0xFF4A1A24), RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(auraTr("⚠ ${failed.joinToString { friendlyName(it.name) }} ยังไม่สำเร็จ ลองเองแล้ว 3 ครั้ง", "⚠ ${failed.joinToString { friendlyName(it.name) }} did not finish. Tried 3 times already"), color = auraTint(0xFFFFB3BD), fontSize = 12.sp)
                    Spacer(Modifier.width(12.dp))
                    Box(
                        Modifier.height(30.dp).clip(RoundedCornerShape(15.dp)).background(auraTint(0xFFE0203F)).clickable(onClick = onStart).padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(auraTr("ลองใหม่", "Try again"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
        if (!allDone) Text(
            auraTr("ดูรายละเอียด", "View details"), color = Color(0xFFA8A8B2), fontSize = 11.5.sp, textDecoration = TextDecoration.Underline,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp).clickable { showList = true }
        )
    }

    if (showList) Dialog(onDismissRequest = { showList = false }) {
        Column(
            Modifier.width(520.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFF16161A)).padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(auraTr("ของที่กำลังเตรียม ($done / $total)", "Items being prepared ($done / $total)"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(22.dp)).clickable { showList = false },
                    contentAlignment = Alignment.Center
                ) { Text("✕", color = Color.White, fontSize = 16.sp) }
            }
            LazyColumn(Modifier.heightIn(max = 260.dp).padding(top = 6.dp)) {
                items(items) { TaskItem(item = it, modifier = Modifier.padding(vertical = 4.dp)) }
            }
        }
    }
}

@Composable
private fun ActionMenu(
    isVisible: Boolean,
    items: List<InstallableItem>,
    modifier: Modifier = Modifier,
    onAgreeClick: () -> Unit = {}
) {
    val states = items.map { item ->
        item.state.collectAsStateWithLifecycle().value
    }
    val installing = states.any { it == InstallableItem.State.RUNNING }
    val hasFailed = states.any { it == InstallableItem.State.FAILED }
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    Column(
        modifier = modifier.animated(ctx, from = AnimatedDirection.Right),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(state = rememberScrollState())
                .weight(1f)
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = if (installing) {
                    stringResource(R.string.splash_screen_installing)
                } else {
                    stringResource(R.string.splash_screen_unpack_desc)
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        ScalingActionButton(
            enabled = !installing && states.any {
                it == InstallableItem.State.NOT_STARTED ||
                it == InstallableItem.State.PENDING ||
                it == InstallableItem.State.FAILED
            },
            modifier = Modifier.fillMaxWidth(),
            onClick = onAgreeClick
        ) {
            MarqueeText(
                text = stringResource(
                    if (hasFailed) R.string.generic_retry else R.string.splash_screen_agree
                )
            )
        }
    }
}

@Composable
private fun UnpackTaskList(
    isVisible: Boolean,
    items: List<InstallableItem>,
    modifier: Modifier = Modifier,
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    BackgroundCard(
        modifier = modifier.animated(ctx),
        influencedByBackground = false,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        val scrollState = rememberLazyListState()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nonInteractiveScrollbar(
                    state = scrollState.scrollIndicatorState!!,
                    orientation = Orientation.Vertical,
                ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            state = scrollState,
        ) {
            items(items) { item ->
                TaskItem(
                    item = item,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun TaskItem(
    item: InstallableItem,
    modifier: Modifier = Modifier
) {
    val state by item.state.collectAsStateWithLifecycle()
    val message by item.task.taskMessage.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = itemColor(),
        contentColor = onItemColor(),
    ) {
        Row {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
                    .animateContentSize(animationSpec = getAnimateTween())
            ) {
                // Aura: plain Thai name first, the technical name small and grey under it
                Text(
                    text = friendlyName(item.name),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF8E8E98)
                )
                if (state == InstallableItem.State.RUNNING || state == InstallableItem.State.FAILED) {
                    message?.let { taskMessage ->
                        Text(
                            text = taskMessage,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }

            val iconModifier = Modifier
                .align(Alignment.CenterVertically)
                .padding(PaddingValues(horizontal = 12.dp, vertical = 8.dp))
                .size(18.dp)
            when (state) {
                InstallableItem.State.NOT_STARTED -> {
                    Icon(
                        modifier = iconModifier,
                        painter = painterResource(R.drawable.ic_folder_zip_outlined),
                        contentDescription = null
                    )
                }
                InstallableItem.State.PENDING -> {
                    Icon(
                        modifier = iconModifier,
                        painter = painterResource(R.drawable.ic_update),
                        contentDescription = null
                    )
                }
                InstallableItem.State.RUNNING -> {
                    com.movtery.zalithlauncher.ui.components.AuraSpinner(modifier = iconModifier, strokeWidth = 2.dp)
                }
                InstallableItem.State.FINISHED -> {
                    Icon(
                        modifier = iconModifier,
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null
                    )
                }
                InstallableItem.State.FAILED -> {
                    Icon(
                        modifier = iconModifier,
                        painter = painterResource(R.drawable.ic_warning_filled),
                        contentDescription = null
                    )
                }
                else -> {}
            }
        }
    }
}

/** Aura: names a non-coder understands for the unpack items (Internal-17, caciocavallo...). */
private fun friendlyName(name: String): String = when {
    name.startsWith("Internal-") -> "Java " + name.removePrefix("Internal-")
    name.startsWith("authlib", true) -> auraTr("ระบบล็อกอินเซิร์ฟอื่น", "Other-server login system")
    name.startsWith("caciocavallo", true) -> auraTr("ตัวช่วยหน้าต่างเกม", "Game window helper") + (if (name.contains("17")) " (Java 17)" else "")
    else -> name
}
