package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ChartPalette(
    val gold: Color,
    val cyan: Color,
    val emerald: Color,
    val rose: Color,
    val violet: Color,
    val gridLine: Color,
    val axisLabel: Color,
    val canvasBg: Color
)

private val DarkChartPalette = ChartPalette(
    gold = PrimeGold,
    cyan = PrimeCyan,
    emerald = PrimeEmerald,
    rose = PrimeRose,
    violet = PrimeViolet,
    gridLine = ObsidianOutlineSubtle,
    axisLabel = TextSecondaryDark,
    canvasBg = Color(0xFF0A101E)
)

private val LightChartPalette = ChartPalette(
    gold = PrimeAmberLight,
    cyan = PrimeCyanLight,
    emerald = PrimeEmeraldLight,
    rose = PrimeRoseLight,
    violet = PrimeVioletLight,
    gridLine = Color(0xFFDDE5F2),
    axisLabel = TextSecondaryLight,
    canvasBg = Color(0xFFF8FAFE)
)

val LocalChartPalette = staticCompositionLocalOf { DarkChartPalette }

private val DarkColorScheme = darkColorScheme(
    primary = PrimeGold,
    onPrimary = OnPrimeGold,
    primaryContainer = PrimeGoldContainer,
    onPrimaryContainer = PrimeGold,
    secondary = PrimeCyan,
    onSecondary = OnPrimeCyan,
    secondaryContainer = PrimeCyanContainer,
    onSecondaryContainer = PrimeCyan,
    tertiary = PrimeEmerald,
    onTertiary = Color(0xFF002116),
    tertiaryContainer = PrimeEmeraldContainer,
    onTertiaryContainer = PrimeEmerald,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = PrimeRose
)

private val LightColorScheme = lightColorScheme(
    primary = PrimeAmberLight,
    onPrimary = Color.White,
    primaryContainer = PrimeAmberContainerLight,
    onPrimaryContainer = Color(0xFF78350F),
    secondary = PrimeCyanLight,
    onSecondary = Color.White,
    secondaryContainer = PrimeCyanContainerLight,
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = PrimeEmeraldLight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = MonographBg,
    onBackground = TextPrimaryLight,
    surface = MonographSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = MonographSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = MonographSurface,
    surfaceContainer = MonographSurfaceVariant,
    surfaceContainerHigh = MonographSurfaceHigh,
    outline = MonographOutline,
    outlineVariant = Color(0xFFD8E1F0),
    error = PrimeRoseLight
)

val PrimeAtlasShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PrimeAtlasTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val chartPalette = if (darkTheme) DarkChartPalette else LightChartPalette

    CompositionLocalProvider(LocalChartPalette provides chartPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PrimeAtlasTypography,
            shapes = PrimeAtlasShapes,
            content = content
        )
    }
}
