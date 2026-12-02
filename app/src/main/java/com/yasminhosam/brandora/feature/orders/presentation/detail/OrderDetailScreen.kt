package com.yasminhosam.brandora.feature.orders.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraButtonVariant
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraDialog
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTextField
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderCustomer
import com.yasminhosam.brandora.feature.orders.domain.model.OrderItem
import com.yasminhosam.brandora.feature.orders.domain.model.OrderRules
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import com.yasminhosam.brandora.feature.orders.presentation.orders.OrderStatusChip
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun OrderDetailScreen(
    state: OrderDetailUiState,
    onEvent: (OrderDetailEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BrandoraTopBar(
            title = stringResource(R.string.orders_detail_title),
            onBack = onBackClick,
            showDivider = true,
            actions = {
                if (state.isRefreshingOrder) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(BrandoraSpacing.space6)
                            .padding(end = BrandoraSpacing.space1),
                        strokeWidth = 2.dp,
                    )
                }
                state.order?.status?.let { OrderStatusChip(it) }
            },
        )

        when {
            state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.order == null -> BrandoraErrorState(
                title = stringResource(state.errorRes ?: R.string.error_unknown),
                onRetry = { onEvent(OrderDetailEvent.RetryClicked) },
                modifier = Modifier.fillMaxSize(),
            )
            else -> OrderDetailContent(state, onEvent)
        }
    }

    val order = state.order
    if (state.showPriceChangeDialog && order != null) {
        PriceChangeDialog(order, state.isApproving, onEvent)
    }
    if (state.showRejectDialog) {
        RejectDialog(state, onEvent)
    }
    if (state.showCompleteDialog && order != null) {
        CompleteDialog(order, state.isCompleting, onEvent)
    }
    if (state.showCancelDialog) {
        CancelDialog(state, onEvent)
    }
}

@Composable
private fun OrderDetailContent(
    state: OrderDetailUiState,
    onEvent: (OrderDetailEvent) -> Unit
) {
    val order = state.order ?: return
    val locale = LocalConfiguration.current.locales[0]
    val zone = ZoneId.systemDefault()
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale)
    }
    val createdText = order.createdAt?.atZone(zone)?.format(dateFormatter)
    val completedText = order.completedAt?.atZone(zone)?.format(dateFormatter)
    val cancelledText = order.cancelledAt?.atZone(zone)?.format(dateFormatter)

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(BrandoraSpacing.phoneGutter),
            verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4)
        ) {
            item { CustomerCard(order, createdText) }
            if (order.requiresReview) {
                item {
                    BrandoraBanner(
                        message = stringResource(R.string.orders_review_banner),
                        tone = BrandoraTheme.semantic.warning,
                    )
                }
            }
            state.notificationRes?.let { res ->
                item {
                    BrandoraBanner(
                        message = stringResource(res),
                        tone = if (state.notificationIsWarning) {
                            BrandoraTheme.semantic.warning
                        } else {
                            BrandoraTheme.semantic.info
                        },
                    )
                }
            }
            state.actionErrorRes?.let { res ->
                item { BrandoraErrorBanner(message = stringResource(res)) }
            }
            item {
                BrandoraSectionHeader(
                    title = stringResource(R.string.orders_items),
                    modifier = Modifier.padding(top = BrandoraSpacing.space2),
                )
            }
            items(order.items.distinctBy { it.id }, key = { it.id }) { item ->
                OrderItemCard(
                    item = item,
                    currency = order.currency,
                    stockWarning = state.lineStockWarnings[item.id],
                    onEditClick = { onEvent(OrderDetailEvent.EditClicked) }
                )
            }
            order.notes?.let { notes ->
                item { NotesCard(notes) }
            }
            if (order.status == OrderStatus.COMPLETED && completedText != null) {
                item {
                    OrderTimestampCard(
                        timestamp = stringResource(R.string.orders_completed_at, completedText)
                    )
                }
            }
            if (order.status == OrderStatus.CANCELLED) {
                if (cancelledText != null || order.cancelReason != null) {
                    item {
                        CancellationCard(
                            cancelledText = cancelledText,
                            reason = order.cancelReason
                        )
                    }
                }
            }
            item { TotalsCard(order) }
        }

        if (order.status == OrderStatus.PENDING_APPROVAL || order.status == OrderStatus.IN_PROGRESS) {
            ActionBar(order, state, onEvent)
        }
    }
}

