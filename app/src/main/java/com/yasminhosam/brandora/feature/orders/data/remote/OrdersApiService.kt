package com.yasminhosam.brandora.feature.orders.data.remote

import com.yasminhosam.brandora.core.network.ApiEndpoints
import com.yasminhosam.brandora.core.network.ApiParams
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Owner-only orders contract. Internal because it exposes internal DTOs; only the
 * RemoteDataSource creates it. Create, edit, approve, reject, complete and cancel are
 * deliberately not retried automatically.
 */
internal interface OrdersApiService {

    @GET(ApiEndpoints.ORDER_LIST)
    suspend fun getOrders(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Query(ApiParams.QUERY_STATUS) status: String?,
        @Query(ApiParams.QUERY_LIMIT) limit: Int,
        @Query(ApiParams.QUERY_OFFSET) offset: Int
    ): OrdersPageDto

    @GET(ApiEndpoints.ORDER)
    suspend fun getOrder(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_ORDER_ID) orderId: String
    ): OrderDto

    /** 201 for a new order, 200 when this source message already has one; both return the order. */
    @POST(ApiEndpoints.ORDER_LIST)
    suspend fun createOrder(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Body body: CreateOrderRequestDto
    ): OrderDto

    /** PATCH carries explicit nulls for cleared custom prices, so it takes a prepared body. */
    @PATCH(ApiEndpoints.ORDER)
    suspend fun updateOrder(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_ORDER_ID) orderId: String,
        @Body body: RequestBody
    ): OrderDto

    @POST(ApiEndpoints.ORDER_APPROVE)
    suspend fun approveOrder(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_ORDER_ID) orderId: String,
        @Body body: ApproveOrderRequestDto
    ): OrderDto

    @POST(ApiEndpoints.ORDER_REJECT)
    suspend fun rejectOrder(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_ORDER_ID) orderId: String,
        @Body body: RejectOrderRequestDto
    ): OrderDto

    @POST(ApiEndpoints.ORDER_COMPLETE)
    suspend fun completeOrder(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_ORDER_ID) orderId: String
    ): OrderDto

    @POST(ApiEndpoints.ORDER_CANCEL)
    suspend fun cancelOrder(
        @Path(ApiParams.PATH_BUSINESS_ID) businessId: String,
        @Path(ApiParams.PATH_ORDER_ID) orderId: String,
        @Body body: CancelOrderRequestDto
    ): OrderDto
}
