package com.movtery.zalithlauncher.ui.screens.game.elements

import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.mio.util.FclScreen
import com.tungsten.fcl.control.GameMenu
import com.tungsten.fclauncher.bridge.FCLBridge
import net.kdt.pojavlaunch.prefs.LauncherPreferences
import org.lwjgl.glfw.CallbackBridge

/**
 * FCL's button system on the game screen (used when the FCL category is picked).
 * Like the Pojav one: a normal Android view above the whole game screen; touches that miss
 * every button fall through to Aura's camera/mouse layer underneath.
 */
@Composable
fun FclControlsOverlay(
    visible: Boolean,
    editing: Boolean,
    isGrabbing: Boolean,
    onExitEditing: () -> Unit,
    onOpenMenu: () -> Unit,
    onSwitchKeyboard: () -> Unit,
) {
    val activity = LocalActivity.current as? AppCompatActivity
    if (activity == null) {
        android.util.Log.w("AuraFcl", "no activity, FCL buttons not shown")
        return
    }
    val exitEditing by rememberUpdatedState(onExitEditing)
    val openMenu by rememberUpdatedState(onOpenMenu)
    val switchKeyboard by rememberUpdatedState(onSwitchKeyboard)
    val menu = remember { GameMenu() }

    DisposableEffect(Unit) {
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        val root = menu.getLayout(activity)
        val bridge = FCLBridge(AuraFclSink)
        menu.setup(activity, LauncherPreferences.getFclController(activity), bridge, object : GameMenu.Host {
            override fun openMenu() = openMenu()
            override fun switchKeyboard() = switchKeyboard()
            override fun onControllerChanged(id: String) = LauncherPreferences.setFclController(activity, id)
        }, false)
        //turning FCL's own "edit mode" switch off ends Aura's editing
        menu.editModeProperty().addListener { _ -> if (!menu.isEditMode) exitEditing() }
        content.addView(root, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        //added while the game screen is laying out, so the request can be lost: ask again next frame
        content.post { root.requestLayout() }

        onDispose {
            menu.onPause()
            content.removeView(root)
        }
    }

    DisposableEffect(editing) {
        if (editing && !menu.isEditMode) {
            menu.isEditMode = true
            menu.openDrawers()
        }
        onDispose { }
    }

    SideEffect {
        menu.setCursorMode(if (isGrabbing) FCLBridge.CursorDisabled else FCLBridge.CursorEnabled)
        menu.layout.visibility = if (visible || editing) View.VISIBLE else View.GONE
    }

    BackHandler(enabled = editing) {
        if (!menu.closeDrawers()) menu.isEditMode = false
    }
}

/** FCL's input into Aura's GLFW bridge. FCL works in screen pixels; the game window may be scaled. */
private object AuraFclSink : FCLBridge.Sink {
    private fun scale(): Float =
        if (FclScreen.width > 0 && CallbackBridge.windowWidth > 0) CallbackBridge.windowWidth.toFloat() / FclScreen.width else 1f

    override fun key(glfwKey: Int, keyChar: Int, press: Boolean) {
        CallbackBridge.sendKeyPress(glfwKey, keyChar.toChar(), 0, CallbackBridge.getCurrentMods(), press)
        CallbackBridge.setModifiers(glfwKey, press)
    }

    override fun mouseButton(glfwButton: Int, press: Boolean) = CallbackBridge.sendMouseButton(glfwButton, press)

    override fun scroll(x: Double, y: Double) = CallbackBridge.sendScroll(x, y)

    override fun character(c: Char) = CallbackBridge.sendChar(c, CallbackBridge.getCurrentMods())

    override fun cursorPos(x: Float, y: Float) = CallbackBridge.sendCursorPos(x * scale(), y * scale())

    override fun lookDelta(dx: Float, dy: Float) = CallbackBridge.sendCursorDelta(dx, dy)

    override fun cursorMode(): Int = if (CallbackBridge.isGrabbing()) FCLBridge.CursorDisabled else FCLBridge.CursorEnabled

    override fun scaleFactor(): Double = scale().toDouble()
}
