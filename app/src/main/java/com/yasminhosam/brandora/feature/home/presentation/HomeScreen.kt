package com.yasminhosam.brandora.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraAvatar
import com.yasminhosam.brandora.core.ui.components.BrandoraBrandHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraHeaderAction
import com.yasminhosam.brandora.core.ui.components.BrandoraLedgerRow
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraStatusBadge
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.inbox.domain.model.Conversation
import com.yasminhosam.brandora.feature.inbox.domain.model.ConversationStatus
import com.yasminhosam.brandora.feature.inbox.domain.model.Customer
import com.yasminhosam.brandora.feature.inbox.presentation.asText
import com.yasminhosam.brandora.feature.inbox.presentation.displayText
import com.yasminhosam.brandora.feature.inbox.presentation.displayTitle
import com.yasminhosam.brandora.feature.inbox.presentation.util.ChatTimeFormatter
import com.yasminhosam.brandora.feature.orders.domain.model.Order
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Home answers "what needs attention today?".
 *
 * It shows only work that is waiting: pending orders (up to three, with low-stock flags) and
 * the latest open chat. Everything else lives in a tab or in Dashboard.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onEvent: (HomeEvent) -> Unit,
    onOrderClick: (String) -> Unit,
    onOrdersClick: () -> Unit,
    onChatsClick: () -> Unit,
    onImportClick: () -> Unit,
    onWorkingHoursClick: () -> Unit,
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { onEvent(HomeEvent.ScreenResumed) }

    val locale = LocalConfiguration.current.locales[0]
    val zone = ZoneId.systemDefault()
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }
    val now = remember { Instant.now() }
    val hour = remember { LocalTime.now().hour }

    val greeting = stringResource(
        when {
            hour < 12 -> R.string.home_greeting_morning
            hour < 17 -> R.string.home_greeting_afternoon
            else -> R.string.home_greeting_evening
        }
    )
    val supporting = when {
        state.pendingOrderCount > 0 ->
            stringResource(R.string.home_pending_summary, state.pendingOrderCount)
        (state.openChatCount ?: 0) > 0 ->
            stringResource(R.string.home_open_chats_summary, state.openChatCount ?: 0)
        state.isLoading -> null
        else -> stringResource(R.string.home_all_clear)
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onEvent(HomeEvent.Refresh) },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                BrandoraBrandHeader(
                    title = greeting,
                    eyebrow = "BRANDORA",
                    supporting = supporting,
                    gradient = true,
                    actions = {
                        BrandoraHeaderAction(
                            icon = Icons.Filled.Person,
                            contentDescription = stringResource(R.string.home_action_profile),
                            onClick = onProfileClick
                        )
                    }
                )
            }

            item {
                Column(
                    Modifier.padding(horizontal = BrandoraSpacing.phoneGutter)
                ) {
                    state.errorRes?.let { errorRes ->
                        Spacer(Modifier.height(BrandoraSpacing.space4))
                        BrandoraErrorBanner(
                            message = stringResource(errorRes),
                            onRetry = { onEvent(HomeEvent.RetryClicked) }
                        )
                    }

                    BrandoraSectionHeader(
                        title = stringResource(R.string.home_needs_attention),
                        action = {
                            when {
                                state.pendingOrderCount > 0 -> BrandoraTextButton(
                                    text = stringResource(R.string.home_view_orders),
                                    onClick = onOrdersClick
                                )
                                (state.openChatCount ?: 0) > 0 -> BrandoraTextButton(
                                    text = stringResource(R.string.home_view_chats),
                                    onClick = onChatsClick
                                )
                            }
                        }
                    )
                }
            }

            when {
                state.isLoading -> item { BrandoraLoadingList(rows = 3) }

                state.isEmpty -> item {
                    BrandoraEmptyState(
                        title = stringResource(R.string.home_all_clear),
                        body = stringResource(R.string.home_all_clear_body),
                        icon = Icons.Filled.CheckCircle
                    )
                }

                else -> {
                    items(state.pendingOrders, key = { "order-${it.id}" }) { order ->
                        HomeOrderRow(
                            order = order,
                            dateText = order.createdAt?.atZone(zone)?.format(dateFormatter),
                            onClick = { onOrderClick(order.id) }
                        )
                    }
                    state.latestConversation?.let { conversation ->
                        item(key = "chat-${conversation.id}") {
                            HomeChatRow(
                                conversation = conversation,
                                timeText = conversation.lastMessageAt?.let {
                                    ChatTimeFormatter
                                        .inboxLabel(it, now, zone, locale)
                                        .asText()
                                },
                                onClick = onChatsClick
                            )
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = BrandoraSpacing.phoneGutter)) {
                    BrandoraSectionHeader(title = stringResource(R.string.home_quick_actions))
                    Row(horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4)) {
                        QuickAction(
                            icon = Icons.Filled.Email,
                            label = stringResource(R.string.home_action_chats),
                            onClick = onChatsClick,
                            modifier = Modifier.weight(1f)
                        )
                        QuickAction(
                            icon = Icons.Filled.Add,
                            label = stringResource(R.string.home_card_import),
                            onClick = onImportClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(BrandoraSpacing.space4))
                    QuickAction(
                        icon = Icons.Filled.DateRange,
                        label = stringResource(R.string.home_card_working_hours),
                        onClick = onWorkingHoursClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(BrandoraSpacing.space7))
                }
            }
        }
    }
}

