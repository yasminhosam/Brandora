@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.yasminhosam.brandora.feature.products.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraButtonVariant
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraDialog
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraIconAction
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.components.BrandoraQuantity
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraStatusBadge
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraShapes
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.core.ui.theme.StatusStyle
import com.yasminhosam.brandora.feature.products.domain.ProductRules
import com.yasminhosam.brandora.feature.products.domain.model.PageInfo
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.Variant

/**
 * Product detail: top bar, then identity/sale state/price, Details, Images and Variants
 * sections. Inventory and the two editors are separate destinations.
 */
@Composable
internal fun ProductDetailScreen(
    state: ProductsState,
    productId: String,
    event: (ProductsEvent) -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddVariant: () -> Unit,
    onEditVariant: (Variant) -> Unit,
    onInventory: (Variant) -> Unit,
    onUpload: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val product = state.selected?.takeIf { it.id == productId }
    var selectedImage by rememberSaveable(productId) { mutableIntStateOf(0) }
    var confirmMessage by
        remember(productId) { mutableIntStateOf(R.string.pm_confirm_delete) }
    var pendingAction by remember(productId) { mutableStateOf<(() -> Unit)?>(null) }

    BackHandler(enabled = state.busy) {}

    Column(
        Modifier.fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        BrandoraTopBar(
            title = product?.name ?: stringResource(R.string.pm_title),
            onBack = { if (!state.busy) onBack() },
            showDivider = true,
            actions = {
                if (state.busy) {
                    Box(
                        Modifier.size(BrandoraSpacing.touchTarget),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(BrandoraSpacing.space6),
                            strokeWidth = 2.dp,
                        )
                    }
                } else {
                    BrandoraIconAction(
                        icon = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.pm_refresh),
                        onClick = { event(ProductsEvent.Refresh) },
                        enabled = state.businessId != null,
                    )
                }
            },
        )
        when {
            state.businessId == null ->
                BrandoraEmptyState(
                    title = stringResource(R.string.pm_business_required),
                    modifier = Modifier.fillMaxSize(),
                )
            product == null && state.error != null && !state.busy ->
                BrandoraErrorState(
                    title = stringResource(ProductsErrorMapper.messageRes(state.error)),
                    onRetry = { event(ProductsEvent.Retry) },
                    onBack = onBack,
                    modifier = Modifier.fillMaxSize(),
                )
            product == null ->
                BrandoraLoadingList(
                    rows = 4,
                    showLeading = false,
                    modifier = Modifier.fillMaxSize().padding(top = BrandoraSpacing.space4),
                )
            else -> ProductDetailContent(
                state = state,
                product = product,
                selectedImage = selectedImage,
                onSelectImage = { selectedImage = it },
                event = event,
                onEdit = onEdit,
                onAddVariant = onAddVariant,
                onEditVariant = onEditVariant,
                onInventory = onInventory,
                onUpload = onUpload,
                onConfirm = { message, action ->
                    confirmMessage = message
                    pendingAction = action
                },
            )
        }
    }

    val action = pendingAction
    if (action != null) {
        BrandoraDialog(
            title = stringResource(R.string.pm_confirm_title),
            onDismissRequest = { pendingAction = null },
            text = { Text(stringResource(confirmMessage)) },
            confirmButton = {
                BrandoraTextButton(
                    text = stringResource(confirmLabel(confirmMessage)),
                    onClick = {
                        pendingAction = null
                        action()
                    },
                    enabled = !state.busy,
                    destructive = confirmMessage == R.string.pm_confirm_delete,
                )
            },
            dismissButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_cancel),
                    onClick = { pendingAction = null },
                )
            },
        )
    }
}

@Composable
private fun ProductDetailContent(
    state: ProductsState,
    product: Product,
    selectedImage: Int,
    onSelectImage: (Int) -> Unit,
    event: (ProductsEvent) -> Unit,
    onEdit: () -> Unit,
    onAddVariant: () -> Unit,
    onEditVariant: (Variant) -> Unit,
    onInventory: (Variant) -> Unit,
    onUpload: () -> Unit,
    onConfirm: (Int, () -> Unit) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val images = product.images.distinctBy { it.id }
    val imageIndex = selectedImage.coerceIn(0, (images.size - 1).coerceAtLeast(0))
    val currentImage = images.getOrNull(imageIndex)

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = BrandoraSpacing.phoneGutter,
                end = BrandoraSpacing.phoneGutter,
                top = BrandoraSpacing.space5,
                bottom = BrandoraSpacing.space7,
            ),
        verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4),
    ) {
        ProductError(
            state = state,
            onRetry = { event(ProductsEvent.Retry) },
            modifier = Modifier.fillMaxWidth(),
        )

        BrandoraCard {
            Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProductStatusBadge(product)
                    val price = product.basePrice
                    if (price != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                stringResource(R.string.pm_base_price_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                            BrandoraMoney(amount = price, style = BrandoraTheme.type.moneyM)
                        }
                    } else {
                        Text(
                            stringResource(R.string.pm_unpriced),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
                    verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                ) {
                    BrandoraButton(
                        text = stringResource(R.string.pm_edit),
                        onClick = onEdit,
                        variant = BrandoraButtonVariant.Secondary,
                        enabled = !state.busy,
                    )
                    // Lifecycle action only: delete is gone; deactivate/reactivate asks first.
                    BrandoraTextButton(
                        text = stringResource(
                            if (product.isActive) R.string.pm_deactivate
                            else R.string.pm_activate,
                        ),
                        onClick = {
                            onConfirm(
                                if (product.isActive) R.string.pm_confirm_deactivate
                                else R.string.pm_confirm_reactivate,
                            ) { event(ProductsEvent.Active(!product.isActive)) }
                        },
                        enabled = !state.busy,
                        destructive = product.isActive,
                    )
                }
            }
        }

        if (product.description != null || product.externalKey != null) {
            BrandoraSectionHeader(title = stringResource(R.string.pm_details))
            BrandoraCard {
                Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                    product.description?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurface,
                        )
                    }
                    product.externalKey?.let {
                        Text(
                            stringResource(R.string.pm_external_value, it),
                            style = BrandoraTheme.type.meta,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        BrandoraSectionHeader(title = stringResource(R.string.pm_images))
        Text(
            stringResource(R.string.pm_images_hint),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
        if (images.isEmpty()) {
            Text(
                stringResource(R.string.pm_no_images),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        }
        if (images.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                itemsIndexed(images, key = { _, image -> image.id }) { index, image ->
                    Box {
                        AsyncImage(
                            model = image.secureUrl,
                            contentDescription = product.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(96.dp)
                                .clip(BrandoraShapes.md)
                                .background(scheme.surfaceContainerLow)
                                .then(
                                    if (index == imageIndex) {
                                        Modifier.border(2.dp, scheme.primary, BrandoraShapes.md)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onSelectImage(index) },
                        )
                        if (image.isMain) {
                            BrandoraStatusBadge(
                                text = stringResource(R.string.pm_main),
                                tone = StatusStyle(
                                    content = scheme.primary,
                                    container = scheme.primaryContainer,
                                ),
                                modifier = Modifier.align(Alignment.TopStart)
                                    .padding(BrandoraSpacing.space2),
                            )
                        }
                    }
                }
            }
        }
        if (currentImage != null) {
            // Every image action stays available, moved onto the selected thumbnail.
            Row(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!currentImage.isMain) {
                    BrandoraIconAction(
                        icon = Icons.Filled.Star,
                        contentDescription = stringResource(R.string.pm_make_main),
                        onClick = { event(ProductsEvent.Main(currentImage.id)) },
                        enabled = !state.busy,
                    )
                }
                BrandoraIconAction(
                    icon = Icons.Filled.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.pm_up),
                    onClick = { event(ProductsEvent.Move(imageIndex, imageIndex - 1)) },
                    enabled = !state.busy && imageIndex > 0,
                )
                BrandoraIconAction(
                    icon = Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.pm_down),
                    onClick = { event(ProductsEvent.Move(imageIndex, imageIndex + 1)) },
                    enabled = !state.busy && imageIndex < images.lastIndex,
                )
                BrandoraIconAction(
                    icon = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.pm_delete),
                    onClick = {
                        onConfirm(R.string.pm_confirm_delete) {
                            event(ProductsEvent.DeleteImage(currentImage.id))
                        }
                    },
                    enabled = !state.busy,
                )
            }
        }
        state.pendingImageIds.forEach { id ->
            BrandoraTextButton(
                text = stringResource(R.string.pm_retry_cleanup),
                onClick = { event(ProductsEvent.DeleteImage(id)) },
                enabled = !state.busy,
            )
        }
        BrandoraButton(
            text = stringResource(R.string.pm_add_images, ProductRules.MAX_IMAGES - images.size),
            onClick = onUpload,
            enabled = !state.busy && images.size < ProductRules.MAX_IMAGES,
        )

        BrandoraSectionHeader(title = stringResource(R.string.pm_variants))
        product.options.forEach { (name, values) ->
            Text(
                name + ": " + values.joinToString(" / "),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        }
        if (product.options.isNotEmpty() || product.variants.isEmpty()) {
            BrandoraButton(
                text = stringResource(R.string.pm_add_variant),
                onClick = onAddVariant,
                enabled = !state.busy && product.isActive,
            )
        }
        product.variants.forEach { variant ->
            VariantCard(
                variant = variant,
                busy = state.busy,
                productActive = product.isActive,
                onEdit = { onEditVariant(variant) },
                onInventory = { onInventory(variant) },
                onToggleActive = {
                    event(ProductsEvent.VariantActive(variant.id, !variant.isActive))
                },
            )
        }
        if (product.variantsPagination.hasMore) {
            BrandoraTextButton(
                text = stringResource(R.string.pm_more_variants),
                onClick = { event(ProductsEvent.MoreVariants) },
                enabled = !state.busy,
            )
        }
    }
}

@Composable
private fun VariantCard(
    variant: Variant,
    busy: Boolean,
    productActive: Boolean,
    onEdit: () -> Unit,
    onInventory: () -> Unit,
    onToggleActive: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    BrandoraCard {
        Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (variant.optionValues.isEmpty()) {
                        stringResource(R.string.pm_default_variant)
                    } else {
                        variant.optionValues.entries.joinToString(" / ") {
                            it.key + ": " + it.value
                        }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                VariantStatusBadge(variant)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space5),
                verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
            ) {
                variant.sku?.let {
                    Text(
                        stringResource(R.string.pm_sku_value, it),
                        style = BrandoraTheme.type.meta,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.pm_effective_price_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    val price = variant.effectivePrice
                    if (price != null) {
                        BrandoraMoney(amount = price, style = BrandoraTheme.type.moneyM)
                    } else {
                        Text(
                            stringResource(R.string.pm_unpriced),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
                if (variant.trackInventory) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.pm_available_quantity),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        BrandoraQuantity(
                            value = variant.stockQuantity ?: 0,
                            style = BrandoraTheme.type.moneyM,
                            color = stockColor(variant),
                        )
                    }
                } else {
                    Text(
                        stringResource(R.string.pm_untracked),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
                verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space1),
            ) {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_edit),
                    onClick = onEdit,
                    enabled = !busy,
                )
                // Quantity and movement history live on the variant inventory destination.
                BrandoraTextButton(
                    text = stringResource(R.string.pm_inventory),
                    onClick = onInventory,
                    enabled = !busy,
                )
                // State-only toggle; reactivation needs an active product.
                BrandoraTextButton(
                    text = stringResource(
                        if (variant.isActive) R.string.pm_deactivate
                        else R.string.pm_activate,
                    ),
                    onClick = onToggleActive,
                    enabled = !busy && (variant.isActive || productActive),
                    destructive = variant.isActive,
                )
            }
        }
    }
}

@Preview(name = "Product detail", showBackground = true)
@Composable
private fun ProductDetailPreview() {
    BrandoraTheme {
        ProductDetailScreen(
            state = ProductsState(
                businessId = "b",
                selected = Product(
                    "p1",
                    "b",
                    "Medjool Dates",
                    categoryId = "c1",
                    basePrice = "25.00",
                    isSellable = true,
                    options = mapOf("Size" to listOf("500g", "1kg")),
                    variants = listOf(
                        Variant(
                            "v1",
                            "p1",
                            "b",
                            sku = "D-500",
                            unitPrice = "25.00",
                            optionValues = mapOf("Size" to "500g"),
                            trackInventory = true,
                            stockQuantity = 12,
                        ),
                        Variant(
                            "v2",
                            "p1",
                            "b",
                            optionValues = mapOf("Size" to "1kg"),
                            isActive = false,
                        ),
                    ),
                    variantsPagination = PageInfo(
                        totalCount = 21,
                        hasMore = true,
                        nextOffset = 20,
                    ),
                ),
            ),
            productId = "p1",
            event = {},
            onBack = {},
            onEdit = {},
            onAddVariant = {},
            onEditVariant = {},
            onInventory = {},
            onUpload = {},
        )
    }
}
