package com.yasminhosam.brandora.feature.dashboard.data.mapper

import com.yasminhosam.brandora.feature.dashboard.data.remote.dto.*
import com.yasminhosam.brandora.feature.dashboard.domain.model.*

internal fun DashboardResponseDto.toDomain(): DashboardData = DashboardData(
    range = range,
    timeZone = timeZone,
    currency = currency,
    generatedAt = generatedAt,
    period = period.toDomain(),
    previousPeriod = previousPeriod.toDomain(),
    kpis = kpis.toDomain(),
    trend = trend.toDomain(),
    topProducts = topProducts.map { it.toDomain() }
)

internal fun PeriodDto.toDomain(): Period = Period(
    from = from,
    to = to
)

internal fun DashboardKpisDto.toDomain(): DashboardKpis = DashboardKpis(
    totalSales = totalSales.toDomain(),
    revenue = revenue.toDomain(),
    averageOrderValue = averageOrderValue.toDomain(),
    topProduct = topProduct?.toDomain()
)

internal fun TotalSalesKpiDto.toDomain(): TotalSalesKpi = TotalSalesKpi(
    value = value,
    previous = previous,
    changePct = changePct,
    unitsSold = unitsSold
)

internal fun RevenueKpiDto.toDomain(): RevenueKpi = RevenueKpi(
    value = value,
    previous = previous,
    changePct = changePct
)

internal fun AverageOrderValueKpiDto.toDomain(): AverageOrderValueKpi = AverageOrderValueKpi(
    value = value,
    previous = previous,
    changePct = changePct
)

internal fun TopProductKpiDto.toDomain(): TopProductKpi = TopProductKpi(
    productId = productId,
    name = name,
    quantity = quantity,
    revenue = revenue,
    sharePct = sharePct
)

internal fun DashboardTrendDto.toDomain(): DashboardTrend = DashboardTrend(
    granularity = granularity,
    points = points.map { it.toDomain() }
)

internal fun TrendPointDto.toDomain(): TrendPoint = TrendPoint(
    bucketStart = bucketStart,
    revenue = revenue,
    orders = orders,
    previousRevenue = previousRevenue,
    previousOrders = previousOrders
)

internal fun TopProductItemDto.toDomain(): TopProduct = TopProduct(
    productId = productId,
    name = name,
    quantity = quantity,
    revenue = revenue
)
