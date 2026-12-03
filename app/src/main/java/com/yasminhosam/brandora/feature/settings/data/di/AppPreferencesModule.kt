package com.yasminhosam.brandora.feature.settings.data.di

import com.yasminhosam.brandora.feature.settings.data.local.AppPreferencesStore
import com.yasminhosam.brandora.feature.settings.domain.repository.AppPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppPreferencesModule {

    @Binds
    @Singleton
    abstract fun bindAppPreferencesRepository(
        implementation: AppPreferencesStore,
    ): AppPreferencesRepository
}
