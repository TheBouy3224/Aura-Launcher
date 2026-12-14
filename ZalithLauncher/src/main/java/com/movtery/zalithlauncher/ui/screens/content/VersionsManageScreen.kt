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
import com.movtery.zalithlauncher.ui.theme.auraTint

import android.os.Environment
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import com.movtery.zalithlauncher.game.path.GamePath
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVBorder
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVIconButton
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVMenu
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVMenuItem
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVRed
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVRedText
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVSegment
import com.movtery.zalithlauncher.ui.screens.content.elements.AuraVersionCard
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.nonInteractiveScrollbar
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.path.GamePathManager
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionComparator
import com.movtery.zalithlauncher.game.version.installed.VersionType
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.version.installed.cleanup.GameAssetCleaner
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.activities.MainActivity
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.AnimatedDirection
import com.movtery.zalithlauncher.ui.components.EdgeDirection
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.PullToRefreshLayout
import com.movtery.zalithlauncher.ui.components.ScalingActionButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.animated
import com.movtery.zalithlauncher.ui.components.fadeEdge
import com.movtery.zalithlauncher.ui.components.rememberAnimatedContext
import com.movtery.zalithlauncher.ui.components.topBarWheelFallback
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.CleanupOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.GamePathItemLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.GamePathOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionCategory
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionCategoryItem
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionItemLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionsOperation
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.canHandlePermission
import com.movtery.zalithlauncher.utils.checkStoragePermissions
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import com.movtery.zalithlauncher.viewmodel.EventViewModel
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import com.movtery.zalithlauncher.viewmodel.backgroundVisible
import com.movtery.zalithlauncher.viewmodel.sendKeepScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

private class VersionsScreenViewModel : ViewModel() {
    /** 版本类别分类 */
    var versionCategory by mutableStateOf(VersionCategory.ALL)
        private set
    /** 重排序刷新key */
    var resortKey by mutableIntStateOf(0)
        private set

    /** 游戏路径相关操作 */
    var gamePathOperation by mutableStateOf<GamePathOperation>(GamePathOperation.None)

    /** 全部版本的数量 */
    var allVersionsCount by mutableIntStateOf(0)
    /** 原版版本数量 */
    var vanillaVersionsCount by mutableIntStateOf(0)
    /** 模组加载器版本数量 */
    var modloaderVersionsCount by mutableIntStateOf(0)

    fun startRefreshVersions() {
        if (!VersionsManager.isRefreshing.value) {
            VersionsManager.refresh("VersionsScreenViewModel.startRefreshVersions")
        }
    }

    private var currentJob: Job? = null
    private var mutex: Mutex = Mutex()

    /**
     * 变更当前版本列表的过滤类型
     */
    fun changeCategory(category: VersionCategory) {
        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            mutex.withLock {
                this@VersionsScreenViewModel.versionCategory = category
            }
        }
    }

    /**
     * 重新排序当前版本列表
     */
    fun resortVersions() {
        resortKey++
    }

    /** 清理游戏文件操作 */
    var cleanupOperation by mutableStateOf<CleanupOperation>(CleanupOperation.None)

    /** 游戏无用资源清理者 */
    var cleaner by mutableStateOf<GameAssetCleaner?>(null)

    fun cleanUnusedFiles(
        onStart: () -> Unit = {},
        onStop: () -> Unit = {}
    ) {
        cleaner = GameAssetCleaner(
            scope = viewModelScope
        ).also {
            cleanupOperation = CleanupOperation.Clean
            it.start(
                onEnd = { count, size ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Success(count, size)
                    onStop()
                },
                onThrowable = { th ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Error(th)
                    onStop()
                }
            )
        }
        onStart()
    }

    fun cancelCleaner() {
        cleaner?.cancel()
        cleaner = null
        cleanupOperation = CleanupOperation.None
    }

    override fun onCleared() {
        cancelCleaner()
        currentJob?.cancel()
    }
}

@Composable
private fun rememberVersionViewModel() : VersionsScreenViewModel {
    return viewModel(
        key = NormalNavKey.VersionsManager.toString()
    ) {
        VersionsScreenViewModel()
    }
}

