package com.yasminhosam.brandora.core.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration

internal val LocalBrandoraType = staticCompositionLocalOf { brandoraTypeTokens() }
internal val LocalBrandoraDarkTheme = staticCompositionLocalOf { false }

/**
 * Brandora app theme.
 *
 * - Light and dark are tonal translations of the same brand, not two palettes.
 * - Typography and shapes are wired here; screens must not define their own.
 * - Arabic switches to Noto Sans Arabic with ~10% more line height.
 * - Dynamic color (Material You) is intentionally not used.
 */
@Composable
fun BrandoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BrandoraDarkColorScheme else BrandoraLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val isArabic = LocalConfiguration.current.isArabic()

    val typography = remember(isArabic) {
        if (isArabic) {
            brandoraTypography(
                display = NotoSansArabicFamily,
                body = NotoSansArabicFamily,
                lineHeightScale = 1.1f,
                letterSpacingEnabled = false,
            )
        } else {
            brandoraTypography()
        }
    }

    val typeTokens = remember(isArabic) {
        if (isArabic) {
            brandoraTypeTokens(
                body = NotoSansArabicFamily,
                lineHeightScale = 1.1f,
                letterSpacingEnabled = false,
            )
        } else {
            brandoraTypeTokens()
        }
    }

    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors,
        LocalBrandoraType provides typeTokens,
        LocalBrandoraDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = BrandoraMaterialShapes,
            content = content,
        )
    }
}

private fun Configuration.isArabic(): Boolean {
    val locales = locales
    if (locales.isEmpty) return false
    return locales[0].language == "ar"
}

/**
 * Design-system accessors.
 *
 *     val tone = BrandoraTheme.semantic.warning
 *     Text("Total", style = BrandoraTheme.type.moneyL)
 *     Modifier.padding(BrandoraTheme.spacing.block)
 */
object BrandoraTheme {
    val semantic: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current

    val type: BrandoraTypeTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalBrandoraType.current

    val shapes: BrandoraShapes get() = BrandoraShapes
    val spacing: BrandoraSpacing get() = BrandoraSpacing
    val brand: BrandPalette get() = BrandPalette
    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalBrandoraDarkTheme.current
}
