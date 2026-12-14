package com.movtery.zalithlauncher.ui.screens.content.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.components.BackgroundCard
import com.movtery.zalithlauncher.ui.components.IconTextButton
import com.movtery.zalithlauncher.ui.components.ScalingLabel
import com.movtery.zalithlauncher.ui.theme.itemColor
import com.movtery.zalithlauncher.ui.theme.onItemColor
import com.tungsten.fcl.FCLApp
import com.tungsten.fcl.activity.ControllerActivity
import com.tungsten.fcl.setting.Controller
import com.tungsten.fcl.setting.Controllers
import com.tungsten.fclauncher.utils.FCLPath
import net.kdt.pojavlaunch.prefs.LauncherPreferences

/** FCL's layout list ready to use (FCL keeps it in memory, files in control_layouts_fcl). */
fun fclControllers(context: Context): List<Controller> {
    context.findActivity()?.let { FCLApp.setActivity(it) }
    FCLPath.loadPaths(context)
    if (!Controllers.isInitialized()) Controllers.init()
    return Controllers.getControllers().toList()
}

/**
 * FCL button sets: list, import, export, copy, delete, new, pick, and open FCL's editor.
 * Layouts are FCL's own json format, one file per layout.
 */
@Composable
fun FclControlsPane(
    modifier: Modifier = Modifier,
    inUse: Boolean,
    onUseFcl: () -> Unit,
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    var list by remember { mutableStateOf(emptyList<Controller>()) }
    var activeId by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<Controller?>(null) }
    var deleting by remember { mutableStateOf<Controller?>(null) }
    var creating by remember { mutableStateOf(false) }
    var skipped by remember { mutableStateOf<Pair<Int, List<String>>?>(null) }

    LaunchedEffect(refresh) {
        list = fclControllers(context)
        //the game shows the picked layout, or FCL's first one
        activeId = LauncherPreferences.getFclController(context)?.takeIf { id -> list.any { it.id == id } }
            ?: list.firstOrNull()?.id
        selected = list.firstOrNull { it.id == selected?.id } ?: list.firstOrNull { it.id == activeId } ?: list.firstOrNull()
    }
    //back from FCL's editor: layouts may have changed
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }

    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        val (ok, bad) = importFclLayouts(context, uris)
        if (bad.isEmpty()) Toast.makeText(context, context.getString(R.string.pojav_ctrl_imported, ok, 0), Toast.LENGTH_LONG).show()
        else skipped = ok to bad
        refresh++
    }

    skipped?.let { (ok, bad) ->
        AlertDialog(
            onDismissRequest = { skipped = null },
            title = { Text(stringResource(R.string.pojav_ctrl_imported, ok, bad.size)) },
            text = { Text(stringResource(R.string.fcl_ctrl_import_skipped) + "\n\n" + bad.joinToString("\n") { "• $it" }) },
            confirmButton = {
                TextButton(onClick = { skipped = null }) { Text(stringResource(R.string.generic_confirm)) }
            }
        )
    }

    var exporting by remember { mutableStateOf<Controller?>(null) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val controller = exporting ?: return@rememberLauncherForActivityResult
        exporting = null
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            //the file on disk is the whole layout, as FCL shares it
            context.contentResolver.openOutputStream(uri)!!.use { out -> controller.file.inputStream().use { it.copyTo(out) } }
        }.onSuccess {
            Toast.makeText(context, R.string.pojav_ctrl_exported, Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, it.message ?: it.toString(), Toast.LENGTH_LONG).show()
        }
    }

    deleting?.let { controller ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.generic_warning)) },
            text = { Text(stringResource(R.string.control_manage_delete_message, controller.name)) },
            confirmButton = {
                TextButton(onClick = {
                    //FCL keeps a removed layout's file as .bak
                    Controllers.removeControllers(controller)
                    deleting = null
                    refresh++
                }) { Text(stringResource(R.string.generic_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.generic_cancel)) }
            }
        )
    }

    if (creating) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { creating = false },
            title = { Text(stringResource(R.string.control_manage_create_new)) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.control_manage_create_new_name)) }
                )
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = {
                    val controller = Controller(name.trim())
                    Controllers.addController(controller)
                    creating = false
                    selected = controller
                    refresh++
                    openFclEditor(context, controller)
                }) { Text(stringResource(R.string.generic_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { creating = false }) { Text(stringResource(R.string.generic_cancel)) }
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
                    onClick = { creating = true },
                    painter = painterResource(R.drawable.ic_add_box_outlined),
                    text = stringResource(R.string.control_manage_create_new),
                )
            }
            if (list.isEmpty()) {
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
                    items(list, key = { it.id }) { controller ->
                        val isActive = controller.id == activeId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            color = if (controller == selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else itemColor(),
                            contentColor = onItemColor(),
                            shape = MaterialTheme.shapes.large,
                            onClick = { selected = controller }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RadioButton(selected = isActive, onClick = {
                                    LauncherPreferences.setFclController(context, controller.id)
                                    selected = controller
                                    refresh++
                                })
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = controller.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isActive) Text(
                                        text = stringResource(R.string.pojav_ctrl_default_set),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    copyFclLayout(controller)
                                    refresh++
                                }) {
                                    Icon(painterResource(R.drawable.ic_content_copy_filled), stringResource(R.string.generic_copy))
                                }
                                IconButton(onClick = { deleting = controller }) {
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
            val controller = selected
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.pojav_ctrl_category_label), style = MaterialTheme.typography.bodySmall)
                Text("FCL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fcl_ctrl_desc), style = MaterialTheme.typography.bodySmall)
                if (controller != null) {
                    Text(stringResource(R.string.control_manage_create_new_name), style = MaterialTheme.typography.bodySmall)
                    Text(controller.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    val info = listOfNotNull(
                        controller.version.takeIf { it.isNotBlank() },
                        controller.author.takeIf { it.isNotBlank() }?.let { stringResource(R.string.fcl_ctrl_author, it) },
                        stringResource(R.string.fcl_ctrl_groups, controller.viewGroups().size)
                    ).joinToString(" · ")
                    Text(info, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.weight(1f))
                if (controller != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            onClick = {
                                exporting = controller
                                exporter.launch(controller.name + ".json")
                            }
                        ) { Text(stringResource(R.string.pojav_ctrl_export)) }
                        // already the layout in game: nothing to switch to
                        if (!(inUse && controller.id == activeId)) OutlinedButton(
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            onClick = {
                                LauncherPreferences.setFclController(context, controller.id)
                                onUseFcl()
                                refresh++
                            }
                        ) { Text(stringResource(R.string.pojav_ctrl_use_this)) }
                        Button(
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            onClick = { openFclEditor(context, controller) }
                        ) { Text(stringResource(R.string.control_manage_info_edit), maxLines = 1, softWrap = false) }
                    }
                }
            }
        }
    }
}

