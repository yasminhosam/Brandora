package com.yasminhosam.brandora.feature.inbox.presentation.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraAvatar
import com.yasminhosam.brandora.core.ui.components.BrandoraBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraBottomSheet
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraIconAction
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraShapes
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.inbox.domain.model.ChatMessage
import com.yasminhosam.brandora.feature.inbox.domain.model.Conversation
import com.yasminhosam.brandora.feature.inbox.domain.model.ConversationStatus
import com.yasminhosam.brandora.feature.inbox.domain.model.Customer
import com.yasminhosam.brandora.feature.inbox.domain.model.DeliveryStatus
import com.yasminhosam.brandora.feature.inbox.domain.model.MessageType
import com.yasminhosam.brandora.feature.inbox.domain.model.SenderType
import com.yasminhosam.brandora.feature.inbox.presentation.asText
import com.yasminhosam.brandora.feature.inbox.presentation.displayTitle
import com.yasminhosam.brandora.feature.inbox.presentation.util.ChatTimeFormatter
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ChatScreen(
    state: ChatUiState,
    onEvent: (ChatEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    // Returning from the order form/detail refreshes the header so the purchase badge clears.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onEvent(ChatEvent.ScreenResumed)
    }
    Column(
        // The root owns all insets so the header and composer stay clear of the bars.
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        val customer = state.conversation?.customer
        val headerAvatar: (@Composable () -> Unit)? = customer?.let { current ->
            { BrandoraAvatar(name = current.name, size = 40.dp) }
        }
        BrandoraTopBar(
            title = customer?.displayTitle() ?: stringResource(R.string.chat_customer_title),
            subtitle = customer?.let {
                if (it.name != null && it.phone.isNotBlank()) it.displayPhone else null
            },
            onBack = onBackClick,
            showDivider = true,
            leading = headerAvatar,
            actions = {
                if (state.conversation != null) {
                    BrandoraIconAction(
                        icon = Icons.Filled.Person,
                        contentDescription = stringResource(R.string.chat_customer_details),
                        onClick = { onEvent(ChatEvent.HeaderClicked) },
                    )
                }
            },
        )

        if (state.conversation?.needsOwnerReply == true) {
            BrandoraBanner(
                message = stringResource(R.string.chat_customer_handoff),
                tone = BrandoraTheme.semantic.warning,
                modifier = Modifier.padding(
                    start = BrandoraSpacing.phoneGutter,
                    end = BrandoraSpacing.phoneGutter,
                    top = BrandoraSpacing.space2,
                ),
            )
        }

        if (state.conversation?.wantsToBuy == true) {
            BrandoraBanner(
                message = stringResource(R.string.chat_wants_to_buy),
                tone = BrandoraTheme.semantic.success,
                modifier = Modifier.padding(
                    start = BrandoraSpacing.phoneGutter,
                    end = BrandoraSpacing.phoneGutter,
                    top = BrandoraSpacing.space2,
                ),
                action = {
                    BrandoraTextButton(
                        text = stringResource(
                            if (state.isOpeningOrder) R.string.chat_making_order
                            else R.string.chat_make_order
                        ),
                        onClick = { onEvent(ChatEvent.MakeOrderClicked) },
                        enabled = !state.isOpeningOrder,
                        contentColor = BrandoraTheme.semantic.success.content,
                    )
                },
            )
        }

        state.makeOrderErrorRes?.let { errorRes ->
            BrandoraBanner(
                message = stringResource(errorRes),
                tone = BrandoraTheme.semantic.danger,
                modifier = Modifier.padding(
                    start = BrandoraSpacing.phoneGutter,
                    end = BrandoraSpacing.phoneGutter,
                    top = BrandoraSpacing.space2,
                ),
            )
        }

        Box(Modifier.weight(1f)) {
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.errorRes != null -> BrandoraErrorState(
                    title = stringResource(state.errorRes),
                    onRetry = { onEvent(ChatEvent.RetryClicked) },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> MessageList(state, onEvent)
            }
        }

        HorizontalDivider(color = scheme.outlineVariant)
        Composer(state, onEvent)
    }

    if (state.showCustomerSheet && state.conversation != null) {
        CustomerSheet(state, onEvent)
    }
}

