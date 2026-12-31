package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusFitLightColorScheme = lightColorScheme(
    primary = DeepForest,
    onPrimary = OffWhiteCanvas,
    primaryContainer = LimeAccent,
    onPrimaryContainer = DeepForest,
    secondary = LimeOnLightText,
    onSecondary = CrispWhiteSurface,
    secondaryContainer = SoftLimeSurface,
    onSecondaryContainer = DeepForest,
    tertiary = WaterTeal,
    onTertiary = CrispWhiteSurface,
    tertiaryContainer = WaterTint,
    onTertiaryContainer = DeepForest,
    background = OffWhiteCanvas,
    onBackground = DeepForest,
    surface = CrispWhiteSurface,
    onSurface = DeepForest,
    surfaceVariant = SoftSageSurface,
    onSurfaceVariant = MutedForest,
    outline = OutlineSage,
    outlineVariant = OutlineSage,
    error = ErrorCrimson,
    onError = CrispWhiteSurface,
    errorContainer = ErrorTint,
    onErrorContainer = ErrorCrimson,
    surfaceContainerLowest = CrispWhiteSurface,
    surfaceContainerLow = OffWhiteCanvas,
    surfaceContainer = SoftSageSurface,
    surfaceContainerHigh = SoftSageSurface,
    surfaceContainerHighest = OutlineSage
)

val CampusFitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CampusFitTheme(
    content: @Composable () -> Unit
) {
    // Intentionally fixed light off-white/deep-green/lime palette as requested.
    MaterialTheme(
        colorScheme = CampusFitLightColorScheme,
        typography = CampusFitTypography,
        shapes = CampusFitShapes,
        content = content
    )
}
