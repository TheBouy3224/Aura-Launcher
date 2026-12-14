/*
 * Aura Launcher - the app's own loading marks (prototype: aura-mockup/1-ใช้จริงแล้ว/loaders.html).
 *  - AuraWordLoader: "AUR" + theme-coloured "A", breathing. For a whole page / big empty area.
 *  - AuraRunBar: thin track with a light running through. For small "still working" spots.
 *  - AuraProgressBar: thin track filled to the known percentage.
 *  - AuraSpinner: small ring, only where neither fits (inside a button or a row).
 * All follow the colour theme through auraTint.
 * Based on ZalithLauncher2, GPL-3.0.
 */

package com.movtery.zalithlauncher.ui.components

import com.movtery.zalithlauncher.utils.auraTr
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.theme.auraTint

private val TrackColor = Color(0xFF24242A)
private val LOADING: String get() = auraTr("กำลังโหลด", "Loading")

/** "AUR" white + theme-coloured glowing "A", the whole word breathing. */
@Composable
fun AuraWordLoader(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 40.sp,
) {
    val pulse by rememberInfiniteTransition(label = "auraWord").animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath",
    )
    val accent = auraTint(0xFFFF2D4A)
    Text(
        text = buildAnnotatedString {
            append("AUR")
            withStyle(SpanStyle(color = accent, shadow = Shadow(auraTint(0xCCE11D48), blurRadius = 28f))) { append("A") }
        },
        modifier = modifier.alpha(pulse).semantics { contentDescription = LOADING },
        color = Color(0xFFF2F2F4),
        fontSize = fontSize,
        fontWeight = FontWeight.Black,
        letterSpacing = fontSize * 0.32f,
        style = TextStyle(),
    )
}

/** Smaller AuraWordLoader for a list/tab area that is still loading. */
@Composable
fun AuraAreaLoader(modifier: Modifier = Modifier) = AuraWordLoader(modifier, fontSize = 30.sp)

/** AuraWordLoader centred in whatever space it is given. */
@Composable
fun AuraWordLoaderBox(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 40.sp,
) {
    Box(modifier, contentAlignment = Alignment.Center) { AuraWordLoader(fontSize = fontSize) }
}

/** Thin track with a theme-coloured light running through (no known percentage). */
@Composable
fun AuraRunBar(
    modifier: Modifier = Modifier.fillMaxWidth(),
    height: Dp = 4.dp,
) {
    val t by rememberInfiniteTransition(label = "auraRun").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing)),
        label = "run",
    )
    val a = auraTint(0xFFE11D48)
    val b = auraTint(0xFFFF4D6D)
    Canvas(modifier.height(height).semantics { contentDescription = LOADING }) {
        val r = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(TrackColor, cornerRadius = r)
        val seg = size.width * 0.35f
        val x = -seg + (size.width + seg) * t
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, a, b, Color.Transparent), startX = x, endX = x + seg),
            topLeft = Offset(x, 0f), size = Size(seg, size.height), cornerRadius = r,
        )
    }
}

/** Thin track filled to [progress] (0..1). */
@Composable
fun AuraProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier.fillMaxWidth(),
    height: Dp = 4.dp,
) {
    val a = auraTint(0xFFE11D48)
    Canvas(modifier.height(height)) {
        val r = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(TrackColor, cornerRadius = r)
        val w = size.width * progress().coerceIn(0f, 1f)
        if (w > 0f) drawRoundRect(a, size = Size(w, size.height), cornerRadius = r)
    }
}

/** Small spinning ring, for spots too small for the bar or the word (buttons, rows). */
@Composable
fun AuraSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Dp = 3.dp,
) {
    val angle by rememberInfiniteTransition(label = "auraSpin").animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing)),
        label = "spin",
    )
    val a = auraTint(0xFFE11D48)
    Canvas(modifier.size(size).semantics { contentDescription = LOADING }) {
        val s = strokeWidth.toPx()
        val arcSize = Size(this.size.width - s, this.size.height - s)
        val tl = Offset(s / 2, s / 2)
        drawArc(TrackColor, 0f, 360f, false, tl, arcSize, style = Stroke(s))
        drawArc(a, angle, 90f, false, tl, arcSize, style = Stroke(s, cap = StrokeCap.Round))
    }
}
