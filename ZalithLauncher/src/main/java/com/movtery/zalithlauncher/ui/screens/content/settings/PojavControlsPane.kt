package com.movtery.zalithlauncher.ui.screens.content.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor
import net.kdt.pojavlaunch.CustomControlsActivity
import net.kdt.pojavlaunch.Tools
import net.kdt.pojavlaunch.customcontrols.LayoutConverter
import net.kdt.pojavlaunch.prefs.LauncherPreferences
import java.io.File

/** The three button systems on the "ชุดปุ่ม" page. */
enum class ControlCategory { AURA, POJAV, FCL }

/**
 * Top row of the "ชุดปุ่ม" page: Aura / Pojav / FCL tabs.
 * The red dot marks the system the game uses.
 */
@Composable
fun ControlCategoryTabs(
    modifier: Modifier = Modifier,
    shown: ControlCategory,
    active: ControlCategory,
    onShow: (ControlCategory) -> Unit,
    onUse: (ControlCategory) -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = itemColor(),
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ControlCategory.entries.forEach { category ->
                    val on = category == shown
                    Surface(
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = if (on) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                        contentColor = if (on) MaterialTheme.colorScheme.onPrimaryContainer else onItemColor(),
                        onClick = { onShow(category) }
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (category == active) {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .then(Modifier.padding(0.dp))
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxSize(),
                                        shape = MaterialTheme.shapes.extraLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    ) {}
                                }
                            }
                            Text(
                                text = categoryName(category),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (shown != active) {
            Button(
                modifier = Modifier.heightIn(min = 48.dp),
                onClick = { onUse(shown) }
            ) {
                Text(stringResource(R.string.pojav_ctrl_use_system, categoryName(shown)))
            }
        } else if (shown == active) {
            Text(
                text = stringResource(R.string.pojav_ctrl_in_use),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun categoryName(category: ControlCategory) = when (category) {
    ControlCategory.AURA -> "Aura"
    ControlCategory.POJAV -> "Pojav"
    ControlCategory.FCL -> "FCL"
}

/**
 * Pojav button sets: list, import, export, copy, delete, pick, and open Pojav's editor.
 * Files live in Tools.CTRLMAP_PATH (control_layouts_pojav), Pojav's own json format.
 */
@Composable
fun PojavControlsPane(
    modifier: Modifier = Modifier,
    inUse: Boolean,
    onUsePojav: () -> Unit,
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    var files by remember { mutableStateOf(emptyList<File>()) }
    var defaultPath by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<File?>(null) }
    var deleting by remember { mutableStateOf<File?>(null) }
    var skipped by remember { mutableStateOf<Pair<Int, List<String>>?>(null) }

    LaunchedEffect(refresh) {
        Tools.init(context)
        LauncherPreferences.DEFAULT_PREF.getString("defaultCtrl", null)?.let { LauncherPreferences.PREF_DEFAULTCTRL_PATH = it }
        defaultPath = LauncherPreferences.PREF_DEFAULTCTRL_PATH
        files = (File(Tools.CTRLMAP_PATH).listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: emptyArray())
            .sortedBy { it.name.lowercase() }
        selected = files.firstOrNull { it.absolutePath == selected?.absolutePath }
            ?: files.firstOrNull { it.absolutePath == defaultPath } ?: files.firstOrNull()
    }
    //back from Pojav's editor: it may have saved new files
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }

    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        val (ok, bad) = importPojavLayouts(context, uris)
        if (bad.isEmpty()) Toast.makeText(context, context.getString(R.string.pojav_ctrl_imported, ok, 0), Toast.LENGTH_LONG).show()
        else skipped = ok to bad
        refresh++
    }

    skipped?.let { (ok, bad) ->
        AlertDialog(
            onDismissRequest = { skipped = null },
            title = { Text(stringResource(R.string.pojav_ctrl_imported, ok, bad.size)) },
            text = { Text(stringResource(R.string.pojav_ctrl_import_skipped) + "\n\n" + bad.joinToString("\n") { "• $it" }) },
            confirmButton = {
                TextButton(onClick = { skipped = null }) { Text(stringResource(R.string.generic_confirm)) }
            }
        )
    }

    var exporting by remember { mutableStateOf<File?>(null) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val file = exporting ?: return@rememberLauncherForActivityResult
        exporting = null
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)!!.use { out -> file.inputStream().use { it.copyTo(out) } }
        }.onSuccess {
            Toast.makeText(context, R.string.pojav_ctrl_exported, Toast.LENGTH_SHORT).show()
        }.onFailure { Tools.showError(context, it) }
    }

    deleting?.let { file ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.generic_warning)) },
            text = { Text(stringResource(R.string.control_manage_delete_message, file.nameWithoutExtension)) },
            confirmButton = {
                TextButton(onClick = {
                    file.delete()
                    deleting = null
                    refresh++
                }) { Text(stringResource(R.string.generic_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.generic_cancel)) }
            }
        )
    }

    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //left: list
        BackgroundCard(
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconTextButton(
                    onClick = { refresh++ },
                    painter = painterResource(R.drawable.ic_refresh),
                    text = stringResource(R.string.generic_refresh),
                )
                IconTextButton(
                    onClick = { importer.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) },
                    painter = painterResource(R.drawable.ic_add_box_outlined),
                    text = stringResource(R.string.pojav_ctrl_import),
                )
                IconTextButton(
                    onClick = { openPojavEditor(context, null) },
                    painter = painterResource(R.drawable.ic_add_box_outlined),
                    text = stringResource(R.string.control_manage_create_new),
                )
            }
            if (files.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ScalingLabel(text = stringResource(R.string.control_manage_list_empty))
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    items(files, key = { it.absolutePath }) { file ->
                        val isDefault = file.absolutePath == defaultPath
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            color = if (file == selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else itemColor(),
                            contentColor = onItemColor(),
                            shape = MaterialTheme.shapes.large,
                            onClick = { selected = file }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RadioButton(selected = isDefault, onClick = {
                                    LauncherPreferences.setDefaultLayout(context, file.absolutePath)
                                    selected = file
                                    refresh++
                                })
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = file.nameWithoutExtension,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isDefault) Text(
                                        text = stringResource(R.string.pojav_ctrl_default_set),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    copyPojavLayout(file)
                                    refresh++
                                }) {
                                    Icon(painterResource(R.drawable.ic_content_copy_filled), stringResource(R.string.generic_copy))
                                }
                                IconButton(onClick = { deleting = file }) {
                                    Icon(painterResource(R.drawable.ic_delete_outlined), stringResource(R.string.generic_delete))
                                }
                            }
                        }
                    }
                }
            }
        }

        //right: details
        BackgroundCard(
            modifier = Modifier
                .weight(0.5f)
                .fillMaxHeight(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            val file = selected
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.pojav_ctrl_category_label), style = MaterialTheme.typography.bodySmall)
                Text("Pojav", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.pojav_ctrl_desc), style = MaterialTheme.typography.bodySmall)
                if (file != null) {
                    Text(stringResource(R.string.control_manage_create_new_name), style = MaterialTheme.typography.bodySmall)
                    Text(file.nameWithoutExtension, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                if (file != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            onClick = {
                                exporting = file
                                exporter.launch(file.name)
                            }
                        ) { Text(stringResource(R.string.pojav_ctrl_export)) }
                        // already the layout in game: nothing to switch to
                        if (!(inUse && file.absolutePath == defaultPath)) OutlinedButton(
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            onClick = {
                                LauncherPreferences.setDefaultLayout(context, file.absolutePath)
                                onUsePojav()
                                refresh++
                            }
                        ) { Text(stringResource(R.string.pojav_ctrl_use_this)) }
                        Button(
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            onClick = { openPojavEditor(context, file) }
                        ) { Text(stringResource(R.string.control_manage_info_edit), maxLines = 1, softWrap = false) }
                    }
                }
            }
        }
    }
}

