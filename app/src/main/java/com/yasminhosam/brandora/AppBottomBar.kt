package com.yasminhosam.brandora

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.yasminhosam.brandora.core.navigation.Routes
import com.yasminhosam.brandora.core.ui.components.BrandoraBottomBar
import com.yasminhosam.brandora.core.ui.components.BrandoraDestination

/**
 * The four top-level destinations, in bar order:
 * Home answers "what needs attention today?", Dashboard answers "how is the business doing?".
 * Chats and Customers are secondary surfaces reached from Home, not tabs.
 */
private data class TopLevelTab(val route: String, val labelRes: Int, val icon: ImageVector)

private val tabs = listOf(
    TopLevelTab(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
    TopLevelTab(Routes.ORDERS, R.string.nav_orders, Icons.AutoMirrored.Filled.List),
    TopLevelTab(Routes.PRODUCTS, R.string.nav_products, Icons.Filled.ShoppingCart),
    TopLevelTab(Routes.DASHBOARD, R.string.nav_dashboard, Icons.Filled.DateRange),
)

private val topLevelRoutes = setOf(
    Routes.HOME,
    Routes.ORDERS,
    Routes.ORDERS_LIST,
    Routes.PRODUCTS,
    Routes.PRODUCTS_BROWSE,
    Routes.DASHBOARD,
)

/** The bar is visible only when the current screen is one of the top-level tab list roots. */
fun NavDestination?.isTopLevel(): Boolean =
    this?.route in topLevelRoutes

private val DefaultBottomBarVisible = mutableStateOf(true)

/**
 * Whether a top-level tab currently shows the bar. Detail, inventory and both editors are
 * compose state inside the single products destination, so [isTopLevel] cannot see them —
 * ProductsRoute writes this and BrandoraRoot reads it. Reset to true when leaving products.
 *
 * Phase 3 removes this once product detail becomes a real navigation destination.
 */
val LocalBottomBarVisible = staticCompositionLocalOf<MutableState<Boolean>> { DefaultBottomBarVisible }

@Composable
fun AppBottomBar(nav: NavHostController) {
    val backStackEntry by nav.currentBackStackEntryAsState()
    val current = backStackEntry?.destination
    val destinations = tabs.map { tab ->
        BrandoraDestination(
            route = tab.route,
            label = stringResource(tab.labelRes),
            icon = tab.icon,
        )
    }
    val currentRoute = tabs
        .firstOrNull { tab -> current?.hierarchy?.any { it.route == tab.route } == true }
        ?.route

    BrandoraBottomBar(
        destinations = destinations,
        currentRoute = currentRoute,
        onSelect = { destination ->
            if (destination.route == currentRoute && current?.route != destination.route) {
                nav.popBackStack(destination.route, inclusive = false)
            } else {
                nav.navigate(destination.route) {
                    // Keep one copy of each tab and remember its state.
                    popUpTo(Routes.HOME) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
    )
}
