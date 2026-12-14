package com.movtery.zalithlauncher.ui.screens.content.download.addon.elements

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.movtery.zalithlauncher.ui.components.AuraCheckbox as Checkbox // Aura
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import com.movtery.zalithlauncher.ui.components.AuraRadioButton as RadioButton // Aura
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.zalithlauncher.game.download.addon.platform.Platform
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformDisplayLabel
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformFilterCode
import com.movtery.zalithlauncher.game.download.addon.platform.PlatformSortField
import org.jackhuang.hmcl.addon.AddonProjectInfo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.version.installed.VersionsManager

private val AuraRed: Color get() = auraTint(0xFFE0203F)
private val AuraBg = Color(0xFF16161A)

private enum class BarDialog { VERSION, PLATFORM, SORT, CATEGORY, LOADER }

/**
 * Aura: one-row filter bar (prototype download-addons.html) that replaces Zalith's right-hand filter panel.
 * Every Zalith filter is still here: name search (+ suggestions), game version (+ suggestions),
 * platform, sort, categories, mod loader. Chips open a small picker dialog.
 */
@Composable
fun AuraFilterBar(
    modifier: Modifier = Modifier,
    enablePlatform: Boolean = true,
    searchPlatform: Platform,
    onPlatformChange: (Platform) -> Unit,
    searchName: String,
    onSearchNameChange: (String) -> Unit,
    onSearch: () -> Unit,
    searchedMcMods: List<AddonProjectInfo>,
    searchedVersions: List<String>,
    gameVersion: String,
    onGameVersionChange: (String) -> Unit,
    sortField: PlatformSortField,
    onSortFieldChange: (PlatformSortField) -> Unit,
    allCategories: List<PlatformFilterCode>,
    categories: List<PlatformFilterCode>,
    onCategoryChanged: (List<PlatformFilterCode>) -> Unit,
    enableModLoader: Boolean,
    modloaders: List<PlatformDisplayLabel>,
    modloader: PlatformDisplayLabel?,
    onModLoaderChange: (PlatformDisplayLabel?) -> Unit,
    extraBar: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showGameTarget: Boolean = false
) {
    var dialog by remember { mutableStateOf<BarDialog?>(null) }

    Column(
        modifier = modifier.padding(start = 12.dp, end = 12.dp, top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // row 1: version / sort / category / loader stretch to fill the width
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BarChip(
                modifier = Modifier.weight(1f),
                text = "${auraTr("เวอร์ชัน", "Version")}: ${gameVersion.ifBlank { auraTr("ทั้งหมด", "All") }} ▾",
                active = gameVersion.isNotBlank()
            ) { dialog = BarDialog.VERSION }
            BarChip(modifier = Modifier.weight(1f), text = auraTr("เรียง: ${stringResource(sortField.getDisplayName())} ▾", "Sort: ${stringResource(sortField.getDisplayName())} ▾")) { dialog = BarDialog.SORT }
            BarChip(
                modifier = Modifier.weight(1f),
                text = "${auraTr("หมวด", "Category")}: ${if (categories.isNotEmpty()) auraTr("${categories.size} อัน", "${categories.size} selected") else auraTr("ทั้งหมด", "All")} ▾",
                active = categories.isNotEmpty()
            ) { dialog = BarDialog.CATEGORY }
            if (enableModLoader) BarChip(
                modifier = Modifier.weight(1f),
                text = "${auraTr("โหลดเดอร์", "Loader")}: ${modloader?.getDisplayName() ?: auraTr("ทั้งหมด", "All")} ▾",
                active = modloader != null
            ) { dialog = BarDialog.LOADER }
            extraBar?.invoke()
        }
        // row 2: search stretches, then the site picker, then the page controller
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            NameField(
                modifier = Modifier.weight(1f),
                value = searchName,
                onValueChange = onSearchNameChange,
                onSearch = onSearch,
                suggestions = searchedMcMods
            )
            if (showGameTarget) GameTargetChip()
            // one tap switches site (there are only two)
            if (enablePlatform) SiteToggle(searchPlatform) {
                val all = Platform.entries
                onPlatformChange(all[(all.indexOf(searchPlatform) + 1) % all.size])
            }
            trailing?.invoke()
        }
    }

    when (dialog) {
        null -> {}
        BarDialog.VERSION -> PickerDialog(title = auraTr("เวอร์ชันเกม", "Game version"), onClose = { dialog = null }) {
            VersionPicker(gameVersion, onGameVersionChange, onSearch, searchedVersions) { dialog = null }
        }
        BarDialog.PLATFORM -> PickerDialog(title = auraTr("แพลตฟอร์มค้นหา", "Search platform"), onClose = { dialog = null }) {
            LazyColumn(Modifier.heightIn(max = 240.dp)) {
                items(Platform.entries) { p ->
                    PickRow(selected = p == searchPlatform, multi = false, label = p.displayName) {
                        if (p != searchPlatform) onPlatformChange(p)
                        dialog = null
                    }
                }
            }
        }
        BarDialog.SORT -> PickerDialog(title = auraTr("เรียงตาม", "Sort by"), onClose = { dialog = null }) {
            LazyColumn(Modifier.heightIn(max = 240.dp)) {
                items(PlatformSortField.entries) { f ->
                    PickRow(selected = f == sortField, multi = false, label = stringResource(f.getDisplayName())) {
                        if (f != sortField) onSortFieldChange(f)
                        dialog = null
                    }
                }
            }
        }
        BarDialog.CATEGORY -> PickerDialog(
            title = auraTr("หมวดหมู่ (เลือกได้หลายอัน)", "Categories (pick several)"),
            onClose = { dialog = null },
            secondary = auraTr("ล้าง", "Clear") to { if (categories.isNotEmpty()) onCategoryChanged(emptyList()) }
        ) {
            LazyColumn(Modifier.heightIn(max = 240.dp)) {
                items(allCategories) { c ->
                    val on = categories.contains(c)
                    PickRow(selected = on, multi = true, label = stringResource(c.getDisplayName())) {
                        onCategoryChanged(if (on) categories - c else categories + c)
                    }
                }
            }
        }
        BarDialog.LOADER -> PickerDialog(
            title = auraTr("โหลดเดอร์", "Loader"),
            onClose = { dialog = null },
            secondary = auraTr("ล้าง", "Clear") to { onModLoaderChange(null); dialog = null }
        ) {
            LazyColumn(Modifier.heightIn(max = 240.dp)) {
                items(modloaders) { m ->
                    PickRow(selected = m == modloader, multi = false, label = m.getDisplayName()) {
                        if (m != modloader) onModLoaderChange(m)
                        dialog = null
                    }
                }
            }
        }
    }
}

