package com.yasminhosam.brandora.feature.products.presentation

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.yasminhosam.brandora.R
import com.yasminhosam.brandora.core.navigation.Routes
import com.yasminhosam.brandora.core.ui.components.BrandoraEmptyState
import com.yasminhosam.brandora.core.ui.components.BrandoraErrorState
import com.yasminhosam.brandora.core.ui.components.BrandoraLoadingList
import com.yasminhosam.brandora.core.ui.components.BrandoraTopBar
import com.yasminhosam.brandora.core.ui.theme.BrandoraSpacing
import com.yasminhosam.brandora.feature.products.domain.CategoryFilter

/**
 * Destination-level route effects for the products graph. The [ProductsViewModel] is scoped to
 * the [Routes.PRODUCTS] graph entry so browse, detail, editors and inventory share one state
 * holder while each screen is a real navigation destination.
 */
@Composable
private fun productsGraphViewModel(nav: NavHostController): ProductsViewModel =
    hiltViewModel<ProductsViewModel>(
        viewModelStoreOwner = nav.getBackStackEntry(Routes.PRODUCTS),
    )

/** Clear/reload the browse list each time browse becomes the visible destination again. */
@Composable
internal fun ProductsBrowseDestination(
    nav: NavHostController,
    onImport: () -> Unit,
) {
    val viewModel = productsGraphViewModel(nav)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event = viewModel::onEvent
    var categoriesRequested by remember(state.businessId) { mutableStateOf(false) }

    LaunchedEffect(Unit) { event(ProductsEvent.BrowseRefresh) }
    // The chip row needs categories on first browse; fetched once per business, then cached.
    // Read the live UI state rather than the captured snapshot: BrowseRefresh may already
    // have marked the view model busy in this same composition.
    LaunchedEffect(state.busy, state.businessId, state.categoriesLoaded) {
        val current = viewModel.uiState.value
        if (
            !current.busy &&
                current.businessId != null &&
                !current.categoriesLoaded &&
                !categoriesRequested
        ) {
            categoriesRequested = true
            event(ProductsEvent.Categories)
        }
    }
    // Only reachable on browse with an active filter: clear it instead of leaving the list.
    BackHandler(enabled = state.filter != CategoryFilter.All) {
        if (!state.busy) event(ProductsEvent.Filter(null))
    }

    ProductsBrowseScreen(
        state = state,
        event = event,
        onProductClick = { id -> nav.navigate(Routes.product(id)) },
        onAddProduct = {
            event(ProductsEvent.NewProduct)
            nav.navigate(Routes.PRODUCT_CREATE)
        },
        onImport = onImport,
    )
}

@Composable
internal fun ProductDetailDestination(
    nav: NavHostController,
    productId: String,
) {
    val viewModel = productsGraphViewModel(nav)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event = viewModel::onEvent

    var openRequested by remember(productId, state.businessId) { mutableStateOf(false) }
    LaunchedEffect(productId, state.businessId, state.busy) {
        val current = viewModel.uiState.value
        if (
            !current.busy &&
                current.businessId != null &&
                !openRequested &&
                current.selected?.id != productId
        ) {
            openRequested = true
            event(ProductsEvent.Open(productId))
        }
    }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            if (uris.isNotEmpty()) event(ProductsEvent.Upload(uris))
        }

    ProductDetailScreen(
        state = state,
        productId = productId,
        event = event,
        onBack = { nav.popBackStack() },
        onEdit = { nav.navigate(Routes.productEdit(productId)) },
        onAddVariant = { nav.navigate(Routes.variantCreate(productId)) },
        onEditVariant = { variant -> nav.navigate(Routes.variantEdit(productId, variant.id)) },
        onInventory = { variant -> nav.navigate(Routes.inventory(productId, variant.id)) },
        onUpload = { picker.launch("image/*") },
    )
}

