package net.kdt.pojavlaunch;

import android.content.Context;

/** Aura: Pojav buttons call these; the game screen plugs in what they do. */
public final class MainActivity {
    public static Runnable onSwitchKeyboard;
    public static Runnable onToggleMouse;

    public static void switchKeyboardState() {
        if (onSwitchKeyboard != null) onSwitchKeyboard.run();
    }

    public static void toggleMouse(Context context) {
        if (onToggleMouse != null) onToggleMouse.run();
    }

    private MainActivity() {}
}
