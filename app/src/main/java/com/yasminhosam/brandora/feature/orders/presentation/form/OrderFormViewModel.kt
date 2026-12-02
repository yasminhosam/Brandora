package com.yasminhosam.brandora.feature.orders.presentation.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.OrderErrorCodes
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.business.domain.repository.CurrentBusinessStore
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestionItem
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestionWarning
import com.yasminhosam.brandora.feature.inbox.domain.usecase.GetConversationUseCase
import com.yasminhosam.brandora.feature.orders.domain.model.OrderItem
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import com.yasminhosam.brandora.feature.orders.domain.model.OrderRules
import com.yasminhosam.brandora.feature.orders.domain.usecase.CreateOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.GetOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.UpdateOrderUseCase
import com.yasminhosam.brandora.feature.products.domain.ProductsRepository
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.Variant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderFormViewModel @Inject constructor(
    private val productsRepository: ProductsRepository,
    private val createOrder: CreateOrderUseCase,
    private val updateOrder: UpdateOrderUseCase,
    private val getOrder: GetOrderUseCase,
    private val getConversation: GetConversationUseCase,
    private val currentBusinessStore: CurrentBusinessStore,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<OrderFormUiState, OrderFormEvent, OrderFormEffect>(
    OrderFormUiState(
        isEditMode = !savedStateHandle.get<String>(ApiParams.PATH_ORDER_ID).isNullOrBlank(),
        isLoadingOrder = !savedStateHandle.get<String>(ApiParams.PATH_ORDER_ID).isNullOrBlank()
    )
) {

    private val editOrderId: String =
        savedStateHandle.get<String>(ApiParams.PATH_ORDER_ID).orEmpty()
    private val sourceMessageId: String =
        savedStateHandle.get<String>(ApiParams.PATH_MESSAGE_ID).orEmpty()
    private val conversationId: String =
        savedStateHandle.get<String>(ApiParams.CONVERSATION_ID).orEmpty()

    private val isEditMode: Boolean get() = editOrderId.isNotBlank()

    private var productsJob: Job? = null
    private var variantsJob: Job? = null

    init {
        if (isEditMode) loadOrder() else loadSuggestion()
        loadProducts()
    }

    override fun onEvent(event: OrderFormEvent) {
        when (event) {
            OrderFormEvent.RetryOrder -> loadOrder()
            OrderFormEvent.RetryProducts -> loadProducts()
            is OrderFormEvent.ProductSelected -> selectProduct(event.productId)
            OrderFormEvent.BackToProducts -> {
                variantsJob?.cancel()
                setState {
                    copy(
                        selectedProduct = null,
                        variants = emptyList(),
                        isLoadingVariants = false,
                        variantsErrorRes = null
                    )
                }
            }
            OrderFormEvent.RetryVariants -> uiState.value.selectedProduct?.let {
                selectProduct(it.id)
            }
            is OrderFormEvent.AddVariant -> addVariant(event.variantId)
            is OrderFormEvent.IncrementLine -> incrementLine(event.variantId)
            is OrderFormEvent.DecrementLine -> decrementLine(event.variantId)
            is OrderFormEvent.RemoveLine -> setState {
                copy(lines = lines.filterNot { it.variantId == event.variantId })
            }
            is OrderFormEvent.CustomPriceChanged -> setState {
                copy(
                    lines = lines.map {
                        if (it.variantId == event.variantId) {
                            it.copy(
                                customPrice = event.price
                            )
                        } else {
                            it
                        }
                    }
                )
            }
            is OrderFormEvent.NotesChanged -> setState {
                copy(notes = event.notes.take(OrderRules.MAX_NOTES))
            }
            OrderFormEvent.SubmitClicked -> submit()
        }
    }

    private fun loadOrder() {
        if (editOrderId.isBlank()) return
        setState { copy(isLoadingOrder = true, orderLoadErrorRes = null) }
        viewModelScope.launch {
            when (val result = getOrder(editOrderId)) {
                is ApiResult.Success -> {
                    val order = result.data
                    setState {
                        copy(
                            lines = order.items.map { it.toFormLine() },
                            orderVersion = order.version,
                            canEditOrder = order.canEdit,
                            isLoadingOrder = false,
                            orderLoadErrorRes = null,
                            // The screen's non-editable banner covers this case; no duplicate error.
                            submitErrorRes = null
                        )
                    }
                }
                is ApiResult.Error -> setState {
                    copy(
                        isLoadingOrder = false,
                        orderLoadErrorRes = result.messageRes()
                    )
                }
            }
        }
    }

    /**
     * The chat has already re-read the conversation before navigating. Read it once more so the
     * form always uses the latest suggestion; a failure leaves the manual form fully usable.
     */
    private fun loadSuggestion() {
        if (conversationId.isBlank() || sourceMessageId.isBlank()) return
        viewModelScope.launch {
            when (val result = getConversation(conversationId)) {
                is ApiResult.Success -> {
                    val suggestion = result.data.orderSuggestion
                        ?.takeIf { it.sourceMessageId == sourceMessageId }
                        ?: return@launch
                    // Never replace lines the owner already added while this read was in flight.
                    if (uiState.value.lines.isNotEmpty()) return@launch
                    setState {
                        copy(
                            lines = suggestion.items
                                .map { it.toFormLine() }
                                .distinctBy { it.variantId },
                            suggestionDiscountRequest = suggestion.discountRequest
                        )
                    }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    private fun loadProducts() {
        productsJob?.cancel()
        setState { copy(isLoadingProducts = true, productsErrorRes = null) }
        productsJob = viewModelScope.launch {
            val businessId = currentBusinessStore.businessId.first()
            if (businessId == null) {
                setState {
                    copy(isLoadingProducts = false, productsErrorRes = R.string.error_unknown)
                }
                return@launch
            }
            val collected = mutableListOf<Product>()
            var offset = 0
            while (true) {
                when (val result = productsRepository.list(businessId, offset)) {
                    is ApiResult.Error -> {
                        setState {
                            copy(
                                isLoadingProducts = false,
                                productsErrorRes = result.messageRes()
                            )
                        }
                        return@launch
                    }
                    is ApiResult.Success -> {
                        collected += result.data.items.filter { it.isActive }
                        val next = result.data.pagination.nextOffset
                        val hasMore = result.data.pagination.hasMore &&
                            next != null && next > offset
                        if (!hasMore) break
                        offset = next
                    }
                }
            }
            setState {
                copy(
                    products = collected.distinctBy { it.id },
                    isLoadingProducts = false,
                    productsErrorRes = null
                )
            }
        }
    }

    private fun selectProduct(productId: String) {
        val product = uiState.value.products.firstOrNull { it.id == productId } ?: return
        variantsJob?.cancel()
        setState {
            copy(
                selectedProduct = product,
                variants = emptyList(),
                isLoadingVariants = true,
                variantsErrorRes = null
            )
        }
        variantsJob = viewModelScope.launch {
            val businessId = currentBusinessStore.businessId.first()
            if (businessId == null) {
                setState {
                    copy(
                        isLoadingVariants = false,
                        variantsErrorRes = R.string.error_unknown
                    )
                }
                return@launch
            }
            val result = loadVariants(businessId, product)
            // A slow answer for a previously selected product must not replace the new one.
            if (uiState.value.selectedProduct?.id != product.id) return@launch
            when (result) {
                is ApiResult.Error -> setState {
                    copy(isLoadingVariants = false, variantsErrorRes = result.messageRes())
                }
                is ApiResult.Success -> setState {
                    copy(
                        variants = result.data,
                        isLoadingVariants = false,
                        variantsErrorRes = null
                    )
                }
            }
        }
    }

    /**
     * Uses the variants embedded in the product response when the product has at most 20;
     * larger catalogs are paged through [ProductsRepository.variants] until complete.
     */
    private suspend fun loadVariants(
        businessId: String,
        product: Product
    ): ApiResult<List<Variant>> {
        val needsAllPages = product.variantsPagination.totalCount > EMBEDDED_VARIANT_LIMIT ||
            product.variantsPagination.hasMore
        val all = if (!needsAllPages) {
            product.variants
        } else {
            val collected = mutableListOf<Variant>()
            var offset: Int? = 0
            while (offset != null) {
                val currentOffset = offset
                when (val result =
                    productsRepository.variants(businessId, product.id, currentOffset)) {
                    is ApiResult.Error -> return result
                    is ApiResult.Success -> {
                        collected += result.data.items
                        val next = result.data.pagination.nextOffset
                        offset = if (result.data.pagination.hasMore &&
                            next != null && next > currentOffset
                        ) {
                            next
                        } else {
                            null
                        }
                    }
                }
            }
            collected
        }
        // Only sellable variants: active and with a resolved price.
        return ApiResult.Success(
            all.filter { it.isActive && it.effectivePrice != null }.distinctBy { it.id }
        )
    }

    private fun addVariant(variantId: String) {
        val state = uiState.value
        val product = state.selectedProduct ?: return
        val variant = state.variants.firstOrNull { it.id == variantId } ?: return
        val existing = state.lines.firstOrNull { it.variantId == variantId }
        if (existing != null) {
            if (existing.quantity >= OrderRules.MAX_QUANTITY) return
            setState {
                copy(
                    lines = lines.map {
                        if (it.variantId == variantId) it.copy(quantity = it.quantity + 1) else it
                    }
                )
            }
            return
        }
        if (state.lines.size >= OrderRules.MAX_LINES) return
        setState {
            copy(
                lines = lines + OrderFormLine(
                    productId = product.id,
                    variantId = variant.id,
                    productName = product.name,
                    variantLabel = variant.optionValues.values
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    catalogUnitPrice = variant.effectivePrice.orEmpty(),
                    customPrice = "",
                    quantity = OrderRules.MIN_QUANTITY
                )
            )
        }
    }

    private fun incrementLine(variantId: String) {
        setState {
            copy(
                lines = lines.map {
                    if (it.variantId == variantId && it.quantity < OrderRules.MAX_QUANTITY)
                        it.copy(quantity = it.quantity + 1) else it
                }
            )
        }
    }

    private fun decrementLine(variantId: String) {
        setState {
            copy(
                lines = lines.map {
                    if (it.variantId == variantId && it.quantity > OrderRules.MIN_QUANTITY)
                        it.copy(quantity = it.quantity - 1) else it
                }
            )
        }
    }

    private fun submit() {
        val state = uiState.value
        if (state.isSubmitting || state.lines.isEmpty()) return
        if (state.isEditMode && !state.canEditOrder) {
            setState { copy(submitErrorRes = R.string.order_form_order_unavailable) }
            return
        }
        val quantitiesValid = state.lines.all {
            it.quantity in OrderRules.MIN_QUANTITY..OrderRules.MAX_QUANTITY
        }
        if (state.lines.size > OrderRules.MAX_LINES || !quantitiesValid) {
            setState {
                copy(
                    submitErrorRes = if (isEditMode) {
                        R.string.order_form_edit_invalid
                    } else {
                        R.string.order_form_invalid
                    }
                )
            }
            return
        }
        if (state.hasInvalidCustomPrice) {
            setState {
                copy(
                    submitErrorRes = if (isEditMode) {
                        R.string.order_form_edit_invalid
                    } else {
                        R.string.order_form_invalid
                    }
                )
            }
            return
        }
        setState { copy(isSubmitting = true, submitErrorRes = null) }
        if (state.isEditMode) submitUpdate(state) else submitCreate(state)
    }

    private fun submitCreate(state: OrderFormUiState) {
        viewModelScope.launch {
            val items = state.lines.map {
                OrderLineDraft(
                    productId = it.productId,
                    variantId = it.variantId,
                    quantity = it.quantity,
                    customUnitPrice = it.customPrice.takeIf { price -> price.isNotBlank() }
                )
            }
            val notes = state.notes.trim().takeIf { it.isNotEmpty() }
            when (val result = createOrder(sourceMessageId, items, notes)) {
                is ApiResult.Success -> {
                    setState { copy(isSubmitting = false) }
                    sendEffect(OrderFormEffect.OrderCreated(result.data.id))
                }
                is ApiResult.Error -> setState {
                    copy(isSubmitting = false, submitErrorRes = result.messageRes())
                }
            }
        }
    }

    private fun submitUpdate(state: OrderFormUiState) {
        viewModelScope.launch {
            val items = state.lines.map {
                OrderLineUpdate(
                    productId = it.productId,
                    variantId = it.variantId,
                    quantity = it.quantity,
                    // The form shows the catalog price when the field is empty, so an empty
                    // field must explicitly clear a stored override instead of keeping it.
                    customUnitPrice = if (it.customPrice.isBlank()) {
                        PatchField.Clear
                    } else {
                        PatchField.Set(it.customPrice)
                    }
                )
            }
            when (val result = updateOrder(editOrderId, state.orderVersion, items)) {
                is ApiResult.Success -> {
                    setState { copy(isSubmitting = false) }
                    sendEffect(OrderFormEffect.OrderUpdated(result.data.id))
                }
                is ApiResult.Error -> {
                    if (result.errorCode == OrderErrorCodes.ORDER_VERSION_CONFLICT ||
                        result.errorCode == OrderErrorCodes.ORDER_NOT_PENDING
                    ) {
                        setState {
                            copy(isSubmitting = false, submitErrorRes = result.messageRes())
                        }
                        reloadAfterConflict(result.messageRes())
                    } else {
                        setState {
                            copy(isSubmitting = false, submitErrorRes = result.messageRes())
                        }
                    }
                }
            }
        }
    }

    /** Never retries the PATCH: reload the backend state and let the owner review it. */
    private fun reloadAfterConflict(originalMessageRes: Int) {
        viewModelScope.launch {
            when (val result = getOrder(editOrderId)) {
                is ApiResult.Success -> {
                    val order = result.data
                    setState {
                        copy(
                            lines = order.items.map { it.toFormLine() },
                            orderVersion = order.version,
                            canEditOrder = order.canEdit,
                            orderLoadErrorRes = null,
                            submitErrorRes = if (order.canEdit) {
                                originalMessageRes
                            } else {
                                null
                            }
                        )
                    }
                }
                is ApiResult.Error -> setState {
                    // Keep the form on screen; the conflict message is replaced by the read
                    // failure so the owner knows the latest version could not be loaded.
                    copy(submitErrorRes = result.messageRes())
                }
            }
        }
    }

    private fun OrderItem.toFormLine(): OrderFormLine {
        val catalog = catalogUnitPrice?.takeIf { it.isNotBlank() }
            ?: unitPrice.takeIf { !isCustomPrice }
            ?: ""
        return OrderFormLine(
            productId = productId,
            variantId = variantId,
            productName = productName,
            variantLabel = selectedOptions.values
                .filter { it.isNotBlank() }
                .joinToString(" · "),
            catalogUnitPrice = catalog,
            customPrice = if (isCustomPrice) unitPrice else "",
            quantity = quantity
        )
    }

    private fun OrderSuggestionItem.toFormLine(): OrderFormLine {
        val shownWarnings = buildList {
            addAll(warnings)
            if (!available && OrderSuggestionWarning.ITEM_UNAVAILABLE !in warnings) {
                add(OrderSuggestionWarning.ITEM_UNAVAILABLE)
            }
        }.distinct()
        return OrderFormLine(
            productId = productId,
            variantId = variantId,
            productName = productName,
            variantLabel = selectedOptions.values
                .filter { it.isNotBlank() }
                .joinToString(" · "),
            catalogUnitPrice = catalogUnitPrice.orEmpty(),
            customPrice = "",
            quantity = quantity,
            warnings = shownWarnings,
            available = available
        )
    }

    private companion object {
        const val EMBEDDED_VARIANT_LIMIT = 20
    }
}
