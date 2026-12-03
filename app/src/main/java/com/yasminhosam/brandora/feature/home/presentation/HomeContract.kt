package com.yasminhosam.brandora.feature.home.presentation

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.inbox.domain.model.Conversation
import com.yasminhosam.brandora.feature.orders.domain.model.Order

sealed interface HomeEvent : UiEvent {
    /** Sent every time the screen resumes so the attention list is fresh after visiting a tab. */
    data object Refresh : HomeEvent

    /** The screen resumed: refresh on return, but not on the first composition. */
    data object ScreenResumed : HomeEvent

    data object RetryClicked : HomeEvent
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    /** Up to three pending orders, newest first. */
    val pendingOrders: List<Order> = emptyList(),
    val pendingOrderCount: Int = 0,
    /** Null until known, or when the request failed and nothing was cached. */
    val openChatCount: Int? = null,
    val latestConversation: Conversation? = null,
    val errorRes: Int? = null
) : UiState {
    val hasAttention: Boolean get() = pendingOrderCount > 0 || (openChatCount ?: 0) > 0
    val isEmpty: Boolean get() = !isLoading && errorRes == null && !hasAttention
}

/** Navigation is handled by callbacks in the screen; Home has no one-shot effects yet. */
sealed interface HomeEffect : UiEffect
