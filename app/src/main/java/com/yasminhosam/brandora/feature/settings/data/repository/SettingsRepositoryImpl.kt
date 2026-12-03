package com.yasminhosam.brandora.feature.settings.data.repository

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.settings.data.remote.SettingsRemoteDataSource
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.CreateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.FaqPage
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateSettingsInput
import com.yasminhosam.brandora.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val remoteDataSource: SettingsRemoteDataSource
) : SettingsRepository {

    override suspend fun getSettings(businessId: String): ApiResult<BusinessSettings> =
        remoteDataSource.getSettings(businessId)

    override suspend fun updateSettings(
        businessId: String,
        input: UpdateSettingsInput
    ): ApiResult<BusinessSettings> =
        remoteDataSource.updateSettings(businessId, input)

    override suspend fun getFaqs(businessId: String, limit: Int, offset: Int): ApiResult<FaqPage> =
        remoteDataSource.getFaqs(businessId, limit, offset)

    override suspend fun createFaq(businessId: String, input: CreateFaqInput): ApiResult<Faq> =
        remoteDataSource.createFaq(businessId, input)

    override suspend fun updateFaq(
        businessId: String,
        faqId: String,
        input: UpdateFaqInput
    ): ApiResult<Faq> =
        remoteDataSource.updateFaq(businessId, faqId, input)

    override suspend fun deleteFaq(businessId: String, faqId: String): ApiResult<Unit> =
        remoteDataSource.deleteFaq(businessId, faqId)
}
