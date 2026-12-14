package net.kdt.pojavlaunch.prefs;

import android.content.Context;
import android.content.SharedPreferences;

/** Aura: the few Pojav preferences the button system reads. */
public final class LauncherPreferences {
    public static SharedPreferences DEFAULT_PREF;
    public static float PREF_BUTTONSIZE = 100f;
    public static boolean PREF_BUTTON_ALL_CAPS = true;
    public static String PREF_DEFAULTCTRL_PATH;

    public static void init(Context context) {
        if (DEFAULT_PREF != null) return;
        DEFAULT_PREF = context.getApplicationContext().getSharedPreferences("aura_pojav_controls", Context.MODE_PRIVATE);
        PREF_DEFAULTCTRL_PATH = DEFAULT_PREF.getString("defaultCtrl", net.kdt.pojavlaunch.Tools.CTRLMAP_PATH + "/default.json");
    }

    /** Aura: the button system picked on the "ชุดปุ่ม" page: "AURA", "POJAV" or "FCL". */
    public static String getControlCategory(Context context) {
        net.kdt.pojavlaunch.Tools.init(context);
        String category = DEFAULT_PREF.getString("auraControlCategory", null);
        if (category != null) return category;
        // older builds kept only a Pojav on/off switch
        // Aura: no choice saved yet = Pojav buttons by default (fresh installs)
        return DEFAULT_PREF.getBoolean("auraUsePojav", true) ? "POJAV" : "AURA";
    }

    public static void setControlCategory(Context context, String category) {
        net.kdt.pojavlaunch.Tools.init(context);
        DEFAULT_PREF.edit().putString("auraControlCategory", category).apply();
    }

    public static boolean isPojavCategory(Context context) {
        return "POJAV".equals(getControlCategory(context));
    }

    /** Aura: id of the FCL layout the game shows (null = FCL's first layout). */
    public static String getFclController(Context context) {
        net.kdt.pojavlaunch.Tools.init(context);
        return DEFAULT_PREF.getString("auraFclController", null);
    }

    public static void setFclController(Context context, String id) {
        net.kdt.pojavlaunch.Tools.init(context);
        DEFAULT_PREF.edit().putString("auraFclController", id).apply();
    }

    public static void setDefaultLayout(Context context, String path) {
        net.kdt.pojavlaunch.Tools.init(context);
        DEFAULT_PREF.edit().putString("defaultCtrl", path).apply();
        PREF_DEFAULTCTRL_PATH = path;
    }

    private LauncherPreferences() {}
}
