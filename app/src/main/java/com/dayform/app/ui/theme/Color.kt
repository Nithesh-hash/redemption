package com.dayform.app.ui.theme

import androidx.compose.ui.graphics.Color

object DayFormColors {
    // Primary Brand Colours
    val DeepBurgundy = Color(0xFF76243D)
    val CherryRed = Color(0xFFB83A50)
    val DustyRose = Color(0xFFD98C96)
    val MustardYellow = Color(0xFFE8B84F)
    val BurntOrange = Color(0xFFD97842)
    val ForestGreen = Color(0xFF386B52)
    val Teal = Color(0xFF4C9290)
    val Lavender = Color(0xFFA997CB)
    val CobaltBlue = Color(0xFF5276B8)

    // Background / Paper Colours
    val WarmIvory = Color(0xFFFFF9F0)
    val SoftPeach = Color(0xFFFCE8DD)
    val PaleLavender = Color(0xFFF0EAF8)
    val SoftYellow = Color(0xFFFFF2CF)
    val PaleMint = Color(0xFFE6F1E8)
    val LightRose = Color(0xFFF8E4E8)
    val PaperCream = Color(0xFFFDF3E4)
    val SoftBlue = Color(0xFFE8EFF9)

    // Text Colours
    val TextPrimary = Color(0xFF29232A)
    val TextSecondary = Color(0xFF716773)
    val TextMuted = Color(0xFF9B9198)

    // Editorial Borders & Dividers
    val Hairline = Color(0xFFE5D8CC)
    val StrongBorder = Color(0xFF3A2E37)

    // Coordinated Accent Pairs (Accent + Soft Pastel Surface)
    data class AccentPair(
        val key: String,
        val label: String,
        val accent: Color,
        val surface: Color,
        val onAccent: Color = WarmIvory
    )

    val BrandAccents: List<AccentPair> = listOf(
        AccentPair("burgundy", "Deep Burgundy", DeepBurgundy, LightRose),
        AccentPair("cherry", "Cherry Coral", CherryRed, SoftPeach),
        AccentPair("mustard", "Mustard Gold", MustardYellow, SoftYellow, TextPrimary),
        AccentPair("orange", "Burnt Orange", BurntOrange, SoftPeach),
        AccentPair("forest", "Forest Green", ForestGreen, PaleMint),
        AccentPair("teal", "Retro Teal", Teal, PaleMint),
        AccentPair("lavender", "Editorial Lavender", Lavender, PaleLavender, TextPrimary),
        AccentPair("cobalt", "Cobalt Blue", CobaltBlue, SoftBlue),
        AccentPair("rose", "Dusty Rose", DustyRose, LightRose, TextPrimary)
    )

    fun accentByKey(key: String?): AccentPair {
        return BrandAccents.firstOrNull { it.key == key } ?: BrandAccents.first()
    }

    fun accentFromHex(hex: Long?): AccentPair {
        if (hex == null) return BrandAccents.first()
        val color = Color(hex)
        return BrandAccents.firstOrNull { it.accent == color }
            ?: AccentPair("custom", "Custom", color, SoftPeach)
    }

    fun pastelForAccent(accent: Color): Color {
        return when (accent) {
            DeepBurgundy -> LightRose
            CherryRed -> LightRose
            DustyRose -> LightRose
            MustardYellow -> SoftYellow
            BurntOrange -> SoftPeach
            ForestGreen -> PaleMint
            Teal -> PaleMint
            Lavender -> PaleLavender
            CobaltBlue -> SoftBlue
            else -> SoftPeach
        }
    }

    fun readableOn(background: Color): Color {
        val luminance = (0.299f * background.red + 0.587f * background.green + 0.114f * background.blue)
        return if (luminance > 0.58f) TextPrimary else WarmIvory
    }
}
