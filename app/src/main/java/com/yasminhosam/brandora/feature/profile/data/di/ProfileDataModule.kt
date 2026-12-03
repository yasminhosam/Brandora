package com.yasminhosam.brandora.feature.profile.data.di

import com.yasminhosam.brandora.feature.profile.data.local.AndroidLogoFileReader
import com.yasminhosam.brandora.feature.profile.data.repository.ProfileRepositoryImpl
import com.yasminhosam.brandora.feature.profile.domain.repository.LogoFileReader
import com.yasminhosam.brandora.feature.profile.domain.repository.ProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileDataModule {

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        implementation: ProfileRepositoryImpl
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindLogoFileReader(
        implementation: AndroidLogoFileReader
    ): LogoFileReader
}
