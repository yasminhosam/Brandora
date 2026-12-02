package com.yasminhosam.brandora.feature.orders.presentation.detail

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.orders.domain.model.Order

sealed interface OrderDetailEvent : UiEvent {
    data object RetryClicked : OrderDetailEvent
    data object RefreshRequested : OrderDetailEvent
    data object EditClicked : OrderDetailEvent
    data object ApproveClicked : OrderDetailEvent
    data object RejectClicked : OrderDetailEvent
    data object RejectDismissed : OrderDetailEvent
    data class RejectReasonChanged(val reason: String) : OrderDetailEvent
    data object RejectConfirmed : OrderDetailEvent
    data object PriceChangeConfirmed : OrderDetailEvent
    data object PriceChangeDismissed : OrderDetailEvent
    data object CompleteClicked : OrderDetailEvent
    data object CompleteDismissed : OrderDetailEvent
    data object CompleteConfirmed : OrderDetailEvent
    data object CancelClicked : OrderDetailEvent
    data object CancelDismissed : OrderDetailEvent
    data class CancelReasonChanged(val reason: String) : OrderDetailEvent
    data class CancelConfirmedChanged(val confirmed: Boolean) : OrderDetailEvent
    data object CancelOrderConfirmed : OrderDetailEvent
}

data class OrderDetailUiState(
    val order: Order? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorRes: Int? = null,
    val isApproving: Boolean = false,
    val isRejecting: Boolean = false,
    val isCompleting: Boolean = false,
    val isCancelling: Boolean = false,
    val actionErrorRes: Int? = null,
    /** Set after approve/reject/complete/cancel when the WhatsApp notification needs a message. */
    val notificationRes: Int? = null,
    val notificationIsWarning: Boolean = false,
    val showRejectDialog: Boolean = false,
    val rejectReason: String = "",
    /** ORDER_PRICE_CHANGED: the refreshed order is shown and approval waits for confirmation. */
    val showPriceChangeDialog: Boolean = false,
    val showCompleteDialog: Boolean = false,
    val showCancelDialog: Boolean = false,
    val cancelReason: String = "",
    val cancelConfirmed: Boolean = false,
    val isRefreshingOrder: Boolean = false,
    val lineStockWarnings: Map<String, Int> = emptyMap()
) : UiState {
    val isBusy: Boolean
        get() = isApproving || isRejecting || isCompleting || isCancelling
}

sealed interface OrderDetailEffect : UiEffect {
    data class OpenEditForm(val orderId: String) : OrderDetailEffect
}
