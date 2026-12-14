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

package com.movtery.zalithlauncher.game.account.microsoft

import android.net.Uri
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "MicrosoftLoginBridge"

/**
 * Bridges the Live Connect (v1) OAuth redirect captured by the built-in WebView
 * back to the login coroutine.
 *
 * Live Connect v1 redirects to [REDIRECT_URI], a normal https URL that cannot be
 * captured by the system browser, so the v1 flow always logs in through the
 * built-in browser and delivers the authorization code through this object.
 */
object MicrosoftLoginBridge {
    /** Redirect URI registered for the legacy Minecraft launcher client id. */
    const val REDIRECT_URI = "https://login.live.com/oauth20_desktop.srf"

    data class RedirectResult(
        val code: String? = null,
        val error: String? = null,
        val errorDescription: String? = null
    )

    private val _result = MutableStateFlow<RedirectResult?>(null)
    val result: StateFlow<RedirectResult?> = _result.asStateFlow()

    /** The last redirected URL, used to avoid handling the same redirect twice. */
    @Volatile
    private var lastHandledUrl: String? = null

    /**
     * Called by the built-in WebView whenever a URL is about to be loaded.
     *
     * @return `true` when [url] is the OAuth redirect, so the WebView should stop loading it
     */
    fun intercept(url: String): Boolean {
        if (!url.startsWith(REDIRECT_URI, ignoreCase = true)) return false
        if (url == lastHandledUrl) return true
        lastHandledUrl = url

        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return true
        var code = uri.getQueryParameter("code")
        var error = uri.getQueryParameter("error")
        var errorDescription = uri.getQueryParameter("error_description")

        // Some responses put the parameters in the fragment instead of the query.
        if (code.isNullOrBlank() && error.isNullOrBlank()) {
            uri.fragment?.split('&')?.forEach { pair ->
                val index = pair.indexOf('=')
                val key = if (index >= 0) pair.substring(0, index) else pair
                val value = if (index >= 0) Uri.decode(pair.substring(index + 1)) else ""
                when (key) {
                    "code" -> code = value
                    "error" -> error = value
                    "error_description" -> errorDescription = value
                }
            }
        }

        if (code.isNullOrBlank() && error.isNullOrBlank()) {
            Logger.debug(TAG, "OAuth redirect without code or error, ignoring")
            return true
        }

        Logger.debug(TAG, "Captured OAuth redirect: error = $error")
        _result.value = RedirectResult(
            code = code,
            error = error,
            errorDescription = errorDescription
        )
        return true
    }

    fun clear() {
        _result.value = null
        lastHandledUrl = null
    }
}