@Composable
internal fun ProductCreateDestination(
    nav: NavHostController,
    onMessage: (String) -> Unit,
) {
    val viewModel = productsGraphViewModel(nav)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event = viewModel::onEvent
    val savedMessage = stringResource(R.string.pm_saved)
    var ready by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        event(ProductsEvent.NewProduct)
        ready = true
    }
    LaunchedEffect(viewModel, savedMessage) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProductsEffect.Saved -> {
                    val productId = viewModel.uiState.value.selected?.id
                    if (productId != null) {
                        val currentId = nav.currentBackStackEntry?.destination?.id
                        nav.navigate(Routes.product(productId)) {
                            if (currentId != null) popUpTo(currentId) { inclusive = true }
                        }
                    } else {
                        nav.popBackStack()
                    }
                    onMessage(savedMessage)
                }
            }
        }
    }

    if (ready) {
        ProductEditor(
            state = state,
            onCancel = { nav.popBackStack() },
            event = event,
        )
    } else {
        // One frame while the graph-scoped selection clears for a new product.
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
    }
}

@Composable
internal fun ProductEditDestination(
    nav: NavHostController,
    productId: String,
    onMessage: (String) -> Unit,
) {
    val viewModel = productsGraphViewModel(nav)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event = viewModel::onEvent
    val savedMessage = stringResource(R.string.pm_saved)
    var openRequested by remember(productId, state.businessId) { mutableStateOf(false) }

    LaunchedEffect(productId, state.businessId, state.busy) {
        val current = viewModel.uiState.value
        if (
            !current.busy &&
                current.businessId != null &&
                !openRequested &&
                current.selected?.id != productId
        ) {
            openRequested = true
            event(ProductsEvent.Open(productId))
        }
    }
    LaunchedEffect(viewModel, savedMessage) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProductsEffect.Saved -> {
                    nav.popBackStack()
                    onMessage(savedMessage)
                }
            }
        }
    }

    val product = state.selected?.takeIf { it.id == productId }
    if (product == null) {
        ProductLoadGate(
            state = state,
            title = stringResource(R.string.pm_edit_product),
            onBack = { nav.popBackStack() },
            onRetry = { event(ProductsEvent.Retry) },
        )
    } else {
        ProductEditor(
            state = state,
            onCancel = { nav.popBackStack() },
            event = event,
        )
    }
}

@Composable
internal fun VariantCreateDestination(
    nav: NavHostController,
    productId: String,
    onMessage: (String) -> Unit,
) {
    val viewModel = productsGraphViewModel(nav)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event = viewModel::onEvent
    val savedMessage = stringResource(R.string.pm_variant_saved)
    var openRequested by remember(productId, state.businessId) { mutableStateOf(false) }

    LaunchedEffect(productId, state.businessId, state.busy) {
        val current = viewModel.uiState.value
        if (
            !current.busy &&
                current.businessId != null &&
                !openRequested &&
                current.selected?.id != productId
        ) {
            openRequested = true
            event(ProductsEvent.Open(productId))
        }
    }
    LaunchedEffect(viewModel, savedMessage) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProductsEffect.Saved -> {
                    nav.popBackStack()
                    onMessage(savedMessage)
                }
            }
        }
    }

    val product = state.selected?.takeIf { it.id == productId }
    if (product == null) {
        ProductLoadGate(
            state = state,
            title = stringResource(R.string.pm_add_variant),
            onBack = { nav.popBackStack() },
            onRetry = { event(ProductsEvent.Retry) },
        )
    } else {
        VariantEditor(
            product = product,
            initial = null,
            state = state,
            onCancel = { nav.popBackStack() },
            event = event,
        ) { id, draft ->
            event(ProductsEvent.SaveVariant(id, draft))
        }
    }
}

