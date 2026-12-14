package com.movtery.zalithlauncher.ui.theme

import android.content.res.Resources
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.movtery.zalithlauncher.setting.LauncherSettings

/**
 * Aura: the app is drawn in Aura red. When the user picks another colour theme,
 * every red is turned to that theme's hue (lightness kept), so the whole app follows.
 */
private const val AURA_HUE = 350f

private data class Accent(val hue: Float, val satScale: Float)

/** Snapshot state, so everything drawn with [auraTint] redraws when the theme changes. */
private var accentState by mutableStateOf(computeAccent())

private fun currentAccent(): Accent? = accentState

/** Called by the app theme whenever the colour settings change. */
fun refreshAuraAccent() {
    accentState = computeAccent()
}

/** null = Aura red (no change) */
private fun computeAccent(): Accent? {
    val seed: Int = when (LauncherSettings.launcherColorTheme.flow.value) {
        ColorThemeType.AURA -> return null
        ColorThemeType.DYNAMIC ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                Resources.getSystem().getColor(android.R.color.system_accent1_500, null)
            else return null
        ColorThemeType.CUSTOM -> LauncherSettings.launcherCustomColor.flow.value
        ColorThemeType.EMBERMIRE -> 0xFFA63A17.toInt()
        ColorThemeType.VELVET_ROSE -> 0xFF9C4A73.toInt()
        ColorThemeType.MISTWAVE -> 0xFF3F8A94.toInt()
        ColorThemeType.GLACIER -> 0xFF0A86B8.toInt()
        ColorThemeType.VERDANTFIELD -> 0xFF8A7F14.toInt()
        ColorThemeType.URBAN_ASH -> 0xFF6E6E70.toInt()
        ColorThemeType.VERDANT_DAWN -> 0xFF1F8A3A.toInt()
    }
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed, hsl)
    // a grey seed gives a grey app; a strong seed keeps Aura's strength
    return Accent(hsl[0], (hsl[1] / 0.75f).coerceIn(0f, 1f))
}

/** Aura red (any alpha) turned to the chosen theme's colour. Greys come back unchanged. */
fun auraTint(argb: Long): Color = auraTint(Color(argb))

fun auraTint(color: Color): Color {
    val accent = currentAccent() ?: return color
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    if (hsl[1] < 0.15f) return color
    hsl[0] = ((hsl[0] - AURA_HUE + accent.hue) % 360f + 360f) % 360f
    hsl[1] = hsl[1] * accent.satScale
    // yellow/green look much brighter than red at the same lightness: darken until no brighter
    // than the Aura red it replaces, so white text on it stays as readable as in Aura
    val maxLum = ColorUtils.calculateLuminance(color.copy(alpha = 1f).toArgb())
    var out = ColorUtils.HSLToColor(hsl)
    while (hsl[2] > 0f && ColorUtils.calculateLuminance(out) > maxLum * 1.05) {
        hsl[2] -= 0.01f
        out = ColorUtils.HSLToColor(hsl)
    }
    return Color(out).copy(alpha = color.alpha)
}

/** Same as [auraTint] for old View code that wants an Int. */
fun auraTintInt(argb: Long): Int = auraTint(argb).toArgb()

/** Every colour of the Aura scheme turned to the chosen theme; errors stay red. */
fun ColorScheme.auraTinted(): ColorScheme {
    if (currentAccent() == null) return this
    return copy(
        primary = auraTint(primary), onPrimary = auraTint(onPrimary),
        primaryContainer = auraTint(primaryContainer), onPrimaryContainer = auraTint(onPrimaryContainer),
        secondary = auraTint(secondary), onSecondary = auraTint(onSecondary),
        secondaryContainer = auraTint(secondaryContainer), onSecondaryContainer = auraTint(onSecondaryContainer),
        tertiary = auraTint(tertiary), onTertiary = auraTint(onTertiary),
        tertiaryContainer = auraTint(tertiaryContainer), onTertiaryContainer = auraTint(onTertiaryContainer),
        inversePrimary = auraTint(inversePrimary),
    )
}
