package com.yasminhosam.brandora.feature.orders.data

import com.yasminhosam.brandora.feature.orders.data.mapper.toDomain
import com.yasminhosam.brandora.feature.orders.data.remote.OrderDto
import com.yasminhosam.brandora.feature.orders.domain.model.OrderStatus
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OrdersMapperTest {

    // Same settings as NetworkModule.provideJson().
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Test
    fun `unknown and missing statuses fall back to UNKNOWN`() {
        val unknown = json.decodeFromString<OrderDto>(
            """{"id":"o1","status":"FUTURE_STATUS"}"""
        ).toDomain()
        assertEquals(OrderStatus.UNKNOWN, unknown.status)

        val missing = json.decodeFromString<OrderDto>(
            """{"id":"o2"}"""
        ).toDomain()
        assertEquals(OrderStatus.UNKNOWN, missing.status)

        val pending = json.decodeFromString<OrderDto>(
            """{"id":"o3","status":"PENDING_APPROVAL"}"""
        ).toDomain()
        assertEquals(OrderStatus.PENDING_APPROVAL, pending.status)
    }

    @Test
    fun `nullable customer name falls back to the phone`() {
        val order = json.decodeFromString<OrderDto>(
            """
            {"id":"o1","customer":{"id":"c1","phone":"201000000002","name":null}}
            """.trimIndent()
        ).toDomain()

        assertNull(order.customer.name)
        assertEquals("+201000000002", order.customer.displayPhone)
        assertEquals("+201000000002", order.customer.title)
    }

    @Test
    fun `money remains the backend formatted string`() {
        val order = json.decodeFromString<OrderDto>(
            """
            {
              "id":"o1",
              "currency":"EGP",
              "subtotal":"125.50",
              "total":"250.00",
              "items":[{
                "id":"i1",
                "productId":"p1",
                "variantId":"v1",
                "productName":"Bag",
                "unitPrice":"12.50",
                "quantity":2,
                "lineTotal":"25.00"
              }]
            }
            """.trimIndent()
        ).toDomain()

        assertEquals("EGP", order.currency)
        assertEquals("125.50", order.subtotal)
        assertEquals("250.00", order.total)
        val item = order.items.single()
        assertEquals("12.50", item.unitPrice)
        assertEquals("25.00", item.lineTotal)
        assertEquals(2, item.quantity)
    }

    @Test
    fun `new order fields parse and old responses keep safe defaults`() {
        val old = json.decodeFromString<OrderDto>(
            """{"id":"o1","status":"PENDING_APPROVAL"}"""
        ).toDomain()
        assertEquals(1, old.version)
        assertNull(old.completedAt)
        assertNull(old.cancelledByUserId)

        val order = json.decodeFromString<OrderDto>(
            """
            {
              "id":"o1",
              "status":"COMPLETED",
              "version":7,
              "completedAt":"2026-12-01T10:00:00Z",
              "completedByUserId":"u1",
              "items":[{
                "id":"i1",
                "unitPrice":"90.00",
                "quantity":1,
                "lineTotal":"90.00",
                "isCustomPrice":true,
                "catalogUnitPrice":"100.00"
              }]
            }
            """.trimIndent()
        ).toDomain()

        assertEquals(7, order.version)
        assertEquals("2026-12-01T10:00:00Z", order.completedAt.toString())
        assertEquals("u1", order.completedByUserId)
        val item = order.items.single()
        assertEquals(true, item.isCustomPrice)
        assertEquals("100.00", item.catalogUnitPrice)
        assertEquals("90.00", item.unitPrice)
    }
}
