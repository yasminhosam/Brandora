package com.yasminhosam.brandora.feature.products.presentation

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraIconAction
import com.yasminhosam.brandora.core.ui.components.BrandoraLedgerRow
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraQuantity
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.StockMovement
import com.yasminhosam.brandora.feature.products.domain.model.Variant
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.FormatStyle

/**
 * Movement timestamps are ISO-8601 from the API; show them as a medium date-time in the
 * device's locale so merchants read a clock time instead of a UTC string. Anything the
 * parser does not recognise is left exactly as the server sent it.
 */
@Composable
private fun MovementTime(iso: String): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(iso, locale) {
        try {
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
                .withLocale(locale)
                .format(Instant.parse(iso).atZone(ZoneId.systemDefault()))
        } catch (e: DateTimeParseException) {
            iso
        }
    }
}

/**
 * Variant inventory: exact quantity with its tracking state, the entry point to the absolute
 * quantity dialog and the movement history. It is its own navigation destination.
 */
@Composable
internal fun VariantInventoryScreen(
    state: ProductsState,
    productId: String,
    variantId: String,
    event: (ProductsEvent) -> Unit,
    onBack: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val product = state.selected?.takeIf { it.id == productId }
    val variant = product?.variants?.firstOrNull { it.id == variantId }
    var stock by remember(productId, variantId) { mutableStateOf<Variant?>(null) }

    BackHandler(enabled = state.busy) {}

    Column(
        Modifier.fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        BrandoraTopBar(
            title = stringResource(R.string.pm_inventory),
            subtitle = product?.name,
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
            product == null ->
                BrandoraLoadingList(
                    rows = 4,
                    showLeading = false,
                    modifier = Modifier.fillMaxSize().padding(top = BrandoraSpacing.space4),
                )
            variant == null ->
                BrandoraErrorState(
                    title = stringResource(R.string.error_variant_not_found),
                    onBack = onBack,
                    modifier = Modifier.fillMaxSize(),
                )
            else -> VariantInventoryContent(
                state = state,
                product = product,
                variant = variant,
                variantId = variantId,
                event = event,
                onAdjustStock = { stock = variant },
            )
        }
    }

    val stockVariant = stock
    if (stockVariant != null) {
        StockDialog(
            variant = stockVariant,
            busy = state.busy,
            onCancel = { stock = null },
        ) { quantity ->
            stock = null
            event(ProductsEvent.Stock(stockVariant.id, quantity))
        }
    }
}

@Composable
private fun VariantInventoryContent(
    state: ProductsState,
    product: Product,
    variant: Variant,
    variantId: String,
    event: (ProductsEvent) -> Unit,
    onAdjustStock: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val historyLoaded = state.historyVariant == variantId

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = BrandoraSpacing.space5, bottom = BrandoraSpacing.space7),
        verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4),
    ) {
        ProductError(
            state = state,
            onRetry = { event(ProductsEvent.Retry) },
            modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter),
        )

        Column(
            Modifier.padding(horizontal = BrandoraSpacing.phoneGutter),
            verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
        ) {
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
                )
                VariantStatusBadge(variant)
            }
            variant.sku?.let {
                Text(
                    stringResource(R.string.pm_sku_value, it),
                    style = BrandoraTheme.type.meta,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        BrandoraSectionHeader(
            title = stringResource(R.string.pm_inventory),
            modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter),
        )
        BrandoraCard(Modifier.padding(horizontal = BrandoraSpacing.phoneGutter)) {
            Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                // Exact stock lives here and on the detail cards — never on browse rows.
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
                            style = BrandoraTheme.type.moneyL,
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
                BrandoraButton(
                    text = stringResource(R.string.pm_adjust),
                    onClick = onAdjustStock,
                    enabled = !state.busy && variant.isActive && product.isActive,
                )
            }
        }

        BrandoraSectionHeader(
            title = stringResource(R.string.pm_history),
            modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter),
        )
        when {
            !historyLoaded && state.error == null ->
                BrandoraLoadingList(rows = 3, showLeading = false)
            !historyLoaded ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BrandoraTextButton(
                        text = stringResource(R.string.action_retry),
                        onClick = { event(ProductsEvent.History(variantId)) },
                        enabled = !state.busy,
                    )
                }
            state.movements.isEmpty() ->
                BrandoraEmptyState(
                    title = stringResource(R.string.pm_no_movements),
                    modifier = Modifier.fillMaxWidth(),
                )
            else -> Column {
                state.movements.forEachIndexed { index, movement ->
                    MovementRow(
                        movement = movement,
                        showDivider = index < state.movements.lastIndex,
                    )
                }
            }
        }
        if (historyLoaded && state.movementPage.hasMore) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_more),
                    onClick = { event(ProductsEvent.MoreHistory) },
                    enabled = !state.busy,
                )
            }
        }
    }
}

@Composable
private fun MovementRow(movement: StockMovement, showDivider: Boolean) {
    val semantic = BrandoraTheme.semantic
    val color = when {
        movement.quantityDelta < 0 -> semantic.danger.content
        movement.quantityDelta > 0 -> semantic.success.content
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val before = movement.quantityBefore
    val after = movement.quantityAfter
    BrandoraLedgerRow(
        title = MovementTime(movement.createdAt),
        trailing = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (before != null) {
                    BrandoraQuantity(
                        value = before,
                        style = BrandoraTheme.type.moneyM,
                        color = color,
                    )
                } else {
                    Text("—", style = BrandoraTheme.type.moneyM, color = color)
                }
                Text("→", style = BrandoraTheme.type.moneyM, color = color)
                if (after != null) {
                    BrandoraQuantity(
                        value = after,
                        style = BrandoraTheme.type.moneyM,
                        color = color,
                    )
                } else {
                    Text("—", style = BrandoraTheme.type.moneyM, color = color)
                }
            }
        },
        showDivider = showDivider,
    )
}

@Preview(name = "Variant inventory", showBackground = true)
@Composable
private fun VariantInventoryPreview() {
    BrandoraTheme {
        VariantInventoryScreen(
            state = ProductsState(
                businessId = "b",
                selected = Product(
                    "p1",
                    "b",
                    "Medjool Dates",
                    variants = listOf(
                        Variant(
                            "v1",
                            "p1",
                            "b",
                            sku = "D-500",
                            optionValues = mapOf("Size" to "500g"),
                            trackInventory = true,
                            stockQuantity = 12,
                        ),
                    ),
                ),
                historyVariant = "v1",
                movements = listOf(
                    StockMovement(
                        id = "m1",
                        type = "ADJUSTMENT",
                        quantityBefore = 8,
                        quantityAfter = 12,
                        quantityDelta = 4,
                        createdAt = "2026-11-08T10:00:00Z",
                    ),
                ),
            ),
            productId = "p1",
            variantId = "v1",
            event = {},
            onBack = {},
        )
    }
}
