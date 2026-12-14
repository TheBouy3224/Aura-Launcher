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

package com.movtery.zalithlauncher.ui.screens.content.versions

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.ui.theme.auraTint

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.produceState
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.context.copyLocalFile
import com.movtery.zalithlauncher.contract.MediaPickerContract
import com.movtery.zalithlauncher.coroutine.Task
import com.movtery.zalithlauncher.coroutine.TaskSystem
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionFolders
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedColumn
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.SimpleEditDialog
import com.movtery.zalithlauncher.ui.components.SimpleTaskDialog
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.screens.NestedNavKey
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.TitledNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.DeleteVersionDialog
import com.movtery.zalithlauncher.ui.screens.content.elements.ImportFileButton
import com.movtery.zalithlauncher.ui.screens.content.elements.RenameVersionDialog
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardDir
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardManager
import com.movtery.zalithlauncher.ui.screens.content.versions.layouts.VersionChunkBackground
import com.movtery.zalithlauncher.ui.screens.content.versions.layouts.VersionOverviewItem
import com.movtery.zalithlauncher.utils.file.ensureDirectory
import com.movtery.zalithlauncher.utils.image.isImageFile
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import org.apache.commons.io.FileUtils
import java.io.File
import androidx.compose.foundation.verticalScroll

private const val TAG = "VersionOverView"

@Composable
fun VersionOverViewScreen(
    mainScreenKey: TitledNavKey?,
    versionsScreenKey: TitledNavKey?,
    backToMainScreen: () -> Unit,
    onExport: () -> Unit,
    eventViewModel: EventViewModel,
    version: Version,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    if (!version.isValid()) {
        backToMainScreen()
        return
    }

    BaseScreen(
        levels1 = listOf(
            Pair(NestedNavKey.VersionSettings::class.java, mainScreenKey)
        ),
        Triple(NormalNavKey.Versions.OverView, versionsScreenKey, false)
    ) { isVisible ->
        var versionSummary by remember { mutableStateOf(version.getVersionSummary()) }

        var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
        VersionsOperation(
            versionsOperation = versionsOperation,
            updateOperation = { versionsOperation = it },
            submitError = submitError,
            setVersionSummary = { value ->
                version.getVersionConfig().apply {
                    this.versionSummary = value
                    save()
                }
                versionSummary = version.getVersionSummary()
            }
        )

        // Aura (prototype aura-mockup/1-ใช้จริงแล้ว/game-overview-d.html): game info on the left, actions on the right
        // Aura (aura-mockup/1-ใช้จริงแล้ว/versions-full6.html): settings-style sections stacked, page scrolls
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(bottom = 8.dp)
                .animated(rememberAnimatedContext(isVisible = isVisible)),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AuraGameInfoCard(
                modifier = Modifier.fillMaxWidth(),
                version = version,
                versionSummary = versionSummary,
                onEditSummary = { versionsOperation = VersionsOperation.EditSummary(version) }
            )
            AuraGameManageCard(
                modifier = Modifier.fillMaxWidth(),
                version = version,
                onRename = { versionsOperation = VersionsOperation.Rename(version) },
                onExport = onExport,
                onShareLog = { logFile ->
                    eventViewModel.sendEvent(EventViewModel.Event.LogShare.ShareGameLog(logFile))
                },
                onDelete = { versionsOperation = VersionsOperation.Delete(version) },
                accessFolder = { path ->
                    val folder = if (path.isEmpty()) version.getGameDir() else File(version.getGameDir(), path)
                    runCatching {
                        folder.ensureDirectory()
                    }.onFailure { e ->
                        submitError(
                            ErrorViewModel.ThrowableMessage(
                                title = androidText(R.string.error_create_dir, folder.absolutePath),
                                message = androidText(e.getMessageOrToString())
                            )
                        )
                        return@AuraGameManageCard
                    }
                    eventViewModel.sendEvent(
                        EventViewModel.Event.OpenFileManager(
                            rootPath = version.getGameHome(),
                            currentPath = folder.absolutePath,
                        )
                    )
                }
            )
        }
    }
}

private val AuraOvCard = Color(0xFF131317)
private val AuraOvChip = Color(0xFF1D1D22)
private val AuraOvLine = Color(0xFF1D1D22)
private val AuraOvMuted = Color(0xFF888888)

