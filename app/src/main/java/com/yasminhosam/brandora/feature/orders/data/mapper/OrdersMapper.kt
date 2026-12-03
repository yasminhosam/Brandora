package com.yasminhosam.brandora.feature.orders.data.mapper

import com.yasminhosam.brandora.feature.inbox.domain.model.PagedList
import com.yasminhosam.brandora.feature.orders.data.remote.CreateOrderItemDto
import com.yasminhosam.brandora.feature.orders.data.remote.OrderCustomerDto
import com.yasminhosam.brandora.feature.orders.data.remote.OrderDto
import com.yasminhosam.brandora.feature.orders.data.remote.OrderItemDto
import com.yasminhosam.brandora.feature.orders.data.remote.OrdersPageDto
import com.yasminhosam.brandora.feature.orders.domain.model.CustomerNotification
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import com.yasminhosam.brandora.feature.orders.domain.model.OrderCustomer
import com.yasminhosam.brandora.feature.orders.domain.model.OrderDecision
import com.yasminhosam.brandora.feature.orders.domain.model.OrderItem
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineDraft
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import java.time.Instant
import java.time.format.DateTimeParseException

/** ISO-8601 UTC. A bad or missing value becomes null, never a crash. */
internal fun String?.toInstantOrNull(): Instant? =
    if (isNullOrBlank()) null else try {
        Instant.parse(this)
    } catch (_: DateTimeParseException) {
        null
    }

internal fun OrderCustomerDto.toDomain() = OrderCustomer(id = id, phone = phone, name = name)

internal fun OrderItemDto.toDomain() = OrderItem(
    id = id,
    productId = productId,
    variantId = variantId,
    productName = productName,
    selectedOptions = selectedOptions,
    unitPrice = unitPrice,
    quantity = quantity,
    lineTotal = lineTotal,
    isCustomPrice = isCustomPrice,
    catalogUnitPrice = catalogUnitPrice?.takeIf { it.isNotBlank() }
)

internal fun OrderDto.toDomain() = Order(
    id = id,
    businessId = businessId,
    conversationId = conversationId,
    sourceMessageId = sourceMessageId,
    status = OrderStatus.from(status),
    currency = currency,
    subtotal = subtotal,
    total = total,
    notes = notes?.takeIf { it.isNotBlank() },
    requiresReview = requiresReview,
    reviewReason = reviewReason?.takeIf { it.isNotBlank() },
    approvedAt = approvedAt.toInstantOrNull(),
    cancelledAt = cancelledAt.toInstantOrNull(),
    cancelReason = cancelReason?.takeIf { it.isNotBlank() },
    createdAt = createdAt.toInstantOrNull(),
    updatedAt = updatedAt.toInstantOrNull(),
    customer = (customer ?: OrderCustomerDto(id = "")).toDomain(),
    items = items.map { it.toDomain() },
    version = version,
    completedAt = completedAt.toInstantOrNull(),
    completedByUserId = completedByUserId?.takeIf { it.isNotBlank() },
    cancelledByUserId = cancelledByUserId?.takeIf { it.isNotBlank() }
)

internal fun OrdersPageDto.toDomain() = PagedList(
    items = items.map { it.toDomain() },
    totalCount = pagination.totalCount,
    nextOffset = if (pagination.hasMore) pagination.nextOffset else null
)

internal fun OrderDto.toDecision() = OrderDecision(
    order = toDomain(),
    customerNotification = CustomerNotification.from(customerNotification)
)

internal fun OrderLineDraft.toRequest() = CreateOrderItemDto(
    productId = productId,
    variantId = variantId,
    quantity = quantity,
    customUnitPrice = customUnitPrice?.takeIf { it.isNotBlank() }
)
