package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NovaDarkScheme = darkColorScheme(
    primary = NovaSapphire,
    onPrimary = ObsidianVoid,
    primaryContainer = Color(0xFF0C2A42),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = NovaIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E2046),
    onSecondaryContainer = Color(0xFFC7D2FE),
    tertiary = NovaMagenta,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TitaniumWhite,
    surface = ObsidianSurface,
    onSurface = TitaniumWhite,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TitaniumMuted,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = Color(0xFF232E44),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1C2536),
    error = NovaCoral,
    onError = Color.White
)

private val NovaLightScheme = lightColorScheme(
    primary = DeepSapphire,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = DeepIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF1E1B4B),
    tertiary = Color(0xFFA21CAF),
    onTertiary = Color.White,
    background = CloudCanvas,
    onBackground = InkPrimary,
    surface = CloudSurface,
    onSurface = InkPrimary,
    surfaceVariant = CloudCard,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CloudSurface,
    surfaceContainerLow = CloudCanvas,
    surfaceContainer = CloudCard,
    surfaceContainerHigh = CloudCardElevated,
    surfaceContainerHighest = Color(0xFFD8E0EC),
    outline = CloudBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White
)

val NovaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NovaUltraTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NovaDarkScheme else NovaLightScheme,
        typography = NovaTypography,
        shapes = NovaShapes,
        content = content
    )
}
