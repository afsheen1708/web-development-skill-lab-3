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

private val LightPastelColorScheme = lightColorScheme(
    primary = PoppyIndigo,
    onPrimary = Color.White,
    primaryContainer = PastelLavenderContainer,
    onPrimaryContainer = DeepIndigoInk,
    secondary = PoppyCoral,
    onSecondary = Color.White,
    secondaryContainer = PastelPeachContainer,
    onSecondaryContainer = DeepCoralInk,
    tertiary = PoppyMint,
    onTertiary = Color.White,
    tertiaryContainer = PastelMintContainer,
    onTertiaryContainer = DeepMintInk,
    background = CreamCanvas,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftLavenderSurface,
    onSurfaceVariant = InkSecondary,
    outline = SoftOutline,
    error = Color(0xFFD92D4B),
    onError = Color.White,
    errorContainer = Color(0xFFFFE0E6),
    onErrorContainer = Color(0xFF4A0A16)
)

private val DarkPastelColorScheme = darkColorScheme(
    primary = DarkLavenderPrimary,
    onPrimary = DeepIndigoInk,
    primaryContainer = Color(0xFF39356E),
    onPrimaryContainer = Color(0xFFECEBFF),
    secondary = DarkCoralSecondary,
    onSecondary = DeepCoralInk,
    secondaryContainer = Color(0xFF5D262D),
    onSecondaryContainer = Color(0xFFFFE5DF),
    tertiary = DarkMintTertiary,
    onTertiary = DeepMintInk,
    tertiaryContainer = Color(0xFF144B38),
    onTertiaryContainer = Color(0xFFD9FAEC),
    background = DarkPlumBg,
    onBackground = DarkInkPrimary,
    surface = DarkPlumSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkPlumCard,
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF3E3863),
    error = Color(0xFFFF8A9B),
    onError = Color(0xFF4A0A16)
)

val CampusShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun CampusBuddyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkPastelColorScheme else LightPastelColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = CampusShapes,
        content = content
    )
}
