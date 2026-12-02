package com.yasminhosam.brandora.feature.orders.presentation

import androidx.lifecycle.SavedStateHandle
import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.OrderErrorCodes
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.inbox.FakeInboxRepository
import com.yasminhosam.brandora.feature.inbox.conversation
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestion
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestionItem
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestionWarning
import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.inbox.domain.usecase.GetConversationUseCase
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderCustomer
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderItem
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.orders.domain.repository.OrdersRepository
import com.yasminhosam.brandora.feature.orders.domain.usecase.CreateOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.GetOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.UpdateOrderUseCase
import com.yasminhosam.brandora.feature.orders.presentation.form.OrderFormEvent
import com.yasminhosam.brandora.feature.orders.presentation.form.OrderFormViewModel
import com.yasminhosam.brandora.feature.products.domain.ProductsRepository
import com.yasminhosam.brandora.feature.products.domain.model.Category
import com.yasminhosam.brandora.feature.products.domain.model.ImageDelete
import com.yasminhosam.brandora.feature.products.domain.model.ImageUpload
import com.yasminhosam.brandora.feature.products.domain.model.Images
import com.yasminhosam.brandora.feature.products.domain.model.InventoryAdjustment
import com.yasminhosam.brandora.feature.products.domain.model.Page
import com.yasminhosam.brandora.feature.products.domain.model.PageInfo
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.ProductDraft
import com.yasminhosam.brandora.feature.products.domain.model.StockMovement
import com.yasminhosam.brandora.feature.products.domain.model.Variant
import com.yasminhosam.brandora.feature.products.domain.model.VariantDraft
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrderFormViewModelTest {

    private val orders = FakeOrdersRepository()
    private val inbox = FakeInboxRepository()
    private val products = EmptyProductsRepository()
    private val business = FakeBusinessStore()

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun createVm() = OrderFormViewModel(
        products,
        CreateOrderUseCase(orders),
        UpdateOrderUseCase(orders),
        GetOrderUseCase(orders),
        GetConversationUseCase(inbox),
        business,
        SavedStateHandle(
            mapOf(
                ApiParams.PATH_MESSAGE_ID to "m1",
                ApiParams.CONVERSATION_ID to "c1"
            )
        )
    )

    private fun editVm() = OrderFormViewModel(
        products,
        CreateOrderUseCase(orders),
        UpdateOrderUseCase(orders),
        GetOrderUseCase(orders),
        GetConversationUseCase(inbox),
        business,
        SavedStateHandle(mapOf(ApiParams.PATH_ORDER_ID to "o1"))
    )

    @Test
    fun suggestionPrefillsLinesAndWarningsButNeverAPriceOrDiscount() {
        inbox.conversationResult = ApiResult.Success(
            conversation("c1").copy(
                orderSuggestion = OrderSuggestion(
                    sourceMessageId = "m1",
                    revision = 2,
                    discountRequest = "Can you do 10% off?",
                    discountApproved = false,
                    currency = "EGP",
                    estimatedTotal = "450.00",
                    items = listOf(
                        OrderSuggestionItem(
                            productId = "p1",
                            variantId = "v1",
                            productName = "Bag",
                            selectedOptions = mapOf("Color" to "Black"),
                            quantity = 2,
                            catalogUnitPrice = "250.00",
                            trackInventory = true,
                            stockQuantity = 1,
                            available = true,
                            warnings = listOf(OrderSuggestionWarning.LOW_STOCK)
                        )
                    )
                )
            )
        )
        orders.createResults += ApiResult.Success(order(status = OrderStatus.PENDING_APPROVAL))

        val vm = createVm()
        val state = vm.uiState.value
        assertEquals(1, state.lines.size)
        val line = state.lines.single()
        assertEquals("p1", line.productId)
        assertEquals("v1", line.variantId)
        assertEquals(2, line.quantity)
        assertEquals("", line.customPrice)
        assertEquals("250.00", line.effectiveUnitPrice)
        assertEquals(listOf(OrderSuggestionWarning.LOW_STOCK), line.warnings)
        assertEquals("Can you do 10% off?", state.suggestionDiscountRequest)

        vm.onEvent(OrderFormEvent.CustomPriceChanged("v1", "99999999999.00"))
        assertFalse(vm.uiState.value.canSubmit)

        vm.onEvent(OrderFormEvent.CustomPriceChanged("v1", "240.00"))
        vm.onEvent(OrderFormEvent.SubmitClicked)

        val call = orders.createCalls.single()
        assertEquals("m1", call.first)
        assertEquals("p1", call.second.single().productId)
        assertEquals("v1", call.second.single().variantId)
        assertEquals(2, call.second.single().quantity)
        assertEquals("240.00", call.second.single().customUnitPrice)
        assertNull(call.third)
    }

    @Test
    fun aStaleSuggestionForAnotherMessageIsIgnored() {
        inbox.conversationResult = ApiResult.Success(
            conversation("c1").copy(
                orderSuggestion = OrderSuggestion(
                    sourceMessageId = "different",
                    revision = 1,
                    discountRequest = null,
                    discountApproved = false,
                    currency = null,
                    estimatedTotal = null,
                    items = listOf(
                        OrderSuggestionItem(
                            productId = "p1",
                            variantId = "v1",
                            productName = "Bag",
                            selectedOptions = emptyMap(),
                            quantity = 1,
                            catalogUnitPrice = "10.00",
                            trackInventory = false,
                            stockQuantity = null,
                            available = true,
                            warnings = emptyList()
                        )
                    )
                )
            )
        )

        val vm = createVm()
        assertTrue(vm.uiState.value.lines.isEmpty())
        assertNull(vm.uiState.value.suggestionDiscountRequest)
    }

    @Test
    fun editingUsesTheLoadedVersionAndClearingACustomPriceSendsAnExplicitClear() {
        orders.orderResults += ApiResult.Success(
            order(
                status = OrderStatus.PENDING_APPROVAL,
                version = 3,
                customPrice = "90.00"
            )
        )
        orders.updateResults += ApiResult.Success(order(status = OrderStatus.PENDING_APPROVAL))

        val vm = editVm()
        assertEquals(3, vm.uiState.value.orderVersion)
        assertEquals("90.00", vm.uiState.value.lines.single().customPrice)

        vm.onEvent(OrderFormEvent.CustomPriceChanged("v1", ""))
        vm.onEvent(OrderFormEvent.SubmitClicked)

        val call = orders.updateCalls.single()
        assertEquals("o1", call.first)
        assertEquals(3, call.second)
        assertEquals(
            com.yasminhosam.brandora.core.model.PatchField.Clear,
            call.third.single().customUnitPrice
        )
    }

    @Test
    fun versionConflictReloadsTheOrderAndNeverRetriesThePatch() {
        orders.orderResults += ApiResult.Success(
            order(status = OrderStatus.PENDING_APPROVAL, version = 3, customPrice = "90.00")
        )
        orders.updateResults += ApiResult.Error(
            ApiErrorType.CONFLICT,
            errorCode = OrderErrorCodes.ORDER_VERSION_CONFLICT
        )
        orders.orderResults += ApiResult.Success(
            order(status = OrderStatus.PENDING_APPROVAL, version = 4, quantity = 3)
        )

        val vm = editVm()
        vm.onEvent(OrderFormEvent.SubmitClicked)

        val state = vm.uiState.value
        assertEquals(1, orders.updateCalls.size)
        assertEquals(3, orders.updateCalls.single().second)
        assertEquals(listOf("o1", "o1"), orders.getOrderCalls)
        assertEquals(4, state.orderVersion)
        assertEquals(3, state.lines.single().quantity)
        assertTrue(state.submitErrorRes != null)
        assertFalse(state.isSubmitting)
    }

    private fun order(
        status: OrderStatus,
        version: Int = 1,
        quantity: Int = 2,
        customPrice: String? = null
    ) = Order(
        id = "o1",
        businessId = "b1",
        conversationId = "c1",
        sourceMessageId = "m1",
        status = status,
        currency = "EGP",
        subtotal = "180.00",
        total = "180.00",
        notes = null,
        requiresReview = false,
        reviewReason = null,
        approvedAt = null,
        cancelledAt = null,
        cancelReason = null,
        createdAt = Instant.parse("2026-12-01T10:00:00Z"),
        updatedAt = Instant.parse("2026-12-01T10:00:00Z"),
        customer = OrderCustomer(id = "c1", phone = "201000000002", name = "Mona"),
        items = listOf(
            OrderItem(
                id = "i1",
                productId = "p1",
                variantId = "v1",
                productName = "Bag",
                selectedOptions = mapOf("Color" to "Black"),
                unitPrice = customPrice ?: "90.00",
                quantity = quantity,
                lineTotal = "180.00",
                isCustomPrice = customPrice != null,
                catalogUnitPrice = if (customPrice != null) "100.00" else null
            )
        ),
        version = version
    )

    private class FakeBusinessStore : CurrentBusinessStore {
        private val id = MutableStateFlow<String?>("b1")
        override val businessId = id
        override suspend fun setBusinessId(id: String, ownerId: String?) {
            this.id.value = id
        }
        override suspend fun clearUnlessOwnedBy(userId: String) = Unit
    }

    private class FakeOrdersRepository : OrdersRepository {
        val orderResults = ArrayDeque<ApiResult<Order>>()
        val createResults = ArrayDeque<ApiResult<Order>>()
        val updateResults = ArrayDeque<ApiResult<Order>>()
        val getOrderCalls = mutableListOf<String>()
        val createCalls = mutableListOf<Triple<String, List<OrderLineDraft>, String?>>()
        val updateCalls = mutableListOf<Triple<String, Int, List<OrderLineUpdate>>>()

        override suspend fun getOrders(
            status: OrderStatus?,
            limit: Int,
            offset: Int
        ): ApiResult<PagedList<Order>> = ApiResult.Success(PagedList(emptyList(), 0, null))

        override suspend fun getOrder(orderId: String): ApiResult<Order> {
            getOrderCalls += orderId
            return orderResults.removeFirstOrNull() ?: ApiResult.Error(ApiErrorType.UNKNOWN)
        }

        override suspend fun createOrder(
            sourceMessageId: String,
            items: List<OrderLineDraft>,
            notes: String?
        ): ApiResult<Order> {
            createCalls += Triple(sourceMessageId, items, notes)
            return createResults.removeFirstOrNull() ?: ApiResult.Error(ApiErrorType.UNKNOWN)
        }

        override suspend fun updateOrder(
            orderId: String,
            expectedVersion: Int,
            items: List<OrderLineUpdate>
        ): ApiResult<Order> {
            updateCalls += Triple(orderId, expectedVersion, items)
            return updateResults.removeFirstOrNull() ?: ApiResult.Error(ApiErrorType.UNKNOWN)
        }

        override suspend fun approveOrder(
            orderId: String,
            expectedVersion: Int,
            acceptCurrentPrices: Boolean
        ): ApiResult<OrderDecision> = ApiResult.Error(ApiErrorType.UNKNOWN)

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

    /** The form only lists products; every write path is unreachable in these tests. */
    private class EmptyProductsRepository : ProductsRepository {
        override suspend fun list(business: String, offset: Int, categoryId: String?) =
            ApiResult.Success(Page(emptyList<Product>(), PageInfo()))

        override suspend fun get(business: String, id: String): ApiResult<Product> = unused()
        override suspend fun save(business: String, id: String?, draft: ProductDraft): ApiResult<Product> = unused()
        override suspend fun setActive(business: String, id: String, active: Boolean): ApiResult<Product> = unused()
        override suspend fun categories(business: String, offset: Int): ApiResult<Page<Category>> = unused()
        override suspend fun createCategory(business: String, name: String): ApiResult<Category> = unused()
        override suspend fun renameCategory(business: String, id: String, name: String): ApiResult<Category> = unused()
        override suspend fun deleteCategory(business: String, id: String): ApiResult<Unit> = unused()
        override suspend fun variants(business: String, product: String, offset: Int): ApiResult<Page<Variant>> = unused()
        override suspend fun saveVariant(
            business: String,
            product: String,
            id: String?,
            draft: VariantDraft
        ): ApiResult<Variant> = unused()
        override suspend fun setVariantActive(
            business: String,
            product: String,
            variant: String,
            active: Boolean
        ): ApiResult<Variant> = unused()
        override suspend fun upload(
            business: String,
            product: String,
            files: List<ImageUpload>
        ): ApiResult<Images> = unused()
        override suspend fun main(business: String, product: String, image: String): ApiResult<Images> = unused()
        override suspend fun order(business: String, product: String, ids: List<String>): ApiResult<Images> = unused()
        override suspend fun deleteImage(
            business: String,
            product: String,
            image: String
        ): ApiResult<ImageDelete> = unused()
        override suspend fun adjust(
            business: String,
            product: String,
            variant: String,
            quantity: Int?
        ): ApiResult<InventoryAdjustment> = unused()
        override suspend fun movements(
            business: String,
            product: String,
            variant: String,
            offset: Int
        ): ApiResult<Page<StockMovement>> = unused()

        private fun <T> unused(): ApiResult<T> = error("Not used by the order form tests")
    }
}
