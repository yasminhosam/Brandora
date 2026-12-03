package com.yasminhosam.brandora.feature.customers.presentation.customers

import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.inbox.domain.usecase.GetCustomersUseCase
import com.yasminhosam.brandora.feature.inbox.presentation.util.appendDistinct
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomersViewModel @Inject constructor(
    private val getCustomers: GetCustomersUseCase
) : BaseViewModel<CustomersUiState, CustomersEvent, CustomersEffect>(CustomersUiState()) {

    private var loadJob: Job? = null

    /** The first ON_RESUME accompanies the initial load; only later resumes refresh. */
    private var hasResumed = false

    init { loadFirstPage() }

    override fun onEvent(event: CustomersEvent) {
        when (event) {
            CustomersEvent.RetryClicked -> {
                setState { copy(isLoading = true, errorRes = null, refreshErrorRes = null) }
                loadFirstPage()
            }
            CustomersEvent.RefreshRequested -> {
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
            CustomersEvent.ScreenResumed -> {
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
            CustomersEvent.LoadMoreClicked -> loadMore()
        }
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val result = getCustomers(offset = 0)) {
                is ApiResult.Success -> setState {
                    copy(
                        customers = result.data.items.distinctBy { it.id },
                        totalCount = result.data.totalCount,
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
                    // A failed pull-to-refresh keeps the old list visible instead of blanking it.
                    val hasItems = customers.isNotEmpty()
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
            when (val result = getCustomers(offset = offset)) {
                is ApiResult.Success -> setState {
                    copy(
                        customers = customers.appendDistinct(result.data.items) { it.id },
                        totalCount = result.data.totalCount,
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
