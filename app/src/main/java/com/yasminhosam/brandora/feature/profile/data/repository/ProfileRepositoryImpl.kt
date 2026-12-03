package com.yasminhosam.brandora.feature.profile.data.repository

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.profile.data.remote.ProfileRemoteDataSource
import com.yasminhosam.brandora.feature.profile.domain.model.BusinessProfileDetail
import com.yasminhosam.brandora.feature.profile.domain.model.LogoResult
import com.yasminhosam.brandora.feature.profile.domain.model.UpdateProfileInput
import com.yasminhosam.brandora.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProfileRemoteDataSource
) : ProfileRepository {

    override suspend fun getProfile(businessId: String): ApiResult<BusinessProfileDetail> =
        remoteDataSource.getProfile(businessId)

    override suspend fun updateProfile(
        businessId: String,
        input: UpdateProfileInput
    ): ApiResult<BusinessProfileDetail> =
        remoteDataSource.updateProfile(businessId, input)

    override suspend fun uploadLogo(
        businessId: String,
        bytes: ByteArray,
        mimeType: String
    ): ApiResult<LogoResult> =
        remoteDataSource.uploadLogo(businessId, bytes, mimeType)

    override suspend fun deleteLogo(businessId: String): ApiResult<LogoResult> =
        remoteDataSource.deleteLogo(businessId)
}