private fun openPojavEditor(context: Context, file: File?) {
    context.startActivity(Intent(context, CustomControlsActivity::class.java).apply {
        file?.let { putExtra(CustomControlsActivity.EXTRA_LAYOUT_PATH, it.absolutePath) }
    })
}

private fun freeFile(name: String): File {
    val dir = File(Tools.CTRLMAP_PATH)
    var file = File(dir, "$name.json")
    var n = 2
    while (file.exists()) file = File(dir, "$name ($n).json").also { n++ }
    return file
}

private fun copyPojavLayout(file: File) {
    file.copyTo(freeFile(file.nameWithoutExtension))
}

/** Copy picked files in; a file that Pojav cannot read is skipped. Returns (added, skipped file names). */
fun importPojavLayouts(context: Context, uris: List<Uri>): Pair<Int, List<String>> {
    Tools.init(context)
    var ok = 0
    val bad = mutableListOf<String>()
    uris.forEach { uri ->
        var name = uri.lastPathSegment ?: "?"
        runCatching {
            name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            } ?: name
            val text = context.contentResolver.openInputStream(uri)!!.use { Tools.read(it) }
            //every Pojav layout version keeps its buttons in "mControlDataList"
            require(text.contains("mControlDataList")) { "not a Pojav layout" }
            val temp = File(context.cacheDir, "pojav_import.json")
            Tools.write(temp.absolutePath, text)
            //throws if this is not a Pojav layout
            requireNotNull(LayoutConverter.loadAndConvertIfNecessary(temp.absolutePath))
            temp.copyTo(freeFile(name.substringBeforeLast('.')))
            temp.delete()
        }.onSuccess { ok++ }.onFailure {
            android.util.Log.w("AuraPojav", "import skipped $name", it)
            bad += name
        }
    }
    return ok to bad
}
