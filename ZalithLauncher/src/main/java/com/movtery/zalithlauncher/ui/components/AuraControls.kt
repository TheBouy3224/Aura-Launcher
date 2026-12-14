package com.movtery.zalithlauncher.ui.components

import com.movtery.zalithlauncher.ui.theme.auraTint

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R

/*
 * Aura: the app's own on/off switch, checkbox and radio (prototype aura-mockup/1-ใช้จริงแล้ว/aura-parts-kit.html, items 1-3).
 * Same parameters as the Material ones so screens can swap them in with an import alias;
 * the Material `colors` arguments are accepted but ignored, every control uses the Aura black/red.
 */

private val AuraCtlRed: Color get() = auraTint(0xFFE0243F)
private val AuraCtlTrack = Color(0xFF2A2A30)
private val AuraCtlBox = Color(0xFF1D1D22)
private val AuraCtlEdge = Color(0xFF34343B)
private val AuraCtlKnobOff = Color(0xFFB8B8C0)
private val AuraCtlEdgeOff = Color(0xFF55555E)

/** Small flat switch: grey track when off, red track + white knob when on */
@Composable
fun AuraSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null
) {
    val track by animateColorAsState(if (checked) AuraCtlRed else AuraCtlTrack)
    val knob by animateColorAsState(if (checked) Color.White else AuraCtlKnobOff)
    val knobX by animateDpAsState(if (checked) 20.dp else 3.dp)
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = interactionSource,
            indication = null,
            onValueChange = onCheckedChange
        )
    } else Modifier
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(toggle),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 23.dp)
                .alpha(if (enabled) 1f else 0.35f)
                .clip(CircleShape)
                .background(track)
                // Aura: visible edge when off, so an off switch doesn't vanish on the dark card (settings.html)
                .border(2.dp, if (checked) track else AuraCtlEdgeOff, CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = knobX, y = 3.dp)
                    .size(17.dp)
                    .clip(CircleShape)
                    .background(knob)
            )
        }
    }
}

/** Rounded dark box, red with a tick when checked */
@Composable
fun AuraCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: CheckboxColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val bg by animateColorAsState(if (checked) AuraCtlRed else AuraCtlBox)
    val edge by animateColorAsState(if (checked) AuraCtlRed else AuraCtlEdge)
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Checkbox,
            interactionSource = interactionSource,
            indication = null,
            onValueChange = onCheckedChange
        )
    } else Modifier
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(toggle),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .alpha(if (enabled) 1f else 0.35f)
                .clip(RoundedCornerShape(6.dp))
                .background(bg)
                .border(1.5.dp, edge, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    modifier = Modifier.size(14.dp),
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}

/** Dark circle; selected = red ring with a red dot */
@Composable
fun AuraRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: RadioButtonColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val edge by animateColorAsState(if (selected) AuraCtlRed else AuraCtlEdge)
    val dot by animateDpAsState(if (selected) 10.dp else 0.dp)
    val select = if (onClick != null) {
        Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else Modifier
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(select),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .alpha(if (enabled) 1f else 0.35f)
                .clip(CircleShape)
                .background(AuraCtlBox)
                .border(1.5.dp, edge, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(dot).clip(CircleShape).background(AuraCtlRed))
        }
    }
}

/*
 * Aura top tabs (aura-parts-kit.html item 5): a dark rounded segment bar, every tab gets an equal
 * share and its full name; the selected one is red-soft. Same call shape as Material
 * SecondaryTabRow/Tab so screens swap them in with an import alias (containerColor is ignored).
 */
@Composable
fun AuraTabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    tabs: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF141418))
            .border(1.dp, AuraCtlTrack, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        content = tabs
    )
}

@Composable
fun RowScope.AuraTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null
) {
    val color = if (selected) auraTint(0xFFFF8A9B) else Color(0xFF999999)
    Row(
        modifier = modifier
            .weight(1f)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) auraTint(0xFF2A0F16) else Color.Transparent)
            .selectable(selected = selected, enabled = enabled, role = Role.Tab, onClick = onClick)
            .alpha(if (enabled) 1f else 0.35f)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(
            LocalContentColor provides color,
            LocalTextStyle provides MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        ) {
            icon?.invoke()
            text?.invoke()
        }
    }
}

/*
 * Aura: the app font draws the arrow characters ↑ ← → ↓ ↖ ↗ ↘ ↙ as wrong letters (ij, IJ, ŉ ...),
 * so arrow labels are drawn as a rotated arrow icon instead. Returns false when [text] is not an arrow.
 */
private val AuraArrowAngles = mapOf(
    "↑" to 0f, "↗" to 45f, "→" to 90f, "↘" to 135f,
    "↓" to 180f, "↙" to 225f, "←" to 270f, "↖" to 315f
)

@Composable
fun AuraArrowLabel(text: String, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 20.dp): Boolean {
    val angle = AuraArrowAngles[text] ?: return false
    Icon(
        painter = painterResource(R.drawable.ic_arrow_upward),
        contentDescription = text,
        modifier = modifier.size(size).rotate(angle)
    )
    return true
}

