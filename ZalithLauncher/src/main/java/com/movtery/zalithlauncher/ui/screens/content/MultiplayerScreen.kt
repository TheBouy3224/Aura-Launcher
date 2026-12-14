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

package com.movtery.zalithlauncher.ui.screens.content

import com.movtery.zalithlauncher.utils.auraTr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.notification.NotificationManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.path.URL_EASYTIER
import com.movtery.zalithlauncher.setting.MiscSettings
import com.movtery.zalithlauncher.terracotta.Terracotta
import com.movtery.zalithlauncher.terracotta.TerracottaPrefs
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AuraSwitch
import com.movtery.zalithlauncher.ui.components.NotificationCheck
import com.movtery.zalithlauncher.ui.components.OwnOutlinedTextField
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.sendToast

// Aura: full-screen "เล่นกับเพื่อน" page (aura-mockup/2-แบบร่าง/friends-page-full.html)
private val MpCard = Color(0xFF141418)
private val MpLine = Color(0xFF24242B)
private val MpEdge = Color(0xFF2C2C34)
private val MpRed = Color(0xFFFF2D4A)
private val MpPink = Color(0xFFFF7A8C)
private val MpGrey = Color(0xFFA8A8B2)
private val MpGreen = Color(0xFF7BE0A0)

private enum class MpDialog { None, Notice, Notification, Advanced }

