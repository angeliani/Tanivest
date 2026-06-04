package com.tanivest.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tanivest.app.ui.screens.auth.AuthViewModel
import com.tanivest.app.ui.screens.auth.LoginScreen
import com.tanivest.app.ui.screens.auth.RegisterScreen
import com.tanivest.app.ui.screens.checkout.CheckoutScreen
import com.tanivest.app.ui.screens.deposit.DepositScreen
import com.tanivest.app.ui.screens.detail.DetailScreen
import com.tanivest.app.ui.screens.home.HomeScreen
import com.tanivest.app.ui.screens.home.HomeViewModel
import com.tanivest.app.ui.screens.listing.ListingScreen
import com.tanivest.app.ui.screens.news.NewsDetailScreen
import com.tanivest.app.ui.screens.news.NewsScreen
import com.tanivest.app.ui.screens.notification.NotificationScreen
import com.tanivest.app.ui.screens.portfolio.PortfolioScreen
import com.tanivest.app.ui.screens.profile.ProfileScreen
import com.tanivest.app.ui.screens.splash.SplashScreen

@Composable
fun TanivestNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    val authViewModel: AuthViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val logoutState by authViewModel.logoutState.collectAsStateWithLifecycle()

    LaunchedEffect(logoutState) {
        if (logoutState is AuthViewModel.LogoutState.Done) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
            authViewModel.resetLogoutState()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // SPLASH
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController, authViewModel = authViewModel)
        }

        // LOGIN
        composable(Screen.Login.route) {
            LoginScreen(navController = navController, viewModel = authViewModel)
        }

        // REGISTER
        composable(Screen.Register.route) {
            RegisterScreen(navController = navController, viewModel = authViewModel)
        }

        // HOME
        composable(Screen.Home.route) {
            HomeScreen(navController = navController, viewModel = homeViewModel)
        }

        // PORTOFOLIO
        composable(Screen.Portfolio.route) {
            PortfolioScreen(navController = navController)
        }

        // ACCOUNT
        composable(Screen.Account.route) {
            ProfileScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }

        // DEPOSIT
        composable(Screen.Deposit.route) {
            DepositScreen(navController = navController)
        }

        // FUNDING LIST
        composable(Screen.FundingList.route) {
            ListingScreen(navController = navController)
        }

        // FUNDING DETAIL
        composable(
            route     = Screen.FundingDetail.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            DetailScreen(navController = navController, projectId = projectId)
        }

        // CHECKOUT
        composable(
            route     = Screen.Checkout.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")?.toLongOrNull() ?: 0L
            CheckoutScreen(navController = navController, projectId = projectId)
        }

        // NEWS / BERITA
        composable(Screen.News.route) {
            NewsScreen(navController = navController)
        }

        // NEWS DETAIL
        composable(
            route     = Screen.NewsDetail.route,
            arguments = listOf(navArgument("newsId") { type = NavType.IntType })
        ) { backStackEntry ->
            val newsId = backStackEntry.arguments?.getInt("newsId") ?: 1
            NewsDetailScreen(navController = navController, newsId = newsId)
        }

        // NOTIFICATION
        composable(Screen.Notification.route) {
            NotificationScreen(navController = navController)
        }

        // HISTORY DETAIL
        composable(
            route     = Screen.HistoryDetail.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { _ -> }
    }
}