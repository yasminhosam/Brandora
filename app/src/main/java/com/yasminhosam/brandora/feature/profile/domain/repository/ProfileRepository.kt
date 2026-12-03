package com.yasminhosam.brandora.feature.profile.domain.repository

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.LogoResult
import com.yasminhosam.brandora.feature.profile.domain.model.UpdateProfileInput

interface ProfileRepository {
    suspend fun getProfile(businessId: String): ApiResult<BusinessProfileDetail>
    suspend fun updateProfile(businessId: String, input: UpdateProfileInput): ApiResult<BusinessProfileDetail>
    suspend fun uploadLogo(businessId: String, bytes: ByteArray, mimeType: String): ApiResult<LogoResult>
    suspend fun deleteLogo(businessId: String): ApiResult<LogoResult>
}