/** Aura: เลือกเกมที่จะลงของให้ (ใช้เป็นเกมปัจจุบันของแอปด้วย) */
@Composable
private fun GameTargetChip() {
    val versions by rememberValidVersions()
    val current by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    var open by remember { mutableStateOf(false) }
    BarChip(
        text = "${auraTr("ลงในเกม", "Install to game")}: ${current?.getVersionName() ?: auraTr("ยังไม่มีเกม", "No game yet")} ▾",
        active = current != null
    ) { open = true }
    if (open) PickerDialog(title = auraTr("ลงในเกม", "Install to game"), onClose = { open = false }) {
        Text(auraTr("แตะเกมที่จะลงม็อด", "Tap the game to install the mod into"), color = Color(0xFFA8A8B2), fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
        if (versions.isEmpty()) {
            Text(auraTr("ยังไม่มีเกมในเครื่อง ไปลงเกมที่หมวด \"เกม\" ก่อนนะ", "No games on this device. Install one in the \"Game\" category first"), color = Color(0xFFA8A8B2), fontSize = 13.sp)
        }
        LazyColumn(Modifier.heightIn(max = 240.dp)) {
            items(versions) { v ->
                PickRow(selected = v == current, multi = false, label = v.getVersionName()) {
                    if (v != current) VersionsManager.saveCurrentVersion(v.getVersionName())
                    open = false
                }
            }
        }
    }
}

@Composable
private fun SiteToggle(platform: Platform, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(shape)
            .background(Color(0xFF17171B))
            .border(1.dp, Color(0xFF2A2A30), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(auraTr("เว็บ", "Web"), color = Color(0xFF8E8E98), fontSize = 11.sp)
        Text(platform.displayName, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text("⇄", color = auraTint(0xFFFF6B80), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AuraBarButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(AuraRed)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun BarChip(modifier: Modifier = Modifier, text: String, active: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(15.dp)
    Box(
        modifier = modifier
            .height(30.dp)
            .clip(shape)
            .background(if (active) auraTint(0x14FF2D4A) else Color.Transparent)
            .border(1.dp, if (active) auraTint(0x66FF2D4A) else Color(0x1CFFFFFF), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (active) Color.White else Color(0xFFA8A8B2),
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun NameField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    suggestions: List<AddonProjectInfo>,
    hint: String = auraTr("ค้นหา", "Search"),
    width: androidx.compose.ui.unit.Dp = 120.dp
) {
    var focused by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            modifier = Modifier
                .then(if (modifier == Modifier) Modifier.width(width) else Modifier.fillMaxWidth())
                .height(30.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0x0DFFFFFF))
                .border(1.dp, Color(0x12FFFFFF), RoundedCornerShape(15.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            androidx.compose.material3.Icon(
                painter = androidx.compose.ui.res.painterResource(com.movtery.zalithlauncher.R.drawable.ic_search),
                contentDescription = null,
                tint = Color(0xFF8E8E98),
                modifier = Modifier.size(14.dp)
            )
            BasicTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = Color(0xFFF2F2F4), fontSize = 12.sp),
                cursorBrush = SolidColor(auraTint(0xFFFF2D4A)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(hint, color = Color(0xFF8E8E98), fontSize = 12.sp)
                    inner()
                }
            )
        }
        DropdownMenu(
            expanded = focused && suggestions.isNotEmpty(),
            onDismissRequest = {}
        ) {
            suggestions.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(item.mainName(), fontSize = 12.sp)
                            if (item.subName().isNotBlank()) Text(item.subName(), fontSize = 10.sp, color = Color(0xFF8E8E98))
                        }
                    },
                    onClick = {
                        onValueChange(item.subName().ifEmpty { item.abbrName() })
                        onSearch()
                    }
                )
            }
        }
    }
}

