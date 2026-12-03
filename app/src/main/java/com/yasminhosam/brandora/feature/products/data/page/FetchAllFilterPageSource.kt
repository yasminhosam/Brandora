package com.yasminhosam.brandora.feature.products.data.page

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.products.domain.CategoryFilter
import com.yasminhosam.brandora.feature.products.domain.ProductPageSource
import com.yasminhosam.brandora.feature.products.domain.ProductsRepository
import com.yasminhosam.brandora.feature.products.domain.model.Page
import com.yasminhosam.brandora.feature.products.domain.model.PageInfo
import com.yasminhosam.brandora.feature.products.domain.model.Product
import javax.inject.Inject

/**
 * Robust [ProductPageSource]: sends `?categoryId=` to the backend first. If the backend handles it,
 * the server-filtered page is returned with local filtering safeguard. If the backend rejects
 * the `categoryId` query param, falls back seamlessly to gathering pages and filtering locally.
 */
class FetchAllFilterPageSource
@Inject
constructor(private val repository: ProductsRepository) : ProductPageSource {
    override suspend fun page(
        business: String,
        filter: CategoryFilter,
        offset: Int,
        targetCount: Int,
    ): ApiResult<Page<Product>> {
        val catId = (filter as? CategoryFilter.Category)?.id
        val matches: (Product) -> Boolean =
            when (filter) {
                CategoryFilter.All -> ({ _: Product -> true })
                is CategoryFilter.Category -> ({ product -> product.categoryId == filter.id })
            }

        var serverFiltering = catId != null
        var firstRequest = true
        var nextOffset: Int? = offset
        val collected = mutableListOf<Product>()
        var last: Page<Product>? = null
        while (nextOffset != null) {
            val current = nextOffset
            when (
                val result =
                    repository.list(
                        business,
                        current,
                        categoryId = if (serverFiltering) catId else null,
                    )
            ) {
                is ApiResult.Error -> {
                    // The backend rejects unknown query params. Only fall back when the very
                    // first request fails; a later error is a real failure, not a rejection.
                    if (serverFiltering && firstRequest && catId != null) {
                        serverFiltering = false
                        continue
                    }
                    return result
                }
                is ApiResult.Success -> {
                    firstRequest = false
                    collected += result.data.items.filter(matches)
                    last = result.data
                    val following = result.data.pagination.nextOffset
                    nextOffset =
                        if (
                            collected.size >= targetCount ||
                                !result.data.pagination.hasMore ||
                                following == null ||
                                following <= current
                        ) {
                            null
                        } else {
                            following
                        }
                }
            }
        }
        val page = last ?: return ApiResult.Success(Page(emptyList(), PageInfo()))
        return ApiResult.Success(Page(collected.distinctBy { it.id }, page.pagination))
    }
}
