package com.yasminhosam.brandora.feature.inbox.data

import com.yasminhosam.brandora.feature.inbox.data.mapper.toDomain
import com.yasminhosam.brandora.feature.inbox.data.mapper.toInstantOrNull
import com.yasminhosam.brandora.feature.inbox.data.remote.ConversationDto
import com.yasminhosam.brandora.feature.inbox.data.remote.ConversationsResponseDto
import com.yasminhosam.brandora.feature.inbox.data.remote.MessagesResponseDto
import com.yasminhosam.brandora.feature.inbox.domain.model.ConversationStatus
import com.yasminhosam.brandora.feature.inbox.domain.model.DeliveryStatus
import com.yasminhosam.brandora.feature.inbox.domain.model.MessageType
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestionWarning
import com.yasminhosam.brandora.feature.inbox.domain.model.SenderType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InboxMapperTest {

    // Same settings as the app's NetworkModule.
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; explicitNulls = false }

    @Test
    fun conversationsList_parsesAndMaps() {
        val dto = json.decodeFromString<ConversationsResponseDto>(
            """
            {"pagination":{"limit":20,"offset":0,"totalCount":2,"hasMore":true,"nextOffset":20},
             "items":[{"id":"a","businessId":"b","customer":{"id":"c","phone":"201000000002","name":null},
               "status":"CLOSED","aiEnabled":false,"handoffReason":"CUSTOMER_REQUESTED_HUMAN",
               "lastMessageAt":"2026-11-08T15:42:45.616Z",
               "lastMessage":{"id":"m","senderType":"AI","messageType":"IMAGE","status":"SENT","content":null,
                 "aiMeta":{"x":1},"createdAt":"2026-11-08T15:42:45.616Z"}}]}
            """.trimIndent()
        ).toDomain()

        assertEquals(2, dto.totalCount)
        assertEquals(20, dto.nextOffset)
        val c = dto.items.single()
        assertEquals(ConversationStatus.CLOSED, c.status)
        assertTrue(c.needsOwnerReply)
        assertNull(c.customer.name)
        assertEquals("+201000000002", c.customer.title)
        assertEquals(SenderType.AI, c.lastMessage?.sender)
        assertEquals(MessageType.IMAGE, c.lastMessage?.type)
        assertFalse(c.lastMessage!!.hasText)
    }

    @Test
    fun unknownEnumValues_degradeInsteadOfCrashing() {
        val page = json.decodeFromString<MessagesResponseDto>(
            """{"pagination":{"hasMore":false},"items":[{"id":"m","senderType":"ROBOT","messageType":"STICKER","status":"WEIRD","content":"hi"}]}"""
        ).toDomain()
        val m = page.items.single()
        assertEquals(SenderType.UNKNOWN, m.sender)
        assertEquals(MessageType.OTHER, m.type)
        assertEquals(DeliveryStatus.UNKNOWN, m.status)
        assertNull(m.createdAt)
        assertNull(page.nextOffset)
    }

    @Test
    fun nextOffset_isNullWhenHasMoreIsFalse() {
        val page = json.decodeFromString<MessagesResponseDto>(
            """{"pagination":{"totalCount":1,"hasMore":false,"nextOffset":20},"items":[]}"""
        ).toDomain()
        assertNull(page.nextOffset)
    }

    @Test
    fun orderSuggestion_parsesNullableFieldsAndWarnings() {
        val conversation = json.decodeFromString<ConversationDto>(
            """
            {
              "id":"c1",
              "purchaseMessageId":"m1",
              "purchaseRevision":4,
              "orderSuggestion":{
                "sourceMessageId":"m1",
                "revision":4,
                "discountApproved":false,
                "discountRequest":"Can you do 10% off?",
                "currency":"EGP",
                "estimatedTotal":"450.00",
                "items":[{
                  "productId":"p1",
                  "variantId":"v1",
                  "productName":"Bag",
                  "selectedOptions":{"Color":"Black"},
                  "quantity":2,
                  "catalogUnitPrice":"250.00",
                  "trackInventory":true,
                  "stockQuantity":1,
                  "available":true,
                  "warnings":["LOW_STOCK","FUTURE_WARNING"]
                },{
                  "productId":"p2",
                  "variantId":"v2",
                  "quantity":1,
                  "available":false,
                  "warnings":["ITEM_UNAVAILABLE"]
                }]
              }
            }
            """.trimIndent()
        ).toDomain()

        assertEquals(4, conversation.purchaseRevision)
        val suggestion = conversation.orderSuggestion!!
        assertEquals("m1", suggestion.sourceMessageId)
        assertEquals("Can you do 10% off?", suggestion.discountRequest)
        assertEquals("EGP", suggestion.currency)
        assertEquals("450.00", suggestion.estimatedTotal)
        assertEquals(2, suggestion.items.size)
        val first = suggestion.items.first()
        assertEquals("250.00", first.catalogUnitPrice)
        assertEquals(1, first.stockQuantity)
        assertTrue(first.available)
        assertEquals(
            listOf(OrderSuggestionWarning.LOW_STOCK, OrderSuggestionWarning.UNKNOWN),
            first.warnings
        )
        assertFalse(suggestion.items[1].available)
    }

    @Test
    fun badTimestamp_becomesNull() {
        assertNull("not-a-date".toInstantOrNull())
        assertNull((null as String?).toInstantOrNull())
    }
}