@Composable
private fun rememberVersions(
    versions: StateFlow<List<Version>>,
    viewModel: VersionsScreenViewModel,
): State<List<Version>> {
    val vers by versions.collectAsStateWithLifecycle()
    val category = viewModel.versionCategory
    val resortKey = viewModel.resortKey

    return remember(vers, category, resortKey) {
        derivedStateOf {
            viewModel.allVersionsCount = vers.size

            val vanillaVersions = vers
                .filter { ver -> ver.versionType == VersionType.VANILLA }
                .also { viewModel.vanillaVersionsCount = it.size }
            val modloaderVersions = vers
                .filter { ver -> ver.versionType == VersionType.MODLOADERS }
                .also { viewModel.modloaderVersionsCount = it.size }

            when (category) {
                VersionCategory.ALL -> vers
                VersionCategory.VANILLA -> vanillaVersions
                VersionCategory.MODLOADER -> modloaderVersions
            }.sortedWith(VersionComparator)
        }
    }
}

@Composable
fun VersionsManageScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val viewModel = rememberVersionViewModel()

    val versions by rememberVersions(VersionsManager.versions, viewModel)
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

    GamePathOperation(
        gamePathOperation = viewModel.gamePathOperation,
        changeState = { viewModel.gamePathOperation = it },
        submitError = submitError
    )

    BaseScreen(
        screenKey = NormalNavKey.VersionsManager,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        // Aura: one full-width list; the old left column (game folders + cleanup) moved into the top bar
        Box {
            VersionsLayout(
                modifier = Modifier.fillMaxSize(),
                isVisible = isVisible,
                isRefreshing = isRefreshing,
                versions = versions,
                currentVersion = currentVersion,
                versionCategory = viewModel.versionCategory,
                onCategoryChange = { viewModel.changeCategory(it) },
                allVersionsCount = viewModel.allVersionsCount,
                vanillaVersionsCount = viewModel.vanillaVersionsCount,
                modloaderVersionsCount = viewModel.modloaderVersionsCount,
                navigateToVersions = navigateToVersions,
                navigateToExport = navigateToExport,
                submitError = submitError,
                onRefresh = {
                    viewModel.startRefreshVersions()
                },
                onVersionPinned = {
                    viewModel.resortVersions()
                },
                onInstall = {
                    backScreenViewModel.navigateToDownload()
                },
                onBack = { backScreenViewModel.mainScreen.backStack.removeLastOrNull() },
                storeChip = {
                    AuraStoreChip(
                        isRefreshing = isRefreshing,
                        swapToFileSelector = { path ->
                            backScreenViewModel.mainScreen.backStack.navigateToFileSelector(
                                startPath = path,
                                selectFile = false,
                                saveKey = NormalNavKey.VersionsManager,
                                canSelect = { !GamePathManager.isForbiddenGamePath(it) }
                            ) { path ->
                                viewModel.gamePathOperation = GamePathOperation.AddNewPath(path)
                            }
                        },
                        changePathOperation = { viewModel.gamePathOperation = it }
                    )
                },
                onCleanupGameFiles = {
                    if (viewModel.cleanupOperation == CleanupOperation.None) {
                        viewModel.cleanupOperation = CleanupOperation.Tip
                    }
                }
            )

            CleanupOperation(
                operation = viewModel.cleanupOperation,
                changeOperation = { viewModel.cleanupOperation = it },
                cleaner = viewModel.cleaner,
                onClean = {
                    viewModel.cleanUnusedFiles(
                        onStart = {
                            eventViewModel.sendKeepScreen(true)
                        },
                        onStop = {
                            eventViewModel.sendKeepScreen(false)
                        }
                    )
                },
                onCancel = {
                    viewModel.cancelCleaner()
                    eventViewModel.sendKeepScreen(false)
                },
                submitError = submitError
            )
        }
    }
}


/**
 * Aura: "📂 <game folder> ▾" chip; its menu lists the game folders (select / rename / delete) and "+ เพิ่มที่เก็บใหม่"
 * (this used to be the left column)
 */
