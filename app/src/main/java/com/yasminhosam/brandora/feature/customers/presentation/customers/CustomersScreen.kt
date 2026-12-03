package com.yasminhosam.brandora.feature.customers.presentation.customers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraAvatar
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraLedgerRow
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraScreenHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.inbox.domain.model.Customer
import com.yasminhosam.brandora.feature.inbox.presentation.displayTitle

/**
 * Read-only customer list. The backend has no search or tags yet, so this screen shows the
 * people who messaged the business and nothing else.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(
    state: CustomersUiState,
    onEvent: (CustomersEvent) -> Unit,
    onBackClick: () -> Unit,
    onCustomerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { onEvent(CustomersEvent.ScreenResumed) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BrandoraScreenHeader(
            title = stringResource(R.string.customers_title),
            supporting = stringResource(R.string.customers_subtitle),
            onBack = onBackClick
        )

        state.refreshErrorRes?.let { errorRes ->
            BrandoraErrorBanner(
                message = stringResource(errorRes),
                onRetry = { onEvent(CustomersEvent.RefreshRequested) },
                modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter)
            )
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(CustomersEvent.RefreshRequested) },
            modifier = Modifier.fillMaxSize()
        ) {
            val loadError = state.errorRes
            when {
                state.isLoading -> BrandoraLoadingList(rows = 6)

                loadError != null -> BrandoraErrorState(
                    title = stringResource(loadError),
                    onRetry = { onEvent(CustomersEvent.RetryClicked) }
                )

                state.isEmpty -> BrandoraEmptyState(
                    title = stringResource(R.string.customers_empty_title),
                    body = stringResource(R.string.customers_empty_body)
                )

                else -> CustomerList(state, onEvent, onCustomerClick)
            }
        }
    }
}

@Composable
private fun CustomerList(
    state: CustomersUiState,
    onEvent: (CustomersEvent) -> Unit,
    onCustomerClick: (String) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize()) {
        items(state.customers, key = { it.id }) { customer ->
            CustomerRow(customer = customer, onClick = { onCustomerClick(customer.id) })
        }
        item {
            when {
                state.isLoadingMore -> Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(BrandoraSpacing.space4),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(Modifier.size(24.dp))
                }

                state.loadMoreErrorRes != null -> Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(BrandoraSpacing.space3),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(state.loadMoreErrorRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    BrandoraTextButton(
                        text = stringResource(R.string.action_retry),
                        onClick = { onEvent(CustomersEvent.LoadMoreClicked) }
                    )
                }

                state.hasMore -> Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(BrandoraSpacing.space3),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrandoraTextButton(
                        text = stringResource(R.string.customers_load_more),
                        onClick = { onEvent(CustomersEvent.LoadMoreClicked) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerRow(customer: Customer, onClick: () -> Unit) {
    BrandoraLedgerRow(
        title = customer.displayTitle(),
        subtitle = customer.displayPhone.ifBlank { null },
        leading = { BrandoraAvatar(customer.name ?: customer.phone) },
        trailing = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        },
        onClick = onClick,
        dividerStartInset = BrandoraSpacing.dividerInset
    )
}

@Preview(name = "Customers", showBackground = true)
@Composable
private fun CustomersScreenPreview() {
    BrandoraTheme {
        CustomersScreen(
            state = CustomersUiState(
                isLoading = false,
                totalCount = 2,
                customers = listOf(
                    Customer(id = "u1", phone = "201000000001", name = "Mona"),
                    Customer(id = "u2", phone = "201000000002", name = null)
                )
            ),
            onEvent = {},
            onBackClick = {},
            onCustomerClick = {}
        )
    }
}
