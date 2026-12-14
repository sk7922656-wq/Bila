package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = VoidBlack,
    primaryContainer = ElectricCyanDim,
    onPrimaryContainer = ElectricCyan,
    secondary = NeonCrimson,
    onSecondary = TextPrimary,
    secondaryContainer = NeonCrimsonDim,
    onSecondaryContainer = NeonCrimson,
    tertiary = MatrixGreen,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = MatteObsidian,
    onSurface = TextPrimary,
    surfaceVariant = PanelCard,
    onSurfaceVariant = TextSecondary,
    outline = PanelBorder,
    error = NeonCrimson,
  )

private val CyberShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
  )

@Composable
fun CyberHudTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = CyberDarkColorScheme,
    typography = CyberTypography,
    shapes = CyberShapes,
    content = content,
  )
}
