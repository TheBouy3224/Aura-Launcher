package com.movtery.zalithlauncher.ui.screens.main

import com.movtery.zalithlauncher.utils.auraTr
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.R

private val CBg = Color(0xFF0A0A0C)
private val CLine = Color(0xFF24242B)
private val CCard = Color(0xFF1C1C22)
private val CBorder = Color(0xFF5A2A34)
private val CRed = Color(0xFFFF2D4A)
private val CRedSoft = Color(0xFFFF7A8C)
private val CGrey = Color(0xFFA8A8B2)
private val CWhite = Color(0xFFF2F2F5)

/** Everything the crash page shows (design: aura-mockup/2-แบบร่าง/crash-screen-d.html) */
data class AuraCrashInfo(
    val meta: String,
    val title: String,
    val subtitle: String,
    val causeLabel: String,
    val cause: String,
    val source: String?,
    val fixes: List<String>,
    val fullText: String,
    val primaryText: String,
    val showHome: Boolean
)

@Composable
fun AuraCrashScreen(
    info: AuraCrashInfo,
    canShare: Boolean,
    canUpload: Boolean,
    onPrimary: () -> Unit,
    onShare: () -> Unit,
    onUpload: () -> Unit,
    onHome: () -> Unit
) {
    var showFull by remember { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxSize().background(CBg)) {
        val wide = maxWidth > 600.dp
        val left: @Composable ColumnScope.() -> Unit = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(CRed, CircleShape))
                Text(info.meta, color = CGrey, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
            }
            Text(info.title, color = CWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
            Text(info.subtitle, color = CGrey, fontSize = 14.sp)
            Box(Modifier.padding(vertical = 12.dp).fillMaxWidth().height(1.dp).background(CLine))
            Text(info.causeLabel, color = CGrey, fontSize = 12.sp)
            Text(highlight(info.cause), color = CWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp, modifier = Modifier.padding(top = 2.dp))
            info.source?.let {
                Text(it, color = Color(0xFF8C8C96), fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 16.sp, maxLines = 3, modifier = Modifier.padding(top = 8.dp))
            }
        }
        val fixes: @Composable ColumnScope.() -> Unit = {
            Text(auraTr("วิธีแก้", "How to fix"), color = CGrey, fontSize = 12.sp)
            info.fixes.forEachIndexed { i, t ->
                Row(Modifier.padding(top = 6.dp)) {
                    Text("${i + 1}", color = CRed, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.width(18.dp))
                    Text(t, color = CWhite, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }
        val buttons: @Composable ColumnScope.() -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onPrimary,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CRed, contentColor = Color.White)
                ) { Text(info.primaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
                if (canShare) CrashButton(R.drawable.ic_share_filled, auraTr("แชร์ไฟล์บันทึก", "Share log file"), null, onShare)
                if (canUpload) CrashButton(R.drawable.ic_link, auraTr("ส่งลิงก์บันทึก", "Send log link"), auraTr("ใครมีลิงก์ก็เปิดได้", "Anyone with the link can open it"), onUpload)
                if (info.showHome) CrashButton(R.drawable.ic_home_filled, auraTr("กลับหน้าหลัก", "Back to home"), null, onHome)
            }
        }
        val fullButton: @Composable () -> Unit = {
            CrashButton(R.drawable.ic_description_outlined, auraTr("ดูข้อความทั้งหมด", "View full text"), null, { showFull = true }, fill = false)
        }

        if (wide) {
            Row(Modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 16.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), content = left)
                    Spacer(Modifier.height(12.dp))
                    fullButton()
                }
                Box(Modifier.padding(horizontal = 32.dp).width(1.dp).fillMaxHeight().background(CLine))
                Column(Modifier.width(340.dp).fillMaxHeight()) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), content = fixes)
                    Spacer(Modifier.height(12.dp))
                    buttons()
                }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
                left()
                Spacer(Modifier.height(20.dp))
                fixes()
                Spacer(Modifier.height(20.dp))
                buttons()
                Spacer(Modifier.height(8.dp))
                fullButton()
            }
        }
    }

    if (showFull) {
        Dialog(onDismissRequest = { showFull = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(
                Modifier.fillMaxWidth(0.92f).fillMaxHeight(0.9f)
                    .background(Color(0xFF121216), RoundedCornerShape(20.dp))
                    .border(1.dp, Color(0xFF2C2C34), RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(auraTr("ข้อความทั้งหมดจากบันทึก", "Full text from the log"), color = CWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { showFull = false }, modifier = Modifier.size(44.dp)) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = auraTr("ปิด", "Close"), tint = CWhite)
                    }
                }
                Box(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState())) {
                    Text(info.fullText, color = Color(0xFFC9C9D1), fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun CrashButton(icon: Int, text: String, small: String?, onClick: () -> Unit, fill: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        modifier = (if (fill) Modifier.fillMaxWidth() else Modifier).heightIn(min = 48.dp),
        border = BorderStroke(1.dp, CBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CCard, contentColor = CWhite)
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = CRedSoft, modifier = Modifier.size(20.dp))
        Column(Modifier.padding(start = 10.dp)) {
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            small?.let { Text(it, fontSize = 10.sp, color = CGrey, lineHeight = 12.sp) }
        }
    }
}

/** text inside ** ** turns soft red */
private fun highlight(s: String) = buildAnnotatedString {
    s.split("**").forEachIndexed { i, part ->
        if (i % 2 == 1) withStyle(SpanStyle(color = CRedSoft)) { append(part) } else append(part)
    }
}
