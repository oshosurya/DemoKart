package com.example.demokart.ui.navigation


sealed class Screen(val route: String) {
    object Login : Screen("login")
    object ProductList : Screen("product_list")
    object ProductDetail : Screen("product_detail")
    object Cart : Screen("cart")
    object Checkout : Screen("checkout/{total}") {
        fun createRoute(total: Double) = "checkout/$total"
    }
    object OrderConfirmed : Screen("order_confirmed")
}