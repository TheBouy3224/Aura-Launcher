package com.movtery.zalithlauncher.ui.screens.game.elements

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.appcompat.view.ContextThemeWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.movtery.zalithlauncher.R
import net.kdt.pojavlaunch.CustomControlsActivity
import net.kdt.pojavlaunch.MainActivity
import net.kdt.pojavlaunch.Tools
import net.kdt.pojavlaunch.customcontrols.ControlLayout
import net.kdt.pojavlaunch.customcontrols.EditorExitable
import net.kdt.pojavlaunch.prefs.LauncherPreferences
import java.io.File

/**
 * Pojav's button system on the game screen (used when the Pojav category is picked).
 * The buttons are a normal Android view placed above the whole game screen, so touches
 * that miss every button fall through to Aura's camera/mouse layer underneath.
 */
@Composable
fun PojavControlsOverlay(
    visible: Boolean,
    editing: Boolean,
    onExitEditing: () -> Unit,
    onOpenMenu: () -> Unit,
    onSwitchKeyboard: () -> Unit,
    onToggleMouse: () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current ?: context.findActivity()
    if (activity == null) {
        android.util.Log.w("AuraPojav", "no activity, Pojav buttons not shown")
        return
    }
    val gameView = LocalView.current
    val exitEditing by rememberUpdatedState(onExitEditing)
    val openMenu by rememberUpdatedState(onOpenMenu)
    val switchKeyboard by rememberUpdatedState(onSwitchKeyboard)
    val toggleMouse by rememberUpdatedState(onToggleMouse)
    //the layout the game shows; editing may load or save another one
    val currentPath = remember {
        Tools.init(activity)
        mutableStateOf(LauncherPreferences.PREF_DEFAULTCTRL_PATH)
    }
    val rootState = remember { mutableStateOf<View?>(null) }
    val layoutState = remember { mutableStateOf<ControlLayout?>(null) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val layout = layoutState.value
        if (uri == null || layout == null) return@rememberLauncherForActivityResult
        runCatching {
            activity.contentResolver.openOutputStream(uri)!!.use {
                it.write(Tools.GLOBAL_GSON.toJson(layout.layout).toByteArray())
            }
        }.onSuccess {
            Toast.makeText(activity, R.string.pojav_ctrl_exported, Toast.LENGTH_SHORT).show()
        }.onFailure { Tools.showError(activity, it) }
    }

    DisposableEffect(editing) {
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        val themed = ContextThemeWrapper(activity, R.style.Theme_AuraPojavControls)
        MainActivity.onSwitchKeyboard = Runnable { switchKeyboard() }
        MainActivity.onToggleMouse = Runnable { toggleMouse() }

        val root: View
        val layout: ControlLayout
        if (editing) {
            root = LayoutInflater.from(themed).inflate(R.layout.activity_custom_controls, content, false)
            layout = CustomControlsActivity.setupEditor(root, EditorExitable {
                currentPath.value = File(Tools.CTRLMAP_PATH, layoutStateName(layoutState.value) + ".json").absolutePath
                exitEditing()
            }) {
                //in game: save the shown layout (with unsaved changes) where the user picks
                exporter.launch(layoutStateName(layoutState.value) + ".json")
            }
            ControlLayout.sGameSurface = null
        } else {
            layout = ControlLayout(themed)
            root = layout
            ControlLayout.sGameSurface = gameView
        }
        layout.setMenuListener { openMenu() }
        runCatching { layout.loadLayout(currentPath.value) }
            .onFailure { Tools.showError(activity, it) }
        //as Pojav's MainActivity: buttons start hidden until toggled on
        if (!editing) layout.toggleControlVisible()
        content.addView(root, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        //added while the game screen is laying out, so the request can be lost: ask again next frame
        content.post { root.requestLayout() }
        rootState.value = root
        layoutState.value = layout

        onDispose {
            content.removeView(root)
            if (ControlLayout.sGameSurface === gameView) ControlLayout.sGameSurface = null
            rootState.value = null
            layoutState.value = null
        }
    }

    SideEffect {
        rootState.value?.visibility = if (visible || editing) View.VISIBLE else View.GONE
    }

    BackHandler(enabled = editing) {
        val layout = layoutState.value ?: return@BackHandler
        if (layout.closeEditLayer()) return@BackHandler
        layout.askToExit {
            currentPath.value = File(Tools.CTRLMAP_PATH, layoutStateName(layout) + ".json").absolutePath
            exitEditing()
        }
    }
}

/** "./name" (Pojav's loaded-file name) to "name". */
private fun layoutStateName(layout: ControlLayout?): String =
    layout?.mLayoutFileName?.removePrefix("./") ?: "default"

private tailrec fun android.content.Context.findActivity(): android.app.Activity? = when (this) {
    is android.app.Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}
