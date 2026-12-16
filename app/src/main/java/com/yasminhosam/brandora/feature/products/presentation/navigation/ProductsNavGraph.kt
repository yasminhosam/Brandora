package com.yasminhosam.brandora.feature.products.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.yasminhosam.brandora.core.navigation.Routes
import com.yasminhosam.brandora.core.network.ApiParams
import com.yasminhosam.brandora.feature.products.presentation.ProductCreateDestination
import com.yasminhosam.brandora.feature.products.presentation.ProductDetailDestination
import com.yasminhosam.brandora.feature.products.presentation.ProductEditDestination
import com.yasminhosam.brandora.feature.products.presentation.ProductsBrowseDestination
import com.yasminhosam.brandora.feature.products.presentation.VariantCreateDestination
import com.yasminhosam.brandora.feature.products.presentation.VariantEditDestination
import com.yasminhosam.brandora.feature.products.presentation.VariantInventoryDestination

/**
 * Nested products graph behind the bottom-bar tab. Browse is the start destination; detail, the
 * product/variant editors and inventory are real destinations so back pops one screen at a time
 * and the bottom bar visibility is derived from [Routes.PRODUCTS_BROWSE] being top-level.
 */
fun NavGraphBuilder.productsGraph(
    nav: NavHostController,
    onImport: () -> Unit,
    onMessage: (String) -> Unit,
) {
    navigation(startDestination = Routes.PRODUCTS_BROWSE, route = Routes.PRODUCTS) {
        composable(Routes.PRODUCTS_BROWSE) {
            ProductsBrowseDestination(nav = nav, onImport = onImport)
        }
        composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(
                navArgument(ApiParams.PATH_PRODUCT_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            ProductDetailDestination(
                nav = nav,
                productId = entry.arguments?.getString(ApiParams.PATH_PRODUCT_ID).orEmpty(),
            )
        }
        composable(Routes.PRODUCT_CREATE) {
            ProductCreateDestination(nav = nav, onMessage = onMessage)
        }
        composable(
            route = Routes.PRODUCT_EDIT,
            arguments = listOf(
                navArgument(ApiParams.PATH_PRODUCT_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            ProductEditDestination(
                nav = nav,
                productId = entry.arguments?.getString(ApiParams.PATH_PRODUCT_ID).orEmpty(),
                onMessage = onMessage,
            )
        }
        composable(
            route = Routes.VARIANT_CREATE,
            arguments = listOf(
                navArgument(ApiParams.PATH_PRODUCT_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            VariantCreateDestination(
                nav = nav,
                productId = entry.arguments?.getString(ApiParams.PATH_PRODUCT_ID).orEmpty(),
                onMessage = onMessage,
            )
        }
        composable(
            route = Routes.VARIANT_EDIT,
            arguments = listOf(
                navArgument(ApiParams.PATH_PRODUCT_ID) { type = NavType.StringType },
                navArgument(ApiParams.PATH_VARIANT_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            VariantEditDestination(
                nav = nav,
                productId = entry.arguments?.getString(ApiParams.PATH_PRODUCT_ID).orEmpty(),
                variantId = entry.arguments?.getString(ApiParams.PATH_VARIANT_ID).orEmpty(),
                onMessage = onMessage,
            )
        }
        composable(
            route = Routes.VARIANT_INVENTORY,
            arguments = listOf(
                navArgument(ApiParams.PATH_PRODUCT_ID) { type = NavType.StringType },
                navArgument(ApiParams.PATH_VARIANT_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            VariantInventoryDestination(
                nav = nav,
                productId = entry.arguments?.getString(ApiParams.PATH_PRODUCT_ID).orEmpty(),
                variantId = entry.arguments?.getString(ApiParams.PATH_VARIANT_ID).orEmpty(),
            )
        }
    }
}
