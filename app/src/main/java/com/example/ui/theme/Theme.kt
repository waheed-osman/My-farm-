package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EcoFarmLightColorScheme = lightColorScheme(
    primary = LeafGreen,
    onPrimary = CrispCream,
    primaryContainer = SoftSage,
    onPrimaryContainer = DeepForest,
    secondary = EarthyBark,
    onSecondary = CrispCream,
    secondaryContainer = WarmClay,
    onSecondaryContainer = InkBrown,
    tertiary = SunbeamGold,
    onTertiary = InkBrown,
    tertiaryContainer = SoftSunbeam,
    onTertiaryContainer = WarmAmberText,
    error = PestCrimson,
    onError = CrispCream,
    errorContainer = SoftPestRose,
    onErrorContainer = PestCrimson,
    background = SunlitLinen,
    onBackground = InkBrown,
    surface = CrispCream,
    onSurface = InkBrown,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = MutedEarth,
    outline = SoftOutline
)

private val EcoFarmShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun EcoFarmTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EcoFarmLightColorScheme,
        typography = EcoFarmTypography,
        shapes = EcoFarmShapes,
        content = content
    )
}
