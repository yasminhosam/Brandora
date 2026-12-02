package com.yasminhosam.brandora.feature.orders.domain.model

import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.CustomerNotificationValues
import com.yasminhosam.brandora.core.network.OrderReviewReasonValues
import com.yasminhosam.brandora.core.network.OrderStatusValues
import java.time.Instant

/** Order lifecycle. A new backend status degrades to [UNKNOWN] instead of crashing. */
enum class OrderStatus {
    PENDING_APPROVAL, IN_PROGRESS, COMPLETED, CANCELLED, UNKNOWN;

    companion object {
        fun from(raw: String?): OrderStatus = when (raw) {
            OrderStatusValues.PENDING_APPROVAL -> PENDING_APPROVAL
            OrderStatusValues.IN_PROGRESS -> IN_PROGRESS
            OrderStatusValues.COMPLETED -> COMPLETED
            OrderStatusValues.CANCELLED -> CANCELLED
            else -> UNKNOWN
        }
    }
}

/** Whether the backend could tell the customer about an approve/reject decision. */
enum class CustomerNotification {
    SENT, PENDING, FAILED, UNKNOWN;

    companion object {
        fun from(raw: String?): CustomerNotification = when (raw) {
            CustomerNotificationValues.SENT -> SENT
            CustomerNotificationValues.PENDING -> PENDING
            CustomerNotificationValues.FAILED -> FAILED
            else -> UNKNOWN
        }
    }
}

/** The WhatsApp customer an order belongs to. [name] is often null; fall back to the phone. */
data class OrderCustomer(
    val id: String,
    val phone: String,
    val name: String?
) {
    val displayPhone: String get() = if (phone.isBlank()) "" else "+$phone"

    /** Name when known, otherwise the phone. Blank only when both are missing. */
    val title: String get() = name?.trim().takeUnless { it.isNullOrEmpty() } ?: displayPhone
}

/** One order line. Money stays a backend-formatted String ("125.50"). */
data class OrderItem(
    val id: String,
    val productId: String,
    val variantId: String,
    val productName: String,
    val selectedOptions: Map<String, String>,
    val unitPrice: String,
    val quantity: Int,
    val lineTotal: String,
    /** True when [unitPrice] is an owner override instead of the catalog price. */
    val isCustomPrice: Boolean = false,
    /** The catalog price at read time; kept for the struck-through comparison. */
    val catalogUnitPrice: String? = null
)

data class Order(
    val id: String,
    val businessId: String,
    val conversationId: String,
    val sourceMessageId: String,
    val status: OrderStatus,
    val currency: String,
    val subtotal: String,
    val total: String,
    val notes: String?,
    val requiresReview: Boolean,
    val reviewReason: String?,
    val approvedAt: Instant?,
    val cancelledAt: Instant?,
    val cancelReason: String?,
    val createdAt: Instant?,
    val updatedAt: Instant?,
    val customer: OrderCustomer,
    val items: List<OrderItem>,
    /** Optimistic-concurrency version; every edit/approve sends the current value. */
    val version: Int = 1,
    val completedAt: Instant? = null,
    val completedByUserId: String? = null,
    val cancelledByUserId: String? = null
) {
    /** Only a pending order can be approved, rejected or edited. */
    val canApprove: Boolean get() = status == OrderStatus.PENDING_APPROVAL
    val canReject: Boolean get() = status == OrderStatus.PENDING_APPROVAL
    val canEdit: Boolean get() = status == OrderStatus.PENDING_APPROVAL
    val canComplete: Boolean get() = status == OrderStatus.IN_PROGRESS
    val canCancel: Boolean get() = status == OrderStatus.IN_PROGRESS

    /** Total quantity across all lines, shown in the list row. */
    val itemsCount: Int get() = items.sumOf { it.quantity }

    /** The backend flagged the order for review because a variant is low on stock. */
    val isLowStock: Boolean
        get() = requiresReview && reviewReason == OrderReviewReasonValues.LOW_STOCK
}

/** One line of a create-order request. */
data class OrderLineDraft(
    val productId: String,
    val variantId: String,
    val quantity: Int,
    /** Null means the catalog price; a String is an owner override. */
    val customUnitPrice: String? = null
)

/**
 * One line of a PATCH body. The complete final list is sent; [customUnitPrice] is tri-state so
 * omitting an unchanged override and clearing one explicitly are different operations.
 */
data class OrderLineUpdate(
    val productId: String,
    val variantId: String,
    val quantity: Int,
    val customUnitPrice: PatchField<String> = PatchField.Unchanged
)

/** Approve/reject/complete/cancel answer: the refreshed order plus how the notification went. */
data class OrderDecision(
    val order: Order,
    val customerNotification: CustomerNotification
)
