package com.yasminhosam.brandora.feature.orders.domain.repository

import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus

/** Owner-only access to the business's orders. The business comes from the current business. */
interface OrdersRepository {

    /** Orders, newest first. A null [status] returns every status. */
    suspend fun getOrders(
        status: OrderStatus?,
        limit: Int,
        offset: Int
    ): ApiResult<PagedList<Order>>

    suspend fun getOrder(orderId: String): ApiResult<Order>

    /**
     * Creates (201) or returns the existing order (200) for [sourceMessageId]. The caller
     * validates line/quantity limits; the backend validates again.
     */
    suspend fun createOrder(
        sourceMessageId: String,
        items: List<OrderLineDraft>,
        notes: String?
    ): ApiResult<Order>

    /**
     * Replaces the complete pending line list. [expectedVersion] is the order.version the caller
     * read; a stale value returns ORDER_VERSION_CONFLICT and is never retried automatically.
     */
    suspend fun updateOrder(
        orderId: String,
        expectedVersion: Int,
        items: List<OrderLineUpdate>
    ): ApiResult<Order>

    /**
     * Approves a pending order with its current [expectedVersion]. Pass [acceptCurrentPrices] =
     * true only after the owner explicitly confirms a price change.
     */
    suspend fun approveOrder(
        orderId: String,
        expectedVersion: Int,
        acceptCurrentPrices: Boolean = false
    ): ApiResult<OrderDecision>

    /** Rejects a pending order; [reason] is optional and max 500 characters. */
    suspend fun rejectOrder(orderId: String, reason: String? = null): ApiResult<OrderDecision>

    /** Completes an IN_PROGRESS order; the body is empty. */
    suspend fun completeOrder(orderId: String): ApiResult<OrderDecision>

    /** Cancels an IN_PROGRESS order and always restores stock. */
    suspend fun cancelOrder(orderId: String, reason: String? = null): ApiResult<OrderDecision>
}