@Composable
internal fun VariantEditDestination(
    nav: NavHostController,
    productId: String,
    variantId: String,
    onMessage: (String) -> Unit,
) {
    val viewModel = productsGraphViewModel(nav)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event = viewModel::onEvent
    val savedMessage = stringResource(R.string.pm_variant_saved)
    var openRequested by remember(productId, state.businessId) { mutableStateOf(false) }

    LaunchedEffect(productId, state.businessId, state.busy) {
        val current = viewModel.uiState.value
        if (
            !current.busy &&
                current.businessId != null &&
                !openRequested &&
                current.selected?.id != productId
        ) {
            openRequested = true
            event(ProductsEvent.Open(productId))
        }
    }
    LaunchedEffect(viewModel, savedMessage) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProductsEffect.Saved -> {
                    nav.popBackStack()
                    onMessage(savedMessage)
                }
            }
        }
    }

    val product = state.selected?.takeIf { it.id == productId }
    val initial = product?.variants?.firstOrNull { it.id == variantId }
    when {
        product == null -> ProductLoadGate(
            state = state,
            title = stringResource(R.string.pm_edit_variant),
            onBack = { nav.popBackStack() },
            onRetry = { event(ProductsEvent.Retry) },
        )
        initial == null -> ProductMessageScreen(
            title = stringResource(R.string.pm_edit_variant),
            message = stringResource(R.string.error_variant_not_found),
            onBack = { nav.popBackStack() },
        )
        else -> VariantEditor(
            product = product,
            initial = initial,
            state = state,
            onCancel = { nav.popBackStack() },
            event = event,
        ) { id, draft ->
            event(ProductsEvent.SaveVariant(id, draft))
        }
    }
}

@Composable
internal fun VariantInventoryDestination(
    nav: NavHostController,
    productId: String,
    variantId: String,
) {
    val viewModel = productsGraphViewModel(nav)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event = viewModel::onEvent

    var openRequested by remember(productId, state.businessId) { mutableStateOf(false) }
    LaunchedEffect(productId, state.businessId, state.busy) {
        val current = viewModel.uiState.value
        if (
            !current.busy &&
                current.businessId != null &&
                !openRequested &&
                current.selected?.id != productId
        ) {
            openRequested = true
            event(ProductsEvent.Open(productId))
        }
    }
    var historyRequested by remember(productId, variantId, state.businessId) {
        mutableStateOf(false)
    }
    LaunchedEffect(state.selected?.id, state.busy, state.error == null, variantId) {
        val current = viewModel.uiState.value
        if (
            current.selected?.id == productId &&
                !current.busy &&
                !historyRequested
        ) {
            historyRequested = true
            event(ProductsEvent.History(variantId))
        }
    }

    val product = state.selected?.takeIf { it.id == productId }
    if (product == null) {
        ProductLoadGate(
            state = state,
            title = stringResource(R.string.pm_inventory),
            onBack = { nav.popBackStack() },
            onRetry = { event(ProductsEvent.Retry) },
        )
    } else {
        VariantInventoryScreen(
            state = state,
            productId = productId,
            variantId = variantId,
            event = event,
            onBack = { nav.popBackStack() },
        )
    }
}

@Composable
private fun ProductLoadGate(
    state: ProductsState,
    title: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    BackHandler(enabled = state.busy) {}
    Column(
        Modifier.fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        BrandoraTopBar(
            title = title,
            onBack = { if (!state.busy) onBack() },
            showDivider = true,
        )
        val error = state.error
        when {
            state.businessId == null ->
                BrandoraEmptyState(
                    title = stringResource(R.string.pm_business_required),
                    modifier = Modifier.fillMaxSize(),
                )
            error != null && !state.busy ->
                BrandoraErrorState(
                    title = stringResource(ProductsErrorMapper.messageRes(error)),
                    onRetry = onRetry,
                    onBack = onBack,
                    modifier = Modifier.fillMaxSize(),
                )
            else ->
                BrandoraLoadingList(
                    rows = 4,
                    showLeading = false,
                    modifier = Modifier.fillMaxSize().padding(top = BrandoraSpacing.space4),
                )
        }
    }
}

@Composable
private fun ProductMessageScreen(
    title: String,
    message: String,
    onBack: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        BrandoraTopBar(title = title, onBack = onBack, showDivider = true)
        BrandoraErrorState(
            title = message,
            onBack = onBack,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
