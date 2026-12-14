package com.movtery.zalithlauncher.ui.screens.content.elements

import com.movtery.zalithlauncher.utils.auraTr
import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.ui.androidText
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.string.getMessageOrToString
import com.movtery.zalithlauncher.viewmodel.ErrorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

// Aura: black/red version list (prototype aura-mockup/1-ใช้จริงแล้ว/version-picker-v2.html)
internal val AuraVRed: Color get() = auraTint(0xFFE0203F)
internal val AuraVRedSoft: Color get() = auraTint(0xFF2A0F16)
internal val AuraVRedText: Color get() = auraTint(0xFFFF8A9B)
internal val AuraVCard = Color(0xFF131317)
internal val AuraVCardOn: Color get() = auraTint(0xFF1A0D11)
internal val AuraVChip = Color(0xFF1D1D22)
internal val AuraVMuted = Color(0xFF9A9AA2)
internal val AuraVBorder = Color(0xFF2A2A30)
internal val AuraVMenu = Color(0xFF17171B)

/** Aura: one rounded tag ("1.21.11", "Fabric 0.20.1", "ม็อด 12 ตัว") */
@Composable
internal fun AuraVTag(text: String, bg: Color = AuraVChip, fg: Color = Color(0xFFAAAAAA)) {
    Text(
        text = text,
        color = fg,
        fontSize = 11.sp,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 2.dp)
    )
}

/** Aura: square icon button used on the cards and the top bar */
@Composable
internal fun AuraVIconButton(
    icon: Int,
    size: Int = 44,
    enabled: Boolean = true,
    rotate: Float = 0f,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .alpha(if (enabled) 1f else 0.3f)
            .clip(RoundedCornerShape(12.dp))
            .background(AuraVChip)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color(0xFFCCCCCC),
            modifier = Modifier.size(20.dp).rotate(rotate)
        )
    }
}

/** Aura: dark menu row */
@Composable
internal fun AuraVMenuItem(
    text: String,
    icon: Int? = null,
    red: Boolean = false,
    enabled: Boolean = true,
    trailing: String? = null,
    onClick: () -> Unit
) {
    val color = if (red) Color(0xFFFF6B80) else Color(0xFFEEEEEE) // delete stays red in every theme
    DropdownMenuItem(
        enabled = enabled,
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text, fontSize = 14.sp)
                if (trailing != null) {
                    Spacer(Modifier.width(10.dp))
                    Text(trailing, fontSize = 11.sp, color = Color(0xFF777777))
                }
            }
        },
        leadingIcon = icon?.let {
            { Icon(painterResource(it), null, modifier = Modifier.size(18.dp)) }
        },
        colors = MenuDefaults.itemColors(
            textColor = color,
            leadingIconColor = color,
            disabledTextColor = color.copy(alpha = 0.35f),
            disabledLeadingIconColor = color.copy(alpha = 0.35f),
        ),
        onClick = onClick
    )
}

/** Aura: number of mod files in the game's mods folder (null while counting) */
@Composable
internal fun rememberModCount(version: Version): Int? {
    val count by produceState<Int?>(null, version) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                File(version.getGameDir(), "mods").listFiles()
                    ?.count { it.isFile && it.name.endsWith(".jar", ignoreCase = true) } ?: 0
            }.getOrDefault(0)
        }
    }
    return count
}

/**
 * Aura: one game in the version list. Tap anywhere to select; ⚙ opens game settings; ••• opens the menu.
 */
