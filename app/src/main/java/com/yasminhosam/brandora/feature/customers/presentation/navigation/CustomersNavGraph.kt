package com.yasminhosam.brandora.feature.customers.presentation.navigation

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.yasminhosam.brandora.core.navigation.Routes
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.feature.customers.presentation.customers.CustomersScreen
import com.yasminhosam.brandora.feature.customers.presentation.customers.CustomersViewModel
import com.yasminhosam.brandora.feature.customers.presentation.detail.CustomerDetailScreen
import com.yasminhosam.brandora.feature.customers.presentation.detail.CustomerDetailViewModel

private val customerIdArg = navArgument(ApiParams.CUSTOMER_ID) { type = NavType.StringType }

/** Nested customers graph: read-only list -> identity detail. Not a bottom tab. */
fun NavGraphBuilder.customersGraph(nav: NavHostController) {
    navigation(startDestination = Routes.CUSTOMERS, route = Routes.CUSTOMERS_GRAPH) {

        composable(Routes.CUSTOMERS) {
            val viewModel: CustomersViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            CustomersScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onBackClick = { nav.popBackStack() },
                onCustomerClick = { customerId -> nav.navigate(Routes.customer(customerId)) }
            )
        }

        composable(Routes.CUSTOMER_DETAIL, arguments = listOf(customerIdArg)) {
            val viewModel: CustomerDetailViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            CustomerDetailScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onBackClick = { nav.popBackStack() }
            )
        }
    }
}
