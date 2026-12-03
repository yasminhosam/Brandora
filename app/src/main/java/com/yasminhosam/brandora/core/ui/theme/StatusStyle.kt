package com.yasminhosam.brandora.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * A semantic tone: a foreground color, a container fill, and the border that
 * separates the container from its parent surface.
 *
 * Components always use the pair. Feature code never reads raw hex.
 */
@Immutable
data class StatusStyle(
    val content: Color,
    val container: Color,
    val onContainer: Color = content,
    val border: Color = content.copy(alpha = 0.24f),
)

/**
 * The single extended-color model.
 *
 * `success`, `warning`, `danger`, `info`, `neutral`, `ai`, and `live` are the
 * only tones. The legacy aliases below map domain states onto them so existing
 * call sites keep working while screens migrate.
 */
@Immutable
data class ExtendedColors(
    val textMuted: Color,
    val success: StatusStyle,
    val warning: StatusStyle,
    val danger: StatusStyle,
    val info: StatusStyle,
    val neutral: StatusStyle,
    val ai: StatusStyle,
    val live: StatusStyle,
) {
    val pending get() = warning
    val approved get() = success
    val rejected get() = danger
    val inProgress get() = info

    /** Cancelled is a normal terminal state, not a failure. */
    val cancelled get() = neutral

    /** Inactive products are a lifecycle state, not an error. */
    val inactive get() = neutral

    val aiActive get() = ai
    val liveSignal get() = live
}

// ---------------------------------------------------------------------------
// Light tones
// ---------------------------------------------------------------------------

internal val LightExtendedColors = ExtendedColors(
    textMuted = LightOnSurfaceVariant,
    success = StatusStyle(content = Color(0xFF046B4E), container = Color(0xFFD3F5E6)),
    warning = StatusStyle(content = Color(0xFF8A4B00), container = Color(0xFFFFF1CC)),
    danger = StatusStyle(content = Color(0xFFB3261E), container = Color(0xFFF9DEDC)),
    info = StatusStyle(content = Color(0xFF3B5B7A), container = Color(0xFFE3EAF1)),
    neutral = StatusStyle(content = Color(0xFF57534E), container = Color(0xFFEDEBEA)),
    ai = StatusStyle(content = Color(0xFF5B3BB5), container = Color(0xFFE9DDFF)),
    live = StatusStyle(content = Color(0xFF0E7490), container = Color(0xFFCFFAFE)),
)

internal val DarkExtendedColors = ExtendedColors(
    textMuted = DarkOnSurfaceVariant,
    success = StatusStyle(content = Color(0xFF6EE7B7), container = Color(0xFF0B3B2E)),
    warning = StatusStyle(content = Color(0xFFFFC46B), container = Color(0xFF3D2A00)),
    danger = StatusStyle(content = Color(0xFFFFB4AB), container = Color(0xFF4A1512)),
    info = StatusStyle(content = Color(0xFFA9C2DB), container = Color(0xFF22313F)),
    neutral = StatusStyle(content = Color(0xFFA8A29E), container = Color(0xFF29221E)),
    ai = StatusStyle(content = Color(0xFFCFBDFF), container = Color(0xFF33215F)),
    live = StatusStyle(content = Color(0xFF67E8F9), container = Color(0xFF0B3A44)),
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

/**
 * Legacy accessor. Prefer `BrandoraTheme.semantic`.
 *
 * Kept so the 20+ existing call sites compile during the migration; it reads
 * the same composition local, so there is no second source of truth.
 */
@Deprecated(
    message = "Use BrandoraTheme.semantic instead.",
    replaceWith = ReplaceWith("BrandoraTheme.semantic"),
)
val MaterialTheme.extended: ExtendedColors
    @Composable get() = LocalExtendedColors.current
