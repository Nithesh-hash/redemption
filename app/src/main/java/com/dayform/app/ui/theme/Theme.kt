package com.dayform.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class DayFormThemeTokens(
    val accentKey: String = "burgundy",
    val primaryAccent: Color = DayFormColors.DeepBurgundy,
    val primaryAccentSurface: Color = DayFormColors.LightRose,
    val onPrimaryAccent: Color = DayFormColors.WarmIvory,
    val fontScale: Float = 1.0f
)

val LocalDayFormTokens = staticCompositionLocalOf { DayFormThemeTokens() }

@Composable
fun DayFormTheme(
    accentKey: String = "burgundy",
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val accentPair = DayFormColors.accentByKey(accentKey)
    val tokens = DayFormThemeTokens(
        accentKey = accentPair.key,
        primaryAccent = accentPair.accent,
        primaryAccentSurface = accentPair.surface,
        onPrimaryAccent = accentPair.onAccent,
        fontScale = fontScale
    )

    // Light mode ONLY — no dark theme exists in DAYFORM.
    val colorScheme = lightColorScheme(
        primary = accentPair.accent,
        onPrimary = accentPair.onAccent,
        primaryContainer = accentPair.surface,
        onPrimaryContainer = DayFormColors.TextPrimary,
        secondary = DayFormColors.Teal,
        onSecondary = DayFormColors.WarmIvory,
        secondaryContainer = DayFormColors.PaleMint,
        onSecondaryContainer = DayFormColors.TextPrimary,
        tertiary = DayFormColors.MustardYellow,
        onTertiary = DayFormColors.TextPrimary,
        tertiaryContainer = DayFormColors.SoftYellow,
        onTertiaryContainer = DayFormColors.TextPrimary,
        background = DayFormColors.WarmIvory,
        onBackground = DayFormColors.TextPrimary,
        surface = DayFormColors.WarmIvory,
        onSurface = DayFormColors.TextPrimary,
        surfaceVariant = DayFormColors.PaperCream,
        onSurfaceVariant = DayFormColors.TextSecondary,
        outline = DayFormColors.Hairline,
        outlineVariant = DayFormColors.Hairline,
        error = DayFormColors.CherryRed,
        onError = DayFormColors.WarmIvory,
        errorContainer = DayFormColors.LightRose,
        onErrorContainer = DayFormColors.TextPrimary
    )

    CompositionLocalProvider(LocalDayFormTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildDayFormTypography(fontScale),
            content = content
        )
    }
}
