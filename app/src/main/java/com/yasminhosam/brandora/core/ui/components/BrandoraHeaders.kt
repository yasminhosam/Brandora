package com.yasminhosam.brandora.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.core.ui.theme.BrandPalette
import com.yasminhosam.brandora.core.ui.theme.BrandoraShapes
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme

// ---------------------------------------------------------------------------
// Inset contract
//
// The screen root owns the status bar inset with `statusBarsPadding()`, so
// every header below assumes it starts at the safe top edge.
//
// The one exception is BrandoraBrandHeader: it paints a full-bleed surface, so
// it applies the status bar inset itself to keep the fill under the clock.
// A screen whose first element is a brand header must NOT also apply
// `statusBarsPadding()` at the root.
// ---------------------------------------------------------------------------

// ---------------------------------------------------------------------------
// Brand header: the one saturated surface in the product.
// Allowed on Home, Dashboard, and the import result screen. Never above a
// BrandoraTopBar, and never on lists, details, forms, chat, or settings.
// ---------------------------------------------------------------------------

private val LightHeroGradient = listOf(BrandPalette.Terracotta, BrandPalette.TerracottaDeep)
private val DarkHeroGradient = listOf(Color(0xFF29201B), Color(0xFF3A2519))
@Composable
fun BrandoraBrandHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    supporting: String? = null,
    gradient: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    footer: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    val content = if (isDark) scheme.onSurface else scheme.onPrimary

    val fill: Modifier =
        if (gradient) {
            Modifier.background(
                Brush.linearGradient(if (isDark) DarkHeroGradient else LightHeroGradient),
            )
        } else if (isDark) {
            Modifier.background(scheme.surfaceContainerHigh)
        } else {
            Modifier.background(scheme.primary)
        }

    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .then(fill)
            .statusBarsPadding()
            .padding(
                start = BrandoraSpacing.space6,
                end = BrandoraSpacing.space6,
                top = BrandoraSpacing.space5,
                bottom = BrandoraSpacing.space5,
            ),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                if (eyebrow != null) {
                    Text(
                        text = eyebrow,
                        style = BrandoraTheme.type.eyebrow,
                        // 0.92 keeps secondary text above 4.5:1 on the terracotta fill.
                        color = content.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(BrandoraSpacing.space2))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = content,
                )
                if (supporting != null) {
                    Spacer(Modifier.height(BrandoraSpacing.space2))
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodyMedium,
                        color = content.copy(alpha = 0.92f),
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space1),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
        if (footer != null) {
            Spacer(Modifier.height(BrandoraSpacing.space5))
            footer()
        }
    }
}

/** Icon button styled for a brand header surface. */
@Composable
fun BrandoraHeaderAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    val content = if (isDark) scheme.onSurface else scheme.onPrimary

    Box(modifier.size(BrandoraSpacing.touchTarget)) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = contentDescription, tint = content)
        }
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .size(8.dp)
                    .clip(BrandoraShapes.full)
                    .background(BrandoraTheme.semantic.warning.content),
            )
        }
    }
}

/** Icon button for paper surfaces (screen headers, top bars, toolbars). */
@Composable
fun BrandoraIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    badge: Boolean = false,
) {
    Box(modifier.size(BrandoraSpacing.touchTarget)) {
        IconButton(onClick = onClick, enabled = enabled) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 10.dp)
                    .size(8.dp)
                    .clip(BrandoraShapes.full)
                    .background(BrandoraTheme.semantic.warning.content),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Screen header: paper, large title, for list roots.
// ---------------------------------------------------------------------------

@Composable
fun BrandoraScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    eyebrow: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(
                start = BrandoraSpacing.phoneGutter,
                end = BrandoraSpacing.phoneGutter,
                top = BrandoraSpacing.space5,
                bottom = BrandoraSpacing.space4,
            ),
    ) {
        if (eyebrow != null) {
            Text(
                text = eyebrow,
                style = BrandoraTheme.type.eyebrow,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(BrandoraSpacing.space1))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(BrandoraSpacing.touchTarget)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.width(BrandoraSpacing.space2))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space1),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
        if (supporting != null) {
            Spacer(Modifier.height(BrandoraSpacing.space1))
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = if (onBack != null) Modifier.padding(start = BrandoraSpacing.space10) else Modifier,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Top bar: detail, editor, and modal screens.
// ---------------------------------------------------------------------------

@Composable
fun BrandoraTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    showDivider: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BrandoraSpacing.space11)
                    .padding(horizontal = BrandoraSpacing.space2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.size(BrandoraSpacing.touchTarget)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                } else {
                    Spacer(Modifier.width(BrandoraSpacing.space4))
                }
                if (leading != null) {
                    leading()
                    Spacer(Modifier.width(BrandoraSpacing.space3))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = BrandoraTheme.type.meta,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space1),
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions,
                )
            }
            if (showDivider) {
                androidx.compose.material3.HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 1.dp,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Process header: one component for every import step.
// ---------------------------------------------------------------------------

@Composable
fun BrandoraProcessHeader(
    step: Int,
    totalSteps: Int,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                horizontal = BrandoraSpacing.phoneGutter,
                vertical = BrandoraSpacing.space4,
            ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onClick = onBack, modifier = Modifier.size(BrandoraSpacing.touchTarget)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                }
                Spacer(Modifier.width(BrandoraSpacing.space2))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Step $step of $totalSteps",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(BrandoraSpacing.space4))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
        ) {
            repeat(totalSteps) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (index < step) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                        ),
                )
            }
        }
    }
}
