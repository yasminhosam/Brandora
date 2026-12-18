package com.yasminhosam.brandora.feature.orders.presentation.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.inbox.presentation.util.appendDistinct
import com.yasminhosam.brandora.feature.orders.domain.usecase.GetOrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val getOrders: GetOrdersUseCase,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<OrdersUiState, OrdersEvent, OrdersEffect>(
    OrdersUiState(
        filter = OrdersFilter.fromRoute(savedStateHandle.get<String>(OrdersFilter.FILTER_ARG))
    )
) {

    // Only one request runs at a time; a filter change cancels the previous one so a slow
    // response for the old filter can never overwrite the new list.
    private var loadJob: Job? = null

    /** The first ON_RESUME accompanies the initial load; only later resumes refresh. */
    private var hasResumed = false

    init { loadFirstPage() }

    override fun onEvent(event: OrdersEvent) {
        when (event) {
            is OrdersEvent.FilterSelected -> {
                if (event.filter == uiState.value.filter) return
                setState {
                    copy(
                        filter = event.filter,
                        orders = emptyList(),
                        nextOffset = null,
                        isLoading = true,
                        isRefreshing = false,
                        isLoadingMore = false,
                        errorRes = null,
                        refreshErrorRes = null,
                        loadMoreErrorRes = null
                    )
                }
                loadFirstPage()
            }
            OrdersEvent.RetryClicked -> {
                setState { copy(isLoading = true, errorRes = null, refreshErrorRes = null) }
                loadFirstPage()
            }
            OrdersEvent.RefreshRequested -> {
                setState {
                    copy(
                        isRefreshing = true,
                        isLoadingMore = false,
                        loadMoreErrorRes = null,
                        refreshErrorRes = null
                    )
                }
                loadFirstPage()
            }
            OrdersEvent.ScreenResumed -> {
                if (!hasResumed) {
                    hasResumed = true
                    return
                }
                if (uiState.value.isLoading || uiState.value.isRefreshing) return
                setState {
                    copy(
                        isRefreshing = true,
                        isLoadingMore = false,
                        loadMoreErrorRes = null,
                        refreshErrorRes = null
                    )
                }
                loadFirstPage()
            }
            OrdersEvent.LoadMoreClicked -> loadMore()
        }
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        val status = uiState.value.filter.status
        loadJob = viewModelScope.launch {
            when (val result = getOrders(status = status, offset = 0)) {
                is ApiResult.Success -> setState {
                    copy(
                        orders = result.data.items.distinctBy { it.id },
                        nextOffset = result.data.nextOffset,
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        errorRes = null,
                        refreshErrorRes = null,
                        loadMoreErrorRes = null
                    )
                }
                is ApiResult.Error -> setState {
                    // A failed pull-to-refresh keeps the old list visible instead of blanking
                    // it; only a failed first load replaces the screen with an error.
                    val hasItems = orders.isNotEmpty()
                    copy(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        errorRes = if (hasItems) null else result.messageRes(),
                        refreshErrorRes = if (hasItems) result.messageRes() else null,
                        loadMoreErrorRes = null
                    )
                }
            }
        }
    }

    private fun loadMore() {
        val state = uiState.value
        val offset = state.nextOffset ?: return
        if (state.isLoadingMore || state.isLoading || state.isRefreshing) return
        setState { copy(isLoadingMore = true, loadMoreErrorRes = null) }
        loadJob = viewModelScope.launch {
            when (val result = getOrders(status = state.filter.status, offset = offset)) {
                is ApiResult.Success -> setState {
                    copy(
                        orders = orders.appendDistinct(result.data.items) { it.id },
                        nextOffset = result.data.nextOffset,
                        isLoadingMore = false
                    )
                }
                is ApiResult.Error -> setState {
                    copy(isLoadingMore = false, loadMoreErrorRes = result.messageRes())
                }
            }
        }
    }
}
