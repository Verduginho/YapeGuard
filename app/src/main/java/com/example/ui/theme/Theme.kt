package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val YapeGuardDarkColorScheme = darkColorScheme(
    primary = YapeNeonPurple,
    onPrimary = TextPrimary,
    primaryContainer = YapeDeepPurple,
    onPrimaryContainer = TextPrimary,
    secondary = ElectricCyan,
    onSecondary = BgDeepPrimary,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = ElectricCyan,
    tertiary = ChampagneGold,
    onTertiary = BgDeepPrimary,
    error = CoralFraudRed,
    onError = BgDeepPrimary,
    background = BgDeepPrimary,
    onBackground = TextPrimary,
    surface = BgDeepSecondary,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceGlass,
    onSurfaceVariant = TextSecondary,
    outline = BorderGradStart,
    outlineVariant = BorderGradEnd
)

val YapeGuardShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun YapeGuardProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = YapeGuardDarkColorScheme,
        typography = YapeGuardTypography,
        shapes = YapeGuardShapes,
        content = content
    )
}