@Composable
private fun AuraOvTitle(text: String) {
    Text(text, color = AuraOvMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
private fun AuraOvRow(label: String, value: String, waiting: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(
            value,
            color = if (waiting) Color(0xFF666666) else Color(0xFFAAAAAA),
            fontSize = 13.sp,
            fontStyle = if (waiting) FontStyle.Italic else FontStyle.Normal,
            maxLines = 1
        )
    }
    HorizontalDivider(color = AuraOvLine)
}

@Composable
private fun AuraOvChip(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    red: Boolean = false,
    onClick: () -> Unit
) {
    Text(
        text = text,
        color = if (red) Color(0xFFFF6B80) else Color(0xFFDDDDDD), // delete stays red in every theme
        fontSize = 12.5.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier
            .alpha(if (enabled) 1f else 0.35f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (red) Color(0xFF1A0D11) else AuraOvChip)
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 6.dp, vertical = 15.dp)
    )
}

/** Aura: only what the app really knows about this game */
@Composable
private fun AuraGameInfoCard(
    modifier: Modifier = Modifier,
    version: Version,
    versionSummary: String,
    onEditSummary: () -> Unit
) {
    val context = LocalContext.current
    val info = remember(version) { version.getVersionInfo() }
    val size by produceState<String?>(null, version) {
        value = withContext(Dispatchers.IO) {
            // isolated games keep worlds/mods inside the version folder, so this is the whole game
            runCatching { Formatter.formatFileSize(context, FileUtils.sizeOfDirectory(version.getVersionPath())) }
                .getOrDefault("-")
        }
    }
    val counts by produceState<Triple<Int, Int, Int>?>(null, version) {
        value = withContext(Dispatchers.IO) {
            val dir = version.getGameDir()
            fun count(sub: String, pick: (File) -> Boolean) =
                runCatching { File(dir, sub).listFiles()?.count(pick) ?: 0 }.getOrDefault(0)
            Triple(
                count("mods") { it.isFile && it.name.endsWith(".jar", true) },
                count("saves") { it.isDirectory },
                count("screenshots") { it.isFile }
            )
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AuraOvCard)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        AuraOvTitle(auraTr("ข้อมูลเกม", "Game info"))
        AuraOvRow(auraTr("รุ่นเกม", "Game version"), info?.minecraftVersion ?: "-")
        AuraOvRow(
            auraTr("ตัวโหลดม็อด", "Mod loader"),
            info?.loaderInfos?.takeIf { it.isNotEmpty() }
                ?.joinToString { "${it.loader.displayName} ${it.version}" } ?: auraTr("ไม่มี (เกมเปล่า)", "None (vanilla)")
        )
        AuraOvRow(auraTr("ขนาดในเครื่อง", "Size on device"), size ?: auraTr("กำลังนับ…", "Counting…"), waiting = size == null)
        AuraOvRow(
            auraTr("ม็อด · โลก · ภาพหน้าจอ", "Mods · Worlds · Screenshots"),
            counts?.let { "${it.first} · ${it.second} · ${it.third}" } ?: auraTr("กำลังนับ…", "Counting…"),
            waiting = counts == null
        )
        Spacer(Modifier.heightIn(min = 8.dp))
        Text(
            text = if (versionSummary.isNotBlank() && version.isSummaryValid()) versionSummary
                   else auraTr("+ เพิ่มคำอธิบายเกม (โชว์ใต้ชื่อในรายการเกม)", "+ Add a description (shown under the name in the game list)"),
            color = AuraOvMuted,
            fontSize = 12.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0F0F12))
                .border(1.dp, Color(0xFF2A2A30), RoundedCornerShape(12.dp))
                .clickable(onClick = onEditSummary)
                .heightIn(min = 48.dp)
                .padding(horizontal = 12.dp, vertical = 15.dp)
        )
    }
}