@Composable
private fun VersionPicker(
    gameVersion: String,
    onGameVersionChange: (String) -> Unit,
    onSearch: () -> Unit,
    suggestions: List<String>,
    close: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x0DFFFFFF))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                modifier = Modifier.fillMaxWidth(),
                value = gameVersion,
                onValueChange = onGameVersionChange,
                singleLine = true,
                textStyle = TextStyle(color = Color(0xFFF2F2F4), fontSize = 14.sp),
                cursorBrush = SolidColor(auraTint(0xFFFF2D4A)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(); close() }),
                decorationBox = { inner ->
                    if (gameVersion.isEmpty()) Text(auraTr("เช่น 1.21.1", "e.g. 1.21.1"), color = Color(0xFF8E8E98), fontSize = 14.sp)
                    inner()
                }
            )
        }
        LazyColumn(Modifier.heightIn(max = 180.dp).padding(top = 6.dp)) {
            items(suggestions) { v ->
                PickRow(selected = v == gameVersion, multi = false, label = v) {
                    onGameVersionChange(v)
                    onSearch()
                    close()
                }
            }
        }
    }
}

@Composable
private fun PickRow(selected: Boolean, multi: Boolean, label: String, onClick: () -> Unit) {
    val rowShape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(rowShape)
            .background(if (selected && !multi) auraTint(0xFF2A1016) else Color.Transparent)
            .border(1.dp, if (selected && !multi) auraTint(0xFFFF2D4A) else Color.Transparent, rowShape)
            .clickable(onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (multi) {
            Checkbox(
                checked = selected, onCheckedChange = null,
                colors = CheckboxDefaults.colors(checkedColor = auraTint(0xFFFF2D4A), uncheckedColor = Color(0xFF5A5A64))
            )
        } else {
            AuraPill(selected)
        }
        Text(label, color = Color(0xFFF2F2F4), fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun PickerDialog(
    title: String,
    onClose: () -> Unit,
    secondary: Pair<String, () -> Unit>? = null,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth(0.55f)
                .clip(RoundedCornerShape(16.dp))
                .background(AuraBg)
                .border(1.dp, Color(0x1CFFFFFF), RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
            content()
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                secondary?.let { (t, f) ->
                    DialogBtn(t, primary = false, onClick = f)
                }
                DialogBtn(if (secondary == null) auraTr("ปิด", "Close") else auraTr("ตกลง", "OK"), primary = secondary != null, onClick = onClose)
            }
        }
    }
}

@Composable
private fun DialogBtn(text: String, primary: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (primary) AuraRed else Color(0x10FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (primary) Color.White else Color(0xFFD8D8DE), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Aura: 一行可横向滚动的筛选条容器 */
@Composable
fun AuraBarRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content
    )
}

/** Aura: 单行文本搜索框（无联想） */
@Composable
fun AuraSearchField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String = auraTr("ค้นหา", "Search"),
    width: androidx.compose.ui.unit.Dp = 190.dp,
    onSearch: () -> Unit = {}
) {
    NameField(modifier = modifier, value = value, onValueChange = onValueChange, onSearch = onSearch, suggestions = emptyList(), hint = hint, width = width)
}

