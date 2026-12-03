package com.yasminhosam.brandora.feature.dashboard.domain.model

enum class DashboardRange(val value: String) {
    TODAY("today"),
    SEVEN_DAYS("7d"),
    THIRTY_DAYS("30d"),
    TWELVE_MONTHS("12m")
}

data class DashboardData(
    val range: String,
    val timeZone: String,
    val currency: String,
    val generatedAt: String,
    val period: Period,
    val previousPeriod: Period,
    val kpis: DashboardKpis,
    val trend: DashboardTrend,
    val topProducts: List<TopProduct>
)

data class Period(
    val from: String,
    val to: String
)

data class DashboardKpis(
    val totalSales: TotalSalesKpi,
    val revenue: RevenueKpi,
    val averageOrderValue: AverageOrderValueKpi,
    val topProduct: TopProductKpi?
)

data class TotalSalesKpi(
    val value: Int,
    val previous: Int?,
    val changePct: Double?,
    val unitsSold: Int
)

data class RevenueKpi(
    val value: String,
    val previous: String?,
    val changePct: Double?
)

data class AverageOrderValueKpi(
    val value: String?,
    val previous: String?,
    val changePct: Double?
)

data class TopProductKpi(
    val productId: String,
    val name: String,
    val quantity: Int,
    val revenue: String,
    val sharePct: Double
)

data class DashboardTrend(
    val granularity: String,
    val points: List<TrendPoint>
)

data class TrendPoint(
    val bucketStart: String,
    val revenue: String,
    val orders: Int,
    val previousRevenue: String,
    val previousOrders: Int
)

data class TopProduct(
    val productId: String,
    val name: String,
    val quantity: Int,
    val revenue: String
)
