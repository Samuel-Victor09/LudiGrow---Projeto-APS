package com.ludigrow.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object LudiColors {
    val BgPage = Color(0xFFF1F5F9)
    val CardLight = Color(0xFFFFFFFF)
    val BorderLight = Color(0xFFE2E8F0)
    val CyanPrimary = Color(0xFF0284C7)
    val CyanLightBg = Color(0xFFF0F9FF)
    val PurplePrimary = Color(0xFF7C3AED)
    val PurpleLightBg = Color(0xFFFAF5FF)
    val PurpleBorder = Color(0xFFE9D5FF)
    val GreenPrimary = Color(0xFF059669)
    val GreenLightBg = Color(0xFFECFDF5)
    val AmberBg = Color(0xFFFFFBEB)
    val AmberBorder = Color(0xFFFDE68A)
    val AmberText = Color(0xFF78350F)
    val TextDark = Color(0xFF0F172A)
    val TextMuted = Color(0xFF64748B)
}

private val LudiLightColorScheme = lightColorScheme(
    primary = LudiColors.CyanPrimary,
    onPrimary = Color.White,
    primaryContainer = LudiColors.CyanLightBg,
    onPrimaryContainer = LudiColors.CyanPrimary,
    secondary = LudiColors.PurplePrimary,
    onSecondary = Color.White,
    secondaryContainer = LudiColors.PurpleLightBg,
    onSecondaryContainer = LudiColors.PurplePrimary,
    tertiary = LudiColors.GreenPrimary,
    onTertiary = Color.White,
    background = LudiColors.BgPage,
    onBackground = LudiColors.TextDark,
    surface = LudiColors.CardLight,
    onSurface = LudiColors.TextDark,
    surfaceVariant = Color(0xFFF8FAFC),
    onSurfaceVariant = LudiColors.TextMuted,
    outline = LudiColors.BorderLight
)

@Composable
fun LudiGrowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LudiLightColorScheme,
        content = content
    )
}