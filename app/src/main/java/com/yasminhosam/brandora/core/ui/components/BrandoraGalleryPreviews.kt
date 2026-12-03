package com.yasminhosam.brandora.core.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme

private val galleryDestinations = listOf(
    BrandoraDestination("home", "Home", Icons.Filled.Home),
    BrandoraDestination("orders", "Orders", Icons.AutoMirrored.Filled.List),
    BrandoraDestination("products", "Products", Icons.Filled.ShoppingCart),
    BrandoraDestination("dashboard", "Dashboard", Icons.Filled.Settings),
)

@Composable
private fun GalleryContent() {
    val semantic = BrandoraTheme.semantic
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        BrandoraBrandHeader(
            title = "Good morning, Yasmin",
            eyebrow = "BRANDORA",
            supporting = "3 orders need attention today.",
            gradient = true,
            actions = {
                BrandoraHeaderAction(
                    icon = Icons.Filled.Notifications,
                    contentDescription = "Notifications",
                    onClick = {},
                    badge = true,
                )
            },
        )

        Column(Modifier.padding(horizontal = BrandoraSpacing.phoneGutter)) {
            BrandoraSectionHeader(
                title = "Needs attention",
                eyebrow = "TODAY",
                action = { BrandoraTextButton(text = "See all", onClick = {}) },
            )

            BrandoraCard(contentPadding = PaddingValues(0.dp)) {
                BrandoraLedgerRow(
                    title = "Order #1042",
                    subtitle = "Nour Textiles · 3 items",
                    meta = "Placed 12 min ago",
                    leading = { BrandoraAvatar("Nour Textiles") },
                    badge = {
                        BrandoraStatusBadge(
                            text = "Pending",
                            tone = semantic.pending,
                            leadingDot = true,
                        )
                    },
                    trailing = { BrandoraMoney(amount = "1,250.00", currency = "EGP") },
                    onClick = {},
                )
                BrandoraLedgerRow(
                    title = "Cotton shirt",
                    subtitle = "SKU CT-100 · 4 left",
                    leading = { BrandoraAvatar("Cotton") },
                    badge = {
                        BrandoraStatusBadge(text = "Low stock", tone = semantic.warning)
                    },
                    trailing = { BrandoraQuantity(value = 4) },
                    onClick = {},
                    showDivider = false,
                )
            }

            BrandoraSectionHeader(title = "Search and filter")
            BrandoraSearchField(
                value = "",
                onValueChange = {},
                placeholder = "Search loaded orders",
                onClear = {},
            )
            Spacer(Modifier.height(BrandoraSpacing.space3))
            Row(horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2)) {
                BrandoraChip(label = "Pending", selected = true, onClick = {})
                BrandoraChip(label = "Approved", selected = false, onClick = {})
                BrandoraChip(label = "Cancelled", selected = false, onClick = {})
            }

            BrandoraSectionHeader(title = "Fields")
            BrandoraTextField(
                value = "Nour Textiles",
                onValueChange = {},
                label = "Customer",
                supportingText = "Shown on the invoice",
            )
            Spacer(Modifier.height(BrandoraSpacing.space3))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Quantity",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                BrandoraStepper(value = 2, onDecrement = {}, onIncrement = {})
            }

            BrandoraSectionHeader(title = "Actions")
            BrandoraButton(text = "Create order", onClick = {}, leadingIcon = Icons.Filled.Add)
            Spacer(Modifier.height(BrandoraSpacing.space3))
            BrandoraButton(
                text = "Saving",
                onClick = {},
                variant = BrandoraButtonVariant.Secondary,
                loading = true,
            )
            Spacer(Modifier.height(BrandoraSpacing.space3))
            Row(horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                BrandoraButton(
                    text = "Cancel",
                    onClick = {},
                    variant = BrandoraButtonVariant.Outlined,
                    modifier = Modifier.weight(1f),
                )
                BrandoraButton(
                    text = "Delete",
                    onClick = {},
                    variant = BrandoraButtonVariant.Destructive,
                    modifier = Modifier.weight(1f),
                )
            }

            BrandoraSectionHeader(title = "Banner")
            BrandoraErrorBanner(
                message = "Could not load orders. Check your connection.",
                onRetry = {},
                onDismiss = {},
            )
            Spacer(Modifier.height(BrandoraSpacing.space3))
            BrandoraBanner(
                message = "This customer wants to buy.",
                tone = semantic.success,
                action = {
                    BrandoraTextButton(
                        text = "Make order",
                        onClick = {},
                        contentColor = semantic.success.content,
                    )
                },
            )

            BrandoraSectionHeader(title = "Loading")
            BrandoraLoadingList(rows = 3, showLeading = true)

            BrandoraSectionHeader(title = "Empty")
            BrandoraEmptyState(
                title = "No orders yet",
                body = "New orders will appear here as soon as customers place them.",
                icon = Icons.Filled.Search,
                primaryAction = { BrandoraButton(text = "Create order", onClick = {}) },
            )
        }

        Spacer(Modifier.height(BrandoraSpacing.space7))
        BrandoraBottomBar(
            destinations = galleryDestinations,
            currentRoute = "home",
            onSelect = {},
        )
    }
}

@Composable
private fun GalleryHeaders() {
    Column(Modifier.fillMaxWidth()) {
        BrandoraScreenHeader(
            title = "Orders",
            eyebrow = "WORK",
            supporting = "42 orders this month",
            onBack = {},
            actions = {
                BrandoraIconAction(
                    icon = Icons.Filled.MoreVert,
                    contentDescription = "More",
                    onClick = {},
                )
            },
        )
        BrandoraTopBar(
            title = "Order #1042",
            subtitle = "Nour Textiles",
            onBack = {},
            showDivider = true,
            actions = {
                BrandoraIconAction(
                    icon = Icons.Filled.MoreVert,
                    contentDescription = "More",
                    onClick = {},
                )
            },
        )
        BrandoraProcessHeader(
            step = 2,
            totalSteps = 4,
            title = "Review products",
            subtitle = "Check quantities and prices before importing.",
            onBack = {},
        )
        Spacer(Modifier.height(BrandoraSpacing.space5))
        Row(Modifier.height(480.dp)) {
            BrandoraNavRail(
                destinations = galleryDestinations,
                currentRoute = "orders",
                onSelect = {},
            )
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
            ) {}
        }
    }
}

@Composable
private fun GalleryScaffold(content: @Composable () -> Unit) {
    BrandoraTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

@Preview(name = "Gallery · Light", showBackground = true, heightDp = 1400)
@Composable
private fun GalleryLightPreview() {
    GalleryScaffold { GalleryContent() }
}

@Preview(
    name = "Gallery · Dark",
    showBackground = true,
    heightDp = 1400,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun GalleryDarkPreview() {
    GalleryScaffold { GalleryContent() }
}

@Preview(name = "Gallery · Large font", showBackground = true, heightDp = 1400, fontScale = 1.3f)
@Composable
private fun GalleryLargeFontPreview() {
    GalleryScaffold { GalleryContent() }
}

@Preview(name = "Headers · Light", showBackground = true, heightDp = 900)
@Composable
private fun HeadersLightPreview() {
    GalleryScaffold { GalleryHeaders() }
}

@Preview(
    name = "Headers · Dark",
    showBackground = true,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun HeadersDarkPreview() {
    GalleryScaffold { GalleryHeaders() }
}
