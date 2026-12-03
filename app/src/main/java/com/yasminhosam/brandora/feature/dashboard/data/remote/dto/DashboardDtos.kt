package com.yasminhosam.brandora.feature.dashboard.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class DashboardResponseDto(
    val range: String,
    val timeZone: String,
    val currency: String,
    val generatedAt: String,
    val period: PeriodDto,
    val previousPeriod: PeriodDto,
    val kpis: DashboardKpisDto,
    val trend: DashboardTrendDto,
    val topProducts: List<TopProductItemDto>
)

@Serializable
internal data class PeriodDto(
    val from: String,
    val to: String
)

@Serializable
internal data class DashboardKpisDto(
    val totalSales: TotalSalesKpiDto,
    val revenue: RevenueKpiDto,
    val averageOrderValue: AverageOrderValueKpiDto,
    val topProduct: TopProductKpiDto? = null
)

@Serializable
internal data class TotalSalesKpiDto(
    val value: Int,
    val previous: Int? = null,
    val changePct: Double? = null,
    val unitsSold: Int
)

@Serializable
internal data class RevenueKpiDto(
    val value: String,
    val previous: String? = null,
    val changePct: Double? = null
)

@Serializable
internal data class AverageOrderValueKpiDto(
    val value: String? = null,
    val previous: String? = null,
    val changePct: Double? = null
)

@Serializable
internal data class TopProductKpiDto(
    val productId: String,
    val name: String,
    val quantity: Int,
    val revenue: String,
    val sharePct: Double
)

@Serializable
internal data class DashboardTrendDto(
    val granularity: String,
    val points: List<TrendPointDto>
)

@Serializable
internal data class TrendPointDto(
    val bucketStart: String,
    val revenue: String,
    val orders: Int,
    val previousRevenue: String,
    val previousOrders: Int
)

@Serializable
internal data class TopProductItemDto(
    val productId: String,
    val name: String,
    val quantity: Int,
    val revenue: String
)
