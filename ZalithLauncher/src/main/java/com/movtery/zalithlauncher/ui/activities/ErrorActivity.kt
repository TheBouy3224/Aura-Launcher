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

package com.movtery.zalithlauncher.ui.activities

import com.movtery.zalithlauncher.utils.auraTr
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.jakewharton.processphoenix.ProcessPhoenix
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.COPY_LABEL_LINK
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.base.BaseAppCompatActivity
import com.movtery.zalithlauncher.BuildConfig
import com.movtery.zalithlauncher.game.crash.CrashAnalyzer
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.unit.getOrMin
import com.movtery.zalithlauncher.ui.screens.main.AuraCrashInfo
import com.movtery.zalithlauncher.ui.screens.main.AuraCrashScreen
import com.movtery.zalithlauncher.utils.platform.getMaxMemoryForSettings
import com.movtery.zalithlauncher.ui.screens.main.crashlogs.ShareLinkOperation
import com.movtery.zalithlauncher.ui.theme.ZalithLauncherTheme
import com.movtery.zalithlauncher.utils.copyText
import com.movtery.zalithlauncher.utils.file.shareFile
import com.movtery.zalithlauncher.utils.getParcelableSafely
import com.movtery.zalithlauncher.utils.getSerializableSafely
import com.movtery.zalithlauncher.utils.network.openLink
import com.movtery.zalithlauncher.utils.string.throwableToString
import com.movtery.zalithlauncher.viewmodel.LogsUploadViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.parcelize.Parcelize
import java.io.File

private const val BUNDLE_EXIT_TYPE = "BUNDLE_EXIT_TYPE"
private const val BUNDLE_THROWABLE = "BUNDLE_THROWABLE"
private const val BUNDLE_JVM_CRASH = "BUNDLE_JVM_CRASH"
private const val BUNDLE_CAN_RESTART = "BUNDLE_CAN_RESTART"
private const val EXIT_JVM = "EXIT_JVM"
private const val EXIT_LAUNCHER = "EXIT_LAUNCHER"
/** MainActivity: launch the current game again once versions are loaded */
const val EXTRA_PLAY_AGAIN = "aura_play_again"

fun showExitMessage(
    context: Context,
    code: Int,
    isSignal: Boolean,
    logPath: String
) {
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_JVM)
        putExtra(BUNDLE_JVM_CRASH, JvmCrash(code, isSignal, logPath))
    }
    context.startActivity(intent)
}

@Parcelize
private data class JvmCrash(
    val code: Int,
    val isSignal: Boolean,
    val logPath: String
): Parcelable

@AndroidEntryPoint
class ErrorActivity : BaseAppCompatActivity() {

    /**
     * 游戏崩溃日志上传逻辑管理 ViewModel
     */
    private val viewModel: LogsUploadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val extras = intent.extras ?: return runFinish()
        extras.classLoader = javaClass.classLoader

        // debug-only: lets adb open this page with a prepared log (test app has it exported)
        val testLog = if (BuildConfig.DEBUG) extras.getString("aura_test_log") else null
        val exitType = if (testLog != null) EXIT_JVM else extras.getString(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)
        val canRestart: Boolean = extras.getBoolean(BUNDLE_CAN_RESTART, true)

