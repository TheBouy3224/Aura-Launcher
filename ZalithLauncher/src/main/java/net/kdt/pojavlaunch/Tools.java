package net.kdt.pojavlaunch;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.movtery.zalithlauncher.path.PathManager;

import net.kdt.pojavlaunch.prefs.LauncherPreferences;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Aura: the parts of Pojav's Tools that the button system uses. */
public final class Tools {
    public static final Gson GLOBAL_GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    public static String CTRLMAP_PATH;
    public static DisplayMetrics currentDisplayMetrics;

    /** Call before any Pojav control view is created. */
    public static void init(Context context) {
        currentDisplayMetrics = context.getResources().getDisplayMetrics();
        //first guess of the button area; ControlLayout corrects it to its real size
        if (org.lwjgl.glfw.CallbackBridge.physicalWidth <= 0) {
            org.lwjgl.glfw.CallbackBridge.physicalWidth = Math.max(currentDisplayMetrics.widthPixels, currentDisplayMetrics.heightPixels);
            org.lwjgl.glfw.CallbackBridge.physicalHeight = Math.min(currentDisplayMetrics.widthPixels, currentDisplayMetrics.heightPixels);
        }
        if (CTRLMAP_PATH == null) {
            File dir = new File(PathManager.DIR_FILES_EXTERNAL, "control_layouts_pojav");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            CTRLMAP_PATH = dir.getAbsolutePath();
        }
        File def = new File(CTRLMAP_PATH, "default.json");
        if (!def.exists()) {
            try (InputStream in = context.getAssets().open("pojav/default.json")) {
                write(def.getAbsolutePath(), read(in));
            } catch (IOException e) {
                Log.e("AuraPojavControls", "default layout copy failed", e);
            }
        }
        LauncherPreferences.init(context);
    }

    public static float dpToPx(float dp) {
        return dp * currentDisplayMetrics.density;
    }

    public static float pxToDp(float px) {
        return px / currentDisplayMetrics.density;
    }

    public static boolean isValidString(String string) {
        return string != null && !string.isEmpty();
    }

    public static void runOnUiThread(Runnable runnable) {
        MAIN_HANDLER.post(runnable);
    }

    public static String read(InputStream is) throws IOException {
        try (InputStream in = is) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    public static String read(String path) throws IOException {
        return read(new FileInputStream(path));
    }

    public static String read(File path) throws IOException {
        return read(new FileInputStream(path));
    }

    public static void write(String path, String content) throws IOException {
        File file = new File(path);
        File parent = file.getParentFile();
        //noinspection ResultOfMethodCallIgnored
        if (parent != null) parent.mkdirs();
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static void showError(Context ctx, Throwable e) {
        showError(ctx, e, false);
    }

    public static void showError(Context ctx, Throwable e, boolean exitIfOk) {
        Log.e("AuraPojavControls", "error", e);
        runOnUiThread(() -> Toast.makeText(ctx, String.valueOf(e.getMessage()), Toast.LENGTH_LONG).show());
    }

    private Tools() {}
}
