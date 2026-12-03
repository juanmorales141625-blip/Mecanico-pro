package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val MecanicoDarkColorScheme = darkColorScheme(
    primary = DiagnosticAmber,
    onPrimary = Color(0xFF1E1300),
    primaryContainer = DiagnosticAmberContainer,
    onPrimaryContainer = DiagnosticAmberBright,
    secondary = SignalCyan,
    onSecondary = Color(0xFF001F25),
    secondaryContainer = SignalCyanContainer,
    onSecondaryContainer = SignalCyanBright,
    tertiary = PassEmerald,
    onTertiary = Color(0xFF002114),
    tertiaryContainer = PassEmeraldContainer,
    onTertiaryContainer = Color(0xFF6EE7B7),
    error = SafetyRed,
    onError = Color.White,
    errorContainer = SafetyRedContainer,
    onErrorContainer = Color(0xFFFCA5A5),
    background = WorkshopObsidian,
    onBackground = WorkshopTextLight,
    surface = WorkshopSlate900,
    onSurface = WorkshopTextLight,
    surfaceVariant = WorkshopSlate800,
    onSurfaceVariant = WorkshopSteelMuted,
    outline = WorkshopSlate700,
    outlineVariant = Color(0xFF1E293B)
)

private val MecanicoLightColorScheme = lightColorScheme(
    primary = LightAmberPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = LightCyanSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF082F49),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightSurface,
    onBackground = LightTextDark,
    surface = Color.White,
    onSurface = LightTextDark,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

val MecanicoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MecanicoProTheme(
    darkTheme: Boolean = true, // Industrial workshop dark by default, toggleable by user
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> MecanicoDarkColorScheme
        else -> MecanicoLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MecanicoTypography,
        shapes = MecanicoShapes,
        content = content
    )
}
