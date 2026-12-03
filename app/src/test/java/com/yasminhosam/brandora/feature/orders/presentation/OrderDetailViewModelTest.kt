package com.yasminhosam.brandora.feature.orders.presentation

import androidx.lifecycle.SavedStateHandle
import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.OrderErrorCodes
import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.orders.domain.model.CustomerNotification
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderCustomer
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderItem
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.orders.domain.repository.OrdersRepository
import com.yasminhosam.brandora.feature.orders.domain.usecase.ApproveOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.CancelOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.CompleteOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.GetOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.RejectOrderUseCase
import com.yasminhosam.brandora.feature.orders.presentation.detail.OrderDetailEvent
import com.yasminhosam.brandora.feature.orders.presentation.detail.OrderDetailViewModel
import com.yasminhosam.brandora.feature.products.domain.ProductsRepository
import com.yasminhosam.brandora.feature.products.domain.model.Category
import com.yasminhosam.brandora.feature.products.domain.model.ImageDelete
import com.yasminhosam.brandora.feature.products.domain.model.ImageUpload
import com.yasminhosam.brandora.feature.products.domain.model.Images
import com.yasminhosam.brandora.feature.products.domain.model.InventoryAdjustment
import com.yasminhosam.brandora.feature.products.domain.model.Page
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.ProductDraft
import com.yasminhosam.brandora.feature.products.domain.model.StockMovement
import com.yasminhosam.brandora.feature.products.domain.model.Variant
import com.yasminhosam.brandora.feature.products.domain.model.VariantDraft
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderDetailViewModelTest {

    private val repo = FakeOrdersRepository()
    private val productsRepo = FakeProductsRepository()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun vm() = OrderDetailViewModel(
        GetOrderUseCase(repo),
        ApproveOrderUseCase(repo),
        RejectOrderUseCase(repo),
        CompleteOrderUseCase(repo),
        CancelOrderUseCase(repo),
        SavedStateHandle(mapOf(ApiParams.PATH_ORDER_ID to "o1")),
        productsRepo
    )

    @Test
    fun `price change reloads and waits for explicit confirmation`() {
        repo.orderResults += ApiResult.Success(order(total = "100.00"))
        repo.approveResults += ApiResult.Error(
            ApiErrorType.CONFLICT,
            errorCode = OrderErrorCodes.ORDER_PRICE_CHANGED
        )
        repo.orderResults += ApiResult.Success(order(total = "120.00", unitPrice = "60.00"))

        val vm = vm()
        assertEquals("100.00", vm.uiState.value.order?.total)

        vm.onEvent(OrderDetailEvent.ApproveClicked)

        val state = vm.uiState.value
        assertEquals(listOf(Triple("o1", 3, false)), repo.approveCalls)
        assertEquals(listOf("o1", "o1"), repo.getOrderCalls)
        assertTrue(state.showPriceChangeDialog)
        assertEquals("120.00", state.order?.total)
        assertEquals("60.00", state.order?.items?.single()?.unitPrice)
        assertFalse(state.isApproving)
    }

    @Test
    fun `confirming the new prices approves with acceptCurrentPrices`() {
        repo.orderResults += ApiResult.Success(order(total = "100.00"))
        repo.approveResults += ApiResult.Error(
            ApiErrorType.CONFLICT,
            errorCode = OrderErrorCodes.ORDER_PRICE_CHANGED
        )
        repo.orderResults += ApiResult.Success(order(total = "120.00", unitPrice = "60.00"))
        repo.approveResults += ApiResult.Success(
            decision(order(status = OrderStatus.IN_PROGRESS, total = "120.00", unitPrice = "60.00"))
        )

        val vm = vm()
        vm.onEvent(OrderDetailEvent.ApproveClicked)
        assertTrue(vm.uiState.value.showPriceChangeDialog)

        vm.onEvent(OrderDetailEvent.PriceChangeConfirmed)

        val state = vm.uiState.value
        assertEquals(
            listOf(Triple("o1", 3, false), Triple("o1", 3, true)),
            repo.approveCalls
        )
        assertFalse(state.showPriceChangeDialog)
        assertFalse(state.isApproving)
        assertEquals(OrderStatus.IN_PROGRESS, state.order?.status)
        assertFalse(state.order!!.canApprove)
    }

    @Test
    fun `dismissing the price change does not retry`() {
        repo.orderResults += ApiResult.Success(order(total = "100.00"))
        repo.approveResults += ApiResult.Error(
            ApiErrorType.CONFLICT,
            errorCode = OrderErrorCodes.ORDER_PRICE_CHANGED
        )
        repo.orderResults += ApiResult.Success(order(total = "120.00", unitPrice = "60.00"))

        val vm = vm()
        vm.onEvent(OrderDetailEvent.ApproveClicked)
        vm.onEvent(OrderDetailEvent.PriceChangeDismissed)

        assertFalse(vm.uiState.value.showPriceChangeDialog)
        assertEquals(listOf(Triple("o1", 3, false)), repo.approveCalls)
    }

    @Test
    fun `a refreshed non-pending order does not ask for price confirmation`() {
        repo.orderResults += ApiResult.Success(order(total = "100.00"))
        repo.approveResults += ApiResult.Error(
            ApiErrorType.CONFLICT,
            errorCode = OrderErrorCodes.ORDER_PRICE_CHANGED
        )
        repo.orderResults += ApiResult.Success(
            order(status = OrderStatus.CANCELLED, total = "100.00")
        )

        val vm = vm()
        vm.onEvent(OrderDetailEvent.ApproveClicked)

        assertFalse(vm.uiState.value.showPriceChangeDialog)
        assertEquals(OrderStatus.CANCELLED, vm.uiState.value.order?.status)
        assertEquals(1, repo.approveCalls.size)
    }

    @Test
    fun `a version conflict reloads the order and never retries approval`() {
        repo.orderResults += ApiResult.Success(order(total = "100.00", version = 3))
        repo.approveResults += ApiResult.Error(
            ApiErrorType.CONFLICT,
            errorCode = OrderErrorCodes.ORDER_VERSION_CONFLICT
        )
        repo.orderResults += ApiResult.Success(order(total = "100.00", version = 4))

        val vm = vm()
        vm.onEvent(OrderDetailEvent.ApproveClicked)

        val state = vm.uiState.value
        assertEquals(listOf(Triple("o1", 3, false)), repo.approveCalls)
        assertEquals(listOf("o1", "o1"), repo.getOrderCalls)
        assertEquals(4, state.order?.version)
        assertTrue(state.actionErrorRes != null)
        assertFalse(state.isApproving)
        assertFalse(state.showPriceChangeDialog)
    }

    @Test
    fun `complete requires confirmation and reports the notification warning`() {
        val inProgress = order(status = OrderStatus.IN_PROGRESS, version = 5)
        val completed = inProgress.copy(status = OrderStatus.COMPLETED)
        repo.orderResults += ApiResult.Success(inProgress)
        repo.completeResults += ApiResult.Success(
            OrderDecision(completed, CustomerNotification.FAILED)
        )

        val vm = vm()
        vm.onEvent(OrderDetailEvent.CompleteClicked)
        assertTrue(vm.uiState.value.showCompleteDialog)
        assertEquals(0, repo.completeCalls.size)

        vm.onEvent(OrderDetailEvent.CompleteConfirmed)

        val state = vm.uiState.value
        assertEquals(listOf("o1"), repo.completeCalls)
        assertFalse(state.showCompleteDialog)
        assertFalse(state.isCompleting)
        assertEquals(OrderStatus.COMPLETED, state.order?.status)
        assertTrue(state.notificationRes != null)
        assertTrue(state.notificationIsWarning)
    }

    @Test
    fun `cancel needs the resale checkbox and sends the trimmed reason`() {
        val inProgress = order(status = OrderStatus.IN_PROGRESS, version = 5)
        val cancelled = inProgress.copy(status = OrderStatus.CANCELLED)
        repo.orderResults += ApiResult.Success(inProgress)
        repo.cancelResults += ApiResult.Success(
            OrderDecision(cancelled, CustomerNotification.SENT)
        )

        val vm = vm()
        vm.onEvent(OrderDetailEvent.CancelClicked)
        vm.onEvent(OrderDetailEvent.CancelReasonChanged("  Customer changed mind  "))
        vm.onEvent(OrderDetailEvent.CancelOrderConfirmed)
        assertEquals(0, repo.cancelCalls.size)

        vm.onEvent(OrderDetailEvent.CancelConfirmedChanged(true))
        vm.onEvent(OrderDetailEvent.CancelOrderConfirmed)

        val state = vm.uiState.value
        assertEquals(listOf("o1" to "Customer changed mind"), repo.cancelCalls)
        assertFalse(state.showCancelDialog)
        assertFalse(state.isCancelling)
        assertEquals(OrderStatus.CANCELLED, state.order?.status)
        assertFalse(state.cancelConfirmed)
    }

    @Test
    fun `low stock line generates warning when quantity exceeds stock`() {
        val lowStockOrder = order(requiresReview = true, reviewReason = "LOW_STOCK")
        repo.orderResults += ApiResult.Success(lowStockOrder)
        productsRepo.getResults["p1"] = ApiResult.Success(
            Product(
                id = "p1",
                businessId = "b1",
                name = "Bag",
                variants = listOf(
                    Variant(id = "v1", productId = "p1", businessId = "b1", trackInventory = true, stockQuantity = 1)
                )
            )
        )

        val vm = vm()
        val state = vm.uiState.value

        assertEquals(1, state.lineStockWarnings["i1"])
    }

    @Test
    fun `no stock warning when line quantity is within stock`() {
        val lowStockOrder = order(requiresReview = true, reviewReason = "LOW_STOCK")
        repo.orderResults += ApiResult.Success(lowStockOrder)
        productsRepo.getResults["p1"] = ApiResult.Success(
            Product(
                id = "p1",
                businessId = "b1",
                name = "Bag",
                variants = listOf(
                    Variant(id = "v1", productId = "p1", businessId = "b1", trackInventory = true, stockQuantity = 5)
                )
            )
        )

        val vm = vm()
        val state = vm.uiState.value

        assertFalse(state.lineStockWarnings.containsKey("i1"))
    }

    @Test
    fun `no stock warning when variant is untracked`() {
        val lowStockOrder = order(requiresReview = true, reviewReason = "LOW_STOCK")
        repo.orderResults += ApiResult.Success(lowStockOrder)
        productsRepo.getResults["p1"] = ApiResult.Success(
            Product(
                id = "p1",
                businessId = "b1",
                name = "Bag",
                variants = listOf(
                    Variant(id = "v1", productId = "p1", businessId = "b1", trackInventory = false, stockQuantity = 0)
                )
            )
        )

        val vm = vm()
        val state = vm.uiState.value

        assertFalse(state.lineStockWarnings.containsKey("i1"))
    }

    @Test
    fun `product lookup failure leaves order intact and warnings empty`() {
        val lowStockOrder = order(requiresReview = true, reviewReason = "LOW_STOCK")
        repo.orderResults += ApiResult.Success(lowStockOrder)
        productsRepo.getResults["p1"] = ApiResult.Error(ApiErrorType.NETWORK)

        val vm = vm()
        val state = vm.uiState.value

        assertEquals("o1", state.order?.id)
        assertTrue(state.lineStockWarnings.isEmpty())
        assertTrue(state.order!!.canApprove)
    }

    @Test
    fun `insufficient stock error reloads order and refreshes stock warnings`() {
        val pendingOrder = order(requiresReview = true, reviewReason = "LOW_STOCK")
        repo.orderResults += ApiResult.Success(pendingOrder)
        productsRepo.getResults["p1"] = ApiResult.Success(
            Product(
                id = "p1",
                businessId = "b1",
                name = "Bag",
                variants = listOf(
                    Variant(id = "v1", productId = "p1", businessId = "b1", trackInventory = true, stockQuantity = 1)
                )
            )
        )

        repo.approveResults += ApiResult.Error(
            ApiErrorType.CONFLICT,
            errorCode = OrderErrorCodes.INVENTORY_INSUFFICIENT_STOCK
        )
        repo.orderResults += ApiResult.Success(pendingOrder)

        val vm = vm()
        vm.onEvent(OrderDetailEvent.ApproveClicked)

        val state = vm.uiState.value
        assertEquals(listOf("o1", "o1"), repo.getOrderCalls)
        assertEquals(1, state.lineStockWarnings["i1"])
    }

    private fun order(
        status: OrderStatus = OrderStatus.PENDING_APPROVAL,
        total: String = "100.00",
        unitPrice: String = "50.00",
        version: Int = 3,
        requiresReview: Boolean = false,
        reviewReason: String? = null
    ) = Order(
        id = "o1",
        businessId = "b1",
        conversationId = "c1",
        sourceMessageId = "m1",
        status = status,
        currency = "EGP",
        subtotal = total,
        total = total,
        notes = null,
        requiresReview = requiresReview,
        reviewReason = reviewReason,
        approvedAt = null,
        cancelledAt = null,
        cancelReason = null,
        createdAt = Instant.parse("2026-11-28T10:00:00Z"),
        updatedAt = Instant.parse("2026-11-28T10:00:00Z"),
        customer = OrderCustomer(id = "c1", phone = "201000000002", name = null),
        items = listOf(
            OrderItem(
                id = "i1",
                productId = "p1",
                variantId = "v1",
                productName = "Bag",
                selectedOptions = mapOf("Color" to "Black"),
                unitPrice = unitPrice,
                quantity = 2,
                lineTotal = total
            )
        ),
        version = version
    )

    private fun decision(order: Order) =
        OrderDecision(order, CustomerNotification.SENT)

    private class FakeOrdersRepository : OrdersRepository {
        val orderResults = mutableListOf<ApiResult<Order>>()
        val approveResults = mutableListOf<ApiResult<OrderDecision>>()
        val completeResults = mutableListOf<ApiResult<OrderDecision>>()
        val cancelResults = mutableListOf<ApiResult<OrderDecision>>()
        val getOrderCalls = mutableListOf<String>()
        val approveCalls = mutableListOf<Triple<String, Int, Boolean>>()
        val completeCalls = mutableListOf<String>()
        val cancelCalls = mutableListOf<Pair<String, String?>>()

        override suspend fun getOrders(
            status: OrderStatus?,
            limit: Int,
            offset: Int
        ): ApiResult<PagedList<Order>> =
            ApiResult.Success(PagedList(emptyList(), 0, null))

        override suspend fun getOrder(orderId: String): ApiResult<Order> {
            getOrderCalls += orderId
            return orderResults.removeFirstOrNull() ?: ApiResult.Error(ApiErrorType.UNKNOWN)
        }

        override suspend fun createOrder(
            sourceMessageId: String,
            items: List<OrderLineDraft>,
            notes: String?
        ): ApiResult<Order> = ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun updateOrder(
            orderId: String,
            expectedVersion: Int,
            items: List<OrderLineUpdate>
        ): ApiResult<Order> = ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun approveOrder(
            orderId: String,
            expectedVersion: Int,
            acceptCurrentPrices: Boolean
        ): ApiResult<OrderDecision> {
            approveCalls += Triple(orderId, expectedVersion, acceptCurrentPrices)
            return approveResults.removeFirstOrNull() ?: ApiResult.Error(ApiErrorType.UNKNOWN)
        }

        override suspend fun rejectOrder(
            orderId: String,
            reason: String?
        ): ApiResult<OrderDecision> = ApiResult.Error(ApiErrorType.UNKNOWN)

        override suspend fun completeOrder(orderId: String): ApiResult<OrderDecision> {
            completeCalls += orderId
            return completeResults.removeFirstOrNull() ?: ApiResult.Error(ApiErrorType.UNKNOWN)
        }

        override suspend fun cancelOrder(
            orderId: String,
            reason: String?
        ): ApiResult<OrderDecision> {
            cancelCalls += orderId to reason
            return cancelResults.removeFirstOrNull() ?: ApiResult.Error(ApiErrorType.UNKNOWN)
        }
    }

    private class FakeProductsRepository : ProductsRepository {
        val getResults = mutableMapOf<String, ApiResult<Product>>()

        override suspend fun get(business: String, id: String): ApiResult<Product> =
            getResults[id] ?: ApiResult.Error(ApiErrorType.NOT_FOUND)

        override suspend fun list(business: String, offset: Int, categoryId: String?): ApiResult<Page<Product>> = error("unused")
        override suspend fun save(business: String, id: String?, draft: ProductDraft): ApiResult<Product> = error("unused")
        override suspend fun setActive(business: String, id: String, active: Boolean): ApiResult<Product> = error("unused")
        override suspend fun categories(business: String, offset: Int): ApiResult<Page<Category>> = error("unused")
        override suspend fun createCategory(business: String, name: String): ApiResult<Category> = error("unused")
        override suspend fun renameCategory(business: String, id: String, name: String): ApiResult<Category> = error("unused")
        override suspend fun deleteCategory(business: String, id: String): ApiResult<Unit> = error("unused")
        override suspend fun variants(business: String, product: String, offset: Int): ApiResult<Page<Variant>> = error("unused")
        override suspend fun saveVariant(business: String, product: String, id: String?, draft: VariantDraft): ApiResult<Variant> = error("unused")
        override suspend fun setVariantActive(business: String, productId: String, variantId: String, active: Boolean): ApiResult<Variant> = error("unused")
        override suspend fun upload(business: String, product: String, files: List<ImageUpload>): ApiResult<Images> = error("unused")
        override suspend fun main(business: String, product: String, image: String): ApiResult<Images> = error("unused")
        override suspend fun order(business: String, product: String, ids: List<String>): ApiResult<Images> = error("unused")
        override suspend fun deleteImage(business: String, product: String, image: String): ApiResult<ImageDelete> = error("unused")
        override suspend fun adjust(business: String, product: String, variant: String, quantity: Int?): ApiResult<InventoryAdjustment> = error("unused")
        override suspend fun movements(business: String, product: String, variant: String, offset: Int): ApiResult<Page<StockMovement>> = error("unused")
    }
}
