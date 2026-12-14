package com.tungsten.fclauncher.bridge;

import com.tungsten.fclauncher.keycodes.LwjglGlfwKeycode;

/**
 * Aura: FCL's game bridge reduced to what the buttons use. Input goes to the {@link Sink}
 * the game screen sets (Aura's own GLFW bridge); with no sink (editor outside the game) input is dropped.
 */
public class FCLBridge {
    public static boolean FORCE_RESOLUTION = false;

    public static final int Button1 = LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_1;
    public static final int Button2 = LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_2;
    public static final int Button3 = LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_3;
    public static final int Button4 = LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_4;
    public static final int Button5 = LwjglGlfwKeycode.GLFW_MOUSE_BUTTON_5;

    public static final int CursorEnabled = 1;
    public static final int CursorDisabled = 0;

    /** What the game screen gives FCL's buttons. Keys are GLFW codes. */
    public interface Sink {
        void key(int glfwKey, int keyChar, boolean press);
        void mouseButton(int glfwButton, boolean press);
        void scroll(double x, double y);
        void character(char c);
        void cursorPos(float x, float y);
        void lookDelta(float dx, float dy);
        /** {@link #CursorEnabled} when a menu/GUI is open, {@link #CursorDisabled} while playing. */
        int cursorMode();
        double scaleFactor();
    }

    private static FCLBridge instance;
    private final Sink sink;

    public FCLBridge(Sink sink) {
        this.sink = sink;
        instance = this;
    }

    public Sink getSink() {
        return sink;
    }

    public void pushEventKey(int glfwKey, int keyChar, boolean press) {
        sink.key(glfwKey, keyChar, press);
    }

    public void pushEventMouseButton(int button, boolean press) {
        sink.mouseButton(button, press);
    }

    public void pushEventScroll(double x, double y) {
        sink.scroll(x, y);
    }

    public void pushEventChar(char c) {
        sink.character(c);
    }

    public void pushEventPointer(float x, float y) {
        sink.cursorPos(x, y);
    }

    public static void pushEventLookDelta(float dx, float dy) {
        if (instance != null) instance.sink.lookDelta(dx, dy);
    }

    public double getScaleFactor() {
        return sink.scaleFactor();
    }
}
