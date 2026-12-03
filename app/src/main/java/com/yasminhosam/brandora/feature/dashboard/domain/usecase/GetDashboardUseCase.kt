package com.yasminhosam.brandora.feature.dashboard.domain.usecase

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardData
import com.yasminhosam.brandora.feature.dashboard.domain.repository.DashboardRepository
import javax.inject.Inject

class GetDashboardUseCase @Inject constructor(
    private val repository: DashboardRepository
) {
    suspend operator fun invoke(range: String): ApiResult<DashboardData> =
        repository.getDashboard(range)
}
