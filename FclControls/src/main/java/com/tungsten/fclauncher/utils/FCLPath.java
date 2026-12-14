package com.tungsten.fclauncher.utils;

import android.content.Context;

import java.io.File;

/** Aura: only the folders FCL's button system uses. Layouts live in the app's own data folder. */
public class FCLPath {
    public static String FILES_DIR;
    public static String CONTROLLER_DIR;
    public static String LT_BACKGROUND_PATH;
    public static String DK_BACKGROUND_PATH;

    public static void loadPaths(Context context) {
        if (CONTROLLER_DIR != null) return;
        FILES_DIR = context.getFilesDir().getAbsolutePath();
        File external = context.getExternalFilesDir(null);
        if (external == null) external = context.getFilesDir();
        CONTROLLER_DIR = new File(external, "control_layouts_fcl").getAbsolutePath();
        new File(CONTROLLER_DIR).mkdirs();
        LT_BACKGROUND_PATH = FILES_DIR + "/background/lt.png";
        DK_BACKGROUND_PATH = FILES_DIR + "/background/dk.png";
    }
}
