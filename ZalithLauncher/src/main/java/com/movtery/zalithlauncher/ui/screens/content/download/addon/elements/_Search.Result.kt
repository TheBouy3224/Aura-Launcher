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

package com.movtery.zalithlauncher.ui.screens.content.download.addon.elements

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.coroutine.TaskSystem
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.download.addon.AuraInstallRecord
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformClasses
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformFilterCode
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSearchData
import com.movtery.zalithlauncher.game.download.addon.utils.getMcmodTitle
import com.movtery.zalithlauncher.game.version.mod.InstalledMod
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.ui.components.MarqueeText
import com.movtery.zalithlauncher.ui.components.PullToRefreshLayout
import com.movtery.zalithlauncher.ui.components.ScalingIconButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.components.SmallOutlinedEditField
import com.movtery.zalithlauncher.ui.components.marquee
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import com.movtery.zalithlauncher.utils.animation.getAnimateTween
import com.movtery.zalithlauncher.utils.formatNumberByLocale
import com.movtery.zalithlauncher.utils.string.isEmptyOrBlank
import org.jackhuang.hmcl.addon.AddonProjectInfo

sealed interface SearchAddonState {
    data object Searching: SearchAddonState
    data class Success(val page: AddonPage): SearchAddonState
    data class Error(val message: AndroidStringText): SearchAddonState
}

/**
 * 资源搜索结果展示列表
 * @param swapToDownload 跳转到下载详情页
 * @param installedInfo 查询项目本地是否已安装，键为平台与平台项目ID
 * @param onQuickDownload 快捷下载，null 时不展示快捷下载入口
 * @param onNavigatePage 导航到指定页面
 */
@Composable
fun ResultListLayout(
    modifier: Modifier = Modifier,
    classes: PlatformClasses,
    searchState: SearchAddonState,
    controllerHeight: Dp = 54.dp,
    controllerMinScale: Float = 0.9f,
    controllerMinAlpha: Float = 0.8f,
    onReload: () -> Unit = {},
    onPreviousPage: (pageNumber: Int) -> Unit,
    onNextPage: (pageNumber: Int, isLastPage: Boolean) -> Unit,
    onNavigatePage: (Int) -> Unit,
    swapToDownload: (Platform, projectId: String, iconUrl: String?) -> Unit = { _, _, _ -> },
    installedInfo: ((Platform, projectId: String) -> InstalledMod?)? = null,
    onQuickDownload: ((PlatformSearchData) -> Unit)? = null,
    showController: Boolean = true,
) {
    PullToRefreshLayout(
        modifier = modifier,
        isRefreshing = false,
        enabled = searchState !is SearchAddonState.Searching,
        onRefresh = onReload
    ) {
        when (searchState) {
            is SearchAddonState.Searching -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(all = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    com.movtery.zalithlauncher.ui.components.AuraRunBar(Modifier.width(168.dp))
                }
            }
            is SearchAddonState.Success -> {
                val page = searchState.page

                val listState = rememberLazyGridState()
                val maxCollapsePx = with(LocalDensity.current) { controllerHeight.toPx() }

                //计算缩放比例，滑动偏移限制在0 ~ maxCollapsePx之间
                val fraction by remember {
                    derivedStateOf {
                        val index = listState.firstVisibleItemIndex
                        val offset = listState.firstVisibleItemScrollOffset.toFloat()

                        when {
                            index > 0 -> 1f
                            else -> (offset.coerceIn(0f, maxCollapsePx) / maxCollapsePx)
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    ResultList(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = if (showController) 60.dp else 6.dp, bottom = 6.dp),
                        classes = classes,
                        data = page.data,
                        swapToDownload = swapToDownload,
                        installedInfo = installedInfo,
                        onQuickDownload = onQuickDownload,
                        // Aura: big page buttons at the end of the list (the top bar has the small pager)
                        footer = if (!showController && page.totalPage > 1) {
                            {
                                AuraPageFooter(
                                    page = page,
                                    onPrev = { onPreviousPage(page.pageNumber) },
                                    onNext = { onNextPage(page.pageNumber, page.isLastPage) }
                                )
                            }
                        } else null,
                    )

                    val targetScale = 1f - (1f - controllerMinScale) * fraction
                    val animatedScale by animateFloatAsState(targetScale)
                    val targetAlpha = 1f - (1f - controllerMinAlpha) * fraction
                    val animatedAlpha by animateFloatAsState(targetAlpha)

                    if (showController) Row(
                        modifier = Modifier
                            .height(controllerHeight)
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 6.dp)
                            .graphicsLayer {
                                alpha = animatedAlpha
                                scaleX = animatedScale
                                scaleY = animatedScale
                                transformOrigin = TransformOrigin(1f, 0f)
                            }
                    ) {
                        PageController(
                            modifier = Modifier.padding(end = 6.dp),
                            page = page,
                            onPreviousPage = {
                                onPreviousPage(page.pageNumber)
                            },
                            onNextPage = {
                                onNextPage(page.pageNumber, page.isLastPage)
                            },
                            onNavigatePage = onNavigatePage,
                        )
                    }
                }
            }
            is SearchAddonState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(all = 12.dp)
                ) {
                    ScalingLabel(
                        modifier = Modifier.align(Alignment.Center),
                        text = {
                            AndroidStringText(
                                text = androidText(
                                    R.string.download_addon_failed_to_get_result,
                                    searchState.message
                                )
                            )
                        },
                        onClick = onReload
                    )
                }
            }
        }
    }
}

