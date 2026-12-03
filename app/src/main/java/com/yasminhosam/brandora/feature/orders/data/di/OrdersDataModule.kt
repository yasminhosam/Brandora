package com.yasminhosam.brandora.feature.orders.data.di

import com.yasminhosam.brandora.feature.orders.data.repository.OrdersRepositoryImpl
import com.yasminhosam.brandora.feature.orders.domain.repository.OrdersRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class OrdersDataModule {

    @Binds
    abstract fun bindOrdersRepository(
        implementation: OrdersRepositoryImpl
    ): OrdersRepository
}
