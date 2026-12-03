package com.yasminhosam.brandora.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object BrandPalette {
    val Ink = Color(0xFF140F0C)
    val Terracotta = Color(0xFFC2410C)
    val TerracottaDeep = Color(0xFF9A3412)
    val Violet = Color(0xFF5B3BB5)
    val Cyan = Color(0xFF38BDF8)
    val Amber = Color(0xFFF59E0B)
    val Paper = Color(0xFFFAFAF9)
    val White = Color(0xFFFFFFFF)
}

// Light
internal val LightPrimary = BrandPalette.Terracotta
internal val LightOnPrimary = BrandPalette.White
internal val LightPrimaryContainer = Color(0xFFFFEDD5)
internal val LightOnPrimaryContainer = Color(0xFF431407)
internal val LightInversePrimary = Color(0xFFFDBA74)

internal val LightSecondary = Color(0xFF57534E)
internal val LightOnSecondary = BrandPalette.White
internal val LightSecondaryContainer = Color(0xFFEDEBEA)
internal val LightOnSecondaryContainer = Color(0xFF1C1917)

internal val LightTertiary = BrandPalette.Violet
internal val LightOnTertiary = BrandPalette.White
internal val LightTertiaryContainer = Color(0xFFE9DDFF)
internal val LightOnTertiaryContainer = Color(0xFF250B52)

internal val LightBackground = BrandPalette.Paper
internal val LightOnBackground = Color(0xFF1C1917)
internal val LightSurface = BrandPalette.White
internal val LightOnSurface = Color(0xFF1C1917)
internal val LightSurfaceVariant = Color(0xFFEDEBEA)
internal val LightOnSurfaceVariant = Color(0xFF57534E)

internal val LightOutline = Color(0xFF78716C)
internal val LightOutlineVariant = Color(0xFFE7E5E4)

internal val LightSurfaceDim = Color(0xFFDDD9D6)
internal val LightSurfaceBright = Color(0xFFFDFCFB)
internal val LightSurfaceContainerLowest = BrandPalette.White
internal val LightSurfaceContainerLow = Color(0xFFFAF9F8)
internal val LightSurfaceContainer = Color(0xFFF5F3F1)
internal val LightSurfaceContainerHigh = Color(0xFFEFECE9)
internal val LightSurfaceContainerHighest = Color(0xFFE7E4E1)

internal val LightError = Color(0xFFB3261E)
internal val LightOnError = BrandPalette.White
internal val LightErrorContainer = Color(0xFFF9DEDC)
internal val LightOnErrorContainer = Color(0xFF410E0B)

internal val LightInverseSurface = Color(0xFF292524)
internal val LightInverseOnSurface = Color(0xFFF5F5F4)

// Dark
internal val DarkPrimary = Color(0xFFFB923C)
internal val DarkOnPrimary = Color(0xFF4A1D05)
internal val DarkPrimaryContainer = Color(0xFF9A3412)
internal val DarkOnPrimaryContainer = Color(0xFFFFEDD5)
internal val DarkInversePrimary = BrandPalette.Terracotta

internal val DarkSecondary = Color(0xFFD6D3D1)
internal val DarkOnSecondary = Color(0xFF292524)
internal val DarkSecondaryContainer = Color(0xFF44403C)
internal val DarkOnSecondaryContainer = Color(0xFFEDEBEA)

internal val DarkTertiary = Color(0xFFCFBDFF)
internal val DarkOnTertiary = Color(0xFF341E6B)
internal val DarkTertiaryContainer = Color(0xFF4A2F8F)
internal val DarkOnTertiaryContainer = Color(0xFFE9DDFF)

internal val DarkBackground = BrandPalette.Ink
internal val DarkOnBackground = Color(0xFFF5F0EC)
internal val DarkSurface = Color(0xFF1A1411)
internal val DarkOnSurface = Color(0xFFF5F0EC)
internal val DarkSurfaceVariant = Color(0xFF29221E)
internal val DarkOnSurfaceVariant = Color(0xFFA8A29E)

internal val DarkOutline = Color(0xFF8A817B)
internal val DarkOutlineVariant = Color(0xFF3A322D)

internal val DarkSurfaceDim = BrandPalette.Ink
internal val DarkSurfaceBright = Color(0xFF3A322D)
internal val DarkSurfaceContainerLowest = Color(0xFF0F0B09)
internal val DarkSurfaceContainerLow = Color(0xFF17120F)
internal val DarkSurfaceContainer = Color(0xFF1F1814)
internal val DarkSurfaceContainerHigh = Color(0xFF29221E)
internal val DarkSurfaceContainerHighest = Color(0xFF342B26)

internal val DarkError = Color(0xFFFFB4AB)
internal val DarkOnError = Color(0xFF690005)
internal val DarkErrorContainer = Color(0xFF93000A)
internal val DarkOnErrorContainer = Color(0xFFFFDAD6)

internal val DarkInverseSurface = Color(0xFFE7E2DE)
internal val DarkInverseOnSurface = Color(0xFF292524)

internal val BrandoraLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    inversePrimary = LightInversePrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = Color.Transparent,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    scrim = Color.Black,
)

internal val BrandoraDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    inversePrimary = DarkInversePrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = Color.Transparent,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    scrim = Color.Black,
)