package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ForzaDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = InkOnVolt,
    primaryContainer = Color(0x334CC9F0),
    onPrimaryContainer = Color(0xFFA8E6FA),
    secondary = MuscleCoral,
    onSecondary = Color(0xFF2B0802),
    secondaryContainer = Color(0x33FF5A3D),
    onSecondaryContainer = Color(0xFFFFB2A2),
    tertiary = WarmAmber,
    onTertiary = Color(0xFF2B1A00),
    tertiaryContainer = Color(0x33F5B041),
    onTertiaryContainer = Color(0xFFFFD89B),
    background = ObsidianBg,
    onBackground = InkLight,
    surface = Color(0xFF0E131D),
    onSurface = InkLight,
    surfaceVariant = GlassFillDarkStrong,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color(0x0DFFFFFF),
    surfaceContainerLow = Color(0x12FFFFFF),
    surfaceContainer = GlassFillDark,
    surfaceContainerHigh = GlassFillDarkStrong,
    surfaceContainerHighest = Color(0x2EFFFFFF),
    outline = Color(0x33FFFFFF),
    outlineVariant = Color(0x20FFFFFF),
    error = CoralRed,
    onError = Color(0xFF2B0505),
    errorContainer = Color(0x38FF5A3D),
    onErrorContainer = Color(0xFFFFB8AA)
)

private val ForzaLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF05324D),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = Color(0xFF7C2D12),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF451A03),
    background = LightBg,
    onBackground = LightInk,
    surface = GlassFillLight,
    onSurface = LightInk,
    surfaceVariant = GlassFillLightStrong,
    onSurfaceVariant = LightInkMuted,
    surfaceContainerLowest = Color(0xAAFFFFFF),
    surfaceContainerLow = Color(0xB8FFFFFF),
    surfaceContainer = GlassFillLight,
    surfaceContainerHigh = GlassFillLightStrong,
    surfaceContainerHighest = Color(0xF0FFFFFF),
    outline = Color(0x6694A3B8),
    outlineVariant = Color(0x4494A3B8),
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

val ForzaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ForzaLabTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ForzaDarkColorScheme else ForzaLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ForzaTypography,
        shapes = ForzaShapes,
        content = content
    )
}
