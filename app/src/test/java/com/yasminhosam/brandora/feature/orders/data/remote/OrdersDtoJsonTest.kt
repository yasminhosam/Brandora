package com.yasminhosam.brandora.feature.orders.data.remote

import com.yasminhosam.brandora.core.model.PatchField
import com.yasminhosam.brandora.feature.orders.domain.model.OrderLineUpdate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrdersDtoJsonTest {

    // Same settings as NetworkModule.provideJson(): nulls and defaults are omitted.
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Test
    fun `approve always sends the expected version`() {
        val sent = json.parseToJsonElement(
            json.encodeToString(
                ApproveOrderRequestDto(expectedVersion = 7, acceptCurrentPrices = null)
            )
        ).jsonObject

        assertEquals(setOf("expectedVersion"), sent.keys)
        assertEquals(7, sent["expectedVersion"]?.jsonPrimitive?.int)
    }

    @Test
    fun `approve with current prices sends the version and the flag`() {
        val sent = json.parseToJsonElement(
            json.encodeToString(
                ApproveOrderRequestDto(expectedVersion = 7, acceptCurrentPrices = true)
            )
        ).jsonObject

        assertEquals(setOf("expectedVersion", "acceptCurrentPrices"), sent.keys)
        assertEquals(7, sent["expectedVersion"]?.jsonPrimitive?.int)
        assertEquals(true, sent["acceptCurrentPrices"]?.jsonPrimitive?.boolean)
    }

    @Test
    fun `empty reject body serializes as {}`() {
        val sent = json.parseToJsonElement(
            json.encodeToString(RejectOrderRequestDto(reason = null))
        ).jsonObject

        assertTrue(sent.isEmpty())
    }

    @Test
    fun `reject reason is sent when present`() {
        val sent = json.parseToJsonElement(
            json.encodeToString(RejectOrderRequestDto(reason = "Customer changed mind"))
        ).jsonObject

        assertEquals(setOf("reason"), sent.keys)
        assertEquals("Customer changed mind", sent["reason"]?.jsonPrimitive?.content)
    }

    @Test
    fun `create order omits null notes and null custom price`() {
        val sent = json.parseToJsonElement(
            json.encodeToString(
                CreateOrderRequestDto(
                    sourceMessageId = "m1",
                    items = listOf(CreateOrderItemDto("p1", "v1", 2)),
                    notes = null
                )
            )
        ).jsonObject

        assertEquals(setOf("sourceMessageId", "items"), sent.keys)
        val item = sent["items"]?.jsonArray?.single()?.jsonObject
        assertEquals(setOf("productId", "variantId", "quantity"), item?.keys)
        assertEquals("p1", item?.get("productId")?.jsonPrimitive?.content)
        assertEquals("v1", item?.get("variantId")?.jsonPrimitive?.content)
        assertEquals(2, item?.get("quantity")?.jsonPrimitive?.int)
    }

    @Test
    fun `create order sends a custom price as a decimal string`() {
        val sent = json.parseToJsonElement(
            json.encodeToString(
                CreateOrderRequestDto(
                    sourceMessageId = "m1",
                    items = listOf(CreateOrderItemDto("p1", "v1", 1, "12.50")),
                    notes = "Leave at the door"
                )
            )
        ).jsonObject

        assertEquals(setOf("sourceMessageId", "items", "notes"), sent.keys)
        val item = sent["items"]?.jsonArray?.single()?.jsonObject
        assertEquals("12.50", item?.get("customUnitPrice")?.jsonPrimitive?.content)
    }

    @Test
    fun `update sends a complete list and an explicit null for a cleared price`() {
        val body = updateOrderJson(
            expectedVersion = 9,
            items = listOf(
                OrderLineUpdate("p1", "v1", 2, PatchField.Set("10.00")),
                OrderLineUpdate("p2", "v2", 1, PatchField.Clear),
                OrderLineUpdate("p3", "v3", 3, PatchField.Unchanged)
            )
        )

        assertEquals(9, body["expectedVersion"]?.jsonPrimitive?.int)
        val items = body["items"]?.jsonArray.orEmpty()
        assertEquals(3, items.size)
        assertEquals("10.00", items[0].jsonObject["customUnitPrice"]?.jsonPrimitive?.content)
        assertTrue(items[1].jsonObject.containsKey("customUnitPrice"))
        assertEquals(JsonNull, items[1].jsonObject["customUnitPrice"])
        assertFalse(items[2].jsonObject.containsKey("customUnitPrice"))
    }

    @Test
    fun `cancel always sends literal true and omits a blank reason`() {
        val sent = json.parseToJsonElement(
            json.encodeToString(CancelOrderRequestDto(confirmRestock = true, reason = null))
        ).jsonObject

        assertEquals(setOf("confirmRestock"), sent.keys)
        assertEquals(true, sent["confirmRestock"]?.jsonPrimitive?.boolean)
    }
}
