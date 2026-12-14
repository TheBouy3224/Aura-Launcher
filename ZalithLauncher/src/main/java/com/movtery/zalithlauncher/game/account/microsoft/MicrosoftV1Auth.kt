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
import com.movtery.zalithlauncher.game.account.AccountLoginException
import com.movtery.zalithlauncher.game.account.LoginApiError
import com.movtery.zalithlauncher.game.account.LoginError
import com.movtery.zalithlauncher.game.account.LoginStage
import com.movtery.zalithlauncher.game.account.microsoft.models.TokenResponse
import com.movtery.zalithlauncher.game.account.toAccountLoginException
import com.movtery.zalithlauncher.utils.logging.Logger
import com.movtery.zalithlauncher.utils.network.submitForm
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.Parameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private const val TAG = "MicrosoftV1Auth"

/**
 * Live Connect (v1) endpoints used by the legacy Minecraft launcher client id.
 * This is the flow the desktop Minecraft launcher used before Microsoft Entra (v2).
 */
private const val AUTHORIZE_URL = "https://login.live.com/oauth20_authorize.srf"
private const val TOKEN_URL = "https://login.live.com/oauth20_token.srf"
internal const val SCOPE = "service::user.auth.xboxlive.com::MBI_SSL" // Aura: also used by the refresh request

/** Give up waiting for the browser sign-in after this long. */
private const val LOGIN_TIMEOUT_MS = 10 * 60 * 1000L

/** How long to wait for the built-in browser screen to appear before assuming it never opened. */
private const val WEB_SCREEN_APPEAR_TIMEOUT_MS = 15 * 1000L

/**
 * Builds the Live Connect v1 authorize URL. The redirect URI must match the token request.
 */
fun buildV1AuthorizeUrl(clientId: String): String = Uri.parse(AUTHORIZE_URL).buildUpon()
    .appendQueryParameter("client_id", clientId)
    .appendQueryParameter("response_type", "code")
    .appendQueryParameter("scope", SCOPE)
    .appendQueryParameter("redirect_uri", MicrosoftLoginBridge.REDIRECT_URI)
    .build()
    .toString()

/**
 * Exchanges the authorization code returned by the built-in browser for an access token
 * and a refresh token.
 */
suspend fun exchangeV1Code(code: String, clientId: String): TokenResponse = try {
    Logger.debug(TAG, "Exchanging the Live Connect authorization code for tokens")
    submitForm<TokenResponse>(
        url = TOKEN_URL,
        parameters = Parameters.build {
            append("client_id", clientId)
            append("code", code)
            append("grant_type", "authorization_code")
            append("redirect_uri", MicrosoftLoginBridge.REDIRECT_URI)
            append("scope", SCOPE)
        }
    )
} catch (e: ResponseException) {
    throw e.toAccountLoginException(LoginStage.MICROSOFT_TOKEN)
}

/**
 * Waits until the built-in browser captures the OAuth redirect.
 *
 * @param checkIfInWebScreen tells whether the built-in browser screen is currently shown
 * @param onUserLeftWebScreen called once when the user navigates away before finishing
 * @return the authorization code from the redirect
 */
suspend fun awaitV1AuthorizationCode(
    checkIfInWebScreen: () -> Boolean,
    onUserLeftWebScreen: () -> Unit
): String {
    val start = System.currentTimeMillis()
    val deadline = start + LOGIN_TIMEOUT_MS

    // Navigation to the built-in browser is asynchronous, so wait for the screen to appear.
    while (!checkIfInWebScreen()) {
        if (System.currentTimeMillis() - start > WEB_SCREEN_APPEAR_TIMEOUT_MS) {
            throw HttpRequestTimeoutException("Microsoft sign-in page was not opened", deadline)
        }
        delay(100)
    }

    var leftNotified = false
    while (System.currentTimeMillis() < deadline) {
        val redirect = MicrosoftLoginBridge.result.value
        if (redirect != null) {
            val error = redirect.error
            if (!error.isNullOrBlank()) {
                throw AccountLoginException(
                    LoginError.Api(
                        stage = LoginStage.MICROSOFT_TOKEN,
                        // Live Connect reports authorization failures as a redirect, not an HTTP status.
                        // Use 400 so this is still treated as a server-side rejection rather than a network error.
                        httpStatus = 400,
                        response = LoginApiError(
                            code = error,
                            message = redirect.errorDescription?.takeIf { it.isNotBlank() } ?: error
                        )
                    )
                )
            }
            redirect.code?.takeIf { it.isNotBlank() }?.let { return it }
        }

        if (!checkIfInWebScreen()) {
            if (!leftNotified) {
                leftNotified = true
                onUserLeftWebScreen()
            }
            throw CancellationException("Microsoft sign-in was cancelled because the user left the web page")
        }

        delay(200)
    }

    throw HttpRequestTimeoutException("Microsoft sign-in timed out", deadline)
}
