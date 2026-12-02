package com.yasminhosam.brandora.feature.orders.presentation.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraChip
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraLedgerRow
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.components.BrandoraScreenHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderCustomer
import com.yasminhosam.brandora.feature.orders.domain.model.OrderItem
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    state: OrdersUiState,
    onEvent: (OrdersEvent) -> Unit,
    onOrderClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    // Returning from detail must show status changes written while the list was stopped.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onEvent(OrdersEvent.ScreenResumed)
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
    ) {
        BrandoraScreenHeader(
            title = stringResource(R.string.orders_title),
            supporting = stringResource(R.string.orders_subtitle),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = BrandoraSpacing.phoneGutter)
                .padding(bottom = BrandoraSpacing.space3),
        ) {
            OrdersFilter.entries.forEach { filter ->
                BrandoraChip(
                    label = stringResource(filter.labelRes()),
                    selected = state.filter == filter,
                    onClick = { onEvent(OrdersEvent.FilterSelected(filter)) },
                )
            }
        }

        state.refreshErrorRes?.let { errorRes ->
            BrandoraErrorBanner(
                message = stringResource(errorRes),
                onRetry = { onEvent(OrdersEvent.RefreshRequested) },
                modifier = Modifier.padding(
                    start = BrandoraSpacing.phoneGutter,
                    end = BrandoraSpacing.phoneGutter,
                    bottom = BrandoraSpacing.space3,
                ),
            )
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(OrdersEvent.RefreshRequested) },
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                state.isLoading -> BrandoraLoadingList(showLeading = false)
                state.errorRes != null -> BrandoraErrorState(
                    title = stringResource(state.errorRes),
                    onRetry = { onEvent(OrdersEvent.RetryClicked) },
                    modifier = Modifier.fillMaxSize(),
                )
                state.isEmpty -> BrandoraEmptyState(
                    title = stringResource(R.string.orders_empty_title),
                    body = stringResource(R.string.orders_empty_body),
                    icon = Icons.Filled.ShoppingCart,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> OrderList(state, onEvent, onOrderClick)
            }
        }
    }
}

@Composable
private fun OrderList(
    state: OrdersUiState,
    onEvent: (OrdersEvent) -> Unit,
    onOrderClick: (String) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val zone = ZoneId.systemDefault()
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }

    LazyColumn(Modifier.fillMaxSize()) {
        items(state.orders.distinctBy { it.id }, key = { it.id }) { order ->
            BrandoraLedgerRow(
                title = order.customer.title.ifBlank {
                    stringResource(R.string.inbox_unknown_customer)
                },
                subtitle = stringResource(R.string.orders_item_count, order.itemsCount),
                meta = order.createdAt?.atZone(zone)?.format(dateFormatter),
                badge = { OrderStatusChip(order.status) },
                trailing = {
                    Column(horizontalAlignment = Alignment.End) {
                        BrandoraMoney(
                            amount = order.total,
                            currency = order.currency,
                            style = BrandoraTheme.type.moneyM,
                        )
                        if (order.isLowStock) {
                            Spacer(Modifier.height(BrandoraSpacing.space2))
                            LowStockBadge()
                        }
                    }
                },
                onClick = { onOrderClick(order.id) },
            )
        }
        item {
            when {
                state.isLoadingMore -> CenteredRow { CircularProgressIndicator(Modifier.size(24.dp)) }
                state.loadMoreErrorRes != null -> CenteredRow {
                    BrandoraTextButton(
                        text = stringResource(state.loadMoreErrorRes),
                        onClick = { onEvent(OrdersEvent.LoadMoreClicked) },
                    )
                }
                state.hasMore -> CenteredRow {
                    BrandoraTextButton(
                        text = stringResource(R.string.orders_load_more),
                        onClick = { onEvent(OrdersEvent.LoadMoreClicked) },
                    )
                }
            }
        }
    }
}

private fun OrdersFilter.labelRes(): Int = when (this) {
    OrdersFilter.ALL -> R.string.orders_filter_all
    OrdersFilter.PENDING_APPROVAL -> R.string.orders_filter_pending
    OrdersFilter.IN_PROGRESS -> R.string.orders_filter_in_progress
    OrdersFilter.COMPLETED -> R.string.orders_filter_completed
    OrdersFilter.CANCELLED -> R.string.orders_filter_cancelled
}

@Composable
private fun CenteredRow(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(BrandoraSpacing.space4),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Preview(name = "Orders", showBackground = true)
@Composable
private fun OrdersScreenPreview() {
    BrandoraTheme {
        OrdersScreen(
            state = OrdersUiState(
                orders = listOf(
                    previewOrder("o1", OrderStatus.PENDING_APPROVAL, lowStock = true),
                    previewOrder("o2", OrderStatus.IN_PROGRESS, lowStock = false)
                ),
                isLoading = false
            ),
            onEvent = {},
            onOrderClick = {}
        )
    }
}

private fun previewOrder(id: String, status: OrderStatus, lowStock: Boolean) = Order(
    id = id,
    businessId = "b1",
    conversationId = "c1",
    sourceMessageId = "m1",
    status = status,
    currency = "EGP",
    subtotal = "250.00",
    total = "250.00",
    notes = null,
    requiresReview = lowStock,
    reviewReason = if (lowStock) "LOW_STOCK" else null,
    approvedAt = null,
    cancelledAt = null,
    cancelReason = null,
    createdAt = Instant.parse("2026-11-21T10:05:00Z"),
    updatedAt = Instant.parse("2026-11-21T10:05:00Z"),
    customer = OrderCustomer(id = "u1", phone = "201000000001", name = "Mona"),
    items = listOf(
        OrderItem(
            id = "i1",
            productId = "p1",
            variantId = "v1",
            productName = "Leather bag",
            selectedOptions = mapOf("color" to "Black"),
            unitPrice = "250.00",
            quantity = 1,
            lineTotal = "250.00"
        )
    )
)