@Composable
private fun AuraStoreChip(
    isRefreshing: Boolean,
    swapToFileSelector: (path: String) -> Unit,
    changePathOperation: (GamePathOperation) -> Unit,
) {
    val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
    val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }

    fun titleOf(item: GamePath) =
        if (item.id == GamePathManager.DEFAULT_ID) auraTr("ที่เก็บหลัก", "Main storage") else item.title
    val current = gamePaths.find { it.path == currentPath }

    Box {
        Row(
            modifier = Modifier
                .height(40.dp)
                .widthIn(max = 180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AuraVMenu)
                .border(1.dp, AuraVBorder, RoundedCornerShape(12.dp))
                .clickable { menu = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(painterResource(R.drawable.ic_folder_outlined), null, tint = Color(0xFFCCCCCC), modifier = Modifier.size(18.dp))
            Text(
                text = current?.let { titleOf(it) } ?: auraTr("ที่เก็บหลัก", "Main storage"),
                color = Color.White, fontSize = 13.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
            )
            Text("▾", color = auraTint(0xFFFF6B80), fontSize = 13.sp)
        }

        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            containerColor = AuraVMenu,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AuraVBorder)
        ) {
            Text(
                auraTr("ที่เก็บเกม", "Game storage"), color = Color(0xFF777777), fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )
            gamePaths.forEach { pathItem ->
                val selected = currentPath == pathItem.path
                val notDefault = pathItem.id != GamePathManager.DEFAULT_ID
                DropdownMenuItem(
                    enabled = canHandlePermission,
                    modifier = Modifier.widthIn(min = 260.dp),
                    text = {
                        Column {
                            Text(titleOf(pathItem), fontSize = 14.sp, color = if (selected) AuraVRedText else Color(0xFFEEEEEE))
                            Text(pathItem.path, fontSize = 10.5.sp, color = Color(0xFF777777), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    },
                    leadingIcon = {
                        Text(if (selected) "●" else "○", color = if (selected) AuraVRedText else Color(0xFF999999))
                    },
                    trailingIcon = if (notDefault) {
                        {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                AuraVIconButton(R.drawable.ic_edit_outlined, size = 32) {
                                    menu = false
                                    changePathOperation(GamePathOperation.RenamePath(pathItem))
                                }
                                AuraVIconButton(R.drawable.ic_delete_outlined, size = 32) {
                                    menu = false
                                    changePathOperation(GamePathOperation.DeletePath(pathItem))
                                }
                            }
                        }
                    } else null,
                    onClick = {
                        menu = false
                        if (isRefreshing) return@DropdownMenuItem //避免频繁刷新，防止currentGameInfo意外重置
                        if (pathItem.id == GamePathManager.DEFAULT_ID) {
                            GamePathManager.saveDefaultPath()
                        } else {
                            (context as? MainActivity)?.let { activity ->
                                checkStoragePermissions(
                                    activity = activity,
                                    message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                    messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                    hasPermission = {
                                        GamePathManager.saveCurrentPath(pathItem.id)
                                    }
                                )
                            }
                        }
                    }
                )
            }
            HorizontalDivider(color = AuraVBorder, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
            AuraVMenuItem(auraTr("เพิ่มที่เก็บใหม่…", "Add new storage…"), R.drawable.ic_add, enabled = canHandlePermission) {
                menu = false
                (context as? MainActivity)?.let { activity ->
                    checkStoragePermissions(
                        activity = activity,
                        message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                        messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                        hasPermission = {
                            swapToFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VersionsLayout(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    isRefreshing: Boolean,
    versions: List<Version>,
    currentVersion: Version?,
    versionCategory: VersionCategory,
    onCategoryChange: (VersionCategory) -> Unit,
    allVersionsCount: Int,
    vanillaVersionsCount: Int,
    modloaderVersionsCount: Int,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    onRefresh: () -> Unit,
    onVersionPinned: () -> Unit,
    onInstall: () -> Unit,
    storeChip: @Composable () -> Unit,
    onCleanupGameFiles: () -> Unit,
    onBack: () -> Unit,
) {
    val ctx = rememberAnimatedContext(isVisible = isVisible)

    var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
    VersionsOperation(
        versionsOperation = versionsOperation,
        updateVersionsOperation = { versionsOperation = it },
        submitError = submitError
    )

    Column(
        modifier = modifier
            .animated(ctx)
            .padding(start = 12.dp, end = 12.dp, top = 12.dp)
    ) {
        // Aura top bar: ← กลับ · เกมของฉัน · 📂 folder · type switch · ⟳ · ⋯ · + ลงเกมใหม่ (page is full screen, no sidebar)
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AuraBackPill(onBack)
            Text(auraTr("เกมของฉัน", "My games"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp))
            storeChip()
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF141418))
                    .horizontalScroll(rememberScrollState())
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                AuraVSegment(auraTr("ทั้งหมด $allVersionsCount", "All $allVersionsCount"), versionCategory == VersionCategory.ALL) { onCategoryChange(VersionCategory.ALL) }
                AuraVSegment(auraTr("เกมเปล่า $vanillaVersionsCount", "Vanilla $vanillaVersionsCount"), versionCategory == VersionCategory.VANILLA) { onCategoryChange(VersionCategory.VANILLA) }
                AuraVSegment(auraTr("ลงตัวโหลดม็อด $modloaderVersionsCount", "Modded $modloaderVersionsCount"), versionCategory == VersionCategory.MODLOADER) { onCategoryChange(VersionCategory.MODLOADER) }
            }
            Spacer(Modifier.weight(0.001f))
            AuraVIconButton(R.drawable.ic_refresh, size = 40, enabled = !isRefreshing, onClick = onRefresh)
            Box {
                var more by remember { mutableStateOf(false) }
                AuraVIconButton(R.drawable.ic_more_horiz, size = 40) { more = true }
                DropdownMenu(
                    expanded = more,
                    onDismissRequest = { more = false },
                    containerColor = AuraVMenu,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AuraVBorder)
                ) {
                    AuraVMenuItem(auraTr("ล้างไฟล์ที่ไม่ได้ใช้", "Clean unused files"), R.drawable.ic_delete_outlined) {
                        more = false
                        onCleanupGameFiles()
                    }
                }
            }
            AuraAddGameButton(onInstall)
        }

        PullToRefreshLayout(
            modifier = Modifier.fillMaxWidth().weight(1f),
            isRefreshing = false,
            enabled = !isRefreshing,
            onRefresh = onRefresh
        ) {
            when {
                isRefreshing -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    com.movtery.zalithlauncher.ui.components.AuraAreaLoader()
                }
                versions.isEmpty() -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        if (allVersionsCount == 0) auraTr("ที่เก็บนี้ยังไม่มีเกม", "No games in this storage yet") else auraTr("ไม่มีเกมในหมวดนี้", "No games in this category"),
                        color = Color(0xFF777777), fontSize = 14.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    AuraAddGameButton(onInstall)
                }
                else -> {
                    val listState = rememberLazyListState()
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .nonInteractiveScrollbar(
                                state = listState.scrollIndicatorState!!,
                                orientation = Orientation.Vertical,
                            ),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        state = listState,
                    ) {
                        items(versions, key = { it.toString() }) { version ->
                            AuraVersionCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                                version = version,
                                selected = version == currentVersion,
                                submitError = submitError,
                                onSelected = {
                                    if (version == currentVersion) return@AuraVersionCard
                                    if (!VersionsManager.saveVersion(version)) {
                                        //不允许选择无效版本
                                        versionsOperation = VersionsOperation.InvalidDelete(version)
                                    }
                                },
                                onSettingsClick = { navigateToVersions(version) },
                                onRenameClick = { versionsOperation = VersionsOperation.Rename(version) },
                                onCopyClick = { versionsOperation = VersionsOperation.Copy(version) },
                                onExportClick = { navigateToExport(version) },
                                onDeleteClick = { versionsOperation = VersionsOperation.Delete(version) },
                                onPinned = onVersionPinned
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Aura: red "+ ลงเกมใหม่" button */
@Composable
private fun AuraAddGameButton(onClick: () -> Unit) {
    Text(
        auraTr("+ ลงเกมใหม่", "+ Install new game"),
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AuraVRed)
            .clickable(onClick = onClick)
            .wrapContentHeight(Alignment.CenterVertically)
            .padding(horizontal = 16.dp)
    )
}


/**
 * 在组件顶部绘制指定像素高度的线性渐隐；高度在绘制阶段读取，随滚动只触发重绘
 */
private fun Modifier.topFade(heightPx: () -> Float): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val height = heightPx()
        if (height <= 0f) return@drawWithContent
        inset(
            left = 0f,
            top = 0f,
            right = 0f,
            bottom = (size.height - height).coerceAtLeast(0f)
        ) {
            drawRect(
                brush = TopFadeBrush,
                blendMode = BlendMode.DstOut
            )
        }
    }

/** 顶部渐隐使用的固定渐变 */
private val TopFadeBrush = Brush.verticalGradient(0f to Color.Black, 1f to Color.Transparent)
/** Aura: "← กลับ" pill, same as the settings page */
@Composable
internal fun AuraBackPill(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF16161A))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.material3.Icon(androidx.compose.ui.res.painterResource(R.drawable.ic_arrow_back), null, tint = Color.White, modifier = Modifier.size(20.dp))
        Text(auraTr("กลับ", "Back"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
