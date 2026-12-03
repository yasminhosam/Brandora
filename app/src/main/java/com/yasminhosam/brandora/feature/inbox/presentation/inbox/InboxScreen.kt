package com.yasminhosam.brandora.feature.inbox.presentation.inbox

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraAvatar
import com.yasminhosam.brandora.core.ui.components.BrandoraChip
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraLedgerRow
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraScreenHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraStatusBadge
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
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
import com.yasminhosam.brandora.feature.inbox.presentation.displayText
import com.yasminhosam.brandora.feature.inbox.presentation.displayTitle
import com.yasminhosam.brandora.feature.inbox.presentation.util.ChatTimeFormatter
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    state: InboxUiState,
    onEvent: (InboxEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    // Returning from Chat must show messages and counters written while the list was stopped.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onEvent(InboxEvent.ScreenResumed)
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BrandoraScreenHeader(
            title = stringResource(R.string.inbox_title),
            supporting = stringResource(R.string.inbox_subtitle),
            onBack = onBackClick,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BrandoraSpacing.phoneGutter)
                .padding(bottom = BrandoraSpacing.space3),
        ) {
            InboxFilter.entries.forEach { filter ->
                BrandoraChip(
                    label = stringResource(filter.labelRes()),
                    selected = state.filter == filter,
                    onClick = { onEvent(InboxEvent.FilterSelected(filter)) },
                )
            }
        }

        state.refreshErrorRes?.let { errorRes ->
            BrandoraErrorBanner(
                message = stringResource(errorRes),
                onRetry = { onEvent(InboxEvent.RefreshRequested) },
                modifier = Modifier.padding(
                    start = BrandoraSpacing.phoneGutter,
                    end = BrandoraSpacing.phoneGutter,
                    bottom = BrandoraSpacing.space3,
                ),
            )
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onEvent(InboxEvent.RefreshRequested) },
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                state.isLoading -> BrandoraLoadingList(rows = 6)
                state.errorRes != null -> BrandoraErrorState(
                    title = stringResource(state.errorRes),
                    onRetry = { onEvent(InboxEvent.RetryClicked) },
                    modifier = Modifier.fillMaxSize(),
                )
                state.isEmpty -> BrandoraEmptyState(
                    title = stringResource(R.string.inbox_empty_title),
                    body = stringResource(R.string.inbox_empty_body),
                    icon = Icons.Filled.Email,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> ConversationList(state, onEvent)
            }
        }
    }
}

@Composable
private fun ConversationList(state: InboxUiState, onEvent: (InboxEvent) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val now = Instant.now()
    val zone = ZoneId.systemDefault()

    LazyColumn(Modifier.fillMaxSize()) {
        items(state.conversations.distinctBy { it.id }, key = { it.id }) { conversation ->
            val timeText = conversation.lastMessageAt?.let {
                ChatTimeFormatter.inboxLabel(it, now, zone, locale).asText()
            }
            val wantsToBuy = conversation.wantsToBuy
            val needsOwnerReply = conversation.needsOwnerReply
            val badges: (@Composable () -> Unit)? =
                if (wantsToBuy || needsOwnerReply) {
                    {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (wantsToBuy) {
                                BrandoraStatusBadge(
                                    text = stringResource(R.string.inbox_wants_to_buy),
                                    tone = BrandoraTheme.semantic.success,
                                    leadingDot = true,
                                )
                            }
                            if (needsOwnerReply) {
                                BrandoraStatusBadge(
                                    text = stringResource(R.string.inbox_needs_reply),
                                    tone = BrandoraTheme.semantic.warning,
                                    leadingDot = true,
                                )
                            }
                        }
                    }
                } else {
                    null
                }

            BrandoraLedgerRow(
                title = conversation.customer.displayTitle(),
                subtitle = previewText(conversation),
                leading = {
                    BrandoraAvatar(
                        name = conversation.customer.name,
                        size = 44.dp,
                    )
                },
                trailing = {
                    if (timeText != null) {
                        Text(
                            text = timeText,
                            style = BrandoraTheme.type.meta,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                footer = badges,
                dividerStartInset = BrandoraSpacing.dividerInset,
                onClick = { onEvent(InboxEvent.ConversationClicked(conversation.id)) },
            )
        }
        item {
            when {
                state.isLoadingMore -> CenteredRow { CircularProgressIndicator(Modifier.size(24.dp)) }
                state.loadMoreErrorRes != null -> CenteredRow {
                    BrandoraTextButton(
                        text = stringResource(state.loadMoreErrorRes),
                        onClick = { onEvent(InboxEvent.LoadMoreClicked) },
                    )
                }
                state.hasMore -> CenteredRow {
                    BrandoraTextButton(
                        text = stringResource(R.string.inbox_load_more),
                        onClick = { onEvent(InboxEvent.LoadMoreClicked) },
                    )
                }
            }
        }
    }
}

@Composable
private fun previewText(conversation: Conversation): String {
    val last = conversation.lastMessage ?: return stringResource(R.string.inbox_no_messages)
    val text = last.displayText()
    return when (last.sender) {
        SenderType.OWNER -> stringResource(R.string.inbox_preview_you, text)
        SenderType.AI -> stringResource(R.string.inbox_preview_ai, text)
        SenderType.CUSTOMER, SenderType.UNKNOWN -> text
    }
}

private fun InboxFilter.labelRes(): Int = when (this) {
    InboxFilter.OPEN -> R.string.inbox_filter_open
    InboxFilter.CLOSED -> R.string.inbox_filter_closed
    InboxFilter.ALL -> R.string.inbox_filter_all
}

@Composable
private fun CenteredRow(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(BrandoraSpacing.space4),
        contentAlignment = Alignment.Center
    ) { content() }
}

@Preview(name = "Inbox", showBackground = true)
@Composable
private fun InboxScreenPreview() {
    BrandoraTheme {
        InboxScreen(
            state = InboxUiState(
                conversations = listOf(
                    previewConversation(
                        id = "c1",
                        name = "Mona",
                        aiEnabled = false,
                        handoffReason = "OWNER_TOOK_OVER",
                        wantsToBuy = true
                    ),
                    previewConversation(id = "c2", name = null)
                ),
                isLoading = false
            ),
            onEvent = {},
            onBackClick = {}
        )
    }
}

/** Layout-only sample for the preview: the real rows come from the conversations endpoint. */
private fun previewConversation(
    id: String,
    name: String?,
    aiEnabled: Boolean = true,
    handoffReason: String? = null,
    wantsToBuy: Boolean = false
) = Conversation(
    id = id,
    customer = Customer(id = "u-$id", phone = "20100000000${id.last()}", name = name),
    status = ConversationStatus.OPEN,
    aiEnabled = aiEnabled,
    handoffReason = handoffReason,
    lastMessageAt = Instant.parse("2026-11-21T10:05:00Z"),
    lastMessage = ChatMessage(
        id = "m-$id",
        sender = SenderType.CUSTOMER,
        content = "Is the leather bag available in black?",
        type = MessageType.TEXT,
        status = DeliveryStatus.RECEIVED,
        createdAt = Instant.parse("2026-11-21T10:05:00Z")
    ),
    purchaseMessageId = if (wantsToBuy) "m-$id" else null
)
