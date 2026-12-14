/*
 * Aura Launcher - minimal home screen (replaces the original ZalithLauncher2 home).
 * Based on ZalithLauncher2, GPL-3.0. Original file backed up in D:\Aura Launcher\backup.
 */

package com.movtery.zalithlauncher.ui.screens.content

import com.movtery.zalithlauncher.utils.auraTr
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import com.movtery.zalithlauncher.ui.theme.auraTint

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.movtery.petlib.ArmModel
import com.movtery.petlib.PetAnimation
import com.movtery.petlib.PetTapReaction
import com.movtery.zalithlauncher.game.account.wardrobe.toArmModel
import com.movtery.zalithlauncher.ui.components.PetModelView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.guide.GuideKeys
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

private val AuraBg = Color(0xFF0A0A0C)
private val AuraSurface = Color(0xFF121215)
private val AuraBorder = Color(0x1AFFFFFF)
private val AuraText = Color(0xFFF2F2F4)
private val AuraMuted = Color(0xFF8E8E98)
private val AuraAccent: Color get() = auraTint(0xFFFF2D4A)
private val AuraButton: Color get() = auraTint(0xFFE0203F)

// shortcut: Thai strings hardcoded, move to strings.xml if more languages are needed
@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onQuickPlayServer: (Version?, String) -> Unit,
    onOpenLink: (String) -> Unit,
    startGuideOnce: (GuideKeys.Keys) -> Unit,
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { _ ->
        val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
        val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
        val refreshWardrobe by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
        val skinFileStamp = account?.getSkinFile()?.lastModified()
        val skin by produceState<ByteArray?>(null, account, refreshWardrobe, skinFileStamp) {
            value = withContext(Dispatchers.IO) {
                account?.getSkinFile()?.takeIf { it.exists() }?.readBytes()
            }
        }
        val arm = account?.skinModelType?.toArmModel()

        // Aura: let the user's app background show through (same rule as the settings page)
        val auraBgValid = com.movtery.zalithlauncher.viewmodel.LocalBackgroundViewModel.current?.isValid == true
        val auraBgAlpha = com.movtery.zalithlauncher.setting.LauncherSettings.launcherBackgroundOpacity.state / 100f
        Box(modifier = Modifier.fillMaxSize().background(if (auraBgValid) AuraBg.copy(alpha = auraBgAlpha) else AuraBg)) {
            // faint watermark, top right (as in the mockup aura-min.html)
            Text(
                text = "AURA",
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 20.dp, top = 0.dp),
                color = Color(0x08FFFFFF),
                fontSize = 120.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 6.sp,
            )

            // hidden, not removed, while the punch scene runs: tearing down its 3D view froze the scene's first frames (~0.5 s)
            AuraCharacter(skin = skin, arm = arm, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 40.dp, bottom = 16.dp)
                .alpha(if (AuraFx.active != null && AuraFx.shown) 0f else 1f))

            // bottom-left block like the mockup: title (version in red), grey info line, then the buttons
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 28.dp, end = 290.dp, bottom = 22.dp),
            ) {
                val summary = if (version?.isValid() == true) version!!.getVersionSummary() else ""
                val mcVersion = summary.substringBefore(',').trim()
                Text(
                    text = androidx.compose.ui.text.buildAnnotatedString {
                        val name = version?.getVersionName()?.uppercase() ?: auraTr("ยังไม่มีเกม", "No game yet")
                        // a vanilla install is named after its MC version: show it once, not "26.3 26.3"
                        if (!name.equals(mcVersion, ignoreCase = true)) append(name + if (mcVersion.isNotEmpty()) " " else "")
                        withStyle(androidx.compose.ui.text.SpanStyle(color = AuraAccent)) { append(mcVersion) }
                    },
                    color = AuraText, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, letterSpacing = 0.3.sp, lineHeight = 38.sp,
                )
                if (summary.isNotEmpty() && summary.trim() != mcVersion) {
                    Text(
                        summary.replace(", ", " · ").replace(" - ", " "),
                        color = AuraMuted, fontSize = 13.sp, maxLines = 1,
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                    )
                } else if (version == null) {
                    Text(auraTr("ลงเวอร์ชันแรกก่อน ใช้เวลาไม่กี่นาที", "Install the first version. It takes a few minutes"), color = AuraMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
                } else Spacer(Modifier.height(14.dp))
                // no game yet: one button straight to the install page instead of "เล่นเลย" that can't play
                if (version == null) AuraButton(auraTr("+ ลงเกมแรก", "+ Install first game"), filled = true) {
                    backStackViewModel.navigateToDownload(backStackViewModel.downloadGameScreen)
                } else Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    // while charging the scene draws its bar here; hide the real button so its edge can't peek out
                    val charging = AuraFx.active != null && AuraFx.shown
                    AuraButton(auraTr("เล่นเลย", "Play"), filled = true, modifier = Modifier.alpha(if (charging) 0f else 1f).onGloballyPositioned { c ->
                        val p = c.positionOnScreen()
                        AuraFx.playRect = floatArrayOf(p.x, p.y, c.size.width.toFloat(), c.size.height.toFloat())
                    }) {
                        // valid version → charge up while it loads; otherwise Zalith shows its own "no version" dialog
                        if (AuraFx.active == null) {
                            if (version?.isValid() == true) AuraFx.active = AuraFxRequest(skin, arm)
                            onLaunchGame(null)
                        }
                    }
                    AuraButton(auraTr("เปลี่ยนเวอร์ชัน", "Change version"), filled = false) {
                        backStackViewModel.mainScreen.removeAndNavigateTo(
                            remove = NestedNavKey.VersionSettings::class,
                            screenKey = NormalNavKey.VersionsManager
                        )
                    }
                }
            }

            // required by Zalith's GPL additional terms: keep this exact English wording on the main screen
            Text(
                text = "Unofficial Modified Version",
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 8.dp),
                color = AuraMuted,
                fontSize = 11.sp,
            )
        }
    }
}