private fun openFclEditor(context: Context, controller: Controller) {
    context.startActivity(Intent(context, ControllerActivity::class.java).apply {
        putExtra(ControllerActivity.EXTRA_CONTROLLER, controller.id)
    })
}

/** As FCL's "copy": all groups loaded, then cloned with a new id. */
private fun copyFclLayout(controller: Controller) {
    controller.ensureAllLoaded()
    Controllers.addController(controller.clone())
}

/** Read picked files in; a file FCL cannot read is skipped. Returns (added, skipped file names). */
fun importFclLayouts(context: Context, uris: List<Uri>): Pair<Int, List<String>> {
    fclControllers(context)
    var ok = 0
    val bad = mutableListOf<String>()
    uris.forEach { uri ->
        var name = uri.lastPathSegment ?: "?"
        runCatching {
            name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            } ?: name
            val text = context.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
            //every FCL layout is one object holding "viewGroups"
            require(JsonParser.parseString(text).asJsonObject.has("viewGroups")) { "not an FCL layout" }
            val controller = requireNotNull(GsonBuilder().create().fromJson(text, Controller::class.java))
            require(controller.name != "Error" && !controller.name.startsWith("Incompatible Controller")) { "FCL cannot read it" }
            //same layout imported again: keep both, as FCL's "copy" does
            //not findControllerById: it falls back to the first layout instead of returning null
            if (Controllers.getControllers().any { it.id == controller.id }) {
                controller.id = Controller.generateRandomId()
                controller.name = controller.name + " (2)"
            }
            Controllers.addController(controller)
        }.onSuccess { ok++ }.onFailure {
            android.util.Log.w("AuraFcl", "import skipped $name", it)
            bad += name
        }
    }
    return ok to bad
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
