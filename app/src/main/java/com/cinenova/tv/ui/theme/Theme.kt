package com.cinenova.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme

object CineNovaColors {
    val ObsidianBg = Color(0xFF0A0B10)
    val SurfaceDark = Color(0xFF131520)
    val SurfaceElevated = Color(0xFF1C1F2E)
    val SurfaceCard = Color(0xFF171A26)
    val CrimsonPrimary = Color(0xFFFF3D57)
    val CrimsonDeep = Color(0xFFE50914)
    val AmberGold = Color(0xFFF59E0B)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
    val BorderSubtle = Color(0xFF282D40)
    val FocusRing = Color(0xFFFFFFFF)
    val SuccessGreen = Color(0xFF10B981)
    val ErrorRed = Color(0xFFEF4444)
}

@OptIn(ExperimentalTvMaterial3Api::class)
private val CineNovaDarkColorScheme = darkColorScheme(
    primary = CineNovaColors.CrimsonPrimary,
    onPrimary = CineNovaColors.TextPrimary,
    primaryContainer = CineNovaColors.CrimsonDeep,
    onPrimaryContainer = CineNovaColors.TextPrimary,
    secondary = CineNovaColors.AmberGold,
    onSecondary = CineNovaColors.ObsidianBg,
    secondaryContainer = CineNovaColors.SurfaceElevated,
    onSecondaryContainer = CineNovaColors.TextPrimary,
    tertiary = Color(0xFF38BDF8),
    onTertiary = CineNovaColors.ObsidianBg,
    background = CineNovaColors.ObsidianBg,
    onBackground = CineNovaColors.TextPrimary,
    surface = CineNovaColors.SurfaceDark,
    onSurface = CineNovaColors.TextPrimary,
    surfaceVariant = CineNovaColors.SurfaceElevated,
    onSurfaceVariant = CineNovaColors.TextSecondary,
    border = CineNovaColors.BorderSubtle,
    error = CineNovaColors.ErrorRed,
    onError = CineNovaColors.TextPrimary
)

@OptIn(ExperimentalTvMaterial3Api::class)
private val CineNovaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun CineNovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CineNovaDarkColorScheme,
        typography = CineNovaTypography,
        content = content
    )
}
