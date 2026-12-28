package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AcademyDarkColorScheme = darkColorScheme(
    primary = GoldLight,
    onPrimary = NavyMidnight,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = GoldLight,
    secondary = TealPrimary,
    onSecondary = NavyMidnight,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = TealBright,
    tertiary = GoldPrimary,
    onTertiary = NavyMidnight,
    background = DarkBackground,
    onBackground = OnSurfaceDark,
    surface = CardSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceMutedDark,
    surfaceContainerLowest = Color(0xFF0E0F11),
    surfaceContainerLow = Color(0xFF18191C),
    surfaceContainer = CardSurfaceDark,
    surfaceContainerHigh = Color(0xFF25262A),
    surfaceContainerHighest = SurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = Color(0xFF2D2A25),
    error = StatusError,
    onError = NavyMidnight
)

private val AcademyLightColorScheme = lightColorScheme(
    primary = GoldPrimary,
    onPrimary = Color.White,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = OnSurfaceLight,
    secondary = TealPrimary,
    onSecondary = Color.White,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = Color(0xFF5C3A10),
    tertiary = NavySoft,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = OnSurfaceLight,
    surface = CardSurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceMutedLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF7F2),
    surfaceContainer = Color(0xFFF2ECE2),
    surfaceContainerHigh = SurfaceVariantLight,
    surfaceContainerHighest = Color(0xFFE4DCCC),
    outline = OutlineLight,
    outlineVariant = Color(0xFFE8E0D3),
    error = Color(0xFFB91C1C),
    onError = Color.White
)

private val AcademyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SahilAkhtarAcademyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AcademyDarkColorScheme else AcademyLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AcademyShapes,
        content = content
    )
}