/** Aura: 单选芯片，点击弹出选择窗口 */
@Composable
fun <T> AuraSingleChip(
    modifier: Modifier = Modifier,
    title: String,
    current: String,
    items: List<T>,
    selected: T,
    active: Boolean = false,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    BarChip(modifier = modifier, text = "$current ▾", active = active) { open = true }
    if (open) PickerDialog(title = title, onClose = { open = false }) {
        LazyColumn(Modifier.heightIn(max = 240.dp)) {
            items(items) { item ->
                PickRow(selected = item == selected, multi = false, label = label(item)) {
                    if (item != selected) onSelect(item)
                    open = false
                }
            }
        }
    }
}

/** Aura: 多选芯片，点击弹出选择窗口 */
@Composable
fun <T> AuraMultiChip(
    modifier: Modifier = Modifier,
    title: String,
    current: String,
    items: List<T>,
    selected: List<T>,
    label: @Composable (T) -> String,
    onChange: (List<T>) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    BarChip(modifier = modifier, text = "$current ▾", active = selected.isNotEmpty()) { open = true }
    if (open) PickerDialog(
        title = title,
        onClose = { open = false },
        secondary = auraTr("ล้าง", "Clear") to { if (selected.isNotEmpty()) onChange(emptyList()) }
    ) {
        LazyColumn(Modifier.heightIn(max = 240.dp)) {
            items(items) { item ->
                val on = selected.contains(item)
                PickRow(selected = on, multi = true, label = label(item)) {
                    onChange(if (on) selected - item else selected + item)
                }
            }
        }
    }
}

/** Aura: เม็ดยาแทนวงกลมเลือกแบบเก่า */
@Composable
private fun AuraPill(on: Boolean) {
    Box(
        modifier = Modifier
            .size(width = 30.dp, height = 18.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (on) auraTint(0xFFFF2D4A) else Color(0xFF2C2C34)),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(Modifier.padding(2.dp).size(14.dp).clip(RoundedCornerShape(7.dp)).background(Color.White))
    }
}
