@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.yasminhosam.brandora.feature.products.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraChip
import com.yasminhosam.brandora.core.ui.components.BrandoraDialog
import com.yasminhosam.brandora.core.ui.components.BrandoraSectionHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.products.domain.OptionDraft
import com.yasminhosam.brandora.feature.products.domain.ProductRules
import com.yasminhosam.brandora.feature.products.domain.model.PageInfo
import com.yasminhosam.brandora.feature.products.domain.model.Product
import com.yasminhosam.brandora.feature.products.domain.model.ProductDraft

/**
 * Create/edit product: grouped sections (Details / Pricing / Category / Product options), a sticky
 * Save+Cancel bar that stays above the keyboard, and inline client-rule feedback after the first
 * save attempt. The A2 options lock is unchanged: once variants exist the switch is off and removals
 * are rejected by the same gate as before.
 */
@Composable
internal fun ProductEditor(
    state: ProductsState,
    onCancel: () -> Unit,
    event: (ProductsEvent) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val p = state.selected
    var categoriesRequested by remember(state.businessId) { mutableStateOf(false) }
    LaunchedEffect(state.busy, state.businessId) {
        if (
            !state.busy &&
                state.businessId != null &&
                !state.categoriesLoaded &&
                !categoriesRequested
        ) {
            categoriesRequested = true
            event(ProductsEvent.Categories)
        }
    }
    var name by rememberSaveable(p?.id) { mutableStateOf(p?.name.orEmpty()) }
    var external by rememberSaveable(p?.id) { mutableStateOf(p?.externalKey.orEmpty()) }
    var description by rememberSaveable(p?.id) { mutableStateOf(p?.description.orEmpty()) }
    var price by rememberSaveable(p?.id) { mutableStateOf(p?.basePrice.orEmpty()) }
    var category by rememberSaveable(p?.id) { mutableStateOf(p?.categoryId) }
    var options: List<OptionDraft> by
        rememberSaveable(p?.id) {
            mutableStateOf<List<OptionDraft>>(
                p?.options?.map { OptionDraft(it.key, it.value.joinToString("\n")) } ?: emptyList()
            )
        }
    var hasOptions by
        rememberSaveable(p?.id) { mutableStateOf(p?.options?.isNotEmpty() ?: false) }
    var saveAttempted by rememberSaveable { mutableStateOf(false) }
    var categoryName by rememberSaveable { mutableStateOf("") }
    // Only options that already exist (and are selected by variants) are locked. A product
    // without options keeps a default variant, and that must not block turning options on.
    val locked = p != null && p.options.isNotEmpty() && p.variantsPagination.totalCount > 0
    val definitions = if (hasOptions) ProductRules.definitions(options) else emptyMap<String, List<String>>()
    // Nothing is discarded without asking: the draft is compared against the saved product
    // (or an empty form in create mode), including a half-typed new category.
    val dirty =
        name != p?.name.orEmpty() ||
            external != (p?.externalKey ?: "") ||
            description != (p?.description ?: "") ||
            price != (p?.basePrice ?: "") ||
            category != p?.categoryId ||
            options !=
                (p?.options?.map { OptionDraft(it.key, it.value.joinToString("\n")) }
                    ?: emptyList<OptionDraft>()) ||
            hasOptions != (p?.options?.isNotEmpty() ?: false) ||
            categoryName.isNotBlank()
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val handleCancel = { if (dirty) confirmDiscard = true else onCancel() }

    BackHandler(enabled = state.busy) {}
    BackHandler(enabled = dirty && !state.busy) { confirmDiscard = true }

    // Client rules surface inline after the first save attempt; the gate below is unchanged.
    val nameError =
        saveAttempted &&
            (name.isBlank() || name.trim().codePointCount(0, name.trim().length) > 200)
    val externalError = saveAttempted && !ProductRules.validExternalKey(external)
    val descriptionError = saveAttempted && description.codePointCount(0, description.length) > 5000
    val priceError = saveAttempted && !ProductRules.validMoney(price.trim())
    val optionsInvalid = saveAttempted && hasOptions && definitions == null
    val optionsSuperset =
        saveAttempted &&
            locked &&
            definitions != null &&
            !ProductRules.validOptionSuperset(p?.options ?: emptyMap(), definitions)

    Column(
        Modifier.fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        BrandoraTopBar(
            title = stringResource(
                if (p == null) R.string.pm_add else R.string.pm_edit_product,
            ),
            onBack = { if (!state.busy) handleCancel() },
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
                value = name,
                change = { name = it },
                label = R.string.pm_name,
                enabled = !state.busy,
                error = if (nameError) R.string.pm_name_error else null,
            )
            Field(
                value = external,
                change = { external = it },
                label = R.string.pm_external,
                enabled = !state.busy,
                error = if (externalError) R.string.pm_external_error else null,
            )
            Text(
                stringResource(R.string.pm_external_hint),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Field(
                value = description,
                change = { description = it },
                label = R.string.pm_description,
                enabled = !state.busy,
                error = if (descriptionError) R.string.pm_description_error else null,
                singleLine = false,
                minLines = 3,
            )

            BrandoraSectionHeader(title = stringResource(R.string.pm_pricing))
            Field(
                value = price,
                change = { price = it },
                label = R.string.pm_base_price,
                enabled = !state.busy,
                keyboard = KeyboardType.Decimal,
                error = if (priceError) R.string.pm_price_error else null,
            )

            BrandoraSectionHeader(title = stringResource(R.string.pm_category))
            if (!state.categoriesLoaded && !state.busy) {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_refresh),
                    onClick = { event(ProductsEvent.Categories) },
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
            ) {
                BrandoraChip(
                    label = stringResource(R.string.pm_no_category),
                    selected = category == null,
                    onClick = { category = null },
                    enabled = !state.busy,
                )
                state.categories.forEach { c ->
                    BrandoraChip(
                        label = c.name,
                        selected = category == c.id,
                        onClick = { category = c.id },
                        enabled = !state.busy,
                    )
                }
            }
            if (state.categoryPage.hasMore) {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_more),
                    onClick = { event(ProductsEvent.MoreCategories) },
                    enabled = !state.busy,
                )
            }
            Field(
                value = categoryName,
                change = { categoryName = it },
                label = R.string.pm_new_category,
                enabled = !state.busy,
            )
            BrandoraTextButton(
                text = stringResource(R.string.pm_add_category),
                onClick = {
                    event(ProductsEvent.CreateCategory(categoryName))
                    categoryName = ""
                },
                enabled =
                    !state.busy &&
                        categoryName.isNotBlank() &&
                        categoryName.trim().codePointCount(0, categoryName.trim().length) <= 200,
            )

            BrandoraSectionHeader(title = stringResource(R.string.pm_options))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
            ) {
                Switch(hasOptions, { hasOptions = it }, enabled = !state.busy && !locked)
                Text(
                    stringResource(R.string.pm_has_options_q),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurface,
                )
            }
            if (locked) {
                Text(
                    stringResource(R.string.pm_options_locked),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(
                visible = hasOptions,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4)) {
                    Text(
                        stringResource(R.string.pm_options_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    // Presets only seed the local draft — the option names stay user-editable data.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                        verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                    ) {
                        listOf(
                            R.string.pm_preset_size,
                            R.string.pm_preset_color,
                            R.string.pm_preset_material,
                            R.string.pm_preset_weight,
                            R.string.pm_preset_volume,
                        ).forEach { presetRes ->
                            val preset = stringResource(presetRes)
                            BrandoraTextButton(
                                text = preset,
                                onClick = {
                                    val emptyIndex = options.indexOfFirst { it.name.isBlank() }
                                    options =
                                        if (emptyIndex >= 0) {
                                            options.mapIndexed { i, o ->
                                                if (i == emptyIndex) o.copy(name = preset) else o
                                            }
                                        } else {
                                            options + OptionDraft(name = preset)
                                        }
                                },
                                enabled = !state.busy,
                            )
                        }
                    }
                    options.forEachIndexed { index, option ->
                        BrandoraCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(BrandoraSpacing.space4)) {
                            Column(verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3)) {
                                Field(
                                    value = option.name,
                                    change = { value ->
                                        options =
                                            options.mapIndexed { i, v ->
                                                if (i == index) v.copy(name = value) else v
                                            }
                                    },
                                    label = R.string.pm_option_name,
                                    enabled = !state.busy,
                                    error =
                                        if (optionsInvalid && option.name.isBlank()) {
                                            R.string.pm_options_error
                                        } else {
                                            null
                                        },
                                )
                                Field(
                                    value = option.values,
                                    change = { value ->
                                        options =
                                            options.mapIndexed { i, v ->
                                                if (i == index) v.copy(values = value) else v
                                            }
                                    },
                                    label = R.string.pm_option_values,
                                    enabled = !state.busy,
                                    error =
                                        if (optionsInvalid && option.values.isBlank()) {
                                            R.string.pm_options_error
                                        } else {
                                            null
                                        },
                                    singleLine = false,
                                    minLines = 2,
                                )
                                if (!locked) {
                                    BrandoraTextButton(
                                        text = stringResource(R.string.pm_remove_option),
                                        onClick = {
                                            options =
                                                options.filterIndexed { i, _ -> i != index }
                                        },
                                        enabled = !state.busy,
                                        destructive = true,
                                    )
                                }
                            }
                        }
                    }
                    BrandoraTextButton(
                        text = stringResource(R.string.pm_add_option),
                        onClick = { options = options + OptionDraft() },
                        enabled = !state.busy && options.size < 10,
                    )
                }
            }
            if (optionsSuperset) {
                Text(
                    stringResource(R.string.pm_options_locked),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.error,
                )
            } else if (optionsInvalid) {
                Text(
                    stringResource(R.string.pm_options_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.error,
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
                    val defs =
                        if (hasOptions) ProductRules.definitions(options)
                        else emptyMap<String, List<String>>()
                    val optionsBlocked =
                        locked &&
                            defs != null &&
                            !ProductRules.validOptionSuperset(p?.options ?: emptyMap(), defs)
                    val invalidNow =
                        name.isBlank() ||
                            name.trim().codePointCount(0, name.trim().length) > 200 ||
                            description.codePointCount(0, description.length) > 5000 ||
                            !ProductRules.validExternalKey(external) ||
                            !ProductRules.validMoney(price.trim()) ||
                            (hasOptions && defs == null)
                    if (!invalidNow && !optionsBlocked) {
                        event(
                            ProductsEvent.Save(
                                p?.id,
                                ProductDraft(
                                    name = name.trim(),
                                    externalKey = external.trim().takeIf { it.isNotEmpty() },
                                    description = description.takeIf { it.isNotEmpty() },
                                    basePrice = price.trim().takeIf { it.isNotEmpty() },
                                    categoryId = category,
                                    options = defs ?: emptyMap(),
                                ),
                            )
                        )
                    }
                },
                enabled = !state.busy && state.businessId != null,
                loading = state.busy,
                modifier = Modifier.weight(1f),
            )
            BrandoraTextButton(
                text = stringResource(R.string.pm_cancel),
                onClick = handleCancel,
                enabled = !state.busy,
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

@Preview(showBackground = true, locale = "ar")
@Composable
private fun Preview() {
    BrandoraTheme {
        ProductEditor(state = ProductsState(businessId = "b1"), onCancel = {}, event = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLocked() {
    BrandoraTheme {
        ProductEditor(
            state = ProductsState(
                businessId = "b1",
                selected = Product(
                    id = "p1",
                    businessId = "b1",
                    name = "Shirt",
                    description = "Cotton shirt",
                    basePrice = "12.50",
                    options = mapOf("Size" to listOf("S", "M")),
                    variantsPagination = PageInfo(totalCount = 2),
                ),
            ),
            onCancel = {},
            event = {},
        )
    }
}
