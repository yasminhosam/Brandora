package com.yasminhosam.brandora.feature.products.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.ui.components.BrandoraBottomSheet
import com.yasminhosam.brandora.core.ui.components.BrandoraButton
import com.yasminhosam.brandora.core.ui.components.BrandoraCard
import com.yasminhosam.brandora.core.ui.components.BrandoraChip
import com.yasminhosam.brandora.core.ui.components.BrandoraDialog
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraIconAction
import com.yasminhosam.brandora.core.ui.components.BrandoraLedgerRow
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraMoney
import com.yasminhosam.brandora.core.ui.components.BrandoraScreenHeader
import com.yasminhosam.brandora.core.ui.components.BrandoraTextButton
import com.yasminhosam.brandora.core.ui.theme.BrandoraShapes
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.core.ui.theme.BrandoraTheme
import com.yasminhosam.brandora.feature.products.domain.CategoryFilter
import com.yasminhosam.brandora.feature.products.domain.ProductRules
import com.yasminhosam.brandora.feature.products.domain.model.Category
import com.yasminhosam.brandora.feature.products.domain.model.PageInfo
import com.yasminhosam.brandora.feature.products.domain.model.Product

/**
 * Products browse tab: category chips, pull-to-refresh ledger list, add sheet and category
 * management sheet. Everything stays inside the tab's own destination.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProductsBrowseScreen(
    state: ProductsState,
    event: (ProductsEvent) -> Unit,
    onProductClick: (String) -> Unit,
    onAddProduct: () -> Unit,
    onImport: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    var addSheet by rememberSaveable(state.businessId) { mutableStateOf(false) }
    var manageSheet by rememberSaveable(state.businessId) { mutableStateOf(false) }
    var categoryName by rememberSaveable(state.businessId) { mutableStateOf("") }
    var renamingId by rememberSaveable(state.businessId) { mutableStateOf<String?>(null) }
    var renameValue by rememberSaveable(state.businessId) { mutableStateOf("") }
    var confirmMessage by
        remember(state.businessId) { mutableIntStateOf(R.string.pm_confirm_delete) }
    var confirmAction by remember(state.businessId) { mutableStateOf<(() -> Unit)?>(null) }

    fun closeManage() {
        manageSheet = false
        categoryName = ""
        renamingId = null
        renameValue = ""
    }

    fun openManage() {
        if (!state.busy) {
            renamingId = null
            renameValue = ""
            categoryName = ""
            manageSheet = true
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize()
                .background(scheme.background)
                .statusBarsPadding(),
        ) {
            BrandoraScreenHeader(
                title = stringResource(R.string.pm_title),
                actions = {
                    if (state.businessId != null) {
                        BrandoraIconAction(
                            icon = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.pm_manage_categories),
                            onClick = { openManage() },
                            enabled = !state.busy,
                        )
                    }
                },
            )
            if (state.businessId == null) {
                BrandoraEmptyState(
                    title = stringResource(R.string.pm_business_required),
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = BrandoraSpacing.phoneGutter),
                    horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandoraChip(
                        label = stringResource(R.string.pm_filter_all),
                        selected = state.filter == CategoryFilter.All,
                        onClick = {
                            if (state.filter != CategoryFilter.All) {
                                event(ProductsEvent.Filter(null))
                            }
                        },
                        enabled = !state.busy,
                    )
                    state.categories.forEach { category ->
                        BrandoraChip(
                            label = category.name,
                            selected = state.filter == CategoryFilter.Category(category.id),
                            onClick = {
                                if (state.filter != CategoryFilter.Category(category.id)) {
                                    event(ProductsEvent.Filter(category.id))
                                }
                            },
                            enabled = !state.busy,
                        )
                    }
                }
                Spacer(Modifier.height(BrandoraSpacing.space3))
                if (!manageSheet) {
                    ProductError(
                        state = state,
                        onRetry = { event(ProductsEvent.Retry) },
                        modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter),
                    )
                }
                PullToRefreshBox(
                    isRefreshing = state.busy && state.items.isNotEmpty(),
                    onRefresh = { event(ProductsEvent.Refresh) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    when {
                        state.items.isEmpty() && state.busy ->
                            BrandoraLoadingList(
                                rows = 5,
                                showLeading = true,
                                modifier = Modifier.fillMaxSize(),
                            )
                        state.items.isEmpty() -> {
                            val filtered = state.filter != CategoryFilter.All
                            BrandoraEmptyState(
                                title = stringResource(
                                    if (filtered) R.string.pm_empty_category_title
                                    else R.string.pm_empty_title,
                                ),
                                body = stringResource(
                                    if (filtered) R.string.pm_empty_category
                                    else R.string.pm_empty,
                                ),
                                icon = Icons.Filled.ShoppingCart,
                                modifier = Modifier.fillMaxSize(),
                                primaryAction = if (!filtered) {
                                    {
                                        BrandoraButton(
                                            text = stringResource(R.string.pm_add),
                                            onClick = { addSheet = true },
                                        )
                                    }
                                } else {
                                    null
                                },
                                secondaryAction = if (!filtered) {
                                    {
                                        BrandoraTextButton(
                                            text = stringResource(R.string.pm_import),
                                            onClick = onImport,
                                        )
                                    }
                                } else {
                                    {
                                        BrandoraTextButton(
                                            text = stringResource(R.string.pm_filter_all),
                                            onClick = { event(ProductsEvent.Filter(null)) },
                                            enabled = !state.busy,
                                        )
                                    }
                                },
                            )
                        }
                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding =
                                PaddingValues(
                                    start = BrandoraSpacing.phoneGutter,
                                    end = BrandoraSpacing.phoneGutter,
                                    top = BrandoraSpacing.space3,
                                    bottom = BrandoraSpacing.bottomBarClearance,
                                ),
                            verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
                        ) {
                            items(state.items.distinctBy { it.id }, key = { it.id }) { product ->
                                ProductRow(
                                    product = product,
                                    busy = state.busy,
                                    onClick = { onProductClick(product.id) },
                                )
                            }
                            if (state.pagination.hasMore) {
                                item {
                                    Box(
                                        Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        BrandoraTextButton(
                                            text = stringResource(R.string.pm_more),
                                            onClick = { event(ProductsEvent.More) },
                                            enabled = !state.busy,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.businessId != null) {
            FloatingActionButton(
                onClick = { addSheet = true },
                shape = BrandoraShapes.lg,
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(BrandoraSpacing.space5),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.pm_add))
            }
        }
    }

    if (addSheet) {
        BrandoraBottomSheet(onDismissRequest = { if (!state.busy) addSheet = false }) {
            Column(Modifier.fillMaxWidth().padding(bottom = BrandoraSpacing.space7)) {
                Text(
                    stringResource(R.string.pm_add),
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                    modifier = Modifier.padding(
                        horizontal = BrandoraSpacing.phoneGutter,
                        vertical = BrandoraSpacing.space3,
                    ),
                )
                BrandoraLedgerRow(
                    title = stringResource(R.string.pm_add_manually),
                    onClick = if (!state.busy) {
                        {
                            addSheet = false
                            onAddProduct()
                        }
                    } else {
                        null
                    },
                    showDivider = true,
                )
                BrandoraLedgerRow(
                    title = stringResource(R.string.pm_import),
                    onClick = if (!state.busy) {
                        {
                            addSheet = false
                            onImport()
                        }
                    } else {
                        null
                    },
                    showDivider = false,
                )
            }
        }
    }

    if (manageSheet) {
        BrandoraBottomSheet(onDismissRequest = { if (!state.busy) closeManage() }) {
            Column(
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = BrandoraSpacing.space7),
                verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
            ) {
                Text(
                    stringResource(R.string.pm_manage_categories),
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                    modifier = Modifier.padding(
                        start = BrandoraSpacing.phoneGutter,
                        end = BrandoraSpacing.phoneGutter,
                        top = BrandoraSpacing.space3,
                    ),
                )
                ProductError(
                    state = state,
                    onRetry = { event(ProductsEvent.Retry) },
                    modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter),
                )
                state.categories.forEach { category ->
                    if (renamingId == category.id) {
                        Column(
                            Modifier.fillMaxWidth()
                                .padding(horizontal = BrandoraSpacing.phoneGutter),
                            verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                        ) {
                            Field(
                                value = renameValue,
                                change = { renameValue = it },
                                label = R.string.pm_category_name,
                                enabled = !state.busy,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
                            ) {
                                BrandoraTextButton(
                                    text = stringResource(R.string.pm_save),
                                    onClick = {
                                        renamingId = null
                                        event(ProductsEvent.RenameCategory(category.id, renameValue.trim()))
                                        renameValue = ""
                                    },
                                    enabled =
                                        !state.busy &&
                                            ProductRules.validCategoryName(renameValue.trim()),
                                )
                                BrandoraTextButton(
                                    text = stringResource(R.string.pm_cancel),
                                    onClick = {
                                        renamingId = null
                                        renameValue = ""
                                    },
                                    enabled = !state.busy,
                                )
                            }
                        }
                    } else {
                        BrandoraLedgerRow(
                            title = category.name,
                            trailing = {
                                BrandoraTextButton(
                                    text = stringResource(R.string.pm_rename),
                                    onClick = {
                                        renamingId = category.id
                                        renameValue = category.name
                                    },
                                    enabled = !state.busy,
                                )
                                BrandoraTextButton(
                                    text = stringResource(R.string.pm_delete),
                                    onClick = {
                                        confirmMessage = R.string.pm_confirm_category_delete
                                        confirmAction = {
                                            event(ProductsEvent.DeleteCategory(category.id))
                                        }
                                    },
                                    enabled = !state.busy,
                                    destructive = true,
                                )
                            },
                            showDivider = true,
                        )
                    }
                }
                if (state.categoryPage.hasMore) {
                    BrandoraTextButton(
                        text = stringResource(R.string.pm_more),
                        onClick = { event(ProductsEvent.MoreCategories) },
                        enabled = !state.busy,
                        modifier = Modifier.padding(horizontal = BrandoraSpacing.space4),
                    )
                }
                Field(
                    value = categoryName,
                    change = { categoryName = it },
                    label = R.string.pm_new_category,
                    enabled = !state.busy,
                    modifier = Modifier.padding(horizontal = BrandoraSpacing.phoneGutter),
                )
                BrandoraButton(
                    text = stringResource(R.string.pm_add_category),
                    onClick = {
                        event(ProductsEvent.CreateCategory(categoryName.trim()))
                        categoryName = ""
                    },
                    enabled =
                        !state.busy &&
                            state.businessId != null &&
                            ProductRules.validCategoryName(categoryName.trim()),
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = BrandoraSpacing.phoneGutter),
                )
            }
        }
    }

    val pendingConfirm = confirmAction
    if (pendingConfirm != null) {
        BrandoraDialog(
            title = stringResource(R.string.pm_confirm_title),
            onDismissRequest = { confirmAction = null },
            text = { Text(stringResource(confirmMessage)) },
            confirmButton = {
                BrandoraTextButton(
                    text = stringResource(confirmLabel(confirmMessage)),
                    onClick = {
                        confirmAction = null
                        pendingConfirm()
                    },
                    enabled = !state.busy,
                    destructive = confirmMessage == R.string.pm_confirm_category_delete,
                )
            },
            dismissButton = {
                BrandoraTextButton(
                    text = stringResource(R.string.pm_cancel),
                    onClick = { confirmAction = null },
                )
            },
        )
    }
}

@Composable
private fun ProductRow(
    product: Product,
    busy: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val price = product.basePrice
    BrandoraCard(onClick = if (!busy) onClick else null) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductThumbnail(product, size = BrandoraSpacing.space11)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BrandoraSpacing.space2),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BrandoraSpacing.space3),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    ProductStatusBadge(product)
                }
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
        }
    }
}

@Composable
private fun ProductThumbnail(product: Product, size: Dp = BrandoraSpacing.space10) {
    Box(
        modifier = Modifier.size(size)
            .clip(BrandoraShapes.md)
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentAlignment = Alignment.Center,
    ) {
        (product.images.firstOrNull { it.isMain } ?: product.images.firstOrNull())?.let { image ->
            AsyncImage(
                model = image.secureUrl,
                contentDescription = product.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Preview(name = "Browse / empty", showBackground = true)
@Composable
private fun ProductsBrowseEmptyPreview() {
    BrandoraTheme {
        ProductsBrowseScreen(
            state = ProductsState(
                businessId = "b",
                categories = listOf(Category("c1", "Dates"), Category("c2", "Nuts")),
                categoriesLoaded = true,
            ),
            event = {},
            onProductClick = {},
            onAddProduct = {},
            onImport = {},
        )
    }
}

@Preview(name = "Browse / filtered list", showBackground = true)
@Composable
private fun ProductsBrowseFilteredPreview() {
    BrandoraTheme {
        ProductsBrowseScreen(
            state = ProductsState(
                businessId = "b",
                categories = listOf(Category("c1", "Dates"), Category("c2", "Nuts")),
                categoriesLoaded = true,
                filter = CategoryFilter.Category("c1"),
                items = listOf(
                    Product(
                        "p1",
                        "b",
                        "Medjool Dates",
                        categoryId = "c1",
                        basePrice = "25.00",
                        isSellable = true,
                    ),
                    Product(
                        "p2",
                        "b",
                        "Deglet Noor",
                        categoryId = "c1",
                        isActive = false,
                    ),
                    Product(
                        "p3",
                        "b",
                        "Sample Pack",
                        categoryId = "c1",
                        isSellable = false,
                    ),
                ),
                pagination = PageInfo(hasMore = true, nextOffset = 20),
            ),
            event = {},
            onProductClick = {},
            onAddProduct = {},
            onImport = {},
        )
    }
}

@Preview(name = "Browse / category empty", showBackground = true)
@Composable
private fun ProductsBrowseCategoryEmptyPreview() {
    BrandoraTheme {
        ProductsBrowseScreen(
            state = ProductsState(
                businessId = "b",
                categories = listOf(Category("c1", "Dates")),
                categoriesLoaded = true,
                filter = CategoryFilter.Category("c1"),
            ),
            event = {},
            onProductClick = {},
            onAddProduct = {},
            onImport = {},
        )
    }
}

@Preview(name = "Browse / loading", showBackground = true)
@Composable
private fun ProductsBrowseLoadingPreview() {
    BrandoraTheme {
        ProductsBrowseScreen(
            state = ProductsState(businessId = "b", busy = true),
            event = {},
            onProductClick = {},
            onAddProduct = {},
            onImport = {},
        )
    }
}
