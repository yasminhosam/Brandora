package com.yasminhosam.brandora.feature.profile.data.remote

import com.yasminhosam.brandora.core.network.ApiEndpoints
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.feature.business.data.remote.BusinessProfileDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

internal interface ProfileApiService {

    @GET(ApiEndpoints.BUSINESS_PROFILE)
    suspend fun getProfile(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String
    ): BusinessProfileDto

    @PATCH(ApiEndpoints.BUSINESS_PROFILE)
    suspend fun updateProfile(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Body body: RequestBody
    ): BusinessProfileDto

    @Multipart
    @PUT(ApiEndpoints.BUSINESS_LOGO)
    suspend fun uploadLogo(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Part file: MultipartBody.Part
    ): LogoResponseDto

    @DELETE(ApiEndpoints.BUSINESS_LOGO)
    suspend fun deleteLogo(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String
    ): LogoResponseDto
}
