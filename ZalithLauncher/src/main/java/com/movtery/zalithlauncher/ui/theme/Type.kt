package com.movtery.zalithlauncher.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Aura: dialog titles (titleLarge) are bold and a bit smaller, like the parts-kit mockup
val AppTypography = Typography().let {
    it.copy(titleLarge = it.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp))
}
