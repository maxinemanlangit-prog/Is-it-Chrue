package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IsItChrueColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = TextOnNavy,
    primaryContainer = BluePastelBg,
    onPrimaryContainer = NavyPrimary,
    secondary = NavySecondary,
    onSecondary = TextOnNavy,
    secondaryContainer = BluePastelCard,
    onSecondaryContainer = NavyPrimary,
    tertiary = RiskModerateOrange,
    onTertiary = SurfaceWhite,
    tertiaryContainer = RiskModerateBg,
    onTertiaryContainer = RiskModerateOrange,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = BluePastelBg,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    outlineVariant = DashedBorder,
    error = RiskHighRed,
    onError = SurfaceWhite,
    errorContainer = RiskHighBg,
    onErrorContainer = RiskHighRed
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun IsItChrueTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IsItChrueColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
