package com.tanivest.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tanivest.app.ui.screens.auth.AuthViewModel
import com.tanivest.app.ui.screens.auth.LoginScreen
import com.tanivest.app.ui.screens.auth.RegisterScreen
import com.tanivest.app.ui.screens.home.HomeScreen
import com.tanivest.app.ui.screens.home.HomeViewModel
import com.tanivest.app.ui.screens.splash.SplashScreen

/**
 * NavGraph.kt — NavGraph utama yang diperbarui untuk Tahap 3.
 * Path: app/src/main/java/com/tanivest/app/ui/navigation/NavGraph.kt
 *
 * HomeViewModel dibuat di sini agar tetap hidup selama navigasi
 * antar bottom-nav items (tidak ter-reset saat berpindah tab).
 */
@Composable
fun TanivestNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    // Satu AuthViewModel untuk Login & Register
    val authViewModel = remember { AuthViewModel() }

    // HomeViewModel dibuat di sini agar tidak ter-recreate saat berpindah tab
    val homeViewModel: HomeViewModel = viewModel()

    NavHost(
        navController    = navController,
        startDestination = startDestination
    ) {

        // ── SPLASH ────────────────────────────────────────────────────────────
        composable(Screen.Splash.route) {
            SplashScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        // ── LOGIN ─────────────────────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(
                navController = navController,
                viewModel     = authViewModel
            )
        }

        // ── REGISTER ──────────────────────────────────────────────────────────
        composable(Screen.Register.route) {
            RegisterScreen(
                navController = navController,
                viewModel     = authViewModel
            )
        }

        // ── HOME ──────────────────────────────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                viewModel     = homeViewModel
            )
        }

        // ── PORTFOLIO (placeholder — Tahap selanjutnya) ───────────────────────
        composable(Screen.Portfolio.route) {
            // PortfolioScreen akan diisi di tahap berikutnya
        }

        // ── ACCOUNT (placeholder) ─────────────────────────────────────────────
        composable(Screen.Account.route) {
            // AccountScreen akan diisi di tahap berikutnya
        }

        // ── DEPOSIT (placeholder) ─────────────────────────────────────────────
        composable(Screen.Deposit.route) {
            // DepositScreen akan diisi di tahap berikutnya
        }

        // ── NEWS (placeholder) ────────────────────────────────────────────────
        composable(Screen.News.route) {
            // NewsScreen akan diisi di tahap berikutnya
        }

        // ── FUNDING LIST (placeholder) ────────────────────────────────────────
        composable(Screen.FundingList.route) {
            // FundingListScreen akan diisi di tahap berikutnya
        }

        // ── FUNDING DETAIL ────────────────────────────────────────────────────
        composable(
            route     = Screen.FundingDetail.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            // FundingDetailScreen(navController, projectId) — tahap berikutnya
        }

        // ── CHECKOUT ──────────────────────────────────────────────────────────
        composable(
            route     = Screen.Checkout.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            // CheckoutScreen(navController, projectId) — tahap berikutnya
        }

        // ── HISTORY DETAIL ────────────────────────────────────────────────────
        composable(
            route     = Screen.HistoryDetail.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
            // HistoryDetailScreen(navController, transactionId) — tahap berikutnya
        }
    }
}