@Composable
private fun HomeOrderRow(
    order: Order,
    dateText: String?,
    onClick: () -> Unit
) {
    val title = order.customer.title.ifBlank {
        stringResource(R.string.inbox_unknown_customer)
    }
    val items = stringResource(R.string.orders_item_count, order.itemsCount)
    val subtitle = if (dateText != null) "$items · $dateText" else items

    BrandoraLedgerRow(
        title = title,
        subtitle = subtitle,
        leading = {
            BrandoraAvatar(order.customer.name ?: order.customer.phone)
        },
        badge = {
            if (order.isLowStock) {
                BrandoraStatusBadge(
                    text = stringResource(R.string.orders_low_stock),
                    tone = BrandoraTheme.semantic.warning
                )
            } else {
                BrandoraStatusBadge(
                    text = stringResource(R.string.orders_status_pending_approval),
                    tone = BrandoraTheme.semantic.pending,
                    leadingDot = true
                )
            }
        },
        trailing = {
            BrandoraMoney(amount = order.total, currency = order.currency)
        },
        onClick = onClick,
        dividerStartInset = BrandoraSpacing.dividerInset
    )
}

@Composable
private fun HomeChatRow(
    conversation: Conversation,
    timeText: String?,
    onClick: () -> Unit
) {
    val title = conversation.customer.displayTitle()
    val preview = conversation.lastMessage?.displayText()
        ?: stringResource(R.string.inbox_no_messages)
    val badge: (@Composable () -> Unit)? = when {
        conversation.wantsToBuy -> {
            {
                BrandoraStatusBadge(
                    text = stringResource(R.string.inbox_wants_to_buy),
                    tone = BrandoraTheme.semantic.info
                )
            }
        }
        conversation.needsOwnerReply -> {
            {
                BrandoraStatusBadge(
                    text = stringResource(R.string.inbox_needs_reply),
                    tone = BrandoraTheme.semantic.warning
                )
            }
        }
        else -> null
    }

    BrandoraLedgerRow(
        title = title,
        subtitle = preview,
        meta = timeText,
        leading = {
            BrandoraAvatar(conversation.customer.name ?: conversation.customer.phone)
        },
        badge = badge,
        onClick = onClick,
        showDivider = false,
        dividerStartInset = BrandoraSpacing.dividerInset
    )
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BrandoraCard(
        onClick = onClick,
        modifier = modifier.height(112.dp),
        contentPadding = PaddingValues(BrandoraSpacing.space5)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(BrandoraSpacing.space3))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(name = "Home · attention", showBackground = true, heightDp = 900)
@Composable
private fun HomeScreenPreview() {
    BrandoraTheme {
        HomeScreen(
            state = HomeUiState(
                isLoading = false,
                openChatCount = 2,
                latestConversation = Conversation(
                    id = "c1",
                    customer = Customer(id = "u1", phone = "201000000001", name = "Mona"),
                    status = ConversationStatus.OPEN,
                    aiEnabled = false,
                    handoffReason = "OWNER_TOOK_OVER",
                    lastMessageAt = Instant.parse("2026-11-29T10:05:00Z"),
                    lastMessage = null,
                    purchaseMessageId = "m1"
                )
            ),
            onEvent = {},
            onOrderClick = {},
            onOrdersClick = {},
            onChatsClick = {},
            onImportClick = {},
            onWorkingHoursClick = {}
        )
    }
}

@Preview(name = "Home · all clear", showBackground = true, heightDp = 900)
@Composable
private fun HomeScreenClearPreview() {
    BrandoraTheme {
        HomeScreen(
            state = HomeUiState(isLoading = false, openChatCount = 0),
            onEvent = {},
            onOrderClick = {},
            onOrdersClick = {},
            onChatsClick = {},
            onImportClick = {},
            onWorkingHoursClick = {}
        )
    }
}
