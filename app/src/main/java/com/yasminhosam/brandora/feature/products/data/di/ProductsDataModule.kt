package com.yasminhosam.brandora.feature.products.data.di

import com.yasminhosam.brandora.feature.products.data.ProductImageFiles
import com.yasminhosam.brandora.feature.products.data.page.FetchAllFilterPageSource
import com.yasminhosam.brandora.feature.products.data.repository.ProductsRepositoryImpl
import com.yasminhosam.brandora.feature.products.domain.ProductImageReader
import com.yasminhosam.brandora.feature.products.domain.ProductPageSource
import com.yasminhosam.brandora.feature.products.domain.ProductsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProductsDataModule {
    @Binds
    @Singleton
    abstract fun repository(implementation: ProductsRepositoryImpl): ProductsRepository

    @Binds abstract fun imageReader(implementation: ProductImageFiles): ProductImageReader

    /** Primary page source: uses `?categoryId=` query param with fallback to local filtering. */
    @Binds abstract fun pageSource(implementation: FetchAllFilterPageSource): ProductPageSource
}
