package com.yasminhosam.brandora.feature.dashboard.presentation

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardData
import com.yasminhosam.brandora.feature.dashboard.domain.model.DashboardRange

sealed interface DashboardEvent : UiEvent {
    data object Refresh : DashboardEvent
    data object ScreenResumed : DashboardEvent
    data object RetryClicked : DashboardEvent
    data class RangeSelected(val range: DashboardRange) : DashboardEvent
}

data class DashboardUiState(
    val range: DashboardRange = DashboardRange.SEVEN_DAYS,
    val data: DashboardData? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorRes: Int? = null
) : UiState

sealed interface DashboardEffect : UiEffect
