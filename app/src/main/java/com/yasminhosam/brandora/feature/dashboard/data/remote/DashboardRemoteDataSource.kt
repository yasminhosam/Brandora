package com.yasminhosam.brandora.feature.dashboard.data.remote

import com.yasminhosam.brandora.core.network.ApiErrorHandler
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.map
import com.yasminhosam.brandora.feature.dashboard.data.mapper.toDomain
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardData
import retrofit2.Retrofit
import javax.inject.Inject

class DashboardRemoteDataSource @Inject constructor(
    retrofit: Retrofit,
    private val errorHandler: ApiErrorHandler
) {
    private val api: DashboardApiService = retrofit.create(DashboardApiService::class.java)

    suspend fun getDashboard(businessId: String, range: String): ApiResult<DashboardData> =
        errorHandler.safeApiCall { api.getDashboard(businessId, range) }.map { it.toDomain() }
}
