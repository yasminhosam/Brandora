package com.yasminhosam.brandora.feature.orders.presentation.orders

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus

/** Status tabs; ALL omits the backend filter. */
enum class OrdersFilter(val status: OrderStatus?) {
    ALL(null),
    PENDING_APPROVAL(OrderStatus.PENDING_APPROVAL),
    IN_PROGRESS(OrderStatus.IN_PROGRESS),
    COMPLETED(OrderStatus.COMPLETED),
    CANCELLED(OrderStatus.CANCELLED);

    companion object {
        const val FILTER_ARG = "filter"

        fun fromRoute(value: String?): OrdersFilter =
            entries.firstOrNull { it.name == value } ?: ALL
    }
}

sealed interface OrdersEvent : UiEvent {
    data class FilterSelected(val filter: OrdersFilter) : OrdersEvent
    data object RetryClicked : OrdersEvent
    data object RefreshRequested : OrdersEvent
    /** The screen resumed: refresh on return from detail, but not on the first composition. */
    data object ScreenResumed : OrdersEvent
    data object LoadMoreClicked : OrdersEvent
}

data class OrdersUiState(
    val filter: OrdersFilter = OrdersFilter.ALL,
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val nextOffset: Int? = null,
    val errorRes: Int? = null,
    /** A failed refresh with an existing list; kept separate from pagination failures. */
    val refreshErrorRes: Int? = null,
    val loadMoreErrorRes: Int? = null
) : UiState {
    val hasMore: Boolean get() = nextOffset != null
    val isEmpty: Boolean get() = !isLoading && errorRes == null && orders.isEmpty()
}

sealed interface OrdersEffect : UiEffect
