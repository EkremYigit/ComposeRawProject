package com.example.composerawproject.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.composerawproject.ui.cart.CartScreen
import com.example.composerawproject.ui.detail.PRODUCT_ID_ARG
import com.example.composerawproject.ui.detail.ProductDetailScreen
import com.example.composerawproject.ui.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val CART = "cart"
    const val PRODUCT_DETAIL = "product/{$PRODUCT_ID_ARG}"

    fun productDetail(productId: Int): String = "product/$productId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(route = Routes.HOME) {
            HomeScreen(
                onProductClick = { id -> navController.navigate(Routes.productDetail(id)) },
                onCartClick = { navController.navigate(Routes.CART) },
            )
        }
        composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument(PRODUCT_ID_ARG) { type = NavType.IntType }),
        ) {
            ProductDetailScreen(
                onBack = { navController.popBackStack() },
                onCartClick = { navController.navigate(Routes.CART) },
            )
        }
        composable(route = Routes.CART) {
            CartScreen(onBack = { navController.popBackStack() })
        }
    }
}
