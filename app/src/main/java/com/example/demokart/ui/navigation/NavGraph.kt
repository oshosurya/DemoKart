package com.example.demokart.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.demokart.model.Product
import com.example.demokart.ui.screens.CartScreen
import com.example.demokart.ui.screens.CheckoutScreen
import com.example.demokart.ui.screens.LoginScreen
import com.example.demokart.ui.screens.OrderConfirmedScreen
import com.example.demokart.ui.screens.ProductDetailScreen
import com.example.demokart.ui.screens.ProductListScreen
import com.example.demokart.ui.viewmodels.CartViewModel
import com.example.demokart.ui.viewmodels.LoginViewModel

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    userId: Int = 1,
) {
    val cartViewModel: CartViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = hiltViewModel()

            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.ProductList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ProductList.route) {
            ProductListScreen(
                cartViewModel = cartViewModel,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.ProductList.route) { inclusive = true }
                    }
                },
                onCartClick = {
                    navController.navigate(Screen.Cart.route)
                },
                onProductClick = { product ->
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("product", product)

                    navController.navigate(Screen.ProductDetail.route)
                }
            )
        }

        composable(Screen.ProductDetail.route) {
            val product = navController
                .previousBackStackEntry
                ?.savedStateHandle
                ?.get<Product>("product")

            if (product == null) {
                Text("Error: Product not found")
            } else {
                ProductDetailScreen(
                    product = product,
                    cartViewModel = cartViewModel,
                    onBackClick = { navController.popBackStack() },
                    onCartClick = { navController.navigate(Screen.Cart.route) },
                )
            }
        }

        composable(Screen.Cart.route) {
            CartScreen(
                cartViewModel = cartViewModel,
                onBack = { navController.popBackStack() },
                onPlaceOrder = {navController.navigate(Screen.Checkout.createRoute(it))}
            )
        }

        composable(
            route = Screen.Checkout.route,
            arguments = listOf(navArgument("total") { type = NavType.FloatType })
        ) { backStackEntry ->
            val total = backStackEntry.arguments?.getFloat("total")?.toDouble() ?: 0.0
            CheckoutScreen(
                userId = userId,
                onBack = { navController.popBackStack() },
                total = total,
                onPlaceOrder = { navController.navigate(Screen.OrderConfirmed.route)},
                cartViewModel = cartViewModel
            )
        }

        composable(Screen.OrderConfirmed.route) {
            OrderConfirmedScreen(
                onContinueShopping = {
                    navController.navigate(Screen.ProductList.route) {
                        popUpTo(Screen.Checkout.route) { inclusive = true }
                    }
                }
            )
        }
    }
}