@Composable
fun AuraVersionCard(
    version: Version,
    selected: Boolean,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    modifier: Modifier = Modifier,
    onSelected: () -> Unit,
    onSettingsClick: () -> Unit,
    onRenameClick: () -> Unit,
    onCopyClick: () -> Unit,
    onExportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPinned: () -> Unit,
) {
    val isValid = remember(version) { version.isValid() }
    val info = remember(version) { version.getVersionInfo() }
    val summary = remember(version) {
        if (isValid && version.isSummaryValid()) version.getVersionSummary() else null
    }
    val modCount = if (isValid) rememberModCount(version) else null
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(if (selected) AuraVCardOn else AuraVCard)
            .border(2.dp, if (selected) AuraVRed else Color.Transparent, shape)
            .clickable { if (!selected) onSelected() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AuraVChip)
                .alpha(if (isValid) 1f else 0.4f),
            contentAlignment = Alignment.Center
        ) {
            VersionIconImage(version = version, modifier = Modifier.size(40.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (version.pinnedState) {
                    Icon(
                        painterResource(R.drawable.ic_pinned_filled), null,
                        tint = AuraVRedText,
                        modifier = Modifier.size(14.dp).rotate(45f)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = version.getVersionName(),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        auraTr("กำลังเล่น", "Playing"),
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AuraVRed)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            if (summary != null) {
                Text(
                    summary,
                    color = AuraVMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Row(
                modifier = Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (!isValid) {
                    AuraVTag(auraTr("⚠ เกมนี้เสีย ใช้ไม่ได้", "⚠ This game is broken and cannot be used"), bg = auraTint(0xFF3A1018), fg = auraTint(0xFFFF6B80))
                } else {
                    info?.let { AuraVTag(it.minecraftVersion) }
                    info?.loaderInfos?.forEach { l ->
                        AuraVTag("${l.loader.displayName} ${l.version}", bg = AuraVRedSoft, fg = AuraVRedText)
                    }
                    if (info?.loaderInfos?.isNotEmpty() == true || (modCount ?: 0) > 0) {
                        when (modCount) {
                            null -> {}
                            0 -> AuraVTag(auraTr("ไม่มีม็อด", "No mods"))
                            else -> AuraVTag(auraTr("ม็อด $modCount ตัว", "$modCount mod${if (modCount == 1) "" else "s"}"), bg = Color(0xFF122A1C), fg = Color(0xFF5FE09A))
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AuraVIconButton(R.drawable.ic_settings_filled, enabled = isValid, onClick = onSettingsClick)

            Box {
                var menu by remember { mutableStateOf(false) }
                AuraVIconButton(R.drawable.ic_more_horiz) { menu = true }
                DropdownMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                    containerColor = AuraVMenu,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AuraVBorder)
                ) {
                    AuraVMenuItem(
                        text = if (version.pinnedState) auraTr("เลิกปักหมุด", "Unpin") else auraTr("ปักหมุดไว้บนสุด", "Pin to top"),
                        icon = R.drawable.ic_pinned_outlined,
                        enabled = isValid
                    ) {
                        menu = false
                        runCatching {
                            version.setPinnedAndSave(!version.pinnedState)
                        }.onFailure { e ->
                            Logger.error("AuraVersionCard", "Failed to save version config!", e)
                            submitError(
                                ErrorViewModel.ThrowableMessage(
                                    title = androidText(R.string.versions_config_failed_to_save),
                                    message = androidText(e.getMessageOrToString())
                                )
                            )
                        }.onSuccess { onPinned() }
                    }
                    // "add card to home" removed: the Aura home screen has no card grid
                    AuraVMenuItem(auraTr("เปลี่ยนชื่อ", "Rename"), R.drawable.ic_edit_outlined) { menu = false; onRenameClick() }
                    AuraVMenuItem(auraTr("คัดลอกเกมนี้", "Copy this game"), R.drawable.ic_file_copy_filled) { menu = false; onCopyClick() }
                    AuraVMenuItem(auraTr("ส่งออกเกม", "Export game"), R.drawable.ic_folder_zip_outlined) { menu = false; onExportClick() }
                    HorizontalDivider(color = AuraVBorder, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                    AuraVMenuItem(auraTr("ลบเกมนี้", "Delete this game"), R.drawable.ic_delete_outlined, red = true) { menu = false; onDeleteClick() }
                }
            }
        }
    }
}

/** Aura: one segment of the "ทั้งหมด / เกมเปล่า / ลงตัวโหลดม็อด" switch */
@Composable
internal fun AuraVSegment(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (selected) AuraVRedText else Color(0xFF999999),
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) AuraVRedSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    )
}

/** Aura: on/off chip (red when on) in place of the plain white checkbox */
@Composable
internal fun AuraVToggleChip(text: String, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    Text(
        text = (if (checked) "✓ " else "") + text,
        color = if (checked) AuraVRedText else Color(0xFFAAAAAA),
        fontSize = 12.5.sp,
        maxLines = 1,
        modifier = Modifier
            .padding(start = 8.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(50))
            .background(if (checked) AuraVRedSoft else AuraVChip)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    )
}
