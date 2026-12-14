package com.movtery.zalithlauncher.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.movtery.zalithlauncher.ui.components.AuraWordLoaderBox

/** Aura: a page still loading shows the breathing AURA mark (was app icon + wavy bar). */
@Composable
fun EmptyLoadingScreen(
    modifier: Modifier = Modifier,
) {
    AuraWordLoaderBox(modifier.fillMaxSize())
}
