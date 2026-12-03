package com.yasminhosam.brandora.feature.inbox.presentation.chat

import com.yasminhosam.brandora.core.base.UiEffect
import com.yasminhosam.brandora.core.base.UiEvent
import com.yasminhosam.brandora.core.base.UiState
import com.yasminhosam.brandora.feature.inbox.domain.model.ChatMessage
import com.yasminhosam.brandora.feature.inbox.domain.model.ChatRules
import com.yasminhosam.brandora.feature.inbox.domain.model.Conversation
import java.time.Instant

sealed interface ChatEvent : UiEvent {
    data object RetryClicked : ChatEvent
    data object RefreshRequested : ChatEvent
    data object LoadOlderClicked : ChatEvent
    data object HeaderClicked : ChatEvent
    data object SheetDismissed : ChatEvent
    data object OpenWhatsAppClicked : ChatEvent
    /** Returning to the chat refreshes its header so an order created meanwhile clears the badge. */
    data object ScreenResumed : ChatEvent
    data object MakeOrderClicked : ChatEvent
    /** Composer text changed; the draft lives in state so rotation and sends keep it. */
    data class ReplyChanged(val text: String) : ChatEvent
    data object SendClicked : ChatEvent
    /** Re-sends a message that came back FAILED. The backend never resends the same row. */
    data class RetrySendClicked(val content: String) : ChatEvent
    data class AiToggled(val enabled: Boolean) : ChatEvent
}

data class ChatUiState(
    val conversation: Conversation? = null,
    /** NEWEST FIRST, exactly as the backend sends them (the list uses reverseLayout). */
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingOlder: Boolean = false,
    val nextOffset: Int? = null,
    val errorRes: Int? = null,
    val loadOlderErrorRes: Int? = null,
    val showCustomerSheet: Boolean = false,
    /** From the customer record, fetched when the sheet opens; null while unknown. */
    val customerSince: Instant? = null,
    val draft: String = "",
    val isSending: Boolean = false,
    /** Why the last reply was not accepted (24-hour window, network...). Cleared on typing. */
    val sendErrorRes: Int? = null,
    val isTogglingAi: Boolean = false,
    val aiErrorRes: Int? = null,
    /** True while "Make order" re-reads the conversation before opening the form. */
    val isOpeningOrder: Boolean = false,
    val makeOrderErrorRes: Int? = null
) : UiState {
    val hasOlder: Boolean get() = nextOffset != null
    val isEmpty: Boolean get() = !isLoading && errorRes == null && messages.isEmpty()
    val draftTooLong: Boolean get() = ChatRules.exceedsLimit(draft)
    val canSend: Boolean get() = !isSending && ChatRules.isSendable(draft)
}

sealed interface ChatEffect : UiEffect {
    /** Escape hatch to the customer's own WhatsApp chat (same thread, owner's personal app). */
    data class OpenWhatsApp(val phone: String) : ChatEffect
    /** Opens the order form seeded with the message that expressed the purchase intent. */
    data class OpenOrderForm(
        val messageId: String,
        val conversationId: String
    ) : ChatEffect
}
