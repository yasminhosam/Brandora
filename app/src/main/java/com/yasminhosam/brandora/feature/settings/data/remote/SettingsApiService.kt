package com.yasminhosam.brandora.feature.settings.data.remote

import com.yasminhosam.brandora.core.network.ApiEndpoints
import com.yasminhosam.brandora.core.network.ApiParams
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface SettingsApiService {

    @GET(ApiEndpoints.BUSINESS_SETTINGS)
    suspend fun getSettings(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String
    ): BusinessSettingsDto

    @PATCH(ApiEndpoints.BUSINESS_SETTINGS)
    suspend fun updateSettings(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Body body: RequestBody
    ): BusinessSettingsDto

    @GET(ApiEndpoints.BUSINESS_FAQS)
    suspend fun getFaqs(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Query(ApiParams.QUERY_LIMIT) limit: Int = 20,
        @Query(ApiParams.QUERY_OFFSET) offset: Int = 0
    ): FaqListResponseDto

    @POST(ApiEndpoints.BUSINESS_FAQS)
    suspend fun createFaq(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Body body: CreateFaqRequestDto
    ): FaqDto

    @PATCH(ApiEndpoints.BUSINESS_FAQ)
    suspend fun updateFaq(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_FAQ_ID) faqId: String,
        @Body body: UpdateFaqRequestDto
    ): FaqDto

    @DELETE(ApiEndpoints.BUSINESS_FAQ)
    suspend fun deleteFaq(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_FAQ_ID) faqId: String
    )
}
