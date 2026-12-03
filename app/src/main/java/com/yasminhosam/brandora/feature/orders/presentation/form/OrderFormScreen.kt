package com.yasminhosam.brandora.feature.orders.presentation.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraStepper
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTextField
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.inbox.domain.model.OrderSuggestionWarning
import com.yasminhosam.brandora.feature.orders.domain.model.OrderRules
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.Variant

@Composable
fun OrderFormScreen(
    state: OrderFormUiState,
    onEvent: (OrderFormEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val productsError = state.productsErrorRes
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        BrandoraTopBar(
            title = stringResource(
                if (state.isEditMode) R.string.order_form_edit_title else R.string.order_form_title
            ),
            onBack = onBackClick,
            showDivider = true,
        )
        when {
            state.isLoadingOrder -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.isEditMode && state.orderLoadErrorRes != null -> BrandoraErrorState(
                title = stringResource(state.orderLoadErrorRes),
                onRetry = { onEvent(OrderFormEvent.RetryOrder) },
                modifier = Modifier.fillMaxSize(),
            )
            !state.isEditMode && state.isLoadingProducts && state.lines.isEmpty() -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            !state.isEditMode && productsError != null && state.lines.isEmpty() -> BrandoraErrorState(
                title = stringResource(productsError),
                onRetry = { onEvent(OrderFormEvent.RetryProducts) },
                modifier = Modifier.fillMaxSize(),
            )
            else -> FormContent(state, onEvent)
        }
    }
}

@Composable
private fun FormContent(state: OrderFormUiState, onEvent: (OrderFormEvent) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val selectedProduct = state.selectedProduct
    val variantsError = state.variantsErrorRes
    val editable = !state.isEditMode || state.canEditOrder
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(BrandoraSpacing.phoneGutter),
        verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4)
    ) {
        state.suggestionDiscountRequest?.let { request ->
            item {
                BrandoraBanner(
                    message = stringResource(R.string.order_form_suggestion_discount, request),
                    tone = BrandoraTheme.semantic.info,
                )
            }
        }
        if (state.isEditMode && !state.canEditOrder) {
            item {
                BrandoraErrorBanner(
                    message = stringResource(R.string.order_form_order_unavailable)
                )
            }
        }

        if (editable) {
            if (selectedProduct == null) {
                item {
                    BrandoraSectionHeader(
                        title = stringResource(R.string.order_form_products),
                        modifier = Modifier.padding(top = BrandoraSpacing.space0),
                    )
                }
                item {
                    Text(
                        stringResource(R.string.order_form_choose_product),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
                when {
                    state.isLoadingProducts -> item {
                        CenteredRow { CircularProgressIndicator() }
                    }
                    state.productsErrorRes != null -> item {
                        CenteredRow {
                            BrandoraTextButton(
                                text = stringResource(state.productsErrorRes),
                                onClick = { onEvent(OrderFormEvent.RetryProducts) },
                            )
                        }
                    }
                    state.products.isEmpty() -> item {
                        EmptyHint(stringResource(R.string.order_form_no_products))
                    }
                    else -> items(
                        state.products.distinctBy { it.id },
                        key = { "product-${it.id}" }
                    ) { product ->
                        ProductPickerRow(product) {
                            onEvent(OrderFormEvent.ProductSelected(product.id))
                        }
                    }
                }
            } else {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.order_form_variants),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                selectedProduct.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        BrandoraTextButton(
                            text = stringResource(R.string.order_form_change_product),
                            onClick = { onEvent(OrderFormEvent.BackToProducts) },
                        )
                    }
                }
                when {
                    state.isLoadingVariants -> item {
                        CenteredRow { CircularProgressIndicator() }
                    }
                    variantsError != null -> item {
                        CenteredRow {
                            BrandoraTextButton(
                                text = stringResource(variantsError),
                                onClick = { onEvent(OrderFormEvent.RetryVariants) },
                            )
                        }
                    }
                    state.variants.isEmpty() -> item {
                        EmptyHint(stringResource(R.string.order_form_no_variants))
                    }
                    else -> items(
                        state.variants.distinctBy { it.id },
                        key = { "variant-${it.id}" }
                    ) { variant ->
                        VariantPickerRow(
                            variant = variant,
                            existingQuantity = state.lines
                                .firstOrNull { it.variantId == variant.id }
                                ?.quantity,
                            canAdd = state.lines
                                .firstOrNull { it.variantId == variant.id }
                                ?.let { it.quantity < OrderRules.MAX_QUANTITY }
                                ?: state.canAddLine,
                            onAdd = { onEvent(OrderFormEvent.AddVariant(variant.id)) }
                        )
                    }
                }
            }
        }

        item { HorizontalDivider(color = scheme.outlineVariant) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.order_form_lines),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${state.lines.size}/${OrderRules.MAX_LINES}",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant
                )
            }
        }
        if (!state.canAddLine && editable) {
            item {
                Text(
                    stringResource(R.string.order_form_full),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandoraTheme.semantic.danger.content
                )
            }
        }
        if (state.lines.isEmpty()) {
            item { EmptyHint(stringResource(R.string.order_form_no_lines)) }
        } else {
            items(state.lines.distinctBy { it.variantId }, key = { "line-${it.variantId}" }) { line ->
                OrderLineRow(
                    line = line,
                    editable = editable,
                    onIncrement = { onEvent(OrderFormEvent.IncrementLine(line.variantId)) },
                    onDecrement = { onEvent(OrderFormEvent.DecrementLine(line.variantId)) },
                    onRemove = { onEvent(OrderFormEvent.RemoveLine(line.variantId)) },
                    onCustomPriceChange = {
                        onEvent(OrderFormEvent.CustomPriceChanged(line.variantId, it))
                    }
                )
            }
        }

        if (!state.isEditMode) {
            item {
                BrandoraTextField(
                    value = state.notes,
                    onValueChange = { onEvent(OrderFormEvent.NotesChanged(it)) },
                    label = stringResource(R.string.order_form_notes),
                    placeholder = stringResource(R.string.order_form_notes_hint),
                    supportingText = stringResource(
                        R.string.order_form_notes_counter,
                        state.notes.length,
                        OrderRules.MAX_NOTES
                    ),
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                )
            }
        }
        state.submitErrorRes?.let { errorRes ->
            item { BrandoraErrorBanner(message = stringResource(errorRes)) }
        }
        item {
            BrandoraButton(
                text = stringResource(
                    when {
                        state.isSubmitting && state.isEditMode -> R.string.order_form_saving
                        state.isSubmitting -> R.string.order_form_submitting
                        state.isEditMode -> R.string.order_form_save
                        else -> R.string.order_form_submit
                    }
                ),
                onClick = { onEvent(OrderFormEvent.SubmitClicked) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item { Spacer(Modifier.height(BrandoraSpacing.space3)) }
    }
}

@Composable
private fun ProductPickerRow(product: Product, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    BrandoraCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleSmall,
                )
                val variantCount = product.variantsPagination.totalCount
                    .takeIf { it > 0 } ?: product.variants.size
                if (variantCount > 0) {
                    Text(
                        stringResource(R.string.order_form_variant_count, variantCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            Text(
                stringResource(R.string.order_form_select),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.primary
            )
        }
    }
}

@Composable
private fun VariantPickerRow(
    variant: Variant,
    existingQuantity: Int?,
    canAdd: Boolean,
    onAdd: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val label = variant.optionValues.values
        .filter { it.isNotBlank() }
        .joinToString(" · ")
        .ifBlank { stringResource(R.string.order_form_variant_default) }
    BrandoraCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(Modifier.height(BrandoraSpacing.space1))
                BrandoraMoney(
                    amount = variant.effectivePrice.orEmpty(),
                    style = BrandoraTheme.type.moneyS,
                    color = scheme.primary,
                )
                if (variant.trackInventory && variant.stockQuantity != null) {
                    Text(
                        stringResource(R.string.order_form_in_stock, variant.stockQuantity),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                if (existingQuantity != null) {
                    Text(
                        stringResource(R.string.order_form_added, existingQuantity),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary
                    )
                }
            }
            Spacer(Modifier.width(BrandoraSpacing.space3))
            BrandoraTextButton(
                text = stringResource(R.string.order_form_add),
                onClick = onAdd,
                enabled = canAdd,
            )
        }
    }
}