/**
 * The reply box. Send stays disabled while the draft is blank, over the code-point limit or a
 * send is in flight; failures are shown right above it so the text is never lost.
 */
@Composable
private fun Composer(state: ChatUiState, onEvent: (ChatEvent) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(scheme.surface)
            .padding(
                horizontal = BrandoraSpacing.space4,
                vertical = BrandoraSpacing.space3,
            )
    ) {
        if (state.draftTooLong) {
            Text(
                text = stringResource(R.string.chat_reply_too_long),
                style = MaterialTheme.typography.bodySmall,
                color = BrandoraTheme.semantic.danger.content,
                modifier = Modifier.padding(bottom = BrandoraSpacing.space2),
            )
        }
        state.sendErrorRes?.let { errorRes ->
            Text(
                text = stringResource(errorRes),
                style = MaterialTheme.typography.bodySmall,
                color = BrandoraTheme.semantic.danger.content,
                modifier = Modifier.padding(bottom = BrandoraSpacing.space2),
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(
                value = state.draft,
                onValueChange = { onEvent(ChatEvent.ReplyChanged(it)) },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.chat_reply_hint)) },
                maxLines = 4,
                isError = state.draftTooLong,
                shape = BrandoraShapes.xl,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
            Spacer(Modifier.size(BrandoraSpacing.space3))
            FilledIconButton(
                onClick = { onEvent(ChatEvent.SendClicked) },
                enabled = state.canSend,
                modifier = Modifier.size(BrandoraSpacing.space10),
            ) {
                if (state.isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(BrandoraSpacing.space5),
                        strokeWidth = 2.dp,
                        color = scheme.onPrimary,
                    )
                } else {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.chat_send),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MessageList(state: ChatUiState, onEvent: (ChatEvent) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val zone = ZoneId.systemDefault()
    val now = Instant.now()

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onEvent(ChatEvent.RefreshRequested) },
        modifier = Modifier.fillMaxSize()
    ) {
        if (state.isEmpty) {
            BrandoraEmptyState(
                title = stringResource(R.string.chat_empty),
                icon = Icons.Filled.Email,
                modifier = Modifier.fillMaxSize(),
            )
            return@PullToRefreshBox
        }
        // Messages are newest-first, so reverseLayout puts index 0 at the bottom.
        LazyColumn(
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = BrandoraSpacing.space4)
        ) {
            itemsIndexed(state.messages.distinctBy { it.id }, key = { _, m -> m.id }) { index, message ->
                MessageBubble(
                    message = message,
                    locale = locale,
                    zone = zone,
                    onRetry = { onEvent(ChatEvent.RetrySendClicked(it)) }
                )
                // With reverseLayout the next index renders ABOVE this one, so a separator
                // after the item sits above the oldest message of a day.
                val older = state.messages.getOrNull(index + 1)
                val at = message.createdAt
                val startsDay = at != null && (
                        (older?.createdAt != null && !ChatTimeFormatter.isSameDay(at, older.createdAt, zone)) ||
                                (older == null && !state.hasOlder)
                        )
                if (startsDay && at != null) {
                    DaySeparator(ChatTimeFormatter.daySeparator(at, now, zone, locale).asText())
                }
            }
            item {
                when {
                    state.isLoadingOlder -> Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(BrandoraSpacing.space4),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator(Modifier.size(BrandoraSpacing.space7)) }
                    state.loadOlderErrorRes != null -> Box(Modifier.fillMaxWidth(), Alignment.Center) {
                        BrandoraTextButton(
                            text = stringResource(state.loadOlderErrorRes),
                            onClick = { onEvent(ChatEvent.LoadOlderClicked) },
                        )
                    }
                    state.hasOlder -> Box(Modifier.fillMaxWidth(), Alignment.Center) {
                        BrandoraTextButton(
                            text = stringResource(R.string.chat_load_older),
                            onClick = { onEvent(ChatEvent.LoadOlderClicked) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DaySeparator(text: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = BrandoraSpacing.space3),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, BrandoraShapes.full)
                .padding(
                    horizontal = BrandoraSpacing.space4,
                    vertical = BrandoraSpacing.space1,
                )
        )
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    locale: java.util.Locale,
    zone: ZoneId,
    onRetry: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val fromCustomer = message.sender == SenderType.CUSTOMER || message.sender == SenderType.UNKNOWN
    val aiTone = BrandoraTheme.semantic.ai
    val container = when (message.sender) {
        SenderType.CUSTOMER, SenderType.UNKNOWN -> scheme.surface
        SenderType.OWNER -> scheme.primary
        SenderType.AI -> aiTone.container
    }
    val content = when (message.sender) {
        SenderType.CUSTOMER, SenderType.UNKNOWN -> scheme.onSurface
        SenderType.OWNER -> scheme.onPrimary
        SenderType.AI -> aiTone.content
    }
    val shape = if (fromCustomer) BrandoraShapes.bubbleIn else BrandoraShapes.bubbleOut
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromCustomer) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            color = container,
            contentColor = content,
            shape = shape,
            border = if (fromCustomer) BorderStroke(1.dp, scheme.outlineVariant) else null,
            shadowElevation = 0.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(
                Modifier.padding(
                    horizontal = BrandoraSpacing.space4,
                    vertical = BrandoraSpacing.space3,
                )
            ) {
                if (message.sender == SenderType.AI) {
                    Text(
                        stringResource(R.string.chat_sender_ai),
                        style = MaterialTheme.typography.labelSmall,
                        color = aiTone.content,
                    )
                    Spacer(Modifier.size(BrandoraSpacing.space1))
                }
                if (message.hasText) {
                    Text(
                        message.content.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = content
                    )
                } else {
                    Text(
                        stringResource(
                            if (message.type == MessageType.TEXT) R.string.message_kind_other
                            else R.string.chat_media_unavailable
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = content.copy(alpha = 0.8f)
                    )
                }
                Spacer(Modifier.size(BrandoraSpacing.space1))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    val failureColor =
                        if (fromCustomer) BrandoraTheme.semantic.danger.content else content
                    when {
                        message.status == DeliveryStatus.FAILED -> {
                            Text(
                                stringResource(R.string.chat_failed),
                                style = MaterialTheme.typography.labelSmall,
                                color = failureColor
                            )
                            // A retry is a new message: the backend never resends a FAILED row.
                            if (message.sender == SenderType.OWNER && message.hasText) {
                                BrandoraTextButton(
                                    text = stringResource(R.string.chat_retry),
                                    onClick = { onRetry(message.content.orEmpty()) },
                                    contentColor = failureColor,
                                )
                            }
                            Spacer(Modifier.size(BrandoraSpacing.space1))
                        }
                        message.status == DeliveryStatus.PENDING && !fromCustomer -> {
                            Text(
                                stringResource(R.string.chat_pending),
                                style = MaterialTheme.typography.labelSmall,
                                color = content.copy(alpha = 0.7f)
                            )
                            Spacer(Modifier.size(BrandoraSpacing.space1))
                        }
                    }
                    message.createdAt?.let {
                        Text(
                            ChatTimeFormatter.clockTime(it, zone, locale),
                            style = MaterialTheme.typography.labelSmall,
                            color = content.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerSheet(state: ChatUiState, onEvent: (ChatEvent) -> Unit) {
    val conversation = state.conversation ?: return
    val customer = conversation.customer
    val locale = LocalConfiguration.current.locales[0]
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }
    val since = state.customerSince?.atZone(ZoneId.systemDefault())?.format(dateFormatter)
    BrandoraBottomSheet(onDismissRequest = { onEvent(ChatEvent.SheetDismissed) }) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BrandoraSpacing.space7, vertical = BrandoraSpacing.space2)
        ) {
            BrandoraAvatar(name = customer.name, size = 72.dp)
            Spacer(Modifier.size(BrandoraSpacing.space4))
            Text(
                customer.displayTitle(),
                style = MaterialTheme.typography.titleLarge,
            )
            if (customer.phone.isNotBlank()) {
                Text(
                    "${stringResource(R.string.chat_customer_phone)}: ${customer.displayPhone}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (since != null) {
                Spacer(Modifier.size(BrandoraSpacing.space2))
                Text(
                    text = stringResource(R.string.customers_since, since),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.size(BrandoraSpacing.space5))
            // The AI switch is a real PATCH: turning it off hands the chat to the owner.
            BrandoraCard(contentPadding = PaddingValues(horizontal = BrandoraSpacing.space5, vertical = BrandoraSpacing.space4)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.chat_ai_toggle),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            stringResource(
                                if (conversation.aiEnabled) R.string.chat_customer_ai_on
                                else R.string.chat_customer_ai_off
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = conversation.aiEnabled,
                        onCheckedChange = { onEvent(ChatEvent.AiToggled(it)) },
                        enabled = !state.isTogglingAi
                    )
                }
            }
            state.aiErrorRes?.let { errorRes ->
                Text(
                    stringResource(errorRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandoraTheme.semantic.danger.content,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = BrandoraSpacing.space2)
                )
            }
            if (conversation.needsOwnerReply) {
                BrandoraBanner(
                    message = stringResource(R.string.chat_customer_handoff),
                    tone = BrandoraTheme.semantic.warning,
                    modifier = Modifier.padding(top = BrandoraSpacing.space3),
                )
            }
            Spacer(Modifier.size(BrandoraSpacing.space5))
            BrandoraButton(
                text = stringResource(R.string.chat_open_whatsapp),
                onClick = { onEvent(ChatEvent.OpenWhatsAppClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.size(BrandoraSpacing.space5))
        }
    }
}

@Preview(name = "Chat", showBackground = true)
@Composable
private fun ChatScreenPreview() {
    BrandoraTheme {
        ChatScreen(
            state = ChatUiState(
                conversation = Conversation(
                    id = "c1",
                    customer = Customer(id = "u1", phone = "201000000001", name = "Mona"),
                    status = ConversationStatus.OPEN,
                    aiEnabled = true,
                    handoffReason = null,
                    lastMessageAt = Instant.parse("2026-11-21T10:05:00Z"),
                    lastMessage = null,
                    purchaseMessageId = "m1",
                ),
                messages = listOf(
                    ChatMessage(
                        id = "m3",
                        sender = SenderType.OWNER,
                        content = "I can deliver it tomorrow.",
                        type = MessageType.TEXT,
                        status = DeliveryStatus.READ,
                        createdAt = Instant.parse("2026-11-21T10:07:00Z"),
                    ),
                    ChatMessage(
                        id = "m2",
                        sender = SenderType.AI,
                        content = "Yes — it is in stock. Would you like me to prepare an order?",
                        type = MessageType.TEXT,
                        status = DeliveryStatus.SENT,
                        createdAt = Instant.parse("2026-11-21T10:06:00Z"),
                    ),
                    ChatMessage(
                        id = "m1",
                        sender = SenderType.CUSTOMER,
                        content = "Is the leather bag available in black?",
                        type = MessageType.TEXT,
                        status = DeliveryStatus.RECEIVED,
                        createdAt = Instant.parse("2026-11-21T10:05:00Z"),
                    ),
                ),
                isLoading = false,
            ),
            onEvent = {},
            onBackClick = {},
        )
    }
}