@Composable
fun PageController(
    modifier: Modifier = Modifier,
    page: AddonPage,
    shape: Shape = androidx.compose.foundation.shape.RoundedCornerShape(15.dp),
    influencedByBackground: Boolean = true,
    color: Color = cardColor(influencedByBackground),
    contentColor: Color = onCardColor(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onNavigatePage: (Int) -> Unit
) {
    var editPageNumber by remember {
        mutableStateOf(false)
    }

    @Composable
    fun PageNumber(modifier: Modifier = Modifier) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.CenterStart
        ) {
            AnimatedVisibility(
                visible = editPageNumber,
                enter = expandHorizontally() + fadeIn(),
                exit = shrinkHorizontally() + fadeOut(),
            ) {
                var number by remember { mutableIntStateOf(page.pageNumber) }
                var numberText by remember { mutableStateOf("${page.pageNumber}") }
                //编辑页码
                SmallOutlinedEditField(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 2.dp)
                        .padding(start = 2.dp, end = 8.dp)
                        .width(72.dp),
                    value = numberText,
                    onValueChange = onValueChange@ { value ->
                        if (page.totalPage <= 0) return@onValueChange
                        val number0 = if (value.isEmptyOrBlank()) {
                            1 //为了编辑体验，留空时视为1
                        } else {
                            value.toIntOrNull() ?: return@onValueChange
                        }
                        number = number0.coerceIn(1, page.totalPage)
                        numberText = if (value.isEmptyOrBlank()) value else number.toString()
                    },
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (number != page.pageNumber) {
                                onNavigatePage(number)
                            }
                            editPageNumber = false
                        }
                    ),
                    singleLine = true
                )
            }

            //页码
            AnimatedVisibility(
                visible = !editPageNumber,
                enter = expandHorizontally() + fadeIn(),
                exit = shrinkHorizontally() + fadeOut(),
            ) {
                Text(
                    modifier = Modifier.padding(start = 12.dp),
                    text = "${page.pageNumber} ",
                    fontSize = 12.sp,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier
                .backgroundGlass(blur, color, influencedByBackground)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clickable(enabled = !editPageNumber && page.totalPage > 0) {
                        editPageNumber = true
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                PageNumber(
                    modifier = Modifier.fillMaxHeight()
                )

                Text(
                    modifier = Modifier.padding(end = 8.dp),
                    text = "/ ${page.totalPage}",
                    fontSize = 12.sp,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            IconButton(
                modifier = Modifier.size(28.dp),
                enabled = page.pageNumber > 1, //不是第一页
                onClick = {
                    onPreviousPage()
                    editPageNumber = false
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left_rounded),
                    contentDescription = stringResource(R.string.download_addon_result_previous_page)
                )
            }

            IconButton(
                modifier = Modifier.size(28.dp),
                enabled = !page.isLastPage, //不是最后一页
                onClick = {
                    onNextPage()
                    editPageNumber = false
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right_rounded),
                    contentDescription = stringResource(R.string.download_addon_result_next_page)
                )
            }
        }
    }
}

