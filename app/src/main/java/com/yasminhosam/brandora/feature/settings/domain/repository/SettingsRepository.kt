package com.yasminhosam.brandora.feature.settings.domain.repository

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.settings.domain.model.BusinessSettings
import com.yasminhosam.brandora.feature.settings.domain.model.CreateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.Faq
import com.yasminhosam.brandora.feature.settings.domain.model.FaqPage
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateFaqInput
import com.yasminhosam.brandora.feature.settings.domain.model.UpdateSettingsInput

interface SettingsRepository {
    suspend fun getSettings(businessId: String): ApiResult<BusinessSettings>
    suspend fun updateSettings(businessId: String, input: UpdateSettingsInput): ApiResult<BusinessSettings>
    suspend fun getFaqs(businessId: String, limit: Int = 20, offset: Int = 0): ApiResult<FaqPage>
    suspend fun createFaq(businessId: String, input: CreateFaqInput): ApiResult<Faq>
    suspend fun updateFaq(businessId: String, faqId: String, input: UpdateFaqInput): ApiResult<Faq>
    suspend fun deleteFaq(businessId: String, faqId: String): ApiResult<Unit>
}
