package com.yasminhosam.brandora.feature.customers.presentation.detail

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.inbox.domain.model.Customer

sealed interface CustomerDetailEvent : UiEvent {
    data object RetryClicked : CustomerDetailEvent
}

data class CustomerDetailUiState(
    val isLoading: Boolean = true,
    val customer: Customer? = null,
    val errorRes: Int? = null
) : UiState

sealed interface CustomerDetailEffect : UiEffect
