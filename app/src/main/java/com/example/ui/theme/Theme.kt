package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorBorderMuted = BorderSubtle.copy(alpha = 0.5f)

private val CinemaDarkColorScheme = darkColorScheme(
    primary = CinemaGold,
    onPrimary = OnGold,
    primaryContainer = DeepAmberContainer,
    onPrimaryContainer = CinemaGold,
    secondary = ElectricCyan,
    onSecondary = OnCyan,
    secondaryContainer = DeepCyanContainer,
    onSecondaryContainer = ElectricCyan,
    tertiary = EmeraldVerified,
    onTertiary = VoidBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldVerified,
    background = VoidBlack,
    onBackground = IvoryText,
    surface = VelvetSurface,
    onSurface = IvoryText,
    surfaceVariant = CardSurface,
    onSurfaceVariant = SlateText,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = MidnightCanvas,
    surfaceContainer = VelvetSurface,
    surfaceContainerHigh = CardSurface,
    surfaceContainerHighest = CardSurfaceHigh,
    outline = BorderSubtle,
    outlineVariant = ColorBorderMuted,
    error = RoseAlert,
    onError = IvoryText,
    errorContainer = RoseContainer,
    onErrorContainer = RoseAlert
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DreamWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CinemaDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