@Composable
private fun AuraButton(label: String, filled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    // mockup: big Play button (52 tall, radius 12, 40 side padding); the other one is a soft grey fill, no outline
    val shape = RoundedCornerShape(if (filled) 12.dp else 10.dp)
    Box(
        modifier = modifier
            .heightIn(min = if (filled) 52.dp else 44.dp)
            .clip(shape)
            .background(if (filled) AuraButton else Color(0x10FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = if (filled) 40.dp else 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (filled) Color.White else Color(0xFFD8D8DE), fontSize = if (filled) 17.sp else 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun AccountCard(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(AuraSurface)
            .border(1.dp, AuraBorder, shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val acc = account
        if (acc != null) {
            PlayerFace(account = acc, avatarSize = 36.dp)
            Column {
                Text(acc.username, color = AuraText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(getAccountTypeName(acc), color = AuraMuted, fontSize = 11.sp)
            }
        } else {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(AuraBorder), contentAlignment = Alignment.Center) {
                Text("+", color = AuraText, fontSize = 20.sp)
            }
            Text(auraTr("เพิ่มบัญชี", "Add account"), color = AuraText, fontSize = 14.sp)
        }
    }
}

/** Pulsing red aura behind the player's 3D model. */
@Composable
private fun AuraCharacter(skin: ByteArray?, arm: ArmModel?, modifier: Modifier = Modifier) {
    val tr = rememberInfiniteTransition(label = "aura")
    val pulse by tr.animateFloat(
        initialValue = 0.75f, targetValue = 1f, label = "pulse",
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse)
    )
    val clock by tr.animateFloat(initialValue = 0f, targetValue = 1f, label = "clock",
        animationSpec = infiniteRepeatable(tween(3600, easing = androidx.compose.animation.core.LinearEasing)))
    Box(modifier = modifier.size(width = 240.dp, height = 300.dp), contentAlignment = Alignment.BottomCenter) {
        // like the mockup: a glow, two rings spreading from the feet, and red sparks rising (drawn past the box edges, no clip)
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(AuraAccent.copy(alpha = 0.45f * pulse), AuraAccent.copy(alpha = 0.12f * pulse), Color.Transparent),
                    center = Offset(cx, size.height * 0.6f), radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f, center = Offset(cx, size.height * 0.6f),
            )
            val feetY = size.height - 58.dp.toPx() // where the model's feet actually are (it floats above the box bottom)
            for (i in 0..1) {
                val q = (clock * 2f + i * 0.5f) % 1f
                drawOval(
                    AuraAccent.copy(alpha = (1f - q) * 0.5f),
                    topLeft = Offset(cx - (40.dp.toPx() + q * 110.dp.toPx()), feetY - (10.dp.toPx() + q * 26.dp.toPx())),
                    size = androidx.compose.ui.geometry.Size((40.dp.toPx() + q * 110.dp.toPx()) * 2f, (10.dp.toPx() + q * 26.dp.toPx()) * 2f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx())
                )
            }
            for (i in 0 until 28) {
                val r1 = ((i * 7919) % 100) / 100f; val r2 = ((i * 104729) % 100) / 100f
                val l = (clock * 2f + r1) % 1f // life 0..1
                val x = cx + (r2 - 0.5f) * 110.dp.toPx() + kotlin.math.sin((l * 6f + r1 * 9f)) * 8.dp.toPx()
                val y = feetY - l * 260.dp.toPx() * (0.6f + r2 * 0.6f)
                drawCircle(AuraAccent.copy(alpha = (1f - l) * 0.9f), radius = (1.5f + r1 * 2.5f).dp.toPx() * (1f - l * 0.5f), center = Offset(x, y))
            }
        }
        PetModelView(
            modifier = Modifier.fillMaxSize(),
            skin = skin,
            arm = arm,
            yaw = Math.toRadians(-20.0).toFloat(),
            animation = PetAnimation.Idle,
            tapReaction = PetTapReaction.Interact,
            dragYaw = false,
            safeArea = 4.dp,
        )
    }
}
