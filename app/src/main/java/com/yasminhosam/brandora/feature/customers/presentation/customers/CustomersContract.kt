package com.yasminhosam.brandora.feature.customers.presentation.customers

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.inbox.domain.model.Customer

sealed interface CustomersEvent : UiEvent {
    data object RetryClicked : CustomersEvent
    data object RefreshRequested : CustomersEvent
    /** The screen resumed: refresh on return from detail, but not on the first composition. */
    data object ScreenResumed : CustomersEvent
    data object LoadMoreClicked : CustomersEvent
}

data class CustomersUiState(
    val customers: List<Customer> = emptyList(),
    val totalCount: Int = 0,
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
    val isEmpty: Boolean get() = !isLoading && errorRes == null && customers.isEmpty()
}

sealed interface CustomersEffect : UiEffect
