package com.my.retailbankingapp.ui.navigation

object AppRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val MAIN = "main"
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    PAYMENTS("payments", "Payments"),
    CARDS("cards", "Cards"),
    PROFILE("profile", "Profile"),
}
