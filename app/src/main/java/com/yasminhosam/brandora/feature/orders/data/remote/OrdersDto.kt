package com.yasminhosam.brandora.feature.orders.data.remote

import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.core.network.dto.PaginationDto
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

@Serializable
internal data class OrderCustomerDto(
    val id: String,
    val phone: String = "",
    val name: String? = null,
)

@Serializable
internal data class OrderItemDto(
    val id: String,
    val productId: String = "",
    val variantId: String = "",
    val productName: String = "",
    val selectedOptions: Map<String, String> = emptyMap(),
    /** Money is a backend-formatted String with two decimals. */
    val unitPrice: String = "",
    val quantity: Int = 0,
    val lineTotal: String = "",
    val isCustomPrice: Boolean = false,
    val catalogUnitPrice: String? = null,
)

@Serializable
internal data class OrderDto(
    val id: String,
    val businessId: String = "",
    val conversationId: String = "",
    val sourceMessageId: String = "",
    val status: String? = null,
    val currency: String = "",
    val subtotal: String = "",
    val total: String = "",
    val notes: String? = null,
    val requiresReview: Boolean = false,
    val reviewReason: String? = null,
    val version: Int = 1,
    val approvedAt: String? = null,
    val completedAt: String? = null,
    val completedByUserId: String? = null,
    val cancelledAt: String? = null,
    val cancelledByUserId: String? = null,
    val cancelReason: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val customer: OrderCustomerDto? = null,
    val items: List<OrderItemDto> = emptyList(),
    /** Present on approve/reject/complete/cancel responses only (SENT | PENDING | FAILED). */
    val customerNotification: String? = null,
)

@Serializable
internal data class OrdersPageDto(
    val pagination: PaginationDto = PaginationDto(),
    val items: List<OrderDto> = emptyList(),
)

@Serializable
internal data class CreateOrderItemDto(
    val productId: String,
    val variantId: String,
    val quantity: Int,
    /** Null is omitted by the global Json (explicitNulls = false) and means catalog price. */
    val customUnitPrice: String? = null,
)

/** POST body: 1-50 lines, quantity 1-100, each variant at most once, notes max 500. */
@Serializable
internal data class CreateOrderRequestDto(
    val sourceMessageId: String,
    val items: List<CreateOrderItemDto>,
    val notes: String? = null,
)

/** PATCH body; the complete final list is sent with an explicit version. */
internal fun updateOrderJson(
    expectedVersion: Int,
    items: List<OrderLineUpdate>
): JsonObject = buildJsonObject {
    put("expectedVersion", expectedVersion)
    putJsonArray("items") {
        items.forEach { line ->
            addJsonObject {
                put("productId", line.productId)
                put("variantId", line.variantId)
                put("quantity", line.quantity)
                when (val price = line.customUnitPrice) {
                    PatchField.Unchanged -> Unit
                    PatchField.Clear -> put("customUnitPrice", JsonNull)
                    is PatchField.Set -> put("customUnitPrice", price.value)
                }
            }
        }
    }
}

/** ALWAYS carries the current order.version; only an explicit true accepts changed prices. */
@Serializable
internal data class ApproveOrderRequestDto(
    val expectedVersion: Int,
    val acceptCurrentPrices: Boolean? = null,
)

/** Empty body means no reason; [reason] is optional and max 500 characters. */
@Serializable
internal data class RejectOrderRequestDto(
    val reason: String? = null,
)

/** Cancel body: [confirmRestock] must be the literal JSON true, so it has no default to omit. */
@Serializable
internal data class CancelOrderRequestDto(
    val confirmRestock: Boolean,
    val reason: String? = null,
)
