package com.cowdrums.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Minimalist dark studio palette inspired by Spellchord:
 * Deep charcoal/obsidian surfaces (#121212..#25252D) with Spellchord green (#68D391).
 */
object CowColors {
    val BgDark = Color(0xFF121212)
    val SurfacePanel = Color(0xFF18181B)
    val SurfaceCard = Color(0xFF1E1E24)
    val SurfaceElevated = Color(0xFF25252D)
    val BorderSubtle = Color(0xFF2E2E38)

    val TextPrimary = Color(0xFFF4F4F6)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextMuted = Color(0xFF71717A)

    val AccentGreen = Color(0xFF68D391)
    val AccentGreenDim = Color(0xFF3D9963)
    val OnAccent = Color(0xFF0E1416)
    val AccentRed = Color(0xFFE53935)

    // Backwards-compatible aliases mapped to the dark + Spellchord green palette
    val AccentOrange = AccentGreen
    val AccentOrangeDim = AccentGreenDim
    val AccentAmber = AccentGreen
    val AccentCoral = AccentRed
    val AccentCyan = AccentGreen
    val AccentViolet = AccentGreen
    val AccentPink = AccentGreen
}

private val CowDarkColorScheme = darkColorScheme(
    primary = CowColors.AccentGreen,
    onPrimary = CowColors.OnAccent,
    secondary = CowColors.AccentGreen,
    onSecondary = CowColors.OnAccent,
    tertiary = CowColors.AccentGreen,
    onTertiary = CowColors.OnAccent,
    background = CowColors.BgDark,
    onBackground = CowColors.TextPrimary,
    surface = CowColors.SurfacePanel,
    onSurface = CowColors.TextPrimary,
    surfaceVariant = CowColors.SurfaceCard,
    onSurfaceVariant = CowColors.TextSecondary,
    outline = CowColors.BorderSubtle
)

@Composable
fun CowDrumsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CowDarkColorScheme,
        content = content
    )
}
