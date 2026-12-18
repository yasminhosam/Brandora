package com.yasminhosam.brandora.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.yasminhosam.brandora.R

// ---------------------------------------------------------------------------
// Families
//
// Static instances are bundled per weight so the scale renders identically on
// every API level (variable-font weight axes are unreliable below API 28).
// ---------------------------------------------------------------------------

val ManropeFamily = FontFamily(
    Font(R.font.manrope_600, weight = FontWeight.W600),
    Font(R.font.manrope_700, weight = FontWeight.W700),
)

val InterFamily = FontFamily(
    Font(R.font.inter_400, weight = FontWeight.W400),
    Font(R.font.inter_500, weight = FontWeight.W500),
    Font(R.font.inter_600, weight = FontWeight.W600),
    Font(R.font.inter_700, weight = FontWeight.W700),
)

val NotoSansArabicFamily = FontFamily(
    Font(R.font.noto_sans_arabic_400, weight = FontWeight.W400),
    Font(R.font.noto_sans_arabic_500, weight = FontWeight.W500),
    Font(R.font.noto_sans_arabic_600, weight = FontWeight.W600),
    Font(R.font.noto_sans_arabic_700, weight = FontWeight.W700),
)

// ---------------------------------------------------------------------------
// Tokens that Material 3 has no slot for
// ---------------------------------------------------------------------------

@Immutable
data class BrandoraTypeTokens(
    /** Section overline, uppercase, primary. */
    val eyebrow: TextStyle,
    /** Secondary metadata: dates, counts, captions. */
    val meta: TextStyle,
    /** Hero total on a summary or brand surface. */
    val moneyXL: TextStyle,
    /** Summary total. */
    val moneyL: TextStyle,
    /** Card total and price. */
    val moneyM: TextStyle,
    /** Row amount. */
    val moneyS: TextStyle,
    /** SKU and external keys. */
    val code: TextStyle,
)

private fun textStyle(
    family: FontFamily,
    weight: FontWeight,
    size: Int,
    line: Int,
    tracking: Double,
    lineHeightScale: Float = 1f,
    letterSpacingEnabled: Boolean = true,
    tabular: Boolean = false,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (line * lineHeightScale).sp,
    letterSpacing = if (letterSpacingEnabled) tracking.sp else 0.sp,
    fontFeatureSettings = if (tabular) "tnum" else null,
)

/**
 * The full Brandora type scale.
 *
 * @param display family for display/headline/title styles.
 * @param body family for body/label/data styles.
 * @param lineHeightScale Arabic needs ~10% more line height for diacritics.
 */
fun brandoraTypography(
    display: FontFamily = ManropeFamily,
    body: FontFamily = InterFamily,
    lineHeightScale: Float = 1f,
    letterSpacingEnabled: Boolean = true,
): Typography = Typography(
    displayLarge = textStyle(display, FontWeight.W700, 57, 64, -0.5, lineHeightScale, letterSpacingEnabled),
    displayMedium = textStyle(display, FontWeight.W700, 45, 52, -0.4, lineHeightScale, letterSpacingEnabled),
    displaySmall = textStyle(display, FontWeight.W700, 36, 44, -0.3, lineHeightScale, letterSpacingEnabled),
    headlineLarge = textStyle(display, FontWeight.W700, 32, 40, -0.4, lineHeightScale, letterSpacingEnabled),
    headlineMedium = textStyle(display, FontWeight.W700, 28, 36, -0.3, lineHeightScale, letterSpacingEnabled),
    headlineSmall = textStyle(display, FontWeight.W600, 24, 32, -0.2, lineHeightScale, letterSpacingEnabled),
    titleLarge = textStyle(display, FontWeight.W600, 22, 28, 0.0, lineHeightScale, letterSpacingEnabled),
    titleMedium = textStyle(body, FontWeight.W600, 16, 24, 0.15, lineHeightScale, letterSpacingEnabled),
    titleSmall = textStyle(body, FontWeight.W600, 14, 20, 0.1, lineHeightScale, letterSpacingEnabled),
    bodyLarge = textStyle(body, FontWeight.W400, 16, 24, 0.15, lineHeightScale, letterSpacingEnabled),
    bodyMedium = textStyle(body, FontWeight.W400, 14, 20, 0.15, lineHeightScale, letterSpacingEnabled),
    bodySmall = textStyle(body, FontWeight.W400, 12, 16, 0.2, lineHeightScale, letterSpacingEnabled),
    labelLarge = textStyle(body, FontWeight.W600, 14, 20, 0.1, lineHeightScale, letterSpacingEnabled),
    labelMedium = textStyle(body, FontWeight.W600, 12, 16, 0.4, lineHeightScale, letterSpacingEnabled),
    labelSmall = textStyle(body, FontWeight.W600, 11, 16, 0.5, lineHeightScale, letterSpacingEnabled),
)

fun brandoraTypeTokens(
    body: FontFamily = InterFamily,
    lineHeightScale: Float = 1f,
    letterSpacingEnabled: Boolean = true,
): BrandoraTypeTokens = BrandoraTypeTokens(
    eyebrow = textStyle(body, FontWeight.W700, 11, 16, 0.8, lineHeightScale, letterSpacingEnabled),
    meta = textStyle(body, FontWeight.W500, 12, 16, 0.2, lineHeightScale, letterSpacingEnabled),
    moneyXL = textStyle(body, FontWeight.W700, 32, 36, -0.5, lineHeightScale, letterSpacingEnabled, tabular = true),
    moneyL = textStyle(body, FontWeight.W700, 24, 28, -0.3, lineHeightScale, letterSpacingEnabled, tabular = true),
    moneyM = textStyle(body, FontWeight.W600, 18, 24, -0.1, lineHeightScale, letterSpacingEnabled, tabular = true),
    moneyS = textStyle(body, FontWeight.W500, 14, 20, 0.0, lineHeightScale, letterSpacingEnabled, tabular = true),
    code = textStyle(FontFamily.Monospace, FontWeight.W500, 12, 16, 0.2, lineHeightScale, letterSpacingEnabled),
)