@Composable
private fun ResultList(
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(),
    classes: PlatformClasses,
    data: List<Pair<PlatformSearchData, AddonProjectInfo?>>,
    swapToDownload: (Platform, projectId: String, iconUrl: String?) -> Unit = { _, _, _ -> },
    installedInfo: ((Platform, projectId: String) -> InstalledMod?)? = null,
    onQuickDownload: ((PlatformSearchData) -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val context = LocalContext.current
    val currentGame by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    //Aura: การ์ด 3 คอลัมน์ (ต้นแบบ mods-grid.html)
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(3),
        state = state,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(data) { (item, mcmod) ->
            val platform = remember(item) { item.platform() }
            val title = remember(item) { item.platformTitle() }
            val description = remember(item) { item.platformDescription() }
            val iconUrl = remember(item) { item.platformIconUrl() }
            val authors = remember(item) { item.platformAuthors() }
            val downloads = remember(item) { item.platformDownloadCount() }
            val modloaders = remember(item) { item.platformModLoaders() }
            val categories = remember(item, classes) { item.platformCategories(classes) }

            val isInstalled = installedInfo?.invoke(platform, item.platformId()) != null
            authors?.firstOrNull()?.let { auraAuthorCache[item.platformId()] = it }
            // only mods depend on the game's loader; packs/shaders/worlds always stay downloadable
            val problem = if (classes == PlatformClasses.MOD) {
                auraModLoaderProblem(platform, modloaders.orEmpty().map { it.getDisplayName() }, currentGame)
            } else null

            AuraAddonCard(
                problem = problem,
                title = mcmod.getMcmodTitle(title, context),
                description = description,
                iconUrl = iconUrl,
                authors = authors,
                downloads = downloads,
                modloaders = modloaders,
                categories = categories?.sortedWith { o1, o2 -> o1.index() - o2.index() },
                projectId = item.platformId(),
                isInstalled = isInstalled,
                onQuickDownload = if (onQuickDownload != null && classes != PlatformClasses.MOD_PACK) {
                    { onQuickDownload(item) }
                } else null,
                onClick = {
                    swapToDownload(platform, item.platformId(), iconUrl)
                }
            )
        }
        footer?.let { f -> item(span = { GridItemSpan(maxLineSpan) }) { f() } }
    }
}

/** Aura: big "‹ หน้าก่อน / หน้าถัดไป ›" buttons under the last card */
@Composable
private fun AuraPageFooter(page: AddonPage, onPrev: () -> Unit, onNext: () -> Unit) {
    val hasPrev = page.pageNumber > 1
    val hasNext = !page.isLastPage
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AuraBigButton(Modifier.weight(0.3f), auraTr("‹ หน้าก่อน", "‹ Previous"), red = false, enabled = hasPrev, onClick = onPrev)
        Text(auraTr("หน้า ${page.pageNumber} / ${page.totalPage}", "Page ${page.pageNumber} / ${page.totalPage}"), color = Color(0xFF8E8E98), fontSize = 12.sp, maxLines = 1)
        AuraBigButton(Modifier.weight(0.7f), auraTr("หน้าถัดไป ›", "Next ›"), red = true, enabled = hasNext, onClick = onNext)
    }
}

@Composable
private fun AuraBigButton(modifier: Modifier, text: String, red: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(52.dp)
            .alpha(if (enabled) 1f else 0.3f)
            .clip(RoundedCornerShape(14.dp))
            .background(if (red) auraTint(0xFFE0243F) else Color(0xFF17171B))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (red) Color.White else Color(0xFFDDDDDD), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** Aura: top pager with big arrow buttons (prototype mod-paging-v3.html) */
@Composable
fun AuraPager(page: AddonPage, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF141418))
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AuraArrow("‹", enabled = page.pageNumber > 1, onClick = onPrev)
        Text(
            "${page.pageNumber} / ${page.totalPage}",
            modifier = Modifier.padding(horizontal = 8.dp),
            color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1
        )
        AuraArrow("›", enabled = !page.isLastPage, onClick = onNext)
    }
}

