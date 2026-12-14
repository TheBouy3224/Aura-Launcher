package com.tungsten.fcl;

import android.app.Activity;
import android.content.Context;

import java.lang.ref.WeakReference;

/** Aura: holds the context FCL's button code asks for. Set by the screen that shows FCL buttons. */
public final class FCLApp {
    private static Context appContext;
    private static WeakReference<Activity> activity = new WeakReference<>(null);

    public static void setActivity(Activity a) {
        appContext = a.getApplicationContext();
        activity = new WeakReference<>(a);
    }

    public static Activity getActivity() {
        return activity.get();
    }

    public static Context getAppContext() {
        return appContext;
    }
}