        val logFile: File
        val info: AuraCrashInfo
        when (exitType) {
            EXIT_JVM -> {
                val jvmCrash = if (testLog != null) {
                    JvmCrash(extras.getInt("aura_test_code", 1), extras.getBoolean("aura_test_signal", false), testLog)
                } else {
                    extras.getParcelableSafely(BUNDLE_JVM_CRASH, JvmCrash::class.java) ?: return runFinish()
                }
                logFile = File(jvmCrash.logPath).also { viewModel.check(it) }
                val log = readTail(logFile)
                val ram = CrashAnalyzer.ramFromLog(log) ?: runCatching { GameSettings.ramAllocation.getOrMin() }.getOrNull()
                val maxRam = runCatching { getMaxMemoryForSettings(this) }.getOrNull()
                val cause = CrashAnalyzer.analyze(log, jvmCrash.isSignal, ram, maxRam)
                val game = logFile.parentFile?.parentFile?.name ?: auraTr("เกม", "Game")
                val how = if (jvmCrash.isSignal) auraTr("ถูกระบบปิด (สัญญาณ ${jvmCrash.code})", "Closed by the system (signal ${jvmCrash.code})") else auraTr("ปิดด้วยรหัส ${jvmCrash.code}", "Closed with code ${jvmCrash.code}")
                info = AuraCrashInfo(
                    meta = "$game · $how",
                    title = when {
                        cause.beforeWorld -> auraTr("เกมเปิดไม่ขึ้น", "The game failed to start")
                        jvmCrash.isSignal -> auraTr("เกมถูกปิดกะทันหัน", "The game was closed suddenly")
                        else -> auraTr("เกมปิดไปกะทันหัน", "The game closed suddenly")
                    },
                    subtitle = if (cause.beforeWorld) auraTr("ยังไม่ได้เข้าโลก ไม่มีอะไรเสียหาย", "You had not entered a world yet. Nothing is damaged") else auraTr("โลกบันทึกไว้ถึงตอนเซฟอัตโนมัติล่าสุด", "Your world is saved up to the last autosave"),
                    causeLabel = if (cause.known) auraTr("สาเหตุ", "Cause") else auraTr("สาเหตุ (ยังไม่แน่ชัด)", "Cause (not certain)"),
                    cause = cause.cause,
                    source = cause.source,
                    fixes = cause.fixes,
                    fullText = log.lines().takeLast(400).joinToString("\n").ifBlank { auraTr("ไม่มีบันทึก", "No log") },
                    primaryText = auraTr("ลองเล่นอีกครั้ง", "Try playing again"),
                    showHome = true
                )
            }
            else -> {
                val throwable = extras.getSerializableSafely(BUNDLE_THROWABLE, Throwable::class.java) ?: return runFinish()
                logFile = PathManager.getLauncherCrashFile(this)
                val text = throwableToString(throwable)
                info = AuraCrashInfo(
                    meta = "Aura",
                    title = auraTr("Aura เจอปัญหา", "Aura hit a problem"),
                    subtitle = auraTr("เกมและโลกของคุณไม่ได้หาย", "Your games and worlds are safe"),
                    causeLabel = auraTr("สาเหตุ", "Cause"),
                    cause = auraTr("ตัวแอปทำงานผิดพลาด ไม่เกี่ยวกับเกม", "The app crashed. It is not related to the game"),
                    source = text.lineSequence().firstOrNull()?.take(240),
                    fixes = listOf(auraTr("เปิดแอปใหม่ ส่วนใหญ่จะกลับมาใช้ได้", "Reopen the app. Most of the time it works again"), auraTr("ถ้าเป็นซ้ำ ส่งลิงก์บันทึกให้คนช่วยดู", "If it keeps happening, send the log link to someone who can help")),
                    fullText = text,
                    primaryText = if (canRestart) auraTr("เปิดแอปใหม่", "Reopen app") else auraTr("ออก", "Exit"),
                    showHome = false
                )
            }
        }

        val logExists = logFile.exists() && logFile.isFile
        val playAgain = exitType == EXIT_JVM

        setContent {
            ZalithLauncherTheme {
                ShareLinkOperation(
                    operation = viewModel.operation,
                    onChange = { viewModel.operation = it },
                    onUploadChancel = { viewModel.cancel() },
                    onUpload = {
                        viewModel.upload(logFile) { link ->
                            openLink(link)
                            copyText(COPY_LABEL_LINK, link, this@ErrorActivity)
                        }
                    }
                )

                AuraCrashScreen(
                    info = info,
                    canShare = logExists,
                    canUpload = viewModel.canUpload,
                    onPrimary = {
                        when {
                            playAgain -> ProcessPhoenix.triggerRebirth(
                                this@ErrorActivity,
                                Intent(this@ErrorActivity, MainActivity::class.java).putExtra(EXTRA_PLAY_AGAIN, true)
                            )
                            canRestart -> ProcessPhoenix.triggerRebirth(this@ErrorActivity)
                            else -> finish()
                        }
                    },
                    onShare = { if (logExists) shareFile(this@ErrorActivity, logFile) },
                    onUpload = { viewModel.operation = ShareLinkOperation.Tip },
                    onHome = { ProcessPhoenix.triggerRebirth(this@ErrorActivity) }
                )
            }
        }
    }

    /** last part of a log, big logs cut from the front */
    private fun readTail(file: File, max: Long = 512 * 1024): String = runCatching {
        java.io.RandomAccessFile(file, "r").use { raf ->
            val start = (raf.length() - max).coerceAtLeast(0)
            raf.seek(start)
            val bytes = ByteArray((raf.length() - start).toInt())
            raf.readFully(bytes)
            String(bytes, Charsets.UTF_8)
        }
    }.getOrDefault("")
}

/**
 * 崩溃类型
 */
enum class CrashType(val textRes: Int) {
    /**
     * 启动器崩溃
     */
    LAUNCHER_CRASH(R.string.crash_type_launcher),

    /**
     * 游戏运行崩溃
     */
    GAME_CRASH(R.string.crash_type_game)
}

/**
 * 启动软件崩溃信息页面
 */
fun showLauncherCrash(context: Context, throwable: Throwable, canRestart: Boolean = true) {
    val intent = Intent(context, ErrorActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(BUNDLE_EXIT_TYPE, EXIT_LAUNCHER)
        putExtra(BUNDLE_THROWABLE, throwable)
        putExtra(BUNDLE_CAN_RESTART, canRestart)
    }
    context.startActivity(intent)
}