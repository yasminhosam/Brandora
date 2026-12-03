package com.yasminhosam.brandora.feature.dashboard.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.dashboard.domain.model.TrendPoint

/**
 * The dashboard's one hero: the revenue total, its previous-period delta, and
 * a two-series trend. The chart mirrors its time axis in RTL so the earliest
 * point sits on the reading edge.
 */
@Composable
fun RevenueTrendCard(
    label: String,
    amount: String,
    currency: String,
    changePct: Double?,
    periodLabel: String?,
    points: List<TrendPoint>,
    granularity: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val primary = scheme.primary
    val previousColor = scheme.onSurfaceVariant.copy(alpha = 0.45f)
    val gridColor = scheme.outlineVariant.copy(alpha = 0.7f)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val current = points.map { it.revenue.toAmount() }
    val previous = points.map { it.previousRevenue.toAmount() }

    BrandoraCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(BrandoraSpacing.summaryCardPadding)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            if (periodLabel != null) {
                Spacer(Modifier.width(BrandoraSpacing.space3))
                Text(
                    text = periodLabel,
                    style = BrandoraTheme.type.meta,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(BrandoraSpacing.space1))
        BrandoraMoney(
            amount = amount,
            currency = currency,
            style = BrandoraTheme.type.moneyXL,
        )
        if (changePct != null) {
            Spacer(Modifier.height(BrandoraSpacing.space2))
            ChangeLabel(changePct)
        }

        if (points.size >= 2) {
            Spacer(Modifier.height(BrandoraSpacing.space4))
            Row(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendItem(
                    color = primary,
                    dashed = false,
                    label = stringResource(R.string.dashboard_trend_current),
                )
                LegendItem(
                    color = previousColor,
                    dashed = true,
                    label = stringResource(R.string.dashboard_trend_previous),
                )
            }
            Spacer(Modifier.height(BrandoraSpacing.space2))
            Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                val maxValue = (current + previous).maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
                val top = 4.dp.toPx()
                val bottom = size.height - 2.dp.toPx()
                val chartHeight = bottom - top
                val stepX = size.width / (points.size - 1)

                fun xOf(index: Int) = if (rtl) size.width - index * stepX else index * stepX
                fun yOf(value: Double) = bottom - (value / maxValue * chartHeight).toFloat()
                fun pathOf(values: List<Double>) = Path().apply {
                    values.forEachIndexed { index, value ->
                        if (index == 0) moveTo(xOf(index), yOf(value))
                        else lineTo(xOf(index), yOf(value))
                    }
                }

                listOf(0f, 0.5f, 1f).forEach { fraction ->
                    val y = bottom - chartHeight * fraction
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                val line = pathOf(current)
                val area = Path().apply {
                    addPath(line)
                    lineTo(if (rtl) 0f else size.width, bottom)
                    lineTo(if (rtl) size.width else 0f, bottom)
                    close()
                }
                drawPath(
                    path = area,
                    color = primary.copy(alpha = 0.12f),
                )
                drawPath(
                    path = pathOf(previous),
                    color = previousColor,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                    ),
                )
                drawPath(
                    path = line,
                    color = primary,
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
                if (current.size <= 12) {
                    current.forEachIndexed { index, value ->
                        val center = Offset(xOf(index), yOf(value))
                        drawCircle(color = scheme.surface, radius = 4.dp.toPx(), center = center)
                        drawCircle(color = primary, radius = 2.5.dp.toPx(), center = center)
                    }
                }
            }
            Spacer(Modifier.height(BrandoraSpacing.space2))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = points.first().bucketStart.toLabel(granularity),
                    style = BrandoraTheme.type.meta,
                    color = scheme.onSurfaceVariant,
                )
                Text(
                    text = points.last().bucketStart.toLabel(granularity),
                    style = BrandoraTheme.type.meta,
                    color = scheme.onSurfaceVariant,
                )
            }
        } else {
            Spacer(Modifier.height(BrandoraSpacing.space3))
            Text(
                text = stringResource(R.string.dashboard_no_trend_data),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, dashed: Boolean, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.width(20.dp).height(2.dp)) {
            drawLine(
                color = color,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = size.height,
                pathEffect = if (dashed) {
                    PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
                } else {
                    null
                },
            )
        }
        Spacer(Modifier.width(BrandoraSpacing.space2))
        Text(
            text = label,
            style = BrandoraTheme.type.meta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun String.toAmount(): Double = replace(",", "").toDoubleOrNull() ?: 0.0

private fun String.toLabel(granularity: String): String =
    if (granularity.equals("hour", ignoreCase = true) && length >= 16) substring(11, 16)
    else if (length >= 10) substring(5, 10)
    else this
