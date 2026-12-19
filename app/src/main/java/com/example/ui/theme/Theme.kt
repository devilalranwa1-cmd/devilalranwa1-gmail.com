package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SathiDarkColorScheme = darkColorScheme(
    primary = CoralRose,
    onPrimary = CoralOnPrimary,
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = Color(0xFFFFD8DC),
    secondary = SaffronGold,
    onSecondary = SaffronOnSecondary,
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = Color(0xFFFFE5B5),
    tertiary = JadeTeal,
    onTertiary = Color(0xFF002D24),
    tertiaryContainer = JadeContainerDark,
    onTertiaryContainer = Color(0xFFB7F8EA),
    background = PlumDeep,
    onBackground = CreamWhite,
    surface = PlumSurface,
    onSurface = CreamWhite,
    surfaceVariant = PlumCard,
    onSurfaceVariant = SoftLavender,
    surfaceContainerLowest = Color(0xFF100A17),
    surfaceContainerLow = PlumSurface,
    surfaceContainer = PlumCard,
    surfaceContainerHigh = PlumElevated,
    surfaceContainerHighest = Color(0xFF3F2B55),
    outline = PlumOutline,
    outlineVariant = Color(0xFF372748),
    error = RoseError,
    onError = Color(0xFF2B000A),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFCCD6)
)

private val SathiLightColorScheme = lightColorScheme(
    primary = CoralRoseDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0E3),
    onPrimaryContainer = Color(0xFF4A0D18),
    secondary = SaffronGoldDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECCC),
    onSecondaryContainer = Color(0xFF3B2400),
    tertiary = JadeTealDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFF7EE),
    onTertiaryContainer = Color(0xFF003227),
    background = BlushCream,
    onBackground = PlumInk,
    surface = BlushCard,
    onSurface = PlumInk,
    surfaceVariant = BlushSurfaceVariant,
    onSurfaceVariant = PlumInkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFBF9),
    surfaceContainer = Color(0xFFFBEFEB),
    surfaceContainerHigh = Color(0xFFF4E4DF),
    surfaceContainerHighest = Color(0xFFECE0DD),
    outline = BlushOutline,
    outlineVariant = Color(0xFFEEE0DC),
    error = Color(0xFFC92A47),
    onError = Color.White,
    errorContainer = Color(0xFFFFDCE2),
    onErrorContainer = Color(0xFF470010)
)

val SathiShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun SathiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SathiDarkColorScheme else SathiLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SathiTypography,
        shapes = SathiShapes,
        content = content
    )
}
