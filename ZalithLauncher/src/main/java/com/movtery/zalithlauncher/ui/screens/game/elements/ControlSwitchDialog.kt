package com.movtery.zalithlauncher.ui.screens.game.elements

import com.movtery.zalithlauncher.utils.auraTr
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.control.ControlManager
import com.movtery.zalithlauncher.ui.components.AppDialog
import com.movtery.zalithlauncher.ui.screens.content.settings.fclControllers
import com.movtery.zalithlauncher.ui.screens.main.control_editor.orUnspecified
import com.movtery.zalithlauncher.ui.theme.auraTint
import net.kdt.pojavlaunch.Tools
import net.kdt.pojavlaunch.prefs.LauncherPreferences
import java.io.File
import com.movtery.layer_controller.data.lang.createTranslatable
import com.movtery.layer_controller.layout.EmptyControlLayout
import com.movtery.layer_controller.layout.EmptyLayoutInfo
import com.movtery.layer_controller.utils.newRandomFileName
import com.movtery.layer_controller.utils.saveToFile
import com.movtery.zalithlauncher.path.PathManager
import com.tungsten.fcl.setting.Controller
import com.tungsten.fcl.setting.Controllers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.kdt.pojavlaunch.customcontrols.CustomControls

/** Aura: one button set of one button system. [id] = file path (Aura, Pojav) or FCL layout id. */
data class ControlSetItem(val id: String, val name: String)

private val SYSTEMS = listOf("AURA", "POJAV", "FCL")
private fun systemName(s: String) = when (s) { "POJAV" -> "Pojav"; "FCL" -> "FCL"; else -> "Aura" }
private fun systemSub(s: String) = when (s) { "POJAV" -> auraTr("ปุ่มแบบ Pojav", "Pojav-style buttons"); "FCL" -> auraTr("ปุ่มแบบ FCL", "FCL-style buttons"); else -> auraTr("ปุ่มของแอป", "App buttons") }

/** Aura: make an empty set named "ชุดใหม่" in [system]; returns its id, or null if it failed. */
suspend fun createControlSet(context: Context, system: String): String? = runCatching {
    when (system) {
        "FCL" -> withContext(Dispatchers.Main) {
            fclControllers(context)
            Controller(auraTr("ชุดใหม่", "New layout")).also { Controllers.addController(it) }.id
        }
        "POJAV" -> withContext(Dispatchers.IO) {
            Tools.init(context)
            val dir = File(Tools.CTRLMAP_PATH)
            var file = File(dir, auraTr("ชุดใหม่.json", "New layout.json"))
            var n = 2
            while (file.exists()) file = File(dir, auraTr("ชุดใหม่ ($n).json", "New layout ($n).json")).also { n++ }
            CustomControls().save(file.absolutePath)
            file.absolutePath
        }
        else -> withContext(Dispatchers.IO) {
            val file = File(PathManager.DIR_CONTROL_LAYOUTS, "${newRandomFileName()}.json")
            EmptyControlLayout.copy(info = EmptyLayoutInfo.copy(name = createTranslatable(default = auraTr("ชุดใหม่", "New layout"))))
                .saveToFile(file)
            ControlManager.refresh()
            file.absolutePath
        }
    }
}.onFailure { android.util.Log.w("AuraControls", "create set failed", it) }.getOrNull()

private fun pojavSets(context: Context): List<ControlSetItem> {
    Tools.init(context)
    return (File(Tools.CTRLMAP_PATH).listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: emptyArray())
        .sortedBy { it.name.lowercase() }
        .map { ControlSetItem(it.absolutePath, it.nameWithoutExtension) }
}

private fun fclSets(context: Context): List<ControlSetItem> =
    fclControllers(context).map { ControlSetItem(it.id, it.name) }

/**
 * Aura: in-game "แทนที่ชุดปุ่มควบคุม". Left: button systems (Aura / Pojav / FCL), right: that
 * system's sets. Pick + "ใช้ชุดนี้" switches without leaving the game; the pencil opens that
 * system's editor on that set; "+ สร้างชุดใหม่" makes an empty set and opens the editor.
 */
