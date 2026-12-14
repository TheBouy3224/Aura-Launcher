package com.movtery.zalithlauncher.ui.screens.splash

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.viewmodel.SplashBackStackViewModel

private val AuraRed: Color get() = auraTint(0xFFE0203F)
private val AuraRedLight: Color get() = auraTint(0xFFFF2D4A)

/** Aura: first-launch welcome (prototype aura-mockup/1-ใช้จริงแล้ว/welcome-variants.html, variant 1). */
@Composable
fun AuraWelcomeScreen(
    onFinished: () -> Unit,
    screenViewModel: SplashBackStackViewModel,
    modifier: Modifier = Modifier
) {
    BaseScreen(
        screenKey = SplashOperation.Welcome,
        currentKey = screenViewModel.splashScreen.currentKey
    ) { _ ->
        var agreed by remember { mutableStateOf(false) }
        var doc by remember { mutableIntStateOf(-1) }
        var nag by remember { mutableStateOf(false) }

        val pulse by rememberInfiniteTransition(label = "aura").animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "pulse"
        )

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(auraTint(0xFF3A0A14), Color(0xFF0A0A0C)),
                        radius = 900f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AuraFlameLogo(150.dp, pulse)
                Spacer(Modifier.height(0.dp))
                Text("AURA", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black, letterSpacing = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text(auraTr("ตัวเปิด Minecraft Java บนมือถือ · ปลุกพลังออร่าของคุณ", "Minecraft Java launcher for phones · Awaken your aura"), color = Color(0xFFA8A8B2), fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (agreed) AuraRed else Color.Transparent)
                            .border(2.dp, if (agreed) AuraRed else if (nag) AuraRedLight else Color(0xFF5A5A64), RoundedCornerShape(6.dp))
                            .clickable { agreed = !agreed; nag = false },
                        contentAlignment = Alignment.Center
                    ) { if (agreed) com.movtery.zalithlauncher.ui.screens.content.AuraCheckMark(Color.White, 12.dp) }
                    Spacer(Modifier.width(9.dp))
                    Text(auraTr("ยอมรับ ", "Accept "), color = Color(0xFFD8D8DE), fontSize = 12.sp, modifier = Modifier.clickable { agreed = !agreed; nag = false })
                    Link(auraTr("ข้อตกลงผู้ใช้", "Terms of Use")) { doc = 0 }
                    Text(auraTr(" และ ", " and "), color = Color(0xFFD8D8DE), fontSize = 12.sp)
                    Link(auraTr("นโยบายความเป็นส่วนตัว", "Privacy Policy")) { doc = 1 }
                }
                if (nag && !agreed) {
                    Spacer(Modifier.height(6.dp))
                    Text(auraTr("● ติ๊กยอมรับก่อนนะ", "● Please tick accept first"), color = auraTint(0xFFFF6B81), fontSize = 12.sp)
                }
                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(AuraRed)
                        .clickable { if (agreed) onFinished() else nag = true }
                        .padding(horizontal = 30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(auraTr("เริ่มเลย ›", "Get started ›"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (doc >= 0) DocDialog(doc) { doc = -1 }
    }
}

@Composable
private fun Link(text: String, onClick: () -> Unit) {
    Text(
        text, color = auraTint(0xFFFF6B81), fontSize = 12.sp,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable(onClick = onClick)
    )
}

// shortcut: draft texts, not legal documents; replace with reviewed ones before public release
private val DOCS: List<Pair<String, String>> get() =
    if (java.util.Locale.getDefault().language == "th") DOCS_TH else DOCS_EN

private val DOCS_TH = listOf(
    "ข้อตกลงผู้ใช้ Aura" to """
1. Aura เป็นแอปเปิดเกม Minecraft: Java Edition บนมือถือ ไม่ได้เป็นของ Mojang หรือ Microsoft และไม่ได้รับการรับรองจากทั้งสองบริษัท
2. บัญชี Microsoft ที่ซื้อเกมแล้วเข้าได้ทุกเซิร์ฟ บัญชีออฟไลน์เล่นคนเดียว เล่นกับเพื่อน หรือเข้าเซิร์ฟที่เปิดรับบัญชีออฟไลน์ได้ แต่เข้าเซิร์ฟที่บังคับบัญชีแท้ไม่ได้ ควรซื้อเกมแท้เพื่อสนับสนุนผู้สร้างเกม
3. ม็อด แพ็ค และไฟล์ที่ดาวน์โหลดผ่าน Modrinth หรือ CurseForge เป็นของผู้สร้างแต่ละคน Aura ไม่ได้ตรวจหรือรับรองทุกไฟล์
4. ใช้แอปตามสภาพที่เป็นอยู่ เราไม่รับผิดชอบความเสียหายของเซฟเกมหรือเครื่อง ควรสำรองโลกไว้เองเสมอ
5. ห้ามใช้ Aura เพื่อโกงในเซิร์ฟของคนอื่น แจกเกมเถื่อน หรือทำผิดกฎหมาย
6. Aura พัฒนาต่อจาก Zalith Launcher ภายใต้สัญญาอนุญาต GPL-3.0
7. ข้อตกลงนี้อาจเปลี่ยนได้ แอปจะให้กดยอมรับใหม่เมื่อมีการเปลี่ยน
""".trim(),
    "นโยบายความเป็นส่วนตัว" to """
เก็บในเครื่องเท่านั้น: ชื่อในเกม สกิน การตั้งค่า เกม ม็อด และโลก

ส่งออกนอกเครื่อง เฉพาะตอนที่คุณใช้ฟีเจอร์นั้น:
• ล็อกอิน Microsoft: ส่งไปที่ Microsoft / Xbox / Mojang โดยตรง Aura ไม่เห็นรหัสผ่าน
• ล็อกอินเซิร์ฟเวอร์อื่น: ส่งไปที่เซิร์ฟเวอร์ที่คุณใส่ เช่น LittleSkin
• ค้นหาและโหลดม็อด/เกม: คำค้นและคำขอไฟล์ส่งไปที่ Modrinth, CurseForge, Mojang และเซิร์ฟเวอร์สำรองที่ช่วยโหลด (ถ้าเปิดใช้)
• แชร์บันทึกเกม: บันทึกจะอัปโหลดไปที่ mclo.gs หรือ logshare.cn เป็นลิงก์สาธารณะ ใครมีลิงก์ก็เปิดได้ อาจมีชื่อในเกมของคุณ
• เล่นกับเพื่อน: เครื่องจะเชื่อมกับเครื่องเพื่อนผ่านเครือข่าย เพื่อนอาจเห็นที่อยู่เครือข่าย (IP) ของคุณ

ไม่ทำ: ไม่ขายข้อมูล ไม่มีโฆษณา ไม่ติดตามการใช้งาน

ลบข้อมูล: ลบบัญชีในแอปได้ ถอนการติดตั้งแล้วข้อมูลในแอปหายหมด ส่วนเกมในโฟลเดอร์ "Aura" ยังอยู่จนกว่าคุณจะลบเอง
""".trim()
)

// shortcut: English draft of the same texts; replace with reviewed ones before public release
private val DOCS_EN = listOf(
    "Aura Terms of Use" to """
1. Aura is an app for running Minecraft: Java Edition on phones. It is not owned by Mojang or Microsoft and is not endorsed by either company.
2. A Microsoft account that owns the game can join any server. An offline account can play alone, with friends, or on servers that accept offline accounts, but cannot join servers that require a genuine account. Please buy the game to support its creators.
3. Mods, packs and files downloaded through Modrinth or CurseForge belong to their creators. Aura does not check or endorse every file.
4. The app is provided as is. We are not responsible for damage to game saves or your device. Always back up your worlds yourself.
5. Do not use Aura to cheat on other people's servers, share pirated games, or break the law.
6. Aura is developed from Zalith Launcher under the GPL-3.0 license.
7. These terms may change. The app will ask you to accept again when they do.
""".trim(),
    "Privacy Policy" to """
Kept on your device only: in-game name, skin, settings, games, mods and worlds.

Sent off your device, only when you use that feature:
• Microsoft login: sent directly to Microsoft / Xbox / Mojang. Aura never sees your password.
• Other-server login: sent to the server you enter, such as LittleSkin.
• Searching and downloading mods/games: search terms and file requests go to Modrinth, CurseForge, Mojang and mirror servers that help download (if enabled).
• Sharing game logs: the log is uploaded to mclo.gs or logshare.cn as a public link. Anyone with the link can open it, and it may contain your in-game name.
• Play with Friends: your device connects to your friend's device over the network. Friends may see your network address (IP).

We do not: sell data, show ads, or track usage.

Deleting data: you can delete accounts in the app. Uninstalling the app removes all data inside the app. Games in the "Aura" folder stay until you delete them yourself.
""".trim()
)

@Composable
private fun DocDialog(index: Int, onClose: () -> Unit) {
    val (title, body) = DOCS[index]
    Dialog(onDismissRequest = onClose) {
        Column(
            modifier = Modifier
                .width(560.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF16161A))
                .border(1.dp, Color(0x1CFFFFFF), RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                body, color = Color(0xFFB4B4BE), fontSize = 12.sp, lineHeight = 20.sp,
                modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .height(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(AuraRed)
                    .clickable(onClick = onClose)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) { Text(auraTr("เข้าใจแล้ว", "Got it"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
        }
    }
}


/** Aura flame logo = the app icon drawable (drawable/aura_icon_foreground.xml), breathing with [pulse] 0.55..1. */
@Composable
fun AuraFlameLogo(size: androidx.compose.ui.unit.Dp, pulse: Float) {
    // the icon art has empty space under the flame: give it a shorter box so text below sits closer
    Box(Modifier.width(size).height(size * 0.8f), contentAlignment = Alignment.TopCenter) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(com.movtery.zalithlauncher.R.drawable.aura_icon_foreground),
        contentDescription = null,
        modifier = Modifier.requiredSize(size).graphicsLayer {
            val k = 0.94f + 0.06f * pulse
            scaleX = k; scaleY = k; alpha = 0.75f + 0.25f * pulse
        }
    )
    }
}
