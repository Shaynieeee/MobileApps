package com.example.nutritrack.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NutriTrackColorScheme = lightColorScheme(
    primary = Coral,
    onPrimary = OnCoral,
    primaryContainer = CoralSoft,
    onPrimaryContainer = OnCoralSoft,
    secondary = ElectricBlue,
    onSecondary = OnElectricBlue,
    secondaryContainer = ElectricBlueSoft,
    onSecondaryContainer = OnElectricBlueSoft,
    tertiary = ElectricBlue,
    onTertiary = OnElectricBlue,
    tertiaryContainer = ElectricBlueSoft,
    onTertiaryContainer = OnElectricBlueSoft,
    background = CreamBackground,
    onBackground = Ink,
    surface = CreamBackground,
    onSurface = Ink,
    surfaceVariant = SurfaceVariantWarm,
    onSurfaceVariant = InkMuted,
    surfaceTint = Coral,
    surfaceBright = CardWhite,
    surfaceDim = DimCream,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = CardWhite,
    surfaceContainer = CardWhite,
    surfaceContainerHigh = CardWhite,
    surfaceContainerHighest = CardCream,
    outline = OutlineWarm,
    outlineVariant = OutlineSoft,
    error = ErrorRed,
    onError = OnErrorWhite,
    errorContainer = ErrorContainerSoft,
    onErrorContainer = OnErrorContainerDark,
)

private val NutriTrackShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Fixed light fitness theme. Dynamic color and dark mode are intentionally not
 * used so the cream, coral, and electric-blue identity stays consistent.
 */
@Composable
fun NutriTrackTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = NutriTrackColorScheme,
        typography = NutriTrackTypography,
        shapes = NutriTrackShapes,
        content = content,
    )
}
