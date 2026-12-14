package com.tungsten.fcl.control

import android.os.Handler
import android.os.Looper
import com.tungsten.fclauncher.bridge.FCLBridge
import com.tungsten.fclauncher.keycodes.FCLKeycodes

/**
 * Sends a button's text to the game: typed straight into an open text box when a menu is open,
 * otherwise the chat is opened (T), the text typed, then Enter.
 * Aura: FCL's SDL text path and options.txt key lookup are not here; chat uses T.
 */
object GameTextSender {

    private const val CHAT_OPEN_DELAY_MS = 150L

    private val handler = Handler(Looper.getMainLooper())

    @JvmStatic
    fun send(menu: GameMenu, text: String) {
        if (menu.cursorMode == FCLBridge.CursorEnabled) {
            text.forEach { menu.input.sendChar(it) }
            return
        }
        menu.input.sendKeyEvent(FCLKeycodes.KEY_T, true)
        menu.input.sendKeyEvent(FCLKeycodes.KEY_T, false)
        handler.postDelayed({
            text.forEach { menu.input.sendChar(it) }
            menu.input.sendKeyEvent(FCLKeycodes.KEY_ENTER, true)
            menu.input.sendKeyEvent(FCLKeycodes.KEY_ENTER, false)
        }, CHAT_OPEN_DELAY_MS)
    }
}