@Composable
private fun CustomerCard(order: Order, createdText: String?) {
    val scheme = MaterialTheme.colorScheme
    BrandoraCard {
        Text(
            stringResource(R.string.orders_customer),
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant
        )
        Spacer(Modifier.height(BrandoraSpacing.space1))
        Text(
            order.customer.title.ifBlank { stringResource(R.string.inbox_unknown_customer) },
            style = MaterialTheme.typography.titleMedium,
        )
        if (order.customer.name != null && order.customer.displayPhone.isNotBlank()) {
            Text(
                order.customer.displayPhone,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
        if (createdText != null) {
            Spacer(Modifier.height(BrandoraSpacing.space2))
            Text(
                stringResource(R.string.orders_created, createdText),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OrderItemCard(
    item: OrderItem,
    currency: String,
    stockWarning: Int? = null,
    onEditClick: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val unitPrice = stringResource(R.string.orders_amount_format, item.unitPrice, currency)
    BrandoraCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    item.productName,
                    style = MaterialTheme.typography.titleSmall,
                )
                if (item.selectedOptions.isNotEmpty()) {
                    Text(
                        item.selectedOptions.optionsText(),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(BrandoraSpacing.space1))
                Text(
                    stringResource(R.string.orders_quantity_amount, item.quantity, unitPrice),
                    style = BrandoraTheme.type.meta,
                    color = scheme.onSurfaceVariant,
                )
                if (stockWarning != null) {
                    val warningColor = BrandoraTheme.semantic.warning.content
                    Spacer(Modifier.height(BrandoraSpacing.space2))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(warningColor.copy(alpha = 0.14f))
                            .then(
                                if (onEditClick != null) Modifier.clickable(onClick = onEditClick)
                                else Modifier
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = warningColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.order_item_low_stock, stockWarning),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = warningColor
                        )
                    }
                }
                if (item.isCustomPrice) {
                    Text(
                        stringResource(R.string.orders_custom_price),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandoraTheme.semantic.warning.content,
                    )
                    item.catalogUnitPrice?.takeIf { it.isNotBlank() }?.let { catalog ->
                        Text(
                            stringResource(
                                R.string.orders_catalog_price,
                                stringResource(
                                    R.string.orders_amount_format,
                                    catalog,
                                    currency
                                )
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                }
            }
            Spacer(Modifier.width(BrandoraSpacing.space4))
            BrandoraMoney(
                amount = item.lineTotal,
                currency = currency,
                style = BrandoraTheme.type.moneyM,
            )
        }
    }
}

@Composable
private fun NotesCard(notes: String) {
    val scheme = MaterialTheme.colorScheme
    BrandoraCard {
        Text(
            stringResource(R.string.orders_notes),
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurfaceVariant
        )
        Spacer(Modifier.height(BrandoraSpacing.space1))
        Text(notes, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun OrderTimestampCard(timestamp: String) {
    BrandoraCard {
        Text(
            timestamp,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CancellationCard(cancelledText: String?, reason: String?) {
    val scheme = MaterialTheme.colorScheme
    BrandoraCard {
        if (cancelledText != null) {
            Text(
                stringResource(R.string.orders_cancelled_at, cancelledText),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        }
        if (reason != null) {
            Spacer(Modifier.height(BrandoraSpacing.space1))
            Text(
                stringResource(R.string.orders_cancel_reason_label, reason),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun TotalsCard(order: Order) {
    val scheme = MaterialTheme.colorScheme
    BrandoraCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.orders_subtotal),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            BrandoraMoney(
                amount = order.subtotal,
                currency = order.currency,
                style = BrandoraTheme.type.moneyS,
            )
        }
        HorizontalDivider(
            color = scheme.outlineVariant,
            modifier = Modifier.padding(vertical = BrandoraSpacing.space3)
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.orders_total),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            BrandoraMoney(
                amount = order.total,
                currency = order.currency,
                style = BrandoraTheme.type.moneyM,
            )
        }
    }
}

@Composable
private fun ActionBar(
    order: Order,
    state: OrderDetailUiState,
    onEvent: (OrderDetailEvent) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = BrandoraSpacing.phoneGutter,
                vertical = BrandoraSpacing.space4,
            )
    ) {
        when (order.status) {
            OrderStatus.PENDING_APPROVAL -> {
                BrandoraButton(
                    text = stringResource(
                        if (state.isRejecting) R.string.orders_rejecting else R.string.orders_reject
                    ),
                    onClick = { onEvent(OrderDetailEvent.RejectClicked) },
                    variant = BrandoraButtonVariant.Outlined,
                    enabled = !state.isBusy,
                    loading = state.isRejecting,
                    modifier = Modifier.weight(1f),
                )
                BrandoraButton(
                    text = stringResource(R.string.orders_edit),
                    onClick = { onEvent(OrderDetailEvent.EditClicked) },
                    variant = BrandoraButtonVariant.Outlined,
                    enabled = !state.isBusy,
                    modifier = Modifier.weight(1f),
                )
                BrandoraButton(
                    text = stringResource(
                        if (state.isApproving) R.string.orders_approving else R.string.orders_approve
                    ),
                    onClick = { onEvent(OrderDetailEvent.ApproveClicked) },
                    enabled = !state.isBusy,
                    loading = state.isApproving,
                    modifier = Modifier.weight(1f),
                )
            }
            OrderStatus.IN_PROGRESS -> {
                BrandoraButton(
                    text = stringResource(
                        if (state.isCancelling) R.string.orders_cancelling
                        else R.string.orders_cancel_order
                    ),
                    onClick = { onEvent(OrderDetailEvent.CancelClicked) },
                    variant = BrandoraButtonVariant.Outlined,
                    enabled = !state.isBusy,
                    loading = state.isCancelling,
                    modifier = Modifier.weight(1f),
                )
                BrandoraButton(
                    text = stringResource(
                        if (state.isCompleting) R.string.orders_completing
                        else R.string.orders_complete
                    ),
                    onClick = { onEvent(OrderDetailEvent.CompleteClicked) },
                    enabled = !state.isBusy,
                    loading = state.isCompleting,
                    modifier = Modifier.weight(1f),
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun PriceChangeDialog(
    order: Order,
    isApproving: Boolean,
    onEvent: (OrderDetailEvent) -> Unit
) {
    BrandoraDialog(
        title = stringResource(R.string.orders_price_changed_title),
        onDismissRequest = {
            if (!isApproving) onEvent(OrderDetailEvent.PriceChangeDismissed)
        },
        text = {
            Column {
                Text(stringResource(R.string.orders_price_changed_body))
                Spacer(Modifier.height(BrandoraSpacing.space4))
                BrandoraMoney(
                    amount = order.total,
                    currency = order.currency,
                    style = BrandoraTheme.type.moneyM,
                )
            }
        },
        confirmButton = {
            BrandoraTextButton(
                text = stringResource(R.string.orders_price_changed_confirm),
                onClick = { onEvent(OrderDetailEvent.PriceChangeConfirmed) },
                enabled = !isApproving,
            )
        },
        dismissButton = {
            BrandoraTextButton(
                text = stringResource(R.string.orders_cancel),
                onClick = { onEvent(OrderDetailEvent.PriceChangeDismissed) },
                enabled = !isApproving,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
private fun RejectDialog(state: OrderDetailUiState, onEvent: (OrderDetailEvent) -> Unit) {
    BrandoraDialog(
        title = stringResource(R.string.orders_reject_title),
        onDismissRequest = {
            if (!state.isRejecting) onEvent(OrderDetailEvent.RejectDismissed)
        },
        text = {
            BrandoraTextField(
                value = state.rejectReason,
                onValueChange = { onEvent(OrderDetailEvent.RejectReasonChanged(it)) },
                label = stringResource(R.string.orders_reject_reason),
                placeholder = stringResource(R.string.orders_reject_reason_hint),
                supportingText = stringResource(
                    R.string.orders_reject_counter,
                    state.rejectReason.length,
                    OrderRules.MAX_REJECT_REASON
                ),
                enabled = !state.isRejecting,
                singleLine = false,
                minLines = 2,
                maxLines = 4,
            )
        },
        confirmButton = {
            BrandoraTextButton(
                text = stringResource(
                    if (state.isRejecting) R.string.orders_rejecting else R.string.orders_reject
                ),
                onClick = { onEvent(OrderDetailEvent.RejectConfirmed) },
                enabled = !state.isRejecting,
                destructive = true,
            )
        },
        dismissButton = {
            BrandoraTextButton(
                text = stringResource(R.string.orders_cancel),
                onClick = { onEvent(OrderDetailEvent.RejectDismissed) },
                enabled = !state.isRejecting,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
private fun CompleteDialog(
    order: Order,
    isCompleting: Boolean,
    onEvent: (OrderDetailEvent) -> Unit
) {
    BrandoraDialog(
        title = stringResource(R.string.orders_complete_title),
        onDismissRequest = {
            if (!isCompleting) onEvent(OrderDetailEvent.CompleteDismissed)
        },
        text = {
            Column {
                Text(stringResource(R.string.orders_complete_body))
                Spacer(Modifier.height(BrandoraSpacing.space4))
                BrandoraMoney(
                    amount = order.total,
                    currency = order.currency,
                    style = BrandoraTheme.type.moneyM,
                )
            }
        },
        confirmButton = {
            BrandoraTextButton(
                text = stringResource(
                    if (isCompleting) R.string.orders_completing
                    else R.string.orders_complete_confirm
                ),
                onClick = { onEvent(OrderDetailEvent.CompleteConfirmed) },
                enabled = !isCompleting,
            )
        },
        dismissButton = {
            BrandoraTextButton(
                text = stringResource(R.string.orders_not_now),
                onClick = { onEvent(OrderDetailEvent.CompleteDismissed) },
                enabled = !isCompleting,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
private fun CancelDialog(state: OrderDetailUiState, onEvent: (OrderDetailEvent) -> Unit) {
    BrandoraDialog(
        title = stringResource(R.string.orders_cancel_title),
        onDismissRequest = {
            if (!state.isCancelling) onEvent(OrderDetailEvent.CancelDismissed)
        },
        text = {
            Column {
                Text(stringResource(R.string.orders_cancel_body))
                Spacer(Modifier.height(BrandoraSpacing.space4))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Checkbox(
                        checked = state.cancelConfirmed,
                        onCheckedChange = {
                            onEvent(OrderDetailEvent.CancelConfirmedChanged(it))
                        },
                        enabled = !state.isCancelling,
                    )
                    Spacer(Modifier.width(BrandoraSpacing.space3))
                    Text(
                        stringResource(R.string.orders_cancel_confirm_checkbox),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(BrandoraSpacing.space4))
                BrandoraTextField(
                    value = state.cancelReason,
                    onValueChange = { onEvent(OrderDetailEvent.CancelReasonChanged(it)) },
                    label = stringResource(R.string.orders_cancel_reason),
                    placeholder = stringResource(R.string.orders_cancel_reason_hint),
                    maxLength = OrderRules.MAX_CANCEL_REASON,
                    enabled = !state.isCancelling,
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                )
            }
        },
        confirmButton = {
            BrandoraTextButton(
                text = stringResource(
                    if (state.isCancelling) R.string.orders_cancelling
                    else R.string.orders_cancel_confirm
                ),
                onClick = { onEvent(OrderDetailEvent.CancelOrderConfirmed) },
                enabled = state.cancelConfirmed && !state.isCancelling,
                destructive = true,
            )
        },
        dismissButton = {
            BrandoraTextButton(
                text = stringResource(R.string.orders_keep_order),
                onClick = { onEvent(OrderDetailEvent.CancelDismissed) },
                enabled = !state.isCancelling,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

private fun Map<String, String>.optionsText(): String =
    entries.joinToString(" · ") { (key, value) ->
        if (key.isBlank()) value else "$key: $value"
    }

@Preview(name = "Order detail", showBackground = true)
@Composable
private fun OrderDetailScreenPreview() {
    BrandoraTheme {
        OrderDetailScreen(
            state = OrderDetailUiState(
                order = previewOrder(),
                isLoading = false
            ),
            onEvent = {},
            onBackClick = {}
        )
    }
}

private fun previewOrder() = Order(
    id = "o1",
    businessId = "b1",
    conversationId = "c1",
    sourceMessageId = "m1",
    status = OrderStatus.PENDING_APPROVAL,
    currency = "EGP",
    subtotal = "500.00",
    total = "500.00",
    notes = "Please deliver after 6 pm.",
    requiresReview = true,
    reviewReason = "LOW_STOCK",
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
            quantity = 2,
            lineTotal = "500.00",
            isCustomPrice = true,
            catalogUnitPrice = "275.00"
        )
    )
)
