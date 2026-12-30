package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NowshadDarkColorScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = VoidBlack,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = TextPrimary,
    secondary = ElectricBlue,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceGlassElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonViolet,
    onTertiary = TextPrimary,
    tertiaryContainer = ColorTokens.TertiaryContainer,
    onTertiaryContainer = TextPrimary,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = DeepNavy,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceGlass,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    outlineVariant = ColorTokens.SubtleBorder,
    error = CrimsonAccent,
    onError = TextPrimary
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF0E334D)
    val TertiaryContainer = androidx.compose.ui.graphics.Color(0xFF2D164E)
    val SubtleBorder = androidx.compose.ui.graphics.Color(0xFF1A2850)
}

val NowshadShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NowshadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NowshadDarkColorScheme,
        typography = NowshadTypography,
        shapes = NowshadShapes,
        content = content
    )
}
