@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.yasminhosam.brandora.feature.products.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraChip
import com.yasminhosam.brandora.core.ui.components.BrandoraDialog
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.products.domain.ProductRules
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.Variant
import com.yasminhosam.brandora.feature.products.domain.model.VariantDraft

/**
 * Create/edit variant: grouped sections (Details / Options / Inventory), a sticky Save+Cancel bar
 * that stays above the keyboard, and inline client-rule feedback after the first save attempt. The
 * create path sends sku/optionValues/unitPrice only (B8) — quantity is set from the inventory screen.
 */
@Composable
internal fun VariantEditor(
    product: Product,
    initial: Variant?,
    state: ProductsState,
    onCancel: () -> Unit,
    event: (ProductsEvent) -> Unit,
    onSave: (String?, VariantDraft) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val busy = state.busy
    var sku by rememberSaveable(initial?.id) { mutableStateOf(initial?.sku.orEmpty()) }
    var price by rememberSaveable(initial?.id) { mutableStateOf(initial?.unitPrice.orEmpty()) }
    var values by
        rememberSaveable(initial?.id) { mutableStateOf(initial?.optionValues ?: emptyMap<String, String>()) }
    var active by rememberSaveable(initial?.id) { mutableStateOf(initial?.isActive ?: true) }
    var saveAttempted by rememberSaveable { mutableStateOf(false) }
    // Client rules surface inline after the first save attempt; the gate below is unchanged.
    val skuError = saveAttempted && sku.trim().codePointCount(0, sku.trim().length) > 200
    val priceError = saveAttempted && !ProductRules.validMoney(price.trim())
    val selectionError = saveAttempted && !ProductRules.selectionMatches(product.options, values)
    // Nothing is discarded without asking: compare the draft against the saved variant.
    val dirty =
        sku != initial?.sku.orEmpty() ||
            price != initial?.unitPrice.orEmpty() ||
            values != (initial?.optionValues ?: emptyMap<String, String>()) ||
            active != (initial?.isActive ?: true)
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val handleCancel = { if (dirty) confirmDiscard = true else onCancel() }

    BackHandler(enabled = busy) {}
    BackHandler(enabled = dirty && !busy) { confirmDiscard = true }

    Column(
        Modifier.fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        BrandoraTopBar(
            title = stringResource(
                if (initial == null) R.string.pm_add_variant else R.string.pm_edit_variant,
            ),
            onBack = { if (!busy) handleCancel() },
            showDivider = true,
            actions = {
                if (busy) {
                    Box(
                        Modifier.size(BrandoraSpacing.touchTarget),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(BrandoraSpacing.space6),
                            strokeWidth = 2.dp,
                        )
                    }
                }
            },
        )
        Column(
            Modifier.weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = BrandoraSpacing.phoneGutter,
                    vertical = BrandoraSpacing.space5,
                ),
            verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4),
        ) {
            ProductError(
                state = state,
                onRetry = { event(ProductsEvent.Retry) },
                modifier = Modifier.fillMaxWidth(),
            )

            BrandoraSectionHeader(title = stringResource(R.string.pm_details))
            Field(
                value = sku,
                change = { sku = it },
                label = R.string.pm_sku,
                enabled = !busy,
                error = if (skuError) R.string.pm_sku_error else null,
            )
            Field(
                value = price,
                change = { price = it },
                label = R.string.pm_unit_price,
                enabled = !busy,
                keyboard = KeyboardType.Decimal,
                error = if (priceError) R.string.pm_price_error else null,
            )
            Text(
                stringResource(R.string.pm_price_inheritance),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )

            if (product.options.isNotEmpty()) {
                BrandoraSectionHeader(title = stringResource(R.string.pm_options))
                product.options.forEach { (name, allowed) ->
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                        verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                    ) {
                        allowed.forEach { value ->
                            BrandoraChip(
                                label = value,
                                selected = values[name] == value,
                                onClick = { values = values + (name to value) },
                                enabled = !busy,
                            )
                        }
                    }
                }
                if (selectionError) {
                    Text(
                        stringResource(R.string.pm_variant_invalid),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.error,
                    )
                }
            }

            BrandoraSectionHeader(title = stringResource(R.string.pm_inventory))
            if (initial != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                ) {
                    Checkbox(checked = active, onCheckedChange = { active = it }, enabled = !busy)
                    Text(
                        stringResource(R.string.pm_active),
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurface,
                    )
                }
            }
            // B8: creation carries no quantity, so point at the place where it is set.
            if (initial == null) {
                Text(
                    stringResource(R.string.pm_set_stock_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(color = scheme.outlineVariant)
        Row(
            Modifier.fillMaxWidth()
                .background(scheme.surfaceContainer)
                .padding(
                    horizontal = BrandoraSpacing.phoneGutter,
                    vertical = BrandoraSpacing.space4,
                ),
            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandoraButton(
                text = stringResource(R.string.pm_save),
                onClick = {
                    saveAttempted = true
                    // Identical gate to before: compute every rule, dispatch only when all pass.
                    val invalidNow =
                        !ProductRules.selectionMatches(product.options, values) ||
                            !ProductRules.validMoney(price.trim()) ||
                            sku.trim().codePointCount(0, sku.trim().length) > 200
                    if (!invalidNow) {
                        onSave(
                            initial?.id,
                            VariantDraft(
                                sku = sku.trim().takeIf { it.isNotEmpty() },
                                unitPrice = price.trim().takeIf { it.isNotEmpty() },
                                optionValues = values,
                                isActive = if (initial != null) active else null,
                            ),
                        )
                    }
                },
                enabled = !busy,
                loading = busy,
                modifier = Modifier.weight(1f),
            )
            BrandoraTextButton(
                text = stringResource(R.string.pm_cancel),
                onClick = handleCancel,
                enabled = !busy,
            )
        }
    }
    if (confirmDiscard) {
        BrandoraDialog(
            title = stringResource(R.string.pm_confirm_title),
            onDismissRequest = { confirmDiscard = false },
            text = { Text(stringResource(R.string.pm_confirm_discard)) },
            confirmButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_discard),
                    onClick = {
                        confirmDiscard = false
                        onCancel()
                    },
                    destructive = true,
                )
            },
            dismissButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_cancel),
                    onClick = { confirmDiscard = false },
                )
            },
        )
    }
}

@Preview(name = "Variant editor / create", showBackground = true)
@Composable
private fun VariantEditorCreatePreview() {
    BrandoraTheme {
        VariantEditor(
            product = Product(
                "p1",
                "b",
                "T-Shirt",
                options = mapOf("Size" to listOf("S", "M", "L")),
            ),
            initial = null,
            state = ProductsState(businessId = "b"),
            onCancel = {},
            event = {},
            onSave = { _, _ -> },
        )
    }
}
