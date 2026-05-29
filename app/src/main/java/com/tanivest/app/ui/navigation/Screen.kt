package com.tanivest.app.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Portfolio : Screen("portfolio")
    object Account : Screen("account")
    object FundingList : Screen("funding_list")
    object FundingDetail : Screen("funding_detail/{projectId}") {
        fun createRoute(projectId: String) = "funding_detail/$projectId"
    }
    object Checkout : Screen("checkout/{projectId}") {
        fun createRoute(projectId: String) = "checkout/$projectId"
    }
    object Deposit : Screen("deposit")
    object News : Screen("news")
    object HistoryDetail : Screen("history_detail/{transactionId}") {
        fun createRoute(transactionId: String) = "history_detail/$transactionId"
    }
}
