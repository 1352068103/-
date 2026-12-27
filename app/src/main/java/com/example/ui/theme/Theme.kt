package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MitamaLightColorScheme = lightColorScheme(
    primary = Vermilion,
    onPrimary = Color.White,
    primaryContainer = VermilionSoft,
    onPrimaryContainer = VermilionDark,
    secondary = Jade,
    onSecondary = Color.White,
    secondaryContainer = JadeContainer,
    onSecondaryContainer = Color(0xFF133B2C),
    tertiary = ImperialGold,
    onTertiary = InkDark,
    tertiaryContainer = ImperialGoldContainer,
    onTertiaryContainer = Color(0xFF4F3400),
    background = WashiCream,
    onBackground = InkDark,
    surface = WashiCard,
    onSurface = InkDark,
    surfaceVariant = WashiSurface,
    onSurfaceVariant = InkMuted,
    outline = WoodBorder,
    outlineVariant = Color(0xFFE1CFAF)
)

private val MitamaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MitamaTDTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MitamaLightColorScheme,
        typography = Typography,
        shapes = MitamaShapes,
        content = content
    )
}
