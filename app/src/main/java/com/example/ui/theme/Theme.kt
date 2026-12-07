package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LastChanceDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = PureWhite,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = EmberHighlight,
    secondary = EmberHighlight,
    onSecondary = PureWhite,
    secondaryContainer = HighSurface,
    onSecondaryContainer = SilverText,
    tertiary = ChampionGold,
    onTertiary = PitchBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CarbonSurface,
    onSurface = PureWhite,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSteel,
    surfaceContainerLowest = PitchBlack,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = HighSurface,
    outline = HairlineBorder,
    outlineVariant = SubtleSteel,
    error = RejectedRed,
    onError = PureWhite,
    errorContainer = RejectedContainer,
    onErrorContainer = PureWhite,
)

val LastChanceShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LastChanceTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LastChanceDarkColorScheme,
        typography = LastChanceTypography,
        shapes = LastChanceShapes,
        content = content,
    )
}
