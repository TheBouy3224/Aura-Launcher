@file:JvmName("AndroidUtilKt")

package com.mio.util

import android.content.res.Resources

/** Size of the area FCL's buttons are laid out in. The screen showing FCL buttons sets it. */
object FclScreen {
    @JvmField var width = -1
    @JvmField var height = -1
}

fun getScreenWidth(): Int =
    if (FclScreen.width > 0) FclScreen.width else Resources.getSystem().displayMetrics.widthPixels

fun getScreenHeight(): Int =
    if (FclScreen.height > 0) FclScreen.height else Resources.getSystem().displayMetrics.heightPixels
