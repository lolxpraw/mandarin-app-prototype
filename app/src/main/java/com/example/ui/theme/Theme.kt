package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val LightCalligraphyScheme = lightColorScheme(
    primary = CinnabarPrimary,
    onPrimary = CinnabarOnPrimary,
    primaryContainer = CinnabarContainer,
    onPrimaryContainer = CinnabarOnContainer,
    secondary = JadeSecondary,
    onSecondary = JadeOnSecondary,
    secondaryContainer = JadeContainer,
    onSecondaryContainer = JadeOnContainer,
    tertiary = OchreTertiary,
    onTertiary = OchreOnTertiary,
    tertiaryContainer = OchreContainer,
    onTertiaryContainer = OchreOnContainer,
    background = XuanPaperBackground,
    onBackground = InkPrimary,
    surface = XuanPaperCard,
    onSurface = InkPrimary,
    surfaceVariant = XuanPaperSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = XuanPaperCard,
    surfaceContainerLow = XuanPaperBackground,
    surfaceContainer = XuanPaperSurface,
    surfaceContainerHigh = XuanPaperSurfaceHigh,
    outline = XuanOutline,
    outlineVariant = XuanOutlineVariant
)

private val DarkCalligraphyScheme = darkColorScheme(
    primary = CinnabarDarkPrimary,
    onPrimary = CinnabarDarkOnPrimary,
    primaryContainer = CinnabarDarkContainer,
    onPrimaryContainer = CinnabarDarkOnContainer,
    secondary = JadeDarkSecondary,
    onSecondary = JadeDarkOnSecondary,
    secondaryContainer = JadeDarkContainer,
    onSecondaryContainer = JadeDarkOnContainer,
    tertiary = OchreDarkTertiary,
    onTertiary = OchreDarkOnTertiary,
    tertiaryContainer = OchreDarkContainer,
    onTertiaryContainer = OchreDarkOnContainer,
    background = NightInkBackground,
    onBackground = NightPaperText,
    surface = NightInkCard,
    onSurface = NightPaperText,
    surfaceVariant = NightInkSurface,
    onSurfaceVariant = NightPaperMuted,
    surfaceContainerLowest = NightInkBackground,
    surfaceContainerLow = NightInkSurface,
    surfaceContainer = NightInkCard,
    surfaceContainerHigh = NightInkSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant
)

val CalligraphyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SoHanNguTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkCalligraphyScheme else LightCalligraphyScheme
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = CalligraphyShapes,
            content = content
        )
    }
}
