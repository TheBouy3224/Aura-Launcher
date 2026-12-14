package com.tungsten.fcl.control;

import androidx.annotation.NonNull;

import com.tungsten.fclauncher.bridge.FCLBridge;
import com.tungsten.fclauncher.keycodes.LwjglGlfwKeycode;
import com.tungsten.fclauncher.keycodes.LwjglKeycodeMap;
import com.tungsten.fclauncher.keycodes.MinecraftKeyBindingMapper;

import java.util.HashMap;

/**
 * Aura: FCL's input sender, reduced to what the buttons need. FCL key codes are turned into
 * GLFW codes here and handed to the game screen through {@link FCLBridge}.
 */
public class FCLInput {

    public static final int MOUSE_LEFT = 1000;
    public static final int MOUSE_MIDDLE = 1001;
    public static final int MOUSE_RIGHT = 1002;
    public static final int MOUSE_SCROLL_UP = 1003;
    public static final int MOUSE_SCROLL_DOWN = 1004;

    public static final HashMap<Integer, Integer> MOUSE_MAP = new HashMap<Integer, Integer>() {
        {
            put(MOUSE_LEFT, FCLBridge.Button1);
            put(MOUSE_MIDDLE, FCLBridge.Button3);
            put(MOUSE_RIGHT, FCLBridge.Button2);
            put(MOUSE_SCROLL_UP, FCLBridge.Button4);
            put(MOUSE_SCROLL_DOWN, FCLBridge.Button5);
        }
    };

    private final GameMenu menu;
    private final HashMap<Integer, Boolean> mouseButtonState = new HashMap<>();
    private String pointerId;
    private String lookOwner;

    public FCLInput(@NonNull GameMenu menu) {
        this.menu = menu;
    }

    public GameMenu getMenu() {
        return menu;
    }

    public void setPointerId(String pointerId) {
        if (pointerId == null) {
            this.pointerId = null;
        } else if (this.pointerId == null) {
            this.pointerId = pointerId;
        }
    }

    public String getPointerId() {
        return pointerId;
    }

    public void setPointer(float x, float y, String id) {
        if (id.equals(pointerId)) setPointer(x, y);
    }

    public void setPointer(float x, float y) {
        if (menu.getCursorMode() == FCLBridge.CursorEnabled) {
            menu.setCursorX(x);
            menu.setCursorY(y);
        }
        menu.setPointerX(x);
        menu.setPointerY(y);
        if (menu.getBridge() != null) menu.getBridge().pushEventPointer(x, y);
    }

    public void sendKeyEvent(int keycode, boolean press) {
        sendKeyEvent(keycode, 0, press);
    }

    public void sendKeyEvent(int keycode, int keyChar, boolean press) {
        FCLBridge bridge = menu.getBridge();
        if (bridge == null) return;
        if (keycode == MOUSE_SCROLL_UP || keycode == MOUSE_SCROLL_DOWN) {
            // FCL's native side turns button 4/5 presses into one wheel step
            if (press) bridge.pushEventScroll(0, keycode == MOUSE_SCROLL_UP ? 1 : -1);
            return;
        }
        Integer button = MOUSE_MAP.get(keycode);
        if (button != null) {
            Boolean pressed = mouseButtonState.get(keycode);
            if (pressed != null && pressed == press) return;
            mouseButtonState.put(keycode, press);
            bridge.pushEventMouseButton(button, press);
            return;
        }
        int glfw = LwjglKeycodeMap.convertKeycode(keycode);
        if (glfw != LwjglGlfwKeycode.KEY_UNKNOWN) bridge.pushEventKey(glfw, keyChar, press);
    }

    /** Aura can't read the game's options.txt here, so FCL's default key is used. */
    public void sendBoundKeyEvent(Object option, String binding, int defaultKeycode, boolean press) {
        sendKeyEvent(MinecraftKeyBindingMapper.mapBindingToKeycode(null, defaultKeycode), press);
    }

    public void sendChar(char keyChar) {
        if (menu.getBridge() != null) menu.getBridge().pushEventChar(keyChar);
    }

    public boolean acquireLookOwner(String owner) {
        if (menu.getMenuSetting().isSimultaneousViewControl()) return true;
        if (lookOwner == null) lookOwner = owner;
        return owner.equals(lookOwner);
    }

    public void releaseLookOwner(String owner) {
        if (owner.equals(lookOwner)) lookOwner = null;
    }

    public void resetLookOwner() {
        lookOwner = null;
    }

    /** Releases mouse buttons still held when the buttons go away. */
    public void resetExternalMouseState() {
        FCLBridge bridge = menu.getBridge();
        if (bridge != null) {
            for (Integer keycode : mouseButtonState.keySet()) {
                Integer button = MOUSE_MAP.get(keycode);
                if (button != null && Boolean.TRUE.equals(mouseButtonState.get(keycode))) bridge.pushEventMouseButton(button, false);
            }
        }
        mouseButtonState.clear();
    }
}
