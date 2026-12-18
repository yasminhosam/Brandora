package com.yasminhosam.brandora.feature.orders.presentation.navigation

import androidx.compose.runtime.LaunchedEffect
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
import com.yasminhosam.brandora.feature.orders.presentation.detail.OrderDetailEffect
import com.yasminhosam.brandora.feature.orders.presentation.detail.OrderDetailScreen
import com.yasminhosam.brandora.feature.orders.presentation.detail.OrderDetailViewModel
import com.yasminhosam.brandora.feature.orders.presentation.form.OrderFormEffect
import com.yasminhosam.brandora.feature.orders.presentation.form.OrderFormScreen
import com.yasminhosam.brandora.feature.orders.presentation.form.OrderFormViewModel
import com.yasminhosam.brandora.feature.orders.presentation.orders.OrdersFilter
import com.yasminhosam.brandora.feature.orders.presentation.orders.OrdersScreen
import com.yasminhosam.brandora.feature.orders.presentation.orders.OrdersViewModel

private val orderIdArg = navArgument(ApiParams.PATH_ORDER_ID) { type = NavType.StringType }
private val ordersFilterArg = navArgument(OrdersFilter.FILTER_ARG) {
    type = NavType.StringType
    defaultValue = OrdersFilter.ALL.name
}
private val messageIdArg = navArgument(ApiParams.PATH_MESSAGE_ID) { type = NavType.StringType }
private val conversationIdArg = navArgument(ApiParams.CONVERSATION_ID) {
    type = NavType.StringType
    defaultValue = ""
}

/**
 * Nested orders graph behind the bottom-bar tab. The graph route is the tab route, so the bar
 * stays visible on the detail screen while Back returns to the filtered list.
 */
fun NavGraphBuilder.ordersGraph(nav: NavHostController) {
    navigation(startDestination = Routes.ORDERS_LIST, route = Routes.ORDERS) {

        composable(Routes.ORDERS_LIST, arguments = listOf(ordersFilterArg)) {
            val viewModel: OrdersViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            OrdersScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onOrderClick = { orderId -> nav.navigate(Routes.order(orderId)) }
            )
        }

        composable(Routes.ORDER_DETAIL, arguments = listOf(orderIdArg)) {
            val viewModel: OrderDetailViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is OrderDetailEffect.OpenEditForm ->
                            nav.navigate(Routes.orderEdit(effect.orderId))
                    }
                }
            }

            OrderDetailScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onBackClick = { nav.popBackStack() }
            )
        }

        composable(
            Routes.ORDER_CREATE,
            arguments = listOf(messageIdArg, conversationIdArg)
        ) {
            val viewModel: OrderFormViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is OrderFormEffect.OrderCreated -> {
                            // Replace the form with the new order so Back returns to the chat.
                            val formId = nav.currentBackStackEntry?.destination?.id
                            nav.navigate(Routes.order(effect.orderId)) {
                                if (formId != null) popUpTo(formId) { inclusive = true }
                            }
                        }
                        is OrderFormEffect.OrderUpdated -> Unit
                    }
                }
            }

            OrderFormScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onBackClick = { nav.popBackStack() }
            )
        }

        composable(Routes.ORDER_EDIT, arguments = listOf(orderIdArg)) {
            val viewModel: OrderFormViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(viewModel) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is OrderFormEffect.OrderUpdated -> {
                            // Drop the old detail and this editor, then show the saved order.
                            val detailId = nav.previousBackStackEntry?.destination?.id
                            nav.navigate(Routes.order(effect.orderId)) {
                                if (detailId != null) popUpTo(detailId) { inclusive = true }
                            }
                        }
                        is OrderFormEffect.OrderCreated -> Unit
                    }
                }
            }

            OrderFormScreen(
                state = state,
                onEvent = viewModel::onEvent,
                onBackClick = { nav.popBackStack() }
            )
        }
    }
}