@Composable
fun ControlSwitchDialog(
    currentSystem: String,
    currentAuraFile: File?,
    onApply: (system: String, id: String) -> Unit,
    onEdit: (system: String, id: String) -> Unit,
    onCreate: (system: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val red = auraTint(0xFFFF2D4A)
    val auraData by ControlManager.dataList.collectAsStateWithLifecycle()

    val auraSets = auraData.filter { it.isSupport }
        .map { ControlSetItem(it.file.absolutePath, it.controlLayout.info.name.translate(locale).orUnspecified()) }
    fun setsOf(system: String): List<ControlSetItem> = when (system) {
        "POJAV" -> pojavSets(context)
        "FCL" -> fclSets(context)
        else -> auraSets
    }
    fun currentIdOf(system: String, sets: List<ControlSetItem>): String? = when (system) {
        "POJAV" -> LauncherPreferences.PREF_DEFAULTCTRL_PATH
        "FCL" -> LauncherPreferences.getFclController(context)?.takeIf { id -> sets.any { it.id == id } } ?: sets.firstOrNull()?.id
        else -> currentAuraFile?.absolutePath
    }

    var shown by remember { mutableStateOf(currentSystem) }
    val sets = remember(shown, auraSets) { setsOf(shown) }
    val inUseId = remember(shown, sets) { currentIdOf(shown, sets) }
    var picked by remember(shown, sets) { mutableStateOf(inUseId?.takeIf { id -> sets.any { it.id == id } } ?: sets.firstOrNull()?.id) }

    AppDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.width(640.dp).heightIn(max = 380.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF121216),
            border = BorderStroke(1.dp, Color(0xFF2C2C34))
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(auraTr("ชุดปุ่มควบคุม", "Control layouts"), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = auraTr("ปิด", "Close"), tint = Color.White)
                    }
                }
                HorizontalDivider(color = Color(0xFF2C2C34))
                Row(modifier = Modifier.weight(1f, fill = false).heightIn(min = 220.dp)) {
                    //left: systems
                    Column(
                        modifier = Modifier.width(170.dp).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SYSTEMS.forEach { s ->
                            val sel = s == shown
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) Color(0xFF2A1016) else Color(0xFF1C1C22))
                                    .border(1.dp, if (sel) red else Color.Transparent, RoundedCornerShape(14.dp))
                                    .selectable(selected = sel, role = Role.Tab) { shown = s }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(systemName(s), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                                Text(systemSub(s), fontSize = 11.sp, color = Color(0xFFA8A8B2))
                                if (s == currentSystem) Text(
                                    auraTr("กำลังใช้", "In use"), fontSize = 11.sp, color = red,
                                    modifier = Modifier.padding(top = 3.dp).clip(RoundedCornerShape(6.dp))
                                        .background(red.copy(alpha = 0.12f)).padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF2C2C34)))
                    //right: sets of the shown system
                    LazyColumn(
                        modifier = Modifier.weight(1f).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sets, key = { it.id }) { item ->
                            val on = item.id == picked
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF1C1C22))
                                    .border(1.dp, if (on) red else Color.Transparent, RoundedCornerShape(14.dp))
                                    .selectable(selected = on, role = Role.RadioButton) { picked = item.id }
                                    .padding(start = 14.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier.size(18.dp).clip(CircleShape)
                                        .border(2.dp, if (on) red else Color(0xFF666666), CircleShape)
                                        .padding(4.dp).clip(CircleShape).background(if (on) red else Color.Transparent)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    item.name + if (shown == currentSystem && item.id == inUseId) auraTr("  •  ใช้อยู่", "  •  In use") else "",
                                    color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onEdit(shown, item.id) }) {
                                    Icon(painterResource(R.drawable.ic_edit_outlined), contentDescription = auraTr("แก้ไขปุ่ม ${item.name}", "Edit buttons ${item.name}"), tint = Color.White)
                                }
                            }
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.5.dp, Color(0xFF444444), RoundedCornerShape(14.dp))
                                    .clickable(role = Role.Button) { onCreate(shown) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(auraTr("+ สร้างชุดใหม่ของ ${systemName(shown)}", "+ Create a new ${systemName(shown)} layout"), color = Color(0xFFA8A8B2), fontSize = 14.sp)
                            }
                        }
                    }
                }
                HorizontalDivider(color = Color(0xFF2C2C34))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(auraTr("ยกเลิก", "Cancel"), color = Color.White)
                    }
                    Button(
                        onClick = { picked?.let { onApply(shown, it) } },
                        enabled = picked != null,
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = red, contentColor = Color.White)
                    ) { Text(auraTr("ใช้ชุดนี้", "Use this layout"), fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}
