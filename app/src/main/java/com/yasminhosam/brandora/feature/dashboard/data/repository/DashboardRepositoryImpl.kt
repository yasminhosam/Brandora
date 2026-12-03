package com.yasminhosam.brandora.feature.dashboard.data.repository

import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.dashboard.data.remote.DashboardRemoteDataSource
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardData
import com.yasminhosam.brandora.feature.dashboard.domain.repository.DashboardRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class DashboardRepositoryImpl @Inject constructor(
    private val remote: DashboardRemoteDataSource,
    private val currentBusinessStore: CurrentBusinessStore
) : DashboardRepository {

    override suspend fun getDashboard(range: String): ApiResult<DashboardData> {
        val businessId = currentBusinessStore.businessId.first() ?: return ApiResult.Error(ApiErrorType.UNKNOWN)
        return remote.getDashboard(businessId, range)
    }
}
