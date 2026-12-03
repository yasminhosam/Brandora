package com.yasminhosam.brandora.feature.dashboard.domain.repository

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardData

interface DashboardRepository {
    suspend fun getDashboard(range: String): ApiResult<DashboardData>
}
