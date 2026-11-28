package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
data class TypeNovaColors(
    val isDark: Boolean,
    val neonCyan: Color,
    val electricBlue: Color,
    val electricPurple: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val textMuted: Color,
    val untypedChar: Color,
    val cursorBg: Color
)

val LocalTypeNovaColors = staticCompositionLocalOf {
    TypeNovaColors(
        isDark = true,
        neonCyan = NeonCyan,
        electricBlue = ElectricBlue,
        electricPurple = ElectricPurple,
        success = EmeraldHit,
        warning = AmberGold,
        danger = LaserCrimson,
        cardElevated = NavySurfaceElevated,
        cardBorder = NavyOutline,
        textMuted = DarkTextSecondary,
        untypedChar = Color(0xFF64748B),
        cursorBg = NeonCyan.copy(alpha = 0.22f)
    )
}

private val TypeNovaDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DarkOnPrimary,
    primaryContainer = Color(0xFF0A2E44),
    onPrimaryContainer = NeonCyan,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF16274B),
    onSecondaryContainer = Color(0xFFBFDBFE),
    tertiary = ElectricPurple,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2B184B),
    onTertiaryContainer = Color(0xFFE9D5FF),
    background = DeepNavy,
    onBackground = DarkTextPrimary,
    surface = NavySurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = NavyOutline,
    error = LaserCrimson,
    onError = Color.White
)

private val TypeNovaLightColorScheme = lightColorScheme(
    primary = LightCyanPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF075985),
    secondary = LightBlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = LightPurpleTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF4C1D95),
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val TypeNovaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun TypeNovaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TypeNovaDarkColorScheme else TypeNovaLightColorScheme
    val extras = if (darkTheme) {
        TypeNovaColors(
            isDark = true,
            neonCyan = NeonCyan,
            electricBlue = ElectricBlue,
            electricPurple = ElectricPurple,
            success = EmeraldHit,
            warning = AmberGold,
            danger = LaserCrimson,
            cardElevated = NavySurfaceElevated,
            cardBorder = NavyOutline,
            textMuted = DarkTextSecondary,
            untypedChar = Color(0xFF64748B),
            cursorBg = NeonCyan.copy(alpha = 0.24f)
        )
    } else {
        TypeNovaColors(
            isDark = false,
            neonCyan = LightCyanPrimary,
            electricBlue = LightBlueSecondary,
            electricPurple = LightPurpleTertiary,
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            danger = Color(0xFFDC2626),
            cardElevated = LightSurfaceElevated,
            cardBorder = LightOutline,
            textMuted = LightTextSecondary,
            untypedChar = Color(0xFF94A3B8),
            cursorBg = LightCyanPrimary.copy(alpha = 0.18f)
        )
    }

    CompositionLocalProvider(LocalTypeNovaColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TypeNovaTypography,
            shapes = TypeNovaShapes,
            content = content
        )
    }
}
