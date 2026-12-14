/*
 * Aura Launcher - "charge up, then punch through the screen" launch effect.
 * The scene lives in assets/aura/punch.html (ported from the approved prototypes
 * aura-mockup/1-ใช้จริงแล้ว/punch-scene.html + launch-flow.html) and runs in a transparent full-screen WebView.
 * Flow: Play → game starts loading right away while the player charges up (bar = real launch progress)
 * → the last launch task waits in [AuraFx.awaitPunch] → punch plays → game starts behind a black screen.
 * Based on ZalithLauncher2, GPL-3.0.
 */

package com.movtery.zalithlauncher.ui.screens.content

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.movtery.petlib.ArmModel
import com.movtery.zalithlauncher.coroutine.TaskStage
import com.movtery.zalithlauncher.game.launch.GameLaunchFlow
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.toAndroidString
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.File

class AuraFxRequest(val skin: ByteArray?, val arm: ArmModel?)

/** Home screen sets [active]; MainScreen draws the overlay full-screen. */
object AuraFx {
    var active by mutableStateOf<AuraFxRequest?>(null)

    /** True once the scene's first frame is on screen; the home character stays until then (no gap). */
    var shown by mutableStateOf(false)

    /** The running launch, set by LaunchGameViewModel; the overlay reads its progress. */
    @Volatile var flow: GameLaunchFlow? = null

    /** True once the game is ready and only waits for the punch. */
    @Volatile var ready = false

    /** Play button spot on screen (px: x, y, w, h); the charge bar is drawn over it */
    @Volatile var playRect: FloatArray? = null
    private var gate: CompletableDeferred<Unit>? = null

    /** Debug: an empty file `aura_slow` in the app's external files dir plays the effect 4x slower. */
    val slowFactor: Int get() = if (File(PathManager.DIR_FILES_EXTERNAL, "aura_slow").exists()) 4 else 1

    /** Called by the last launch task right before the game starts: lets the punch play first. */
    suspend fun awaitPunch() {
        if (active == null) return
        val g = CompletableDeferred<Unit>()
        withContext(Dispatchers.Main) { gate = g; ready = true }
        // shortcut: 20 s cap so a broken WebView can never block the launch
        withTimeoutOrNull(20_000L * slowFactor) { g.await() }
    }

    /** Punch finished (screen is black) → let the game start. The overlay stays until the launch is over. */
    fun punchDone() { gate?.complete(Unit); gate = null }

    /** Launch ended, failed or was interrupted by a dialog: drop the overlay. */
    fun close() { punchDone(); ready = false; shown = false; active = null }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AuraPunchOverlay(request: AuraFxRequest) {
    val context = LocalContext.current
    val webView = remember {
        WebView(context).apply {
            setBackgroundColor(AndroidColor.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.allowFileAccess = true
            settings.mediaPlaybackRequiresUserGesture = false // punch sounds start without a tap inside the WebView
            addJavascriptInterface(object {
                @JavascriptInterface
                fun done() { post { AuraFx.punchDone() } }

                @JavascriptInterface
                fun shown() { post { AuraFx.shown = true } }

                /** the punch lands: one heavy buzz */
                @JavascriptInterface
                fun vibrate() {
                    val v = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator ?: return
                    runCatching {
                        if (android.os.Build.VERSION.SDK_INT >= 26)
                            v.vibrate(android.os.VibrationEffect.createWaveform(longArrayOf(0, 40, 20, 160), intArrayOf(0, 255, 0, 200), -1))
                        else @Suppress("DEPRECATION") v.vibrate(longArrayOf(0, 40, 20, 160), -1)
                    }
                }
            }, "AuraBridge")
            webChromeClient = object : android.webkit.WebChromeClient() { // scene console → logcat (tag AuraFx)
                override fun onConsoleMessage(m: android.webkit.ConsoleMessage): Boolean { android.util.Log.w("AuraFx", m.message()); return true }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    val skinUrl = request.skin?.let {
                        "'data:image/png;base64," + Base64.encodeToString(it, Base64.NO_WRAP) + "'"
                    } ?: "null"
                    val slim = request.arm == ArmModel.Slim
                    // Aura: the ending AURA's last "A" follows the colour theme
                    val accent = "'#%06X'".format(com.movtery.zalithlauncher.ui.theme.auraTintInt(0xFFFF2D4A) and 0xFFFFFF)
                    view.evaluateJavascript("start($skinUrl, $slim, ${AuraFx.slowFactor}, $accent)", null)
                    AuraFx.playRect?.let { r ->
                        val loc = IntArray(2).also { view.getLocationOnScreen(it) }
                        // as a share of the view: the page may be scaled differently from the screen
                        val w = view.width.toFloat(); val h = view.height.toFloat()
                        view.evaluateJavascript("setPlayBtn(${(r[0] - loc[0]) / w}, ${(r[1] - loc[1]) / h}, ${r[2] / w}, ${r[3] / h})", null)
                    }
                }
            }
            // phone set to "remove animations" → plain punch (no flashes, shakes, slow-mo or sound)
            val reduced = android.provider.Settings.Global.getFloat(context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
            // debug: a file `aura_fx` in the app's external files dir picks the effects (comma list), for speed tests
            val fxFile = File(PathManager.DIR_FILES_EXTERNAL, "aura_fx")
            // effect level from Settings > App (low / medium / high); must match aura-mockup/1-ใช้จริงแล้ว/quality-slider.html
            val level = when (com.movtery.zalithlauncher.setting.LauncherSettings.auraEffectLevel.getValue()) {
                0 -> "?fx=hit,shard,logo,sound,buzz,fast"
                1 -> "?fx=flame,charge,hit,bolt,eyes,shard,logo,sound,buzz,slowmo,fist,crack,fast,streak"
                else -> ""
            }
            val q = when { reduced -> "?fx="; fxFile.exists() -> "?fx=" + fxFile.readText().trim(); else -> level }
            loadUrl("file:///android_asset/aura/punch.html$q")
        }
    }

    // feed the real launch progress into the charge bar; close the overlay if the launch stops early
    LaunchedEffect(request) {
        var sawFlow = false
        var waited = 0
        while (true) {
            val flow = AuraFx.flow
            if (flow != null) sawFlow = true
            if (flow == null && (sawFlow || waited > 50)) { AuraFx.close(); break } // ended / failed / never started
            if (flow != null) {
                val tasks = flow.tasksFlow.value
                val n = tasks.size.coerceAtLeast(1)
                var sum = 0f
                var text: String? = null
                for (t in tasks) {
                    when (t.task.stage.value) {
                        TaskStage.COMPLETED -> sum += 1f
                        TaskStage.RUNNING -> { sum += t.task.progress.value.coerceIn(0f, 1f); if (text == null) text = t.title.toAndroidString(context) }
                        else -> {}
                    }
                }
                val p = if (AuraFx.ready) 1f else (sum / n).coerceAtMost(0.95f)
                webView.evaluateJavascript("setLoad($p, ${JSONObject.quote(text ?: "")}, ${AuraFx.ready})", null)
            }
            waited++
            delay(100)
        }
    }

    AndroidView(modifier = Modifier.fillMaxSize(), factory = { webView }, onRelease = { it.destroy() })
}
