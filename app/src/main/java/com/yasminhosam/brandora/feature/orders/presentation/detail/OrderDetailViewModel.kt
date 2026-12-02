package com.yasminhosam.brandora.feature.orders.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.network.OrderErrorCodes
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.orders.domain.model.CustomerNotification
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderRules
import com.yasminhosam.brandora.feature.orders.domain.usecase.ApproveOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.CancelOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.CompleteOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.GetOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.usecase.RejectOrderUseCase
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.products.domain.ProductsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    private val getOrder: GetOrderUseCase,
    private val approveOrder: ApproveOrderUseCase,
    private val rejectOrder: RejectOrderUseCase,
    private val completeOrder: CompleteOrderUseCase,
    private val cancelOrder: CancelOrderUseCase,
    savedStateHandle: SavedStateHandle,
    private val productsRepository: ProductsRepository? = null
) : BaseViewModel<OrderDetailUiState, OrderDetailEvent, OrderDetailEffect>(OrderDetailUiState()) {

    private val orderId: String =
        savedStateHandle.get<String>(ApiParams.PATH_ORDER_ID).orEmpty()

    init { load() }

    override fun onEvent(event: OrderDetailEvent) {
        when (event) {
            OrderDetailEvent.RetryClicked -> {
                setState { copy(isLoading = true, errorRes = null) }
                load()
            }
            OrderDetailEvent.RefreshRequested -> {
                setState { copy(isRefreshing = true, actionErrorRes = null) }
                load()
            }
            OrderDetailEvent.EditClicked -> {
                val state = uiState.value
                if (state.order?.canEdit == true && !state.isBusy) {
                    sendEffect(OrderDetailEffect.OpenEditForm(orderId))
                }
            }
            OrderDetailEvent.ApproveClicked -> approve(acceptCurrentPrices = false)
            OrderDetailEvent.RejectClicked -> {
                val state = uiState.value
                if (state.order?.canReject == true && !state.isBusy) {
                    setState { copy(showRejectDialog = true) }
                }
            }
            OrderDetailEvent.RejectDismissed ->
                setState { copy(showRejectDialog = false, rejectReason = "") }
            is OrderDetailEvent.RejectReasonChanged ->
                setState {
                    copy(rejectReason = event.reason.take(OrderRules.MAX_REJECT_REASON))
                }
            OrderDetailEvent.RejectConfirmed -> reject()
            OrderDetailEvent.PriceChangeConfirmed -> {
                setState { copy(showPriceChangeDialog = false) }
                approve(acceptCurrentPrices = true)
            }
            OrderDetailEvent.PriceChangeDismissed ->
                setState { copy(showPriceChangeDialog = false) }
            OrderDetailEvent.CompleteClicked -> {
                val state = uiState.value
                if (state.order?.canComplete == true && !state.isBusy) {
                    setState { copy(showCompleteDialog = true) }
                }
            }
            OrderDetailEvent.CompleteDismissed ->
                setState { copy(showCompleteDialog = false) }
            OrderDetailEvent.CompleteConfirmed -> complete()
            OrderDetailEvent.CancelClicked -> {
                val state = uiState.value
                if (state.order?.canCancel == true && !state.isBusy) {
                    setState {
                        copy(
                            showCancelDialog = true,
                            cancelReason = "",
                            cancelConfirmed = false
                        )
                    }
                }
            }
            OrderDetailEvent.CancelDismissed ->
                setState {
                    copy(
                        showCancelDialog = false,
                        cancelReason = "",
                        cancelConfirmed = false
                    )
                }
            is OrderDetailEvent.CancelReasonChanged ->
                setState {
                    copy(cancelReason = event.reason.take(OrderRules.MAX_CANCEL_REASON))
                }
            is OrderDetailEvent.CancelConfirmedChanged ->
                setState { copy(cancelConfirmed = event.confirmed) }
            OrderDetailEvent.CancelOrderConfirmed -> cancel()
        }
    }

    private fun load() {
        viewModelScope.launch {
            when (val result = getOrder(orderId)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            order = result.data,
                            isLoading = false,
                            isRefreshing = false,
                            errorRes = null
                        )
                    }
                    loadStockWarnings(result.data)
                }
                is ApiResult.Error -> setState {
                    // A failed refresh keeps the order on screen; only a failed first load
                    // replaces the screen with the error state.
                    val hasOrder = order != null
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorRes = if (hasOrder) null else result.messageRes(),
                        actionErrorRes = if (hasOrder) result.messageRes() else null
                    )
                }
            }
        }
    }

    private fun approve(acceptCurrentPrices: Boolean) {
        val state = uiState.value
        val order = state.order ?: return
        if (!order.canApprove || state.isBusy) return
        setState {
            copy(
                isApproving = true,
                actionErrorRes = null,
                notificationRes = null
            )
        }
        viewModelScope.launch {
            when (val result = approveOrder(orderId, order.version, acceptCurrentPrices)) {
                is ApiResult.Success -> applyDecision(result.data)
                is ApiResult.Error -> handleDecisionError(result)
            }
        }
    }

    private fun reject() {
        val state = uiState.value
        val order = state.order ?: return
        if (!order.canReject || state.isBusy) return
        val reason = state.rejectReason.trim().takeIf { it.isNotEmpty() }
        setState {
            copy(
                isRejecting = true,
                actionErrorRes = null,
                notificationRes = null
            )
        }
        viewModelScope.launch {
            when (val result = rejectOrder(orderId, reason)) {
                is ApiResult.Success -> applyDecision(result.data)
                is ApiResult.Error -> handleDecisionError(result)
            }
        }
    }

    private fun complete() {
        val state = uiState.value
        val order = state.order ?: return
        if (!order.canComplete || state.isBusy) return
        setState {
            copy(
                isCompleting = true,
                actionErrorRes = null,
                notificationRes = null
            )
        }
        viewModelScope.launch {
            when (val result = completeOrder(orderId)) {
                is ApiResult.Success -> applyDecision(result.data)
                is ApiResult.Error -> handleDecisionError(result)
            }
        }
    }

    private fun cancel() {
        val state = uiState.value
        val order = state.order ?: return
        if (!order.canCancel || state.isBusy || !state.cancelConfirmed) return
        val reason = state.cancelReason.trim().takeIf { it.isNotEmpty() }
        setState {
            copy(
                isCancelling = true,
                actionErrorRes = null,
                notificationRes = null
            )
        }
        viewModelScope.launch {
            when (val result = cancelOrder(orderId, reason)) {
                is ApiResult.Success -> applyDecision(result.data)
                is ApiResult.Error -> handleDecisionError(result)
            }
        }
    }

    private fun applyDecision(decision: OrderDecision) {
        setState {
            copy(
                order = decision.order,
                isApproving = false,
                isRejecting = false,
                isCompleting = false,
                isCancelling = false,
                actionErrorRes = null,
                showRejectDialog = false,
                rejectReason = "",
                showPriceChangeDialog = false,
                showCompleteDialog = false,
                showCancelDialog = false,
                cancelReason = "",
                cancelConfirmed = false,
                notificationRes = when (decision.customerNotification) {
                    CustomerNotification.FAILED -> R.string.orders_notification_failed
                    CustomerNotification.PENDING -> R.string.orders_notification_pending
                    CustomerNotification.SENT, CustomerNotification.UNKNOWN -> null
                },
                notificationIsWarning = decision.customerNotification == CustomerNotification.FAILED
            )
        }
        loadStockWarnings(decision.order)
    }

    private fun handleDecisionError(error: ApiResult.Error) {
        when (error.errorCode) {
            // Never retry a price change automatically: reload, then ask the owner.
            OrderErrorCodes.ORDER_PRICE_CHANGED -> {
                setState { withActionsReset() }
                refreshAfterPriceChange()
            }
            // The order changed elsewhere. Pick up the new version and require a fresh action.
            OrderErrorCodes.ORDER_VERSION_CONFLICT -> {
                setState { withActionsReset().copy(actionErrorRes = error.messageRes()) }
                refreshOrder()
            }
            // The order stays pending; show the message and pick up the backend's state.
            OrderErrorCodes.INVENTORY_INSUFFICIENT_STOCK -> {
                setState { withActionsReset().copy(actionErrorRes = error.messageRes()) }
                refreshOrder()
            }
            // Complete/cancel raced another action; the backend state wins.
            OrderErrorCodes.ORDER_NOT_IN_PROGRESS -> {
                setState { withActionsReset().copy(actionErrorRes = error.messageRes()) }
                refreshOrder()
            }
            // Cancellation was rolled back, so nothing changed on the backend.
            OrderErrorCodes.INVENTORY_CONFLICT -> {
                setState { withActionsReset().copy(actionErrorRes = error.messageRes()) }
                refreshOrder()
            }
            // Someone else handled it: refresh and let the status hide the buttons.
            OrderErrorCodes.ORDER_NOT_PENDING -> {
                setState { withActionsReset().copy(actionErrorRes = null) }
                refreshOrder()
            }
            else -> setState {
                withActionsReset().copy(actionErrorRes = error.messageRes())
            }
        }
    }

    private fun OrderDetailUiState.withActionsReset(): OrderDetailUiState = copy(
        isApproving = false,
        isRejecting = false,
        isCompleting = false,
        isCancelling = false,
        showRejectDialog = false,
        rejectReason = "",
        showPriceChangeDialog = false,
        showCompleteDialog = false,
        showCancelDialog = false,
        cancelReason = "",
        cancelConfirmed = false
    )

    private fun refreshOrder() {
        setState { copy(isRefreshingOrder = true) }
        viewModelScope.launch {
            when (val result = getOrder(orderId)) {
                is ApiResult.Success -> {
                    setState {
                        copy(order = result.data, isRefreshingOrder = false)
                    }
                    loadStockWarnings(result.data)
                }
                is ApiResult.Error -> setState {
                    copy(isRefreshingOrder = false, actionErrorRes = result.messageRes())
                }
            }
        }
    }

    private fun refreshAfterPriceChange() {
        setState { copy(isRefreshingOrder = true) }
        viewModelScope.launch {
            when (val result = getOrder(orderId)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            order = result.data,
                            isRefreshingOrder = false,
                            // Only ask for confirmation if the order is still pending.
                            showPriceChangeDialog = result.data.canApprove
                        )
                    }
                    loadStockWarnings(result.data)
                }
                is ApiResult.Error -> setState {
                    copy(isRefreshingOrder = false, actionErrorRes = result.messageRes())
                }
            }
        }
    }

    private fun loadStockWarnings(order: Order) {
        if (order.status != OrderStatus.PENDING_APPROVAL || !order.requiresReview) {
            setState { copy(lineStockWarnings = emptyMap()) }
            return
        }
        val repo = productsRepository ?: return
        viewModelScope.launch {
            val warnings = mutableMapOf<String, Int>()
            val productIds = order.items.map { it.productId }.distinct()
            for (productId in productIds) {
                when (val result = repo.get(order.businessId, productId)) {
                    is ApiResult.Success -> {
                        val product = result.data
                        val variantMap = product.variants.associateBy { it.id }
                        for (item in order.items.filter { it.productId == productId }) {
                            val variant = variantMap[item.variantId]
                            if (variant != null && variant.trackInventory) {
                                val stock = variant.stockQuantity ?: 0
                                if (item.quantity > stock) {
                                    warnings[item.id] = stock
                                }
                            }
                        }
                    }
                    is ApiResult.Error -> {
                        // Stock lookup failure: keep screen working, do not block Approve
                    }
                }
            }
            setState { copy(lineStockWarnings = warnings) }
        }
    }
}
