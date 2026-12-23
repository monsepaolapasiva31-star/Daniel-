package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PrismDarkColorScheme = darkColorScheme(
    primary = PrismMagenta,
    onPrimary = PrismOnMagenta,
    primaryContainer = PrismMagentaContainer,
    onPrimaryContainer = PrismOnMagentaContainer,
    secondary = PrismMint,
    onSecondary = PrismOnMint,
    secondaryContainer = PrismMintContainer,
    onSecondaryContainer = PrismOnMintContainer,
    tertiary = PrismAmber,
    onTertiary = PrismOnAmber,
    tertiaryContainer = PrismAmberContainer,
    onTertiaryContainer = PrismOnAmberContainer,
    background = PrismBgDark,
    onBackground = PrismTextLight,
    surface = PrismSurfaceDark,
    onSurface = PrismTextLight,
    surfaceVariant = PrismSurfaceElevated,
    onSurfaceVariant = PrismTextMuted,
    surfaceContainerLowest = PrismBgDark,
    surfaceContainerLow = PrismSurfaceDark,
    surfaceContainer = PrismSurfaceElevated,
    surfaceContainerHigh = PrismSurfaceHigh,
    surfaceContainerHighest = Color(0xFF362856),
    outline = PrismOutlineDark,
    outlineVariant = PrismOutlineSubtle,
    error = PrismErrorDark,
    onError = PrismOnErrorDark,
)

private val PrismLightColorScheme = lightColorScheme(
    primary = PrismMagentaLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD8E6),
    onPrimaryContainer = Color(0xFF3B001D),
    secondary = PrismMintLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB3F7E4),
    onSecondaryContainer = Color(0xFF002119),
    tertiary = PrismAmberLight,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDFB0),
    onTertiaryContainer = Color(0xFF2D1600),
    background = PrismBgLight,
    onBackground = PrismTextDark,
    surface = PrismSurfaceLight,
    onSurface = PrismTextDark,
    surfaceVariant = PrismSurfaceVariantLight,
    onSurfaceVariant = PrismTextMutedLight,
    outline = PrismOutlineLight,
    outlineVariant = Color(0xFFEBE2F6),
)

val PrismaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PrismaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PrismDarkColorScheme else PrismLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PrismaTypography,
        shapes = PrismaShapes,
        content = content
    )
}
