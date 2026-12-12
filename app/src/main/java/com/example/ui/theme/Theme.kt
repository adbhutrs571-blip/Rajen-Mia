package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RajLightColorScheme = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = Color.White,
    primaryContainer = DeepSapphire,
    onPrimaryContainer = Color.White,
    secondary = RoyalGold,
    onSecondary = MidnightNavy,
    secondaryContainer = Color(0xFFFFF3CC),
    onSecondaryContainer = Color(0xFF4A3600),
    tertiary = ElectricCyan,
    onTertiary = MidnightNavy,
    tertiaryContainer = Color(0xFFD9F7FF),
    onTertiaryContainer = Color(0xFF003642),
    background = PearlBackground,
    onBackground = InkPrimary,
    surface = PearlSurface,
    onSurface = InkPrimary,
    surfaceVariant = PearlSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = SlateOutline,
    error = CrimsonError,
    onError = Color.White
)

private val RajDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = MidnightNavy,
    primaryContainer = RoyalBlue,
    onPrimaryContainer = DarkTextPrimary,
    secondary = RoyalGold,
    onSecondary = MidnightNavy,
    secondaryContainer = Color(0xFF3E2F00),
    onSecondaryContainer = SoftGold,
    tertiary = SoftCyan,
    onTertiary = MidnightNavy,
    tertiaryContainer = Color(0xFF004B5C),
    onTertiaryContainer = SoftCyan,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    error = Color(0xFFF87171),
    onError = MidnightNavy
)

val RajShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RajBookingUltraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useBengaliTypography: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RajDarkColorScheme else RajLightColorScheme
    val typography = buildRajTypography(useBengaliFont = useBengaliTypography)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = RajShapes,
        content = content
    )
}
