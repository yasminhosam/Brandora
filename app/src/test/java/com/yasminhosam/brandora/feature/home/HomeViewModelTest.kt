package com.yasminhosam.brandora.feature.home

import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.feature.home.presentation.HomeEvent
import com.yasminhosam.brandora.feature.home.presentation.HomeViewModel
import com.yasminhosam.brandora.feature.inbox.FakeInboxRepository
import com.yasminhosam.brandora.feature.inbox.domain.model.ConversationStatus
import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.inbox.domain.usecase.GetConversationsUseCase
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.orders.domain.repository.OrdersRepository
import com.yasminhosam.brandora.feature.orders.domain.usecase.GetOrdersUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val inbox = FakeInboxRepository()
    private val orders = FakeOrdersRepository()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = HomeViewModel(
        getOrders = GetOrdersUseCase(orders),
        getConversations = GetConversationsUseCase(inbox)
    )

    @Test
    fun badge_usesTotalCountOfOpenChats_withOneItemPage() {
        inbox.conversationsResult = { _, _ -> ApiResult.Success(PagedList(emptyList(), 7, null)) }
        val vm = viewModel()
        vm.onEvent(HomeEvent.Refresh)
        assertEquals(7, vm.uiState.value.openChatCount)
        // One call from init and one from the explicit refresh; both ask for OPEN at offset 0.
        assertEquals(
            listOf(ConversationStatus.OPEN to 0, ConversationStatus.OPEN to 0),
            inbox.conversationCalls
        )
    }

    @Test
    fun failedRefresh_keepsLastKnownCount() {
        inbox.conversationsResult = { _, _ -> ApiResult.Success(PagedList(emptyList(), 3, null)) }
        val vm = viewModel()
        inbox.conversationsResult = { _, _ -> ApiResult.Error(ApiErrorType.NETWORK) }
        vm.onEvent(HomeEvent.Refresh)
        assertEquals(3, vm.uiState.value.openChatCount)
    }

    @Test
    fun pendingOrders_askForThreeItemsAndUseTotalCount() {
        orders.ordersResult = ApiResult.Success(PagedList(emptyList(), 5, null))
        val vm = viewModel()
        assertEquals(5, vm.uiState.value.pendingOrderCount)
        assertEquals(
            listOf(Triple(OrderStatus.PENDING_APPROVAL, 3, 0)),
            orders.ordersCalls
        )
    }

    @Test
    fun partialFailure_keepsChatsAndReportsTheError() {
        orders.ordersResult = ApiResult.Error(ApiErrorType.NETWORK)
        inbox.conversationsResult = { _, _ -> ApiResult.Success(PagedList(emptyList(), 2, null)) }
        val vm = viewModel()
        assertEquals(2, vm.uiState.value.openChatCount)
        assertEquals(true, vm.uiState.value.errorRes != null)
    }

    private class FakeOrdersRepository : OrdersRepository {
        val ordersCalls = mutableListOf<Triple<OrderStatus?, Int, Int>>()
        var ordersResult: ApiResult<PagedList<Order>> =
            ApiResult.Success(PagedList(emptyList(), 0, null))

        override suspend fun getOrders(
            status: OrderStatus?,
            limit: Int,
            offset: Int
        ): ApiResult<PagedList<Order>> {
            ordersCalls += Triple(status, limit, offset)
            return ordersResult
        }

        override suspend fun getOrder(orderId: String): ApiResult<Order> =
            ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun createOrder(
            sourceMessageId: String,
            items: List<OrderLineDraft>,
            notes: String?
        ): ApiResult<Order> = ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun approveOrder(
            orderId: String,
            expectedVersion: Int,
            acceptCurrentPrices: Boolean
        ): ApiResult<OrderDecision> = ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun updateOrder(
            orderId: String,
            expectedVersion: Int,
            items: List<OrderLineUpdate>
        ): ApiResult<Order> = ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun rejectOrder(
            orderId: String,
            reason: String?
        ): ApiResult<OrderDecision> = ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun completeOrder(orderId: String): ApiResult<OrderDecision> =
            ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun cancelOrder(
            orderId: String,
            reason: String?
        ): ApiResult<OrderDecision> = ApiResult.Error(ApiErrorType.UNKNOWN)
    }
}
