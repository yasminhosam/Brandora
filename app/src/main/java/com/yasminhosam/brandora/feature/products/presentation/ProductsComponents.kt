package com.yasminhosam.brandora.feature.products.presentation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.network.ApiErrorType
import com.yasminhosam.brandora.core.network.ApiResult
import com.yasminhosam.brandora.core.ui.components.BrandoraBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraDialog
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorBanner
import com.yasminhosam.brandora.core.ui.components.BrandoraStatusBadge
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTextField
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.Variant

/** Error banner + cleanup warning shared by every products screen. */
@Composable
internal fun ProductError(
    state: ProductsState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = state.error
    // Hold the last error so the banner can animate out after the state clears it.
    var shownError by remember { mutableStateOf(error) }
    if (error != null) shownError = error
    AnimatedVisibility(
        visible = error != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier,
    ) {
        val displayed = shownError
        if (displayed != null) {
            BrandoraErrorBanner(
                message = stringResource(ProductsErrorMapper.messageRes(displayed)),
                onRetry =
                    if (ProductsErrorMapper.isRetryable(displayed) && !state.busy) onRetry
                    else null,
            )
        }
    }
    AnimatedVisibility(
        visible = state.cleanupPending,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier,
    ) {
        BrandoraBanner(
            message = stringResource(R.string.pm_cleanup_pending),
            tone = BrandoraTheme.semantic.warning,
        )
    }
}

/** Product lifecycle state is always shown, plus a warning when it is not sellable. */
@Composable
internal fun ProductStatusBadge(product: Product, modifier: Modifier = Modifier) {
    val semantic = BrandoraTheme.semantic
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (product.isActive) {
            BrandoraStatusBadge(
                text = stringResource(R.string.pm_active),
                tone = semantic.success,
            )
        } else {
            BrandoraStatusBadge(
                text = stringResource(R.string.pm_inactive),
                tone = semantic.inactive,
            )
        }
        if (product.isActive && !product.isSellable) {
            BrandoraStatusBadge(
                text = stringResource(R.string.pm_not_sellable),
                tone = semantic.warning,
            )
        }
    }
}

/** Active and inactive variants both carry a lifecycle pill. */
@Composable
internal fun VariantStatusBadge(variant: Variant, modifier: Modifier = Modifier) {
    BrandoraStatusBadge(
        text = stringResource(
            if (variant.isActive) R.string.pm_active else R.string.pm_inactive,
        ),
        tone = if (variant.isActive) {
            BrandoraTheme.semantic.success
        } else {
            BrandoraTheme.semantic.neutral
        },
        modifier = modifier,
    )
}

/** Out-of-stock quantities read red; anything else keeps the default text color. */
@Composable
internal fun stockColor(variant: Variant): Color =
    if (variant.trackInventory && (variant.stockQuantity ?: 0) == 0) {
        BrandoraTheme.semantic.danger.content
    } else {
        MaterialTheme.colorScheme.onSurface
    }

/** Confirm dialogs carry their own message; the button follows from it. */
@StringRes
internal fun confirmLabel(@StringRes message: Int): Int =
    when (message) {
        R.string.pm_confirm_deactivate -> R.string.pm_deactivate
        R.string.pm_confirm_reactivate -> R.string.pm_activate
        else -> R.string.pm_delete
    }

/** Absolute-quantity dialog used by the variant inventory screen. */
@Composable
internal fun StockDialog(
    variant: Variant,
    busy: Boolean,
    onCancel: () -> Unit,
    onSave: (Int?) -> Unit,
) {
    var tracked by rememberSaveable { mutableStateOf(variant.trackInventory) }
    var quantity by rememberSaveable { mutableStateOf(variant.stockQuantity?.toString().orEmpty()) }
    var invalid by rememberSaveable { mutableStateOf(false) }
    BrandoraDialog(
        title = stringResource(R.string.pm_stock),
        onDismissRequest = onCancel,
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = tracked, onCheckedChange = { tracked = it }, enabled = !busy)
                    Text(
                        stringResource(R.string.pm_tracking),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Field(
                    value = quantity,
                    change = { quantity = it },
                    label = R.string.pm_quantity,
                    enabled = !busy && tracked,
                    keyboard = KeyboardType.Number,
                    error = if (invalid) R.string.pm_quantity_invalid else null,
                )
                Text(
                    stringResource(R.string.pm_absolute_quantity),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            BrandoraTextButton(
                text = stringResource(R.string.pm_save),
                onClick = {
                    val n = quantity.toIntOrNull()
                    invalid = tracked && (n == null || n < 0)
                    if (!invalid) onSave(if (tracked) n else null)
                },
                enabled = !busy,
            )
        },
        dismissButton = {
            BrandoraTextButton(
                text = stringResource(R.string.pm_cancel),
                onClick = onCancel,
            )
        },
    )
}

/** Shared labeled text field; full-width unless the caller overrides [modifier]. */
@Composable
internal fun Field(
    value: String,
    change: (String) -> Unit,
    label: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    keyboard: KeyboardType = KeyboardType.Text,
    @StringRes error: Int? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    BrandoraTextField(
        value = value,
        onValueChange = change,
        label = stringResource(label),
        modifier = modifier,
        enabled = enabled,
        isError = error != null,
        supportingText = error?.let { stringResource(it) },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
    )
}

@Preview(name = "Error / retry", showBackground = true)
@Composable
private fun ProductErrorPreview() {
    BrandoraTheme {
        Column(Modifier.fillMaxSize().padding(BrandoraSpacing.phoneGutter)) {
            ProductError(
                state =
                    ProductsState(
                        error =
                            ApiResult.Error(
                                ApiErrorType.CONFLICT,
                                errorCode = "PRODUCT_WRITE_CONFLICT",
                            )
                    ),
                onRetry = {},
            )
        }
    }
}
