package com.yasminhosam.brandora.feature.settings.data.remote

import com.yasminhosam.brandora.core.network.ApiErrorHandler
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.map
import com.yasminhosam.brandora.core.network.toJsonRequestBody
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.CreateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.FaqPage
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateSettingsInput
import javax.inject.Inject
import retrofit2.Retrofit

class SettingsRemoteDataSource @Inject constructor(
    retrofit: Retrofit,
    private val errorHandler: ApiErrorHandler
) {
    private val api: SettingsApiService = retrofit.create(SettingsApiService::class.java)

    suspend fun getSettings(businessId: String): ApiResult<BusinessSettings> =
        errorHandler.safeApiCall { api.getSettings(businessId) }.map { it.toDomain() }

    suspend fun updateSettings(businessId: String, input: UpdateSettingsInput): ApiResult<BusinessSettings> =
        errorHandler.safeApiCall {
            api.updateSettings(businessId, input.toJsonObject().toJsonRequestBody())
        }.map { it.toDomain() }

    suspend fun getFaqs(businessId: String, limit: Int = 20, offset: Int = 0): ApiResult<FaqPage> =
        errorHandler.safeApiCall {
            api.getFaqs(businessId, limit, offset)
        }.map { it.toDomain() }

    suspend fun createFaq(businessId: String, input: CreateFaqInput): ApiResult<Faq> =
        errorHandler.safeApiCall {
            api.createFaq(businessId, input.toDto())
        }.map { it.toDomain() }

    suspend fun updateFaq(businessId: String, faqId: String, input: UpdateFaqInput): ApiResult<Faq> =
        errorHandler.safeApiCall {
            api.updateFaq(businessId, faqId, input.toDto())
        }.map { it.toDomain() }

    suspend fun deleteFaq(businessId: String, faqId: String): ApiResult<Unit> =
        errorHandler.safeApiCall { api.deleteFaq(businessId, faqId) }
}
