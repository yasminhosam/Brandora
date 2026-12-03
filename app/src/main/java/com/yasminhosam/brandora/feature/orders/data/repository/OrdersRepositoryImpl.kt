package com.yasminhosam.brandora.feature.orders.data.repository

import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.orders.data.remote.OrdersRemoteDataSource
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.orders.domain.repository.OrdersRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Refuses to call the backend without a current business rather than sending a placeholder id. */
class OrdersRepositoryImpl @Inject constructor(
    private val remote: OrdersRemoteDataSource,
    private val currentBusinessStore: CurrentBusinessStore
) : OrdersRepository {

    override suspend fun getOrders(
        status: OrderStatus?,
        limit: Int,
        offset: Int
    ): ApiResult<PagedList<Order>> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.getOrders(businessId, status, limit, offset)
    }

    override suspend fun getOrder(orderId: String): ApiResult<Order> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.getOrder(businessId, orderId)
    }

    override suspend fun createOrder(
        sourceMessageId: String,
        items: List<OrderLineDraft>,
        notes: String?
    ): ApiResult<Order> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.createOrder(businessId, sourceMessageId, items, notes)
    }

    override suspend fun approveOrder(
        orderId: String,
        expectedVersion: Int,
        acceptCurrentPrices: Boolean
    ): ApiResult<OrderDecision> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.approveOrder(businessId, orderId, expectedVersion, acceptCurrentPrices)
    }

    override suspend fun updateOrder(
        orderId: String,
        expectedVersion: Int,
        items: List<OrderLineUpdate>
    ): ApiResult<Order> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.updateOrder(businessId, orderId, expectedVersion, items)
    }

    override suspend fun rejectOrder(
        orderId: String,
        reason: String?
    ): ApiResult<OrderDecision> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.rejectOrder(businessId, orderId, reason)
    }

    override suspend fun completeOrder(orderId: String): ApiResult<OrderDecision> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.completeOrder(businessId, orderId)
    }

    override suspend fun cancelOrder(orderId: String, reason: String?): ApiResult<OrderDecision> {
        val businessId = currentBusinessStore.businessId.first() ?: return noBusiness()
        return remote.cancelOrder(businessId, orderId, reason)
    }

    private fun noBusiness() = ApiResult.Error(ApiErrorType.UNKNOWN)
}
