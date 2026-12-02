package com.yasminhosam.brandora.feature.orders.data.remote

import com.yasminhosam.brandora.core.network.ApiErrorHandler
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.map
import com.yasminhosam.brandora.core.network.toJsonRequestBody
import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.orders.data.mapper.toDecision
import com.yasminhosam.brandora.feature.orders.data.mapper.toDomain
import com.yasminhosam.brandora.feature.orders.data.mapper.toRequest
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import retrofit2.Retrofit
import javax.inject.Inject

class OrdersRemoteDataSource @Inject constructor(
    retrofit: Retrofit,
    private val errorHandler: ApiErrorHandler
) {
    private val api: OrdersApiService = retrofit.create(OrdersApiService::class.java)

    suspend fun getOrders(
        businessId: String,
        status: OrderStatus?,
        limit: Int,
        offset: Int
    ): ApiResult<PagedList<Order>> =
        errorHandler.safeApiCall {
            api.getOrders(businessId, status.toQuery(), limit, offset)
        }.map { it.toDomain() }

    suspend fun getOrder(businessId: String, orderId: String): ApiResult<Order> =
        errorHandler.safeApiCall { api.getOrder(businessId, orderId) }.map { it.toDomain() }

    suspend fun createOrder(
        businessId: String,
        sourceMessageId: String,
        items: List<OrderLineDraft>,
        notes: String?
    ): ApiResult<Order> =
        errorHandler.safeApiCall {
            api.createOrder(
                businessId,
                CreateOrderRequestDto(
                    sourceMessageId = sourceMessageId,
                    items = items.map { it.toRequest() },
                    notes = notes?.takeIf { it.isNotBlank() }
                )
            )
        }.map { it.toDomain() }

    suspend fun updateOrder(
        businessId: String,
        orderId: String,
        expectedVersion: Int,
        items: List<OrderLineUpdate>
    ): ApiResult<Order> =
        errorHandler.safeApiCall {
            api.updateOrder(
                businessId,
                orderId,
                updateOrderJson(expectedVersion, items).toJsonRequestBody()
            )
        }.map { it.toDomain() }

    suspend fun approveOrder(
        businessId: String,
        orderId: String,
        expectedVersion: Int,
        acceptCurrentPrices: Boolean
    ): ApiResult<OrderDecision> =
        errorHandler.safeApiCall {
            api.approveOrder(
                businessId,
                orderId,
                // false must serialize as omitted: only an explicit true accepts new prices.
                ApproveOrderRequestDto(
                    expectedVersion = expectedVersion,
                    acceptCurrentPrices = acceptCurrentPrices.takeIf { it }
                )
            )
        }.map { it.toDecision() }

    suspend fun rejectOrder(
        businessId: String,
        orderId: String,
        reason: String?
    ): ApiResult<OrderDecision> =
        errorHandler.safeApiCall {
            api.rejectOrder(
                businessId,
                orderId,
                RejectOrderRequestDto(reason = reason?.takeIf { it.isNotBlank() })
            )
        }.map { it.toDecision() }

    suspend fun completeOrder(
        businessId: String,
        orderId: String
    ): ApiResult<OrderDecision> =
        errorHandler.safeApiCall {
            api.completeOrder(businessId, orderId)
        }.map { it.toDecision() }

    suspend fun cancelOrder(
        businessId: String,
        orderId: String,
        reason: String?
    ): ApiResult<OrderDecision> =
        errorHandler.safeApiCall {
            api.cancelOrder(
                businessId,
                orderId,
                CancelOrderRequestDto(
                    confirmRestock = true,
                    reason = reason?.takeIf { it.isNotBlank() }
                )
            )
        }.map { it.toDecision() }

    /** null / UNKNOWN omit the filter (backend returns every status). */
    private fun OrderStatus?.toQuery(): String? = when (this) {
        OrderStatus.PENDING_APPROVAL -> "PENDING_APPROVAL"
        OrderStatus.IN_PROGRESS -> "IN_PROGRESS"
        OrderStatus.COMPLETED -> "COMPLETED"
        OrderStatus.CANCELLED -> "CANCELLED"
        else -> null
    }
}
