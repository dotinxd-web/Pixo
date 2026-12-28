package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PixoDarkColorScheme = darkColorScheme(
    primary = NeonMint,
    onPrimary = OnNeonMint,
    primaryContainer = NeonMintContainer,
    onPrimaryContainer = NeonMint,
    secondary = ArcadeViolet,
    onSecondary = IceWhite,
    secondaryContainer = ArcadeVioletContainer,
    onSecondaryContainer = IceWhite,
    tertiary = AmberPop,
    onTertiary = OnAmber,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberPop,
    background = ObsidianBg,
    onBackground = IceWhite,
    surface = ObsidianSurface,
    onSurface = IceWhite,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = CoolMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianSurfaceHighest,
    error = CoralError,
    onError = ObsidianBg,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

val PixoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PixoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PixoDarkColorScheme,
        typography = PixoTypography,
        shapes = PixoShapes,
        content = content
    )
}
