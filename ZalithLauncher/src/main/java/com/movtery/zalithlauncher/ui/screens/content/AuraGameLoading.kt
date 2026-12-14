/*
 * Aura Launcher - game window "loading" screen: black with a breathing red AURA,
 * continuing the end of the punch scene (assets/aura/punch.html) until the game draws.
 * Based on ZalithLauncher2, GPL-3.0.
 */

package com.movtery.zalithlauncher.ui.screens.content

import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun AuraGameLoading() {
    // Aura: same mark as the home logo - white "AUR", theme-coloured "A"
    com.movtery.zalithlauncher.ui.components.AuraWordLoaderBox(Modifier.fillMaxSize().background(Color.Black))
}