@Composable
private fun OrderLineRow(
    line: OrderFormLine,
    editable: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onCustomPriceChange: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val label = line.variantLabel.ifBlank {
        stringResource(R.string.order_form_variant_default)
    }
    BrandoraCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    line.productName,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                Spacer(Modifier.height(BrandoraSpacing.space1))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandoraMoney(
                        amount = line.effectiveUnitPrice,
                        style = BrandoraTheme.type.moneyS,
                        color = scheme.primary,
                    )
                    if (line.hasCustomPrice && line.catalogUnitPrice.isNotBlank()) {
                        Spacer(Modifier.width(BrandoraSpacing.space3))
                        Text(
                            stringResource(
                                R.string.orders_catalog_price,
                                line.catalogUnitPrice
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough,
                        )
                    }
                }
                if (line.hasCustomPrice) {
                    Text(
                        stringResource(R.string.order_form_custom_price_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandoraTheme.semantic.warning.content,
                    )
                }
                line.warnings.forEach { warning -> SuggestionWarning(warning) }
            }
            BrandoraTextButton(
                text = stringResource(R.string.order_form_remove),
                onClick = onRemove,
                enabled = editable,
                destructive = true,
            )
        }
        Spacer(Modifier.height(BrandoraSpacing.space2))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.order_form_quantity),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            BrandoraStepper(
                value = line.quantity,
                onDecrement = onDecrement,
                onIncrement = onIncrement,
                canDecrement = editable && line.quantity > OrderRules.MIN_QUANTITY,
                canIncrement = editable && line.quantity < OrderRules.MAX_QUANTITY,
            )
        }
        Spacer(Modifier.height(BrandoraSpacing.space2))
        BrandoraTextField(
            value = line.customPrice,
            onValueChange = onCustomPriceChange,
            label = stringResource(R.string.order_form_custom_price),
            placeholder = stringResource(R.string.order_form_custom_price_hint),
            supportingText = if (line.customPriceInvalid) {
                stringResource(R.string.order_form_custom_price_invalid)
            } else if (line.catalogUnitPrice.isNotBlank()) {
                stringResource(R.string.order_form_catalog_price, line.catalogUnitPrice)
            } else {
                stringResource(R.string.order_form_custom_price_hint)
            },
            isError = line.customPriceInvalid,
            enabled = editable,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
    }
}

@Composable
private fun SuggestionWarning(warning: OrderSuggestionWarning) {
    when (warning) {
        OrderSuggestionWarning.LOW_STOCK -> Text(
            stringResource(R.string.order_form_suggestion_low_stock),
            style = MaterialTheme.typography.bodySmall,
            color = BrandoraTheme.semantic.warning.content,
        )
        OrderSuggestionWarning.ITEM_UNAVAILABLE -> Text(
            stringResource(R.string.order_form_suggestion_unavailable),
            style = MaterialTheme.typography.bodySmall,
            color = BrandoraTheme.semantic.danger.content,
        )
        OrderSuggestionWarning.UNKNOWN -> Unit
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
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