@Composable
fun MultiplayerScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel
) {
    val context = LocalContext.current
    var dialog by remember { mutableStateOf(MpDialog.None) }
    val enabled = MiscSettings.enableTerracotta.state

    fun afterEnabled() {
        dialog = if (!NotificationManager.checkNotificationEnabled(context)) MpDialog.Notification else MpDialog.None
    }

    when (dialog) {
        MpDialog.None -> {}
        MpDialog.Notice -> SimpleAlertDialog(
            title = auraTr("ก่อนเปิดเล่นกับเพื่อน", "Before playing with friends"),
            text = auraTr("• เครื่องคุณจะต่อกับเครื่องเพื่อนตรงๆ ไม่ผ่านเซิร์ฟเวอร์ของใคร\n", "• Your device connects directly to your friend's device, not through anyone's server\n") +
                auraTr("• เพื่อนในห้องจะเห็นที่อยู่เน็ต (IP) ของคุณ\n", "• Friends in the room can see your internet address (IP)\n") +
                auraTr("• มือถืออาจถามขอใช้ VPN ให้กด \"อนุญาต\" ไม่งั้นต่อไม่ได้\n", "• The phone may ask to use a VPN. Tap \"Allow\", or it cannot connect\n") +
                auraTr("• ใช้ได้กับบัญชีออฟไลน์ และเล่นข้ามกับ FCL / HMCL / PCL ได้\n", "• Works with offline accounts, and plays with FCL / HMCL / PCL\n") +
                auraTr("• เล่นตามกฎหมายของประเทศคุณ", "• Play within your country's laws"),
            confirmText = auraTr("เข้าใจแล้ว เปิดเลย", "Got it, turn on"),
            dismissText = auraTr("ยังก่อน", "Not yet"),
            onConfirm = {
                TerracottaPrefs.noticeVersion = Terracotta.TERRACOTTA_USER_NOTICE_VERSION
                MiscSettings.enableTerracotta.save(true)
                afterEnabled()
            },
            onDismiss = { dialog = MpDialog.None }
        )
        MpDialog.Notification -> NotificationCheck(
            text = stringResource(R.string.notification_data_terracotta_message),
            onGranted = { dialog = MpDialog.None },
            onIgnore = { dialog = MpDialog.None },
            onDismiss = { dialog = MpDialog.None }
        )
        MpDialog.Advanced -> SimpleAlertDialog(
            title = auraTr("ตั้งค่าขั้นสูง", "Advanced settings"),
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(auraTr("ใช้เซิร์ฟเวอร์ตัวกลางของตัวเอง", "Use my own relay server"), fontSize = 15.sp, color = Color.White)
                            Text(auraTr("สำหรับคนที่มีเซิร์ฟเวอร์ EasyTier เอง ปกติไม่ต้องเปิด", "For people who have their own EasyTier server. Normally leave this off"), fontSize = 12.sp, color = MpGrey)
                        }
                        AuraSwitch(
                            checked = MiscSettings.enableTerracottaNodes.state,
                            onCheckedChange = { MiscSettings.enableTerracottaNodes.save(it) }
                        )
                    }
                    if (MiscSettings.enableTerracottaNodes.state) {
                        OwnOutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = MiscSettings.terracottaNodes.state,
                            onValueChange = { MiscSettings.terracottaNodes.save(it) },
                            label = { Text(stringResource(R.string.terracotta_custom_note_list_hint)) },
                            textStyle = MaterialTheme.typography.labelMedium,
                            singleLine = true,
                            shape = MaterialTheme.shapes.large,
                        )
                    }
                    Text(
                        auraTr("เกี่ยวกับ EasyTier (ตัวที่ใช้ต่อเครื่องถึงกัน) ›", "About EasyTier (what connects the devices) ›"),
                        fontSize = 14.sp, color = MpPink,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clickable { eventViewModel.sendEvent(EventViewModel.Event.OpenLink(URL_EASYTIER)) }
                            .padding(vertical = 12.dp)
                    )
                }
            },
            confirmText = auraTr("เสร็จ", "Done"),
            onDismiss = { dialog = MpDialog.None }
        )
    }

    BaseScreen(
        screenKey = NormalNavKey.Multiplayer,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MpCard)
                        .border(1.dp, MpEdge, CircleShape)
                        .clickable { backScreenViewModel.mainScreen.clearWith(NormalNavKey.LauncherMain) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(R.drawable.ic_arrow_back), auraTr("ย้อนกลับ", "Back"), tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(auraTr("เล่นกับเพื่อน", "Play with Friends"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(auraTr("เล่นโลกเดียวกันผ่านเน็ต ไม่ต้องมีเซิร์ฟเวอร์", "Play in the same world over the internet, no server needed"), fontSize = 13.sp, color = MpGrey)
                }
                Row(
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(MpCard)
                        .border(1.dp, if (enabled) Color(0xFF5A2A34) else MpEdge, RoundedCornerShape(26.dp))
                        .clickable {
                            when {
                                enabled -> MiscSettings.enableTerracotta.save(false)
                                TerracottaPrefs.noticeVersion < Terracotta.TERRACOTTA_USER_NOTICE_VERSION -> dialog = MpDialog.Notice
                                else -> { MiscSettings.enableTerracotta.save(true); afterEnabled() }
                            }
                        }
                        .padding(start = 20.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(auraTr("เปิดใช้", "Turn on"), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.width(12.dp))
                    AuraSwitch(checked = enabled, onCheckedChange = null)
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StepCard(
                    modifier = Modifier.weight(1f),
                    icon = R.drawable.ic_home_filled,
                    title = auraTr("เปิดห้องให้เพื่อน", "Open a room for friends"),
                    desc = auraTr("คุณเป็นเจ้าของโลก เพื่อนเข้ามาเล่นด้วย", "You own the world and friends join you"),
                    steps = listOf(
                        listOf(auraTr("เข้าเกม เปิดเมนู แตะแท็บ ", "In game, open the menu, tap the "), auraTr("*เพื่อน", "*Party"), auraTr(" เลือก ", " tab, then choose "), auraTr("*เปิดห้อง", "*Open Room")),
                        listOf(auraTr("เข้าโลกที่จะเล่น หยุดเกม กด ", "Enter the world you want to play, pause the game, tap "), "*Open to LAN"),
                        listOf(auraTr("ได้รหัสห้อง ส่งให้เพื่อน (คัดลอกให้แล้ว)", "You get a room code. Send it to your friend (already copied)"))
                    )
                )
                StepCard(
                    modifier = Modifier.weight(1f),
                    icon = R.drawable.ic_login,
                    title = auraTr("เข้าห้องเพื่อน", "Join a friend's room"),
                    desc = auraTr("ขอรหัสห้องจากเพื่อนก่อน", "Ask your friend for the room code first"),
                    steps = listOf(
                        listOf(auraTr("เข้าเกม (ยังไม่ต้องเข้าโลก)", "Start the game (no need to enter a world)")),
                        listOf(auraTr("แตะแท็บ ", "Tap the "), auraTr("*เพื่อน", "*Party"), auraTr(" ในเมนูเกม เลือก ", " tab in the game menu, choose "), auraTr("*เข้าห้อง", "*Join Room"), auraTr(" ใส่รหัส", " and enter the code")),
                        listOf(auraTr("ไปที่ ", "Go to "), "*Multiplayer", auraTr(" กดรีเฟรช แล้วแตะห้องเพื่อน 2 ที", " tap refresh, then tap your friend's room twice"))
                    )
                )
            }

            if (!enabled) {
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.ic_info_outlined), null, tint = MpPink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(auraTr("เปิดสวิตช์ด้านบนก่อน ปุ่ม \"เล่นกับเพื่อน\" ถึงจะขึ้นในเกม", "Turn on the switch above first, then the \"Play with Friends\" button will show in the game"), fontSize = 13.sp, color = MpPink)
                }
            }

            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FootButton(R.drawable.ic_settings_filled, auraTr("ตั้งค่าขั้นสูง", "Advanced settings")) { dialog = MpDialog.Advanced }
                FootButton(R.drawable.ic_share_filled, auraTr("แชร์บันทึกเล่นกับเพื่อน", "Share logs for Play with Friends")) {
                    val logFile = PathManager.FILE_TERRACOTTA_LOG
                    if (logFile.exists()) shareFile(context, logFile)
                    else eventViewModel.sendToast(androidText(R.string.terracotta_export_log_share_null))
                }
                Spacer(Modifier.weight(1f))
                if (enabled) {
                    Icon(painterResource(R.drawable.ic_check), null, tint = MpGreen, modifier = Modifier.size(18.dp))
                    Text(auraTr("พร้อมแล้ว ปุ่มจะขึ้นในเกม", "Ready. The button will show in the game"), fontSize = 13.sp, color = MpGreen)
                }
            }
        }
    }
}

/** steps: each step is parts; a part starting with '*' is highlighted */
@Composable
private fun StepCard(modifier: Modifier, icon: Int, title: String, desc: String, steps: List<List<String>>) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(MpCard)
            .border(1.dp, MpLine, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), null, tint = MpPink, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Text(desc, fontSize = 13.sp, color = MpGrey, modifier = Modifier.padding(top = 2.dp))
        Spacer(Modifier.height(12.dp))
        steps.forEachIndexed { i, parts ->
            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF2A1016)),
                    contentAlignment = Alignment.Center
                ) { Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MpPink) }
                Spacer(Modifier.width(12.dp))
                Text(
                    buildAnnotatedString {
                        parts.forEach { p ->
                            if (p.startsWith("*")) withStyle(SpanStyle(color = MpPink, fontWeight = FontWeight.Bold)) { append(p.drop(1)) }
                            else append(p)
                        }
                    },
                    fontSize = 15.sp, color = Color.White, lineHeight = 21.sp
                )
            }
        }
    }
}

@Composable
private fun FootButton(icon: Int, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, MpEdge, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), null, tint = MpGrey, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 13.sp, color = MpGrey)
    }
}
