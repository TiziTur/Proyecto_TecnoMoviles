// Mapa de navegación: qué pantalla se muestra en cada ruta y a dónde se puede ir desde ahí.
package com.undef.superahorroturina.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.undef.superahorroturina.ui.screens.auth.LoginScreen
import com.undef.superahorroturina.ui.screens.auth.RegisterScreen
import com.undef.superahorroturina.ui.screens.chat.ChatScreen
import com.undef.superahorroturina.ui.screens.history.HistoryScreen
import com.undef.superahorroturina.ui.screens.home.HomeScreen
import com.undef.superahorroturina.ui.screens.prices.PriceComparisonScreen
import com.undef.superahorroturina.ui.screens.product.ProductFormScreen
import com.undef.superahorroturina.ui.screens.profile.ProfileScreen
import com.undef.superahorroturina.ui.screens.purchase.NewPurchaseScreen
import com.undef.superahorroturina.ui.screens.purchase.PurchaseComparisonScreen
import com.undef.superahorroturina.ui.screens.purchase.PurchaseDetailScreen
import com.undef.superahorroturina.ui.screens.settings.SettingsScreen
import com.undef.superahorroturina.ui.screens.splash.SplashScreen
import com.undef.superahorroturina.ui.screens.stats.StatsScreen

// openPrices = true cuando la app se abrió tocando una notificación de ahorro.
@Composable
fun NavGraph(navController: NavHostController, openPrices: Boolean) {

    // Volver a la pantalla anterior.
    val goBack: () -> Unit = { navController.popBackStack() }

    // Ir a una pantalla borrando todas las anteriores.
    // Así, después de entrar, el botón "atrás" no vuelve al login.
    val startFrom: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }
    val goToLogin = { startFrom(Routes.Login.route) }
    val goToHome = {
        startFrom(Routes.Home.route)
        if (openPrices) navController.navigate(Routes.PriceComparison.route)
    }

    // Cambiar de pestaña en la barra inferior. Todas quedan encima de Inicio.
    val goToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.Home.route)
            launchSingleTop = true
        }
    }

    val goToPurchase: (Int) -> Unit = { id ->
        navController.navigate(Routes.PurchaseDetail.createRoute(id))
    }

    // Datos que viajan en la ruta. Cada ViewModel los lee con SavedStateHandle.
    val purchaseIdArgument = navArgument("purchaseId") { type = NavType.IntType }
    val productIdArgument = navArgument("productId") { type = NavType.IntType }

    NavHost(
        navController = navController,
        startDestination = Routes.Splash.route,
        enterTransition = { fadeIn(tween(250)) },
        exitTransition = { fadeOut(tween(250)) }
    ) {
        // ── Ingreso ─────────────────────────────────────
        composable(Routes.Splash.route) {
            SplashScreen(onLoggedIn = goToHome, onLoggedOut = goToLogin)
        }
        composable(Routes.Login.route) {
            LoginScreen(
                onLoginSuccess = goToHome,
                onRegisterClick = { navController.navigate(Routes.Register.route) }
            )
        }
        composable(Routes.Register.route) {
            RegisterScreen(onRegisterSuccess = goToHome, onBack = goBack)
        }

        // ── Barra inferior ──────────────────────────────
        composable(Routes.Home.route) {
            HomeScreen(
                onTabClick = goToTab,
                onNewPurchaseClick = { navController.navigate(Routes.NewPurchase.route) },
                onPurchaseClick = goToPurchase,
                onSettingsClick = { navController.navigate(Routes.Settings.route) },
                onChatClick = { navController.navigate(Routes.Chat.route) },
                onPricesClick = { navController.navigate(Routes.PriceComparison.route) },
                onLogout = goToLogin
            )
        }
        composable(Routes.History.route) {
            HistoryScreen(onTabClick = goToTab, onPurchaseClick = goToPurchase)
        }
        composable(Routes.Stats.route) {
            StatsScreen(onTabClick = goToTab)
        }
        composable(Routes.Profile.route) {
            ProfileScreen(onTabClick = goToTab)
        }

        // ── Menú ────────────────────────────────────────
        composable(Routes.Settings.route) { SettingsScreen(onBack = goBack) }
        composable(Routes.Chat.route) { ChatScreen(onBack = goBack) }
        composable(Routes.PriceComparison.route) { PriceComparisonScreen(onBack = goBack) }

        // ── Compras ─────────────────────────────────────
        composable(Routes.NewPurchase.route) {
            NewPurchaseScreen(
                onBack = goBack,
                onSaved = { id ->
                    // Va al detalle de la compra nueva y saca el formulario del medio.
                    navController.navigate(Routes.PurchaseDetail.createRoute(id)) {
                        popUpTo(Routes.NewPurchase.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.EditPurchase.route, arguments = listOf(purchaseIdArgument)) {
            NewPurchaseScreen(onBack = goBack, onSaved = { goBack() })
        }
        composable(Routes.PurchaseDetail.route, arguments = listOf(purchaseIdArgument)) {
            PurchaseDetailScreen(
                onBack = goBack,
                onEditClick = { id -> navController.navigate(Routes.EditPurchase.createRoute(id)) },
                onCompareClick = { id -> navController.navigate(Routes.PurchaseComparison.createRoute(id)) },
                onAddProductClick = { id -> navController.navigate(Routes.NewProduct.createRoute(id)) },
                onEditProductClick = { id, productId ->
                    navController.navigate(Routes.EditProduct.createRoute(id, productId))
                }
            )
        }
        composable(Routes.PurchaseComparison.route, arguments = listOf(purchaseIdArgument)) {
            PurchaseComparisonScreen(onBack = goBack)
        }

        // ── Productos ───────────────────────────────────
        composable(Routes.NewProduct.route, arguments = listOf(purchaseIdArgument)) {
            ProductFormScreen(onBack = goBack)
        }
        composable(
            Routes.EditProduct.route,
            arguments = listOf(purchaseIdArgument, productIdArgument)
        ) {
            ProductFormScreen(onBack = goBack)
        }
    }
}
