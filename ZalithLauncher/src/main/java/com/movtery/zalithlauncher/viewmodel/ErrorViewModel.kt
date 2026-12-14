/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.viewmodel

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.android.material.button.MaterialButton
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.AndroidStringText
import com.movtery.zalithlauncher.ui.theme.showThemed
import com.movtery.zalithlauncher.ui.toAndroidString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ErrorViewModel : ViewModel() {
    private val _errorEvents = MutableSharedFlow<ThrowableMessage>()
    val errorEvents: SharedFlow<ThrowableMessage> = _errorEvents

    fun showError(message: ThrowableMessage) {
        viewModelScope.launch {
            _errorEvents.emit(message)
        }
    }

    /**
     * 通用的错误信息展示对话框
     */
    suspend fun showErrorDialog(
        context: Context,
        tm: ThrowableMessage
    ) {
        withContext(Dispatchers.Main) {
            //展示一个一次性的错误信息对话框
            MaterialAlertDialogBuilder(context)
                .setTitle(tm.title.toAndroidString(context))
                .setMessage(tm.message.toAndroidString(context))
                .setPositiveButton(R.string.generic_confirm) { dialog, _ ->
                    dialog.dismiss()
                }.setCancelable(false)
                .showThemed()
                .auraErrorLook()
        }
    }

    /** Aura: bold title + red rounded "ตกลง" button (aura-mockup/1-ใช้จริงแล้ว/login-dialogs.html, dialog 3) */
    private fun AlertDialog.auraErrorLook() {
        val dp = context.resources.displayMetrics.density
        findViewById<TextView>(androidx.appcompat.R.id.alertTitle)?.apply {
            textSize = 20f
            setTypeface(typeface, Typeface.BOLD)
        }
        findViewById<TextView>(android.R.id.message)?.setLineSpacing(4 * dp, 1f)
        (getButton(AlertDialog.BUTTON_POSITIVE) as? MaterialButton)?.apply {
            backgroundTintList = ColorStateList.valueOf(0xFFE0243F.toInt())
            setTextColor(Color.WHITE)
            post { setTextColor(Color.WHITE) } // the shared show-listener recolours it pink after this
            cornerRadius = (26 * dp).toInt()
            minHeight = (52 * dp).toInt()
            minimumHeight = (52 * dp).toInt()
            setPadding((28 * dp).toInt(), paddingTop, (28 * dp).toInt(), paddingBottom)
            setTypeface(typeface, Typeface.BOLD)
        }
    }

    data class ThrowableMessage(val title: AndroidStringText, val message: AndroidStringText)
}