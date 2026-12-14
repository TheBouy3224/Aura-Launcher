package com.movtery.zalithlauncher.utils

import java.util.Locale

/** Aura: pick Thai or English text by the app's current language (non-Thai languages get English). */
fun auraTr(th: String, en: String): String =
    if (Locale.getDefault().language == "th") th else en
