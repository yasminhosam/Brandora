package com.yasminhosam.brandora.feature.dashboard.data.di

import com.yasminhosam.brandora.feature.dashboard.data.repository.DashboardRepositoryImpl
import com.yasminhosam.brandora.feature.dashboard.domain.repository.DashboardRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DashboardDataModule {

    @Binds
    abstract fun bindDashboardRepository(
        implementation: DashboardRepositoryImpl
    ): DashboardRepository
}
