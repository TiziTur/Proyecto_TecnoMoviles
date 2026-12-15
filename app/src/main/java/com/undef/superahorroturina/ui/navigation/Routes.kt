// Direcciones de todas las pantallas de la app.
// Las que llevan {purchaseId} reciben ese dato en la ruta; createRoute() la arma con el valor real.
package com.undef.superahorroturina.ui.navigation

sealed class Routes(val route: String) {

    // Ingreso
    object Splash : Routes("splash")
    object Login : Routes("login")
    object Register : Routes("register")

    // Barra inferior
    object Home : Routes("home")
    object History : Routes("history")
    object Stats : Routes("stats")
    object Profile : Routes("profile")

    // Otras pantallas del menú
    object Settings : Routes("settings")
    object Chat : Routes("chat")
    object PriceComparison : Routes("price_comparison")

    // Compras
    object NewPurchase : Routes("new_purchase")
    object EditPurchase : Routes("edit_purchase/{purchaseId}") {
        fun createRoute(purchaseId: Int) = "edit_purchase/$purchaseId"
    }
    object PurchaseDetail : Routes("purchase_detail/{purchaseId}") {
        fun createRoute(purchaseId: Int) = "purchase_detail/$purchaseId"
    }
    object PurchaseComparison : Routes("purchase_comparison/{purchaseId}") {
        fun createRoute(purchaseId: Int) = "purchase_comparison/$purchaseId"
    }

    // Productos
    object NewProduct : Routes("new_product/{purchaseId}") {
        fun createRoute(purchaseId: Int) = "new_product/$purchaseId"
    }
    object EditProduct : Routes("edit_product/{purchaseId}/{productId}") {
        fun createRoute(purchaseId: Int, productId: Int) = "edit_product/$purchaseId/$productId"
    }
}
