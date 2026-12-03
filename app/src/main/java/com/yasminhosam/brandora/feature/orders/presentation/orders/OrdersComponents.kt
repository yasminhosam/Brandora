package com.yasminhosam.brandora.feature.orders.presentation.orders

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraStatusBadge
import com.yasminhosam.brandora.core.ui.theme.StatusStyle
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus

/** Status pill used by both the list and the detail top bar. */
@Composable
fun OrderStatusChip(status: OrderStatus) {
    BrandoraStatusBadge(
        text = stringResource(status.labelRes()),
        tone = status.style(),
    )
}

@Composable
fun LowStockBadge() {
    BrandoraStatusBadge(
        text = stringResource(R.string.orders_low_stock),
        tone = BrandoraTheme.semantic.warning,
        leadingDot = true,
    )
}

@Composable
internal fun OrderStatus.style(): StatusStyle {
    val scheme = MaterialTheme.colorScheme
    val extended = BrandoraTheme.semantic
    return when (this) {
        OrderStatus.PENDING_APPROVAL -> extended.pending
        OrderStatus.IN_PROGRESS -> extended.inProgress
        OrderStatus.COMPLETED -> extended.approved
        OrderStatus.CANCELLED -> extended.cancelled
        OrderStatus.UNKNOWN -> StatusStyle(scheme.onSurfaceVariant, scheme.surfaceVariant)
    }
}

internal fun OrderStatus.labelRes(): Int = when (this) {
    OrderStatus.PENDING_APPROVAL -> R.string.orders_status_pending_approval
    OrderStatus.IN_PROGRESS -> R.string.orders_status_in_progress
    OrderStatus.COMPLETED -> R.string.orders_status_completed
    OrderStatus.CANCELLED -> R.string.orders_status_cancelled
    OrderStatus.UNKNOWN -> R.string.orders_status_unknown
}
