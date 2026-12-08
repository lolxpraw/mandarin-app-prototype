package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light Theme — Impeccable Editorial Xuan Paper & Cinnabar Seal (WCAG AA+ contrast)
val XuanPaperBackground = Color(0xFFFAF7F1)
val XuanPaperSurface = Color(0xFFF2ECE1)
val XuanPaperSurfaceHigh = Color(0xFFE9E0D1)
val XuanPaperCard = Color(0xFFFFFDF9)
val XuanOutline = Color(0xFFD5C9B6)
val XuanOutlineVariant = Color(0xFFE7DEC9)

val InkPrimary = Color(0xFF1C1917)       // > 14:1 contrast on XuanPaperBackground
val InkSecondary = Color(0xFF574F46)     // > 7.1:1 contrast on XuanPaperBackground
val InkMuted = Color(0xFF70665B)         // > 5.0:1 contrast on XuanPaperBackground

val CinnabarPrimary = Color(0xFFB22E22)
val CinnabarOnPrimary = Color(0xFFFFFBF7)
val CinnabarContainer = Color(0xFFFAE2DC)
val CinnabarOnContainer = Color(0xFF64120B)

val JadeSecondary = Color(0xFF245D44)
val JadeOnSecondary = Color(0xFFF6FBF8)
val JadeContainer = Color(0xFFD8ECE1)
val JadeOnContainer = Color(0xFF103625)

val OchreTertiary = Color(0xFF946924)
val OchreOnTertiary = Color(0xFFFFFCF5)
val OchreContainer = Color(0xFFF5E7CA)
val OchreOnContainer = Color(0xFF47300C)

val IndigoAccentLight = Color(0xFF2B4A66)
val PlumAccentLight = Color(0xFF763550)

// Dark Theme — Warm Sumi Night Ink & Luminous Vermilion (No harsh #000000)
val NightInkBackground = Color(0xFF141210)
val NightInkSurface = Color(0xFF1E1B18)
val NightInkSurfaceHigh = Color(0xFF2C2722)
val NightInkCard = Color(0xFF231F1B)
val NightOutline = Color(0xFF4D443B)
val NightOutlineVariant = Color(0xFF342E28)

val NightPaperText = Color(0xFFF2ECE1)   // > 14:1 contrast on NightInkBackground
val NightPaperMuted = Color(0xFFBDB3A5)  // > 8.1:1 contrast on NightInkBackground

val CinnabarDarkPrimary = Color(0xFFEB7365)
val CinnabarDarkOnPrimary = Color(0xFF3E0A05)
val CinnabarDarkContainer = Color(0xFF5A1A14)
val CinnabarDarkOnContainer = Color(0xFFFFDAD5)

val JadeDarkSecondary = Color(0xFF78C7A0)
val JadeDarkOnSecondary = Color(0xFF0A301F)
val JadeDarkContainer = Color(0xFF183E2E)
val JadeDarkOnContainer = Color(0xFFD6F2E1)

val OchreDarkTertiary = Color(0xFFE2B96E)
val OchreDarkOnTertiary = Color(0xFF382405)
val OchreDarkContainer = Color(0xFF503910)
val OchreDarkOnContainer = Color(0xFFFFEBC5)

val IndigoAccentDark = Color(0xFF8EB8DF)
val PlumAccentDark = Color(0xFFD994B0)

@Composable
fun accentColorForKey(key: String): Color {
    val isDark = LocalIsDarkTheme.current
    return when (key) {
        "jade" -> if (isDark) JadeDarkSecondary else JadeSecondary
        "ochre" -> if (isDark) OchreDarkTertiary else OchreTertiary
        "indigo" -> if (isDark) IndigoAccentDark else IndigoAccentLight
        "plum" -> if (isDark) PlumAccentDark else PlumAccentLight
        else -> if (isDark) CinnabarDarkPrimary else CinnabarPrimary
    }
}

@Composable
fun easyActionAccentColor(): Color =
    if (LocalIsDarkTheme.current) IndigoAccentDark else IndigoAccentLight
