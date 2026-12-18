package com.yasminhosam.brandora.feature.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraBrandHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraHeaderAction
import com.yasminhosam.brandora.core.ui.components.BrandoraLedgerRow
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.components.BrandoraQuantity
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.dashboard.domain.model.AverageOrderValueKpi
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardData
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardKpis
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardRange
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardTrend
import com.yasminhosam.brandora.feature.dashboard.domain.model.Period
import com.yasminhosam.brandora.feature.dashboard.domain.model.RevenueKpi
import com.yasminhosam.brandora.feature.dashboard.domain.model.TopProduct
import com.yasminhosam.brandora.feature.dashboard.domain.model.TopProductKpi
import com.yasminhosam.brandora.feature.dashboard.domain.model.TotalSalesKpi
import com.yasminhosam.brandora.feature.dashboard.domain.model.TrendPoint
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onEvent: (DashboardEvent) -> Unit,
    onOrdersClick: () -> Unit,
    onSoldOrdersClick: () -> Unit,
    onProductsClick: () -> Unit,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { onEvent(DashboardEvent.ScreenResumed) }

    val scheme = MaterialTheme.colorScheme
    val data = state.data
    val headerContent = if (scheme.surface.luminance() < 0.5f) scheme.onSurface else scheme.onPrimary
    val locale = LocalConfiguration.current.locales[0]
    val topProducts = data?.let { dashboard ->
        dashboard.topProducts.ifEmpty {
            listOfNotNull(
                dashboard.kpis.topProduct?.let {
                    TopProduct(
                        productId = it.productId,
                        name = it.name,
                        quantity = it.quantity,
                        revenue = it.revenue,
                    )
                }
            )
        }
    }.orEmpty()
    val hasSales = data != null && (data.kpis.totalSales.value > 0 || topProducts.isNotEmpty())

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onEvent(DashboardEvent.Refresh) },
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                BrandoraBrandHeader(
                    title = stringResource(R.string.dashboard_title),
                    eyebrow = "BRANDORA",
                    supporting = stringResource(R.string.dashboard_subtitle),
                    gradient = true,
                    actions = {
                        if (state.isRefreshing) {
                            Box(
                                modifier = Modifier.size(BrandoraSpacing.touchTarget),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = headerContent,
                                )
                            }
                        } else {
                            BrandoraHeaderAction(
                                icon = Icons.Filled.Refresh,
                                contentDescription = stringResource(R.string.dashboard_refresh),
                                onClick = { onEvent(DashboardEvent.Refresh) },
                            )
                        }
                    },
                )
            }

            item {
                RangeSelector(
                    selected = state.range,
                    isLoading = state.isLoading && data != null,
                    onSelected = { onEvent(DashboardEvent.RangeSelected(it)) },
                )
            }

            if (data == null) {
                if (state.isLoading) {
                    item { DashboardSkeleton() }
                } else {
                    item {
                        BrandoraErrorState(
                            title = stringResource(state.errorRes ?: R.string.error_unknown),
                            onRetry = { onEvent(DashboardEvent.RetryClicked) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = BrandoraSpacing.phoneGutter),
                        )
                    }
                }
            } else {
                val products = topProducts.distinctBy { it.productId }

                item {
                    Column(Modifier.padding(horizontal = BrandoraSpacing.phoneGutter)) {
                        state.errorRes?.let { errorRes ->
                            Spacer(Modifier.height(BrandoraSpacing.space3))
                            BrandoraErrorBanner(
                                message = stringResource(errorRes),
                                onRetry = { onEvent(DashboardEvent.RetryClicked) },
                            )
                        }

                        Spacer(Modifier.height(BrandoraSpacing.space4))

                        if (!hasSales) {
                            BrandoraEmptyState(
                                title = stringResource(R.string.dashboard_empty_title),
                                body = stringResource(R.string.dashboard_empty_body),
                                icon = Icons.Filled.DateRange,
                                primaryAction = {
                                    BrandoraButton(
                                        text = stringResource(R.string.dashboard_view_orders),
                                        onClick = onOrdersClick,
                                    )
                                },
                            )
                        } else {
                            RevenueTrendCard(
                                label = stringResource(R.string.dashboard_revenue),
                                amount = data.kpis.revenue.value,
                                currency = data.currency,
                                changePct = data.kpis.revenue.changePct,
                                periodLabel = remember(locale, data.period, data.trend.granularity) {
                                    formatPeriod(data.period, data.trend.granularity, locale)
                                },
                                points = data.trend.points,
                                granularity = data.trend.granularity,
                            )

                            BrandoraSectionHeader(
                                title = stringResource(R.string.dashboard_summary),
                                action = {
                                    BrandoraTextButton(
                                        text = stringResource(R.string.dashboard_view_orders),
                                        onClick = onOrdersClick,
                                    )
                                },
                            )
                            SummaryCard(data = data, onSoldOrdersClick = onSoldOrdersClick)

                            if (products.isEmpty()) {
                                Spacer(Modifier.height(BrandoraSpacing.space6))
                                Text(
                                    text = stringResource(R.string.dashboard_no_top_products),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                            } else {
                                BrandoraSectionHeader(
                                    title = stringResource(R.string.dashboard_top_products),
                                    action = {
                                        BrandoraTextButton(
                                            text = stringResource(R.string.dashboard_view_products),
                                            onClick = onProductsClick,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                if (hasSales && products.isNotEmpty()) {
                    val rankInset = BrandoraSpacing.phoneGutter +
                        BrandoraSpacing.space9 +
                        BrandoraSpacing.space4

                    itemsIndexed(
                        items = products,
                        key = { _, product -> product.productId },
                    ) { index, product ->
                        val share = data.kpis.topProduct
                            ?.takeIf { it.productId == product.productId }
                            ?.sharePct
                        val units = stringResource(R.string.dashboard_units_sold, product.quantity)
                        val subtitle = if (share != null) {
                            units + " · " + stringResource(R.string.dashboard_share_pct, share)
                        } else {
                            units
                        }

                        BrandoraLedgerRow(
                            title = product.name,
                            subtitle = subtitle,
                            leading = { RankBadge(index + 1) },
                            trailing = {
                                BrandoraMoney(
                                    amount = product.revenue,
                                    currency = data.currency,
                                    style = BrandoraTheme.type.moneyM,
                                )
                            },
                            onClick = { onProductClick(product.productId) },
                            showDivider = index < products.lastIndex,
                            dividerStartInset = rankInset,
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(BrandoraSpacing.space7))
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    data: DashboardData,
    onSoldOrdersClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme

    BrandoraCard {
        StatRow(
            label = stringResource(R.string.dashboard_sold_orders),
            value = {
                BrandoraQuantity(
                    value = data.kpis.totalSales.value,
                    style = BrandoraTheme.type.moneyM,
                )
            },
            changePct = data.kpis.totalSales.changePct,
            caption = stringResource(R.string.dashboard_sold_orders_caption),
            onClick = onSoldOrdersClick,
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = BrandoraSpacing.space3),
            color = scheme.outlineVariant,
        )
        StatRow(
            label = stringResource(R.string.dashboard_avg_order_value),
            value = {
                val average = data.kpis.averageOrderValue.value
                if (average != null) {
                    BrandoraMoney(
                        amount = average,
                        currency = data.currency,
                        style = BrandoraTheme.type.moneyM,
                    )
                } else {
                    Text(
                        text = "—",
                        style = BrandoraTheme.type.moneyM,
                        color = scheme.onSurfaceVariant,
                    )
                }
            },
            changePct = data.kpis.averageOrderValue.changePct,
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = BrandoraSpacing.space3),
            color = scheme.outlineVariant,
        )
        StatRow(
            label = stringResource(R.string.dashboard_units_sold_label),
            value = {
                BrandoraQuantity(
                    value = data.kpis.totalSales.unitsSold,
                    style = BrandoraTheme.type.moneyM,
                )
            },
        )
    }
}

@Composable
private fun StatRow(
    label: String,
    value: @Composable () -> Unit,
    changePct: Double? = null,
    caption: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (caption != null) {
                Spacer(Modifier.height(BrandoraSpacing.space1))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(BrandoraSpacing.space4))
        Column(horizontalAlignment = Alignment.End) {
            value()
            if (changePct != null) {
                Spacer(Modifier.height(BrandoraSpacing.space1))
                ChangeLabel(changePct)
            }
        }
    }
}

private fun formatPeriod(period: Period, granularity: String, locale: Locale): String {
    fun parse(value: String): LocalDate? =
        runCatching { LocalDate.parse(value.take(10)) }.getOrNull()

    val from = parse(period.from)
    val to = parse(period.to)
    if (from == null || to == null) return "${period.from} – ${period.to}"

    val monthly = granularity.equals("month", ignoreCase = true)
    if (from == to) {
        return DateTimeFormatter
            .ofPattern(if (monthly) "MMM yyyy" else "d MMM", locale)
            .format(from)
    }

    val pattern = when {
        monthly -> "MMM yyyy"
        from.year == to.year -> "d MMM"
        else -> "d MMM yyyy"
    }
    val formatter = DateTimeFormatter.ofPattern(pattern, locale)
    return "${formatter.format(from)} – ${formatter.format(to)}"
}

@Preview(name = "Dashboard", showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    BrandoraTheme {
        DashboardScreen(
            state = DashboardUiState(
                range = DashboardRange.SEVEN_DAYS,
                data = DashboardData(
                    range = "7d",
                    timeZone = "UTC",
                    currency = "EGP",
                    generatedAt = "2026-11-30T20:00:00Z",
                    period = Period(from = "2026-11-23", to = "2026-11-30"),
                    previousPeriod = Period(from = "2026-11-16", to = "2026-11-23"),
                    kpis = DashboardKpis(
                        totalSales = TotalSalesKpi(value = 150, previous = 120, changePct = 25.0, unitsSold = 180),
                        revenue = RevenueKpi(value = "45,000", previous = "36,000", changePct = 25.0),
                        averageOrderValue = AverageOrderValueKpi(value = "300", previous = "300", changePct = 0.0),
                        topProduct = TopProductKpi(
                            productId = "p1",
                            name = "Linen Summer Dress",
                            quantity = 42,
                            revenue = "12,600",
                            sharePct = 28.0
                        )
                    ),
                    trend = DashboardTrend(
                        granularity = "day",
                        points = listOf(
                            TrendPoint("2026-11-23", "4,000", 16, "3,600", 14),
                            TrendPoint("2026-11-24", "5,200", 19, "4,300", 16),
                            TrendPoint("2026-11-25", "5,000", 18, "4,100", 15),
                            TrendPoint("2026-11-26", "6,300", 22, "5,000", 18),
                            TrendPoint("2026-11-27", "5,800", 20, "4,800", 17),
                            TrendPoint("2026-11-28", "7,000", 24, "5,600", 20),
                            TrendPoint("2026-11-29", "5,700", 19, "4,700", 17),
                            TrendPoint("2026-11-30", "6,000", 12, "4,900", 9)
                        )
                    ),
                    topProducts = listOf(
                        TopProduct(productId = "p1", name = "Linen Summer Dress", quantity = 42, revenue = "12,600"),
                        TopProduct(productId = "p2", name = "Classic Denim Jacket", quantity = 25, revenue = "10,000"),
                        TopProduct(productId = "p3", name = "Cotton T-Shirt", quantity = 60, revenue = "9,000")
                    )
                ),
                isLoading = false
            ),
            onEvent = {},
            onOrdersClick = {},
            onSoldOrdersClick = {},
            onProductsClick = {},
            onProductClick = {}
        )
    }
}
