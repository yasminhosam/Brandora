package com.yasminhosam.brandora.feature.orders.domain.usecase

import com.yasminhosam.brandora.core.network.ApiConfig
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.orders.domain.repository.OrdersRepository
import javax.inject.Inject

class GetOrdersUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(
        status: OrderStatus?,
        offset: Int = ApiConfig.DEFAULT_OFFSET,
        limit: Int = ApiConfig.DEFAULT_LIMIT
    ): ApiResult<PagedList<Order>> = repository.getOrders(status, limit, offset)
}

class GetOrderUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(orderId: String): ApiResult<Order> = repository.getOrder(orderId)
}

class ApproveOrderUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(
        orderId: String,
        expectedVersion: Int,
        acceptCurrentPrices: Boolean = false
    ): ApiResult<OrderDecision> =
        repository.approveOrder(orderId, expectedVersion, acceptCurrentPrices)
}

class RejectOrderUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(orderId: String, reason: String?): ApiResult<OrderDecision> =
        repository.rejectOrder(orderId, reason)
}

class CreateOrderUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(
        sourceMessageId: String,
        items: List<OrderLineDraft>,
        notes: String?
    ): ApiResult<Order> = repository.createOrder(sourceMessageId, items, notes)
}

class UpdateOrderUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(
        orderId: String,
        expectedVersion: Int,
        items: List<OrderLineUpdate>
    ): ApiResult<Order> = repository.updateOrder(orderId, expectedVersion, items)
}

class CompleteOrderUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(orderId: String): ApiResult<OrderDecision> =
        repository.completeOrder(orderId)
}

class CancelOrderUseCase @Inject constructor(
    private val repository: OrdersRepository
) {
    suspend operator fun invoke(orderId: String, reason: String?): ApiResult<OrderDecision> =
        repository.cancelOrder(orderId, reason)
}
