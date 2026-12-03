package com.yasminhosam.brandora.feature.customers.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.yasminhosam.brandora.core.base.BaseViewModel
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.messageRes
import com.yasminhosam.brandora.feature.inbox.domain.usecase.GetCustomerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerDetailViewModel @Inject constructor(
    private val getCustomer: GetCustomerUseCase,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<CustomerDetailUiState, CustomerDetailEvent, CustomerDetailEffect>(
    CustomerDetailUiState()
) {

    private val customerId: String =
        savedStateHandle.get<String>(ApiParams.CUSTOMER_ID).orEmpty()

    init { load() }

    override fun onEvent(event: CustomerDetailEvent) {
        when (event) {
            CustomerDetailEvent.RetryClicked -> {
                setState { copy(isLoading = true, errorRes = null) }
                load()
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            when (val result = getCustomer(customerId)) {
                is ApiResult.Success -> setState {
                    copy(isLoading = false, customer = result.data, errorRes = null)
                }
                is ApiResult.Error -> setState {
                    copy(isLoading = false, errorRes = result.messageRes())
                }
            }
        }
    }
}
