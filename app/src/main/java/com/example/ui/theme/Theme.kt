package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Density Definitions ---
enum class DensityMode {
    COMPACT, COMFORTABLE, SPACIOUS
}

data class DensitySpecs(
    val padding: Dp,
    val gap: Dp,
    val heroTextSize: TextUnit,
    val headlineTextSize: TextUnit,
    val bodyTextSize: TextUnit,
    val monoTextSize: TextUnit
)

val CompactSpecs = DensitySpecs(
    padding = 16.dp,
    gap = 12.dp,
    heroTextSize = 36.sp,
    headlineTextSize = 22.sp,
    bodyTextSize = 14.sp,
    monoTextSize = 8.sp
)

val ComfortableSpecs = DensitySpecs(
    padding = 20.dp,
    gap = 16.dp,
    heroTextSize = 44.sp,
    headlineTextSize = 26.sp,
    bodyTextSize = 15.sp,
    monoTextSize = 9.sp
)

val SpaciousSpecs = DensitySpecs(
    padding = 24.dp,
    gap = 20.dp,
    heroTextSize = 52.sp,
    headlineTextSize = 30.sp,
    bodyTextSize = 16.sp,
    monoTextSize = 10.sp
)

val LocalDensitySpecs = compositionLocalOf { ComfortableSpecs }

// Custom color schemes containing our custom love-letter aesthetic tokens
private val LightColorScheme = lightColorScheme(
    primary = LightAccentForest,
    onPrimary = LightCardBg,
    secondary = LightGold,
    onSecondary = LightTextPrimary,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightCardBg,
    onSurface = LightTextPrimary,
    error = LightDangerRed,
    onError = LightCardBg,
    surfaceVariant = LightSunkenBg,
    onSurfaceVariant = LightTextSecondary,
    outline = LightGold
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccentForest,
    onPrimary = DarkTextPrimary,
    secondary = DarkGold,
    onSecondary = DarkBg,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkCardBg,
    onSurface = DarkTextPrimary,
    error = DarkDangerRed,
    onError = DarkBg,
    surfaceVariant = DarkSunkenBg,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkGold
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    densityMode: DensityMode = DensityMode.COMFORTABLE,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val specs = when (densityMode) {
        DensityMode.COMPACT -> CompactSpecs
        DensityMode.COMFORTABLE -> ComfortableSpecs
        DensityMode.SPACIOUS -> SpaciousSpecs
    }

    CompositionLocalProvider(
        LocalDensitySpecs provides specs
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