@Composable
private fun AuraGameManageCard(
    modifier: Modifier = Modifier,
    version: Version,
    onRename: () -> Unit,
    onExport: () -> Unit,
    onShareLog: (File) -> Unit,
    onDelete: () -> Unit,
    accessFolder: (folderName: String) -> Unit
) {
    val logFile = remember(version) { version.getLatestLog() }
    val logExists = remember(logFile) { logFile.exists() }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AuraOvCard)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        AuraOvTitle(auraTr("จัดการ", "Manage"))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AuraOvChip(auraTr("เปลี่ยนชื่อ", "Rename"), Modifier.weight(0.9f), onClick = onRename)
            AuraOvChip(auraTr("ส่งออกม็อดแพ็ค", "Export modpack"), Modifier.weight(1.3f), onClick = onExport)
            AuraOvChip(auraTr("บันทึกการทำงาน", "Activity log"), Modifier.weight(1.3f), enabled = logExists) { onShareLog(logFile) }
            AuraOvChip(auraTr("ลบเกม", "Delete game"), Modifier.weight(0.8f), red = true, onClick = onDelete)
        }

        Spacer(Modifier.height(10.dp))
        AuraOvTitle(auraTr("เปิดโฟลเดอร์", "Open folder"))
        val folders = listOf(
            auraTr("เกม", "Game") to "",
            auraTr("โลก", "Worlds") to VersionFolders.SAVES.folderName,
            auraTr("ม็อด", "Mods") to VersionFolders.MOD.folderName,
            auraTr("รีซอร์สแพ็ค", "Resource packs") to VersionFolders.RESOURCE_PACK.folderName,
            auraTr("แสงเงา", "Shaders") to VersionFolders.SHADERS.folderName,
            auraTr("ภาพหน้าจอ", "Screenshots") to "screenshots",
            auraTr("บันทึก", "Save") to "logs",
            auraTr("รายงานเกมเด้ง", "Report game crash") to "crash-reports",
        )
        folders.chunked(4).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                row.forEach { (label, path) ->
                    AuraOvChip(label, modifier = Modifier.weight(1f)) { accessFolder(path) }
                }
            }
        }
    }
}

/**
 * 版本概览操作
 */
sealed interface VersionsOperation {
    data object None: VersionsOperation
    data object ResetIconAlert: VersionsOperation
    data class EditSummary(val version: Version): VersionsOperation
    data class Rename(val version: Version): VersionsOperation
    data class Delete(val version: Version): VersionsOperation
    data class RunTask(val title: Int, val task: suspend () -> Unit): VersionsOperation
}

@Composable
private fun VersionsOperation(
    versionsOperation: VersionsOperation,
    updateOperation: (VersionsOperation) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    resetIcon: () -> Unit = {},
    setVersionSummary: (String) -> Unit = {}
) {
    when(versionsOperation) {
        is VersionsOperation.None -> {}
        is VersionsOperation.ResetIconAlert -> {
            SimpleAlertDialog(
                title = stringResource(R.string.generic_reset),
                text = stringResource(R.string.versions_overview_reset_version_icon_message),
                onDismiss = { updateOperation(VersionsOperation.None) },
                onConfirm = {
                    resetIcon()
                    updateOperation(VersionsOperation.None)
                }
            )
        }
        is VersionsOperation.Rename -> {
            RenameVersionDialog(
                version = versionsOperation.version,
                onDismissRequest = { updateOperation(VersionsOperation.None) },
                onConfirm = {
                    updateOperation(
                        VersionsOperation.RunTask(
                            title = R.string.versions_manage_rename_version,
                            task = {
                                VersionsManager.renameVersion(versionsOperation.version, it)
                                VersionCardManager.onVersionRenamed(
                                    gameHome = versionsOperation.version.getGameHome(),
                                    oldName = versionsOperation.version.getVersionName(),
                                    newName = it
                                )
                            }
                        )
                    )
                }
            )
        }
        is VersionsOperation.Delete -> {
            val version = versionsOperation.version

            DeleteVersionDialog(
                version = version,
                onDismissRequest = { updateOperation(VersionsOperation.None) },
                onConfirm = { title, task ->
                    updateOperation(
                        VersionsOperation.RunTask(
                            title = title,
                            task = task
                        )
                    )
                }
            )
        }
        is VersionsOperation.EditSummary -> {
            val version = versionsOperation.version
            var value by remember { mutableStateOf(version.getVersionConfig().versionSummary) }

            SimpleEditDialog(
                title = stringResource(R.string.versions_overview_edit_version_summary),
                value = value,
                onValueChange = { value = it },
                label = {
                    Text(text = stringResource(R.string.versions_overview_edit_version_summary_label))
                },
                singleLine = true,
                onDismissRequest = { updateOperation(VersionsOperation.None) },
                onConfirm = {
                    setVersionSummary(value)
                    updateOperation(VersionsOperation.None)
                }
            )
        }
        is VersionsOperation.RunTask -> {
            val errorMessage = stringResource(R.string.versions_manage_task_error)
            SimpleTaskDialog(
                title = stringResource(versionsOperation.title),
                task = versionsOperation.task,
                context = Dispatchers.IO,
                onDismiss = { updateOperation(VersionsOperation.None) },
                onError = { e ->
                    Logger.error(TAG, "Failed to run task.", e)
                    submitError(
                        ErrorViewModel.ThrowableMessage(
                            title = androidText(errorMessage),
                            message = androidText(e.getMessageOrToString())
                        )
                    )
                }
            )
        }
    }
}

