package com.yasminhosam.brandora.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.core.ui.theme.BrandoraShapes
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.core.ui.theme.StatusStyle

// ---------------------------------------------------------------------------
// Card: a surface plus a 1 dp rule. No shadow, no elevation.
// ---------------------------------------------------------------------------

@Composable
fun BrandoraCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(BrandoraSpacing.cardPadding),
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val border = BorderStroke(1.dp, scheme.outlineVariant)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = BrandoraShapes.md,
            color = scheme.surface,
            contentColor = scheme.onSurface,
            border = border,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(contentPadding),
                content = content,
            )
        }
    } else {
        Surface(
            shape = BrandoraShapes.md,
            color = scheme.surface,
            contentColor = scheme.onSurface,
            border = border,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(contentPadding),
                content = content,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Section header
// ---------------------------------------------------------------------------

@Composable
fun BrandoraSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = BrandoraSpacing.space6,
                bottom = BrandoraSpacing.space3,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow,
                    style = BrandoraTheme.type.eyebrow,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        action?.invoke()
    }
}

// ---------------------------------------------------------------------------
// Ledger row: the single row primitive for orders, products, customers, chats.
// ---------------------------------------------------------------------------

@Composable
fun BrandoraLedgerRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    meta: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
    dividerStartInset: Dp = BrandoraSpacing.block,
) {
    val scheme = MaterialTheme.colorScheme
    val base = if (onClick != null) modifier.clickable(onClick = onClick) else modifier

    Column(base.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = BrandoraSpacing.listRowMinHeight)
                .padding(horizontal = BrandoraSpacing.block, vertical = BrandoraSpacing.space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(BrandoraSpacing.space4))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (badge != null) {
                        Spacer(Modifier.width(BrandoraSpacing.space3))
                        badge()
                    }
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (meta != null) {
                    Text(
                        text = meta,
                        style = BrandoraTheme.type.meta,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                if (footer != null) {
                    Spacer(Modifier.height(BrandoraSpacing.space2))
                    footer()
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(BrandoraSpacing.space4))
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing,
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = dividerStartInset),
                color = scheme.outlineVariant,
                thickness = 1.dp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Status badge: pill, always text + tone, never color alone.
// ---------------------------------------------------------------------------

@Composable
fun BrandoraStatusBadge(
    text: String,
    tone: StatusStyle,
    modifier: Modifier = Modifier,
    leadingDot: Boolean = false,
) {
    Row(
        modifier = modifier
            .clip(BrandoraShapes.full)
            .background(tone.container)
            .padding(horizontal = BrandoraSpacing.space3, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingDot) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(BrandoraShapes.full)
                    .background(tone.content),
            )
            Spacer(Modifier.width(BrandoraSpacing.space2))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = tone.content,
            maxLines = 1,
        )
    }
}

// ---------------------------------------------------------------------------
// Chip: filter/selection only, never a button.
// ---------------------------------------------------------------------------

@Composable
fun BrandoraChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val scheme = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        },
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        shape = BrandoraShapes.sm,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = scheme.surface,
            labelColor = scheme.onSurfaceVariant,
            iconColor = scheme.onSurfaceVariant,
            selectedContainerColor = scheme.primaryContainer,
            selectedLabelColor = scheme.onPrimaryContainer,
            selectedLeadingIconColor = scheme.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = scheme.outlineVariant,
            selectedBorderColor = scheme.primaryContainer,
        ),
        modifier = modifier,
    )
}
