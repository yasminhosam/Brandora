package com.yasminhosam.brandora.feature.profile.data.remote

import com.yasminhosam.brandora.core.network.ApiErrorHandler
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.map
import com.yasminhosam.brandora.core.network.toJsonRequestBody
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.LogoResult
import com.yasminhosam.brandora.feature.profile.domain.model.UpdateProfileInput
import javax.inject.Inject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit

class ProfileRemoteDataSource @Inject constructor(
    retrofit: Retrofit,
    private val errorHandler: ApiErrorHandler
) {
    private val api: ProfileApiService = retrofit.create(ProfileApiService::class.java)

    suspend fun getProfile(businessId: String): ApiResult<BusinessProfileDetail> =
        errorHandler.safeApiCall { api.getProfile(businessId) }.map { it.toProfileDetail() }

    suspend fun updateProfile(businessId: String, input: UpdateProfileInput): ApiResult<BusinessProfileDetail> =
        errorHandler.safeApiCall {
            api.updateProfile(businessId, input.toJsonObject().toJsonRequestBody())
        }.map { it.toProfileDetail() }

    suspend fun uploadLogo(businessId: String, bytes: ByteArray, mimeType: String): ApiResult<LogoResult> {
        val extension = when (mimeType) {
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            else -> ".jpg"
        }
        val filePart = MultipartBody.Part.createFormData(
            "file",
            "logo$extension",
            bytes.toRequestBody(mimeType.toMediaType())
        )
        return errorHandler.safeApiCall {
            api.uploadLogo(businessId, filePart)
        }.map { it.toDomain() }
    }

    suspend fun deleteLogo(businessId: String): ApiResult<LogoResult> =
        errorHandler.safeApiCall { api.deleteLogo(businessId) }.map { it.toDomain() }
}
