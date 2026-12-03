package com.yasminhosam.brandora.feature.dashboard.data.remote

import com.yasminhosam.brandora.core.network.ApiEndpoints
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.feature.dashboard.data.remote.dto.DashboardResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

internal interface DashboardApiService {

    @GET(ApiEndpoints.DASHBOARD)
    suspend fun getDashboard(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Query(ApiParams.QUERY_RANGE) range: String
    ): DashboardResponseDto
}
