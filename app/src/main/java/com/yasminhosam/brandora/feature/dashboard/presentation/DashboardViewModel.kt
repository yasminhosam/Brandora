package com.yasminhosam.brandora.feature.dashboard.presentation

import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardRange
import com.yasminhosam.brandora.feature.dashboard.domain.usecase.GetDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboard: GetDashboardUseCase
) : BaseViewModel<DashboardUiState, DashboardEvent, DashboardEffect>(DashboardUiState()) {

    private var loadJob: Job? = null
    private var hasResumed = false

    init {
        load(uiState.value.range)
    }

    override fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.Refresh,
            DashboardEvent.RetryClicked -> load(
                range = uiState.value.range,
                isRefresh = uiState.value.data != null,
            )
            DashboardEvent.ScreenResumed -> {
                if (!hasResumed) {
                    hasResumed = true
                    return
                }
                // A tab revisit refreshes quietly: no pull indicator, no header
                // spinner. A failure still surfaces as a banner over stale data.
                load(uiState.value.range, isRefresh = true, showIndicator = false)
            }
            is DashboardEvent.RangeSelected -> {
                if (event.range != uiState.value.range) {
                    setState { copy(range = event.range) }
                    load(event.range)
                }
            }
        }
    }

    private fun load(
        range: DashboardRange,
        isRefresh: Boolean = false,
        showIndicator: Boolean = isRefresh,
    ) {
        loadJob?.cancel()
        setState {
            copy(
                isLoading = !isRefresh,
                isRefreshing = isRefresh && showIndicator,
                errorRes = null
            )
        }
        loadJob = viewModelScope.launch {
            when (val result = getDashboard(range.value)) {
                is ApiResult.Success -> {
                    setState {
                        copy(
                            data = result.data,
                            isLoading = false,
                            isRefreshing = false,
                            errorRes = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    val errorRes = result.messageRes()
                    setState {
                        copy(
                            // Keep the chips honest: if a range change fails, fall
                            // back to the range the retained data actually covers.
                            range = data
                                ?.range
                                ?.let { value ->
                                    DashboardRange.entries.firstOrNull { it.value == value }
                                }
                                ?: range,
                            isLoading = false,
                            isRefreshing = false,
                            errorRes = errorRes
                        )
                    }
                }
            }
        }
    }
}
