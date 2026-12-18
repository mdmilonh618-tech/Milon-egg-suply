package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EggLightColorScheme = lightColorScheme(
    primary = EggRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = EggRoyalBlueSoft,
    onPrimaryContainer = EggRoyalBlueDark,
    secondary = EggEmerald,
    onSecondary = Color.White,
    secondaryContainer = EggEmeraldSoft,
    onSecondaryContainer = EggEmeraldRich,
    tertiary = EggAmber,
    onTertiary = Color.White,
    tertiaryContainer = EggAmberSoft,
    onTertiaryContainer = EggGold,
    background = EggBgLight,
    onBackground = EggInkDark,
    surface = EggSurfaceLight,
    onSurface = EggInkDark,
    surfaceVariant = EggSurfaceVariantLight,
    onSurfaceVariant = EggInkMutedLight,
    surfaceContainerLowest = EggSurfaceLight,
    surfaceContainerLow = EggBgLight,
    surfaceContainer = EggSurfaceLight,
    surfaceContainerHigh = EggSurfaceVariantLight,
    outline = EggBorderLight,
    outlineVariant = EggBorderLight,
    error = EggRed,
    onError = Color.White,
    errorContainer = EggRedSoft,
    onErrorContainer = EggRed
)

private val EggDarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0A192F),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = Color(0xFFFB923C),
    onTertiary = Color(0xFF431407),
    tertiaryContainer = Color(0xFF7C2D12),
    onTertiaryContainer = Color(0xFFFFEDD5),
    background = EggBgDark,
    onBackground = EggInkLight,
    surface = EggSurfaceDark,
    onSurface = EggInkLight,
    surfaceVariant = EggSurfaceVariantDark,
    onSurfaceVariant = EggInkMutedDark,
    surfaceContainerLowest = EggBgDark,
    surfaceContainerLow = EggSurfaceDark,
    surfaceContainer = EggSurfaceDark,
    surfaceContainerHigh = EggSurfaceVariantDark,
    outline = EggBorderDark,
    outlineVariant = EggBorderDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EggSupplyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EggDarkColorScheme else EggLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
