package com.yasminhosam.brandora.feature.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraChip
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraSkeleton
import com.yasminhosam.brandora.core.ui.theme.BrandoraShapes
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardRange
import java.text.NumberFormat
import kotlin.math.abs

/**
 * A finite delta is only "real" when it has moved by at least 0.05%; anything
 * inside that band is reported as flat so rounding noise does not become a
 * green or red signal.
 */
private const val FlatChangeThreshold = 0.05

@Composable
internal fun RangeSelector(
    selected: DashboardRange,
    isLoading: Boolean,
    onSelected: (DashboardRange) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = BrandoraSpacing.phoneGutter,
                vertical = BrandoraSpacing.space3,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
        ) {
            DashboardRange.entries.forEach { range ->
                BrandoraChip(
                    label = stringResource(range.labelRes()),
                    selected = range == selected,
                    onClick = { onSelected(range) },
                )
            }
        }
        if (isLoading) {
            Spacer(Modifier.width(BrandoraSpacing.space3))
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
            )
        }
    }
}

@Composable
internal fun ChangeLabel(
    changePct: Double?,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelMedium,
) {
    if (changePct == null) return

    val locale = LocalConfiguration.current.locales[0]
    val numberFormat = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = 1
            maximumFractionDigits = 1
        }
    }
    val isFlat = abs(changePct) < FlatChangeThreshold
    val text = if (isFlat) {
        stringResource(R.string.dashboard_change_flat)
    } else {
        val formatted = numberFormat.format(changePct)
        val signed = if (changePct > 0) "+$formatted" else formatted
        stringResource(R.string.dashboard_change_vs_previous, signed)
    }
    val tone = when {
        isFlat -> BrandoraTheme.semantic.neutral.content
        changePct > 0 -> BrandoraTheme.semantic.success.content
        else -> BrandoraTheme.semantic.danger.content
    }

    Text(
        text = text,
        style = style,
        color = tone,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Rank marker for a top-products ledger row; the leader uses the action tint. */
@Composable
internal fun RankBadge(rank: Int) {
    val scheme = MaterialTheme.colorScheme
    val isLeader = rank == 1

    Box(
        modifier = Modifier
            .size(BrandoraSpacing.space9)
            .clip(BrandoraShapes.sm)
            .background(if (isLeader) scheme.primaryContainer else scheme.surfaceContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = rank.toString().padStart(2, '0'),
            style = BrandoraTheme.type.moneyS,
            color = if (isLeader) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun DashboardSkeleton() {
    Column(
        modifier = Modifier.padding(top = BrandoraSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4),
    ) {
        BrandoraSkeleton(
            modifier = Modifier
                .padding(horizontal = BrandoraSpacing.phoneGutter)
                .fillMaxWidth()
                .height(280.dp),
            shape = BrandoraShapes.md,
        )
        BrandoraCard(modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter)) {
            repeat(3) { index ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = BrandoraSpacing.space3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandoraSkeleton(Modifier.width(96.dp).height(14.dp))
                    Spacer(Modifier.weight(1f))
                    BrandoraSkeleton(Modifier.width(64.dp).height(18.dp))
                }
                if (index < 2) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
        BrandoraLoadingList(rows = 3, showLeading = true)
    }
}

private fun DashboardRange.labelRes(): Int = when (this) {
    DashboardRange.TODAY -> R.string.dashboard_range_today
    DashboardRange.SEVEN_DAYS -> R.string.dashboard_range_7d
    DashboardRange.THIRTY_DAYS -> R.string.dashboard_range_30d
    DashboardRange.TWELVE_MONTHS -> R.string.dashboard_range_12m
}
