package com.yasminhosam.brandora.feature.home.presentation

import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.inbox.domain.model.ConversationStatus
import com.yasminhosam.brandora.feature.inbox.domain.usecase.GetConversationsUseCase
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.orders.domain.usecase.GetOrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Home is the attention surface: it asks for the pending orders and the open chats in parallel
 * and never pages through either list. Counts come from `pagination.totalCount`, which the
 * backend already returns for a one-item page.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getOrders: GetOrdersUseCase,
    private val getConversations: GetConversationsUseCase
) : BaseViewModel<HomeUiState, HomeEvent, HomeEffect>(HomeUiState()) {

    private var loadJob: Job? = null

    /** The first ON_RESUME accompanies the initial load; only later resumes refresh. */
    private var hasResumed = false

    /** Keeps pull-to-refresh from flashing the skeleton once the screen has data. */
    private var hasLoadedOnce = false

    init { refresh() }

    override fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.Refresh,
            HomeEvent.RetryClicked -> refresh()
            HomeEvent.ScreenResumed -> {
                if (!hasResumed) {
                    hasResumed = true
                    return
                }
                refresh()
            }
        }
    }

    private fun refresh() {
        loadJob?.cancel()
        setState {
            copy(
                isLoading = !hasLoadedOnce,
                isRefreshing = hasLoadedOnce,
                errorRes = null
            )
        }
        loadJob = viewModelScope.launch {
            val (ordersResult, chatsResult) = coroutineScope {
                val orders = async {
                    getOrders(status = OrderStatus.PENDING_APPROVAL, offset = 0, limit = 3)
                }
                val chats = async {
                    getConversations(status = ConversationStatus.OPEN, offset = 0, limit = 1)
                }
                orders.await() to chats.await()
            }

            val orders = (ordersResult as? ApiResult.Success)?.data
            val chats = (chatsResult as? ApiResult.Success)?.data
            val error = (ordersResult as? ApiResult.Error) ?: (chatsResult as? ApiResult.Error)

            hasLoadedOnce = true
            setState {
                copy(
                    isLoading = false,
                    isRefreshing = false,
                    pendingOrders = orders?.items ?: pendingOrders,
                    pendingOrderCount = orders?.totalCount ?: pendingOrderCount,
                    openChatCount = chats?.totalCount ?: openChatCount,
                    latestConversation = chats?.items?.firstOrNull() ?: latestConversation,
                    errorRes = error?.messageRes()
                )
            }
        }
    }
}