@Composable
private fun AuraArrow(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(44.dp)
            .alpha(if (enabled) 1f else 0.3f)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF26262C))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AuraAddonCard(
    problem: String?,
    title: String,
    description: String,
    iconUrl: String?,
    authors: List<String>?,
    downloads: Long,
    modloaders: List<PlatformDisplayLabel>?,
    categories: List<PlatformFilterCode>?,
    projectId: String,
    isInstalled: Boolean,
    onQuickDownload: (() -> Unit)?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()
    val task = tasks.firstOrNull { it.id.contains("/$projectId/") }
    val current by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    // recorded only after a successful install, and kept across app restarts
    val installed = isInstalled || AuraInstallRecord.isInstalled(projectId, current?.getGameDir())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF111114))
            .border(1.dp, Color(0x14FFFFFF), shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AddonIcon(
                modifier = Modifier.clip(RoundedCornerShape(10.dp)),
                size = 48.dp,
                iconUrl = iconUrl
            )
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = listOfNotNull(authors?.firstOrNull(), "⬇ " + formatNumberByLocale(context, downloads)).joinToString(" · "),
                    color = Color(0xFF8E8E98), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = description,
            color = Color(0xFFB4B4BC), fontSize = 12.sp, lineHeight = 16.sp,
            minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
        AuraTagRow(
            modifier = Modifier.fillMaxWidth().height(26.dp),
            tags = modloaders.orEmpty().map { it.getDisplayName() to true } +
                categories.orEmpty().map { stringResource(it.getDisplayName()) to false }
        )
        // ปุ่มใหญ่เต็มกว้าง: ดาวน์โหลดตรงๆ ไม่ต้องเข้าไปดูรายละเอียด
        val btnShape = RoundedCornerShape(10.dp)
        val blocked = problem != null && task == null && !installed
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(btnShape)
                .background(if (task == null && !installed && !blocked) auraTint(0xFFE5303A) else Color(0xFF1C1C21))
                .clickable(enabled = task == null && !installed && !blocked) { (onQuickDownload ?: onClick)() },
            contentAlignment = Alignment.Center
        ) {
            if (blocked) {
                Text(auraTr("ใช้กับเกมนี้ไม่ได้", "Cannot be used with this game"), color = Color(0xFF8A8A92), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            } else if (task != null) {
                val p by task.progress.collectAsStateWithLifecycle()
                if (p >= 0f) Box(
                    Modifier.align(Alignment.CenterStart).fillMaxHeight().fillMaxWidth(p.coerceIn(0f, 1f)).background(auraTint(0xFF7A1A20))
                )
                Text(if (p >= 0f) auraTr("กำลังโหลด ${(p * 100).toInt()}%", "Downloading ${(p * 100).toInt()}%") else auraTr("กำลังเตรียม…", "Preparing…"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            } else if (installed) {
                Text(auraTr("✓ ลงแล้ว", "✓ Installed"), color = Color(0xFF4ADE80), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Text(if (onQuickDownload != null) auraTr("ดาวน์โหลด", "Download") else auraTr("ดูรายละเอียด", "View details"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (blocked) Text(
            problem!!, modifier = Modifier.fillMaxWidth().padding(top = 0.dp),
            color = auraTint(0xFFFF6B80), fontSize = 10.5.sp, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Aura: tags in one line; whatever does not fit becomes a grey "+N" tag instead of being cut in half. */
@Composable
internal fun AuraTagRow(modifier: Modifier, tags: List<Pair<String, Boolean>>) {
    SubcomposeLayout(modifier.clipToBounds()) { c ->
        val gap = 4.dp.roundToPx()
        val loose = c.copy(minWidth = 0, minHeight = 0)
        val placeables = subcompose("tags") { tags.forEach { (t, red) -> AuraTag(t, red) } }.map { it.measure(loose) }
        fun widthOf(n: Int) = placeables.take(n).sumOf { it.width } + gap * (n - 1).coerceAtLeast(0)
        var shown = placeables.size
        var more: androidx.compose.ui.layout.Placeable? = null
        if (widthOf(shown) > c.maxWidth) {
            // reserve room for the "+N" tag, sized for the worst case
            val moreW = subcompose("probe") { AuraTag("+${placeables.size}", false) }.first().measure(loose).width
            while (shown > 0 && widthOf(shown) + gap + moreW > c.maxWidth) shown--
            more = subcompose("more") { AuraTag("+${placeables.size - shown}", false) }.first().measure(loose)
        }
        val h = (placeables.maxOfOrNull { it.height } ?: 0).coerceIn(c.minHeight, c.maxHeight)
        layout(c.maxWidth, h) {
            var x = 0
            placeables.take(shown).forEach { it.placeRelative(x, (h - it.height) / 2); x += it.width + gap }
            more?.let { it.placeRelative(x, (h - it.height) / 2) }
        }
    }
}

@Composable
private fun AuraTag(text: String, red: Boolean) {
    Text(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (red) auraTint(0x26E5303A) else Color(0x14FFFFFF))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        text = text,
        color = if (red) auraTint(0xFFFF6B73) else Color(0xFFA0A0A8),
        fontSize = 10.sp,
        maxLines = 1
    )
}

@Composable
fun ResultProjectLayout(
    modifier: Modifier = Modifier,
    platform: Platform,
    title: String,
    description: String,
    classes: PlatformClasses? = null,
    iconUrl: String? = null,
    authors: List<String>? = null,
    downloads: Long = 0L,
    modloaders: List<PlatformDisplayLabel>? = null,
    categories: List<PlatformFilterCode>? = null,
    followsCount: Long? = null,
    isInstalled: Boolean = false,
//    isFavorite: Boolean = false,
//    onFavoriteClick: (() -> Unit)? = null,
    onQuickDownload: (() -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.large,
    influencedByBackground: Boolean = true,
    color: Color = cardColor(influencedByBackground),
    contentColor: Color = onCardColor(),
    blur: Int = LauncherSettings.backgroundBlur.state,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val scale = remember { Animatable(initialValue = 0.95f) }
    LaunchedEffect(Unit) {
        scale.animateTo(targetValue = 1f, animationSpec = getAnimateTween())
    }

    Surface(
        modifier = modifier.graphicsLayer(scaleY = scale.value, scaleX = scale.value),
        shape = shape,
        color = color,
        contentColor = contentColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .backgroundGlass(blur, color, influencedByBackground)
                .padding(all = 8.dp)
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.align(Alignment.CenterVertically),
            ) {
                AddonIcon(
                    modifier = Modifier.clip(shape = RoundedCornerShape(10.dp)),
                    size = 72.dp,
                    iconUrl = iconUrl
                )
                if (isInstalled) {
                    InstalledModBadge(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(all = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ProjectTitleHead(
                    platform = platform,
                    title = title,
                    classes = classes,
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .alpha(0.7f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 作者
                            authors?.let {
                                Row(
                                    modifier = Modifier.weight(1f, fill = false),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        modifier = Modifier.size(14.dp),
                                        painter = painterResource(R.drawable.ic_person_filled),
                                        contentDescription = null
                                    )
                                    MarqueeText(
                                        text = it.joinToString(", "),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }

                            // 下载量
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    modifier = Modifier.size(14.dp),
                                    painter = painterResource(R.drawable.ic_download_2_filled),
                                    contentDescription = null
                                )
                                Text(
                                    text = formatNumberByLocale(context, downloads),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }

                            // 收藏数量（Modrinth）
                            followsCount?.let {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        modifier = Modifier.size(14.dp),
                                        painter = painterResource(R.drawable.ic_star_filled),
                                        contentDescription = null
                                    )
                                    Text(
                                        text = formatNumberByLocale(context, it),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        //描述
                        Text(
                            text = description,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            //标签栏
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .marquee()
                                    .alpha(0.7f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                modloaders?.let {
                                    it.forEach { modloader ->
                                        Text(
                                            text = modloader.getDisplayName(),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                categories?.let {
                                    it.forEach { category ->
                                        Text(
                                            text = stringResource(category.getDisplayName()),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }

//                            onFavoriteClick?.let { onFavorite ->
//                                FavoriteToggleLabel(
//                                    isFavorite = isFavorite,
//                                    onClick = onFavorite
//                                )
//                            }
                        }
                    }

                    onQuickDownload?.let { handler ->
                        ScalingIconButton(
                            modifier = Modifier
                                .align(Alignment.Bottom)
                                .padding(bottom = 2.dp),
                            onClick = handler,
                            size = 32.dp
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                painter = painterResource(R.drawable.ic_download),
                                contentDescription = stringResource(R.string.download_addon_quick_download)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectTitleHead(
    modifier: Modifier = Modifier,
    platform: Platform,
    title: String,
    classes: PlatformClasses? = null,
) {
    //标题栏、作者栏、平台标签
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        //标题栏
        MarqueeText(
            modifier = Modifier.weight(1f),
            text = title,
            style = MaterialTheme.typography.titleSmall,
        )
        //资源的类别
        if (classes != null) {
            ClassesIdentifier(classes = classes)
        }
        //平台标签
        PlatformIdentifier(platform = platform)
    }
}