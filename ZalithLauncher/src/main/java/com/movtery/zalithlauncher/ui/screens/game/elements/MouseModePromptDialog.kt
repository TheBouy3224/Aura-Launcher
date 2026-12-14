package com.movtery.zalithlauncher.ui.screens.game.elements

import com.movtery.zalithlauncher.utils.auraTr
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.setting.ControlSettings
import com.movtery.zalithlauncher.setting.enums.MouseControlMode
import com.movtery.zalithlauncher.ui.components.AppDialog
import com.movtery.zalithlauncher.ui.theme.auraTint
import androidx.compose.foundation.selection.selectable

private val CardBg = Color(0xFF121215)
private val OptBg = Color(0xFF17171B)
private val Line = Color(0xFF2A2A31)
private val Sub = Color(0xFFA8A8B2)

// เส้นไอคอน (ขนาด 24x24) เหมือนต้นแบบ aura-mockup/2-แบบร่าง/mouse-mode-ask.html
private const val HAND_PATH = "M9 11V5a2 2 0 0 1 4 0v6M13 10a2 2 0 0 1 4 0v2M17 11a2 2 0 0 1 4 0v3a7 7 0 0 1-7 7h-1a7 7 0 0 1-5.6-2.8L4 15.5a1.8 1.8 0 0 1 2.8-2.3L9 15"
private const val ARROW_PATH = "M4 3l7 17 2.5-7.5L21 10z"

/** Aura: ถามโหมดเมาส์ครั้งแรกที่เข้าเกม แล้วจำไว้ */
@Composable
fun MouseModePromptDialog() {
    if (ControlSettings.mouseModeAsked.state) return
    val red = auraTint(0xFFE0203F)
    var selected by remember { mutableStateOf(MouseControlMode.CLICK) }
    fun close(mode: MouseControlMode?) {
        mode?.let { ControlSettings.mouseControlMode.save(it) }
        ControlSettings.mouseModeAsked.save(true)
    }

    AppDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.width(560.dp),
            shape = RoundedCornerShape(24.dp),
            color = CardBg,
            border = BorderStroke(1.dp, Line),
            contentColor = Color.White
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(auraTr("อยากใช้เมาส์แบบไหน?", "Which mouse style do you want?"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(auraTr("เลือกวิธีกดในหน้าเมนูและช่องเก็บของ", "Choose how to tap in menus and the inventory"), fontSize = 14.sp, color = Sub, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ModeCard(
                        Modifier.weight(1f), selected == MouseControlMode.CLICK, red, HAND_PATH,
                        auraTr("แตะตรงไหน คลิกตรงนั้น", "Tap to click there"), auraTr("ใช้เหมือนจอทัชปกติ\nไม่มีลูกศรบนจอ", "Works like a normal touchscreen\nNo arrow on screen"), recommended = true
                    ) { selected = MouseControlMode.CLICK }
                    ModeCard(
                        Modifier.weight(1f), selected == MouseControlMode.SLIDE, red, ARROW_PATH,
                        auraTr("ทัชแพด (ลากลูกศร)", "Touchpad (drag the arrow)"), auraTr("ลากนิ้วเลื่อนลูกศร แตะเพื่อคลิก\nเหมือนทัชแพดโน้ตบุ๊ก", "Drag a finger to move the arrow, tap to click\nLike a laptop touchpad"), recommended = false
                    ) { selected = MouseControlMode.SLIDE }
                }
                Button(
                    onClick = { close(selected) },
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = red, contentColor = Color.White)
                ) { Text(auraTr("ตกลง", "OK"), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(auraTr("เปลี่ยนทีหลังได้ที่เมนู ≡ ในเกม ·", "You can change this later in the ≡ menu in the game ·"), fontSize = 13.sp, color = Sub)
                    TextButton(onClick = { close(null) }) {
                        Text(auraTr("ข้าม", "Skip"), fontSize = 13.sp, color = Color.White, textDecoration = TextDecoration.Underline)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeCard(
    modifier: Modifier,
    selected: Boolean,
    red: Color,
    iconPath: String,
    title: String,
    desc: String,
    recommended: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) Color(0xFF1E0F13) else OptBg,
        border = BorderStroke(2.dp, if (selected) red else Line),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                Modifier.size(56.dp).background(Color(0xFF22121A), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) { PathIcon(iconPath, auraTint(0xFFFF2D4A)) }
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(desc, fontSize = 13.sp, color = Sub, textAlign = TextAlign.Center, lineHeight = 19.sp)
            if (recommended) {
                Text(
                    auraTr("แนะนำ", "Recommended"), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(red, RoundedCornerShape(99.dp)).padding(horizontal = 10.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun PathIcon(d: String, color: Color) {
    val path = remember(d) { PathParser().parsePathString(d).toPath() }
    Canvas(Modifier.size(30.dp)) {
        val s = size.width / 24f
        scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(path, color, style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
