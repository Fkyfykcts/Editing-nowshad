package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val VoidBlack = Color(0xFF040712)
val DeepNavy = Color(0xFF090F24)
val MidnightIndigo = Color(0xFF0E1734)
val SurfaceGlass = Color(0xFF111B3A)
val SurfaceGlassElevated = Color(0xFF17244A)
val SurfaceBorder = Color(0xFF283A6E)

val CyanGlow = Color(0xFF22D3EE)
val ElectricBlue = Color(0xFF3B82F6)
val NeonViolet = Color(0xFFA855F7)
val MagentaPulse = Color(0xFFEC4899)
val NeonEmerald = Color(0xFF10B981)
val GoldAccent = Color(0xFFF59E0B)
val CrimsonAccent = Color(0xFFF43F5E)

val TextPrimary = Color(0xFFF4F7FF)
val TextSecondary = Color(0xFF9EB0D6)
val TextMuted = Color(0xFF6B7FA6)

val PrimaryGlowBrush = Brush.linearGradient(
    colors = listOf(CyanGlow, ElectricBlue, NeonViolet)
)

val SurfaceAmbientBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF070C1F),
        VoidBlack,
        Color(0xFF060B1A)
    )
)

val GlassCardBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xCC162347),
        Color(0xB30B132B)
    )
)

val GlassBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color(0x6622D3EE),
        Color(0x333B82F6),
        Color(0x55A855F7)
    )
)
