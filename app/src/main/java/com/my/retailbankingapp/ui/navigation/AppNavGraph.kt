package com.my.retailbankingapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.my.retailbankingapp.AppContainer
import com.my.retailbankingapp.ui.login.LoginScreen
import com.my.retailbankingapp.ui.login.LoginViewModel
import com.my.retailbankingapp.ui.splash.SplashScreen

@Composable
fun AppNavGraph(appContainer: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH,
    ) {
        composable(AppRoutes.SPLASH) {
            SplashScreen(
                onFinished = {
                    val destination = if (appContainer.sessionManager.isLoggedIn.value) {
                        AppRoutes.MAIN
                    } else {
                        AppRoutes.LOGIN
                    }
                    navController.navigate(destination) {
                        popUpTo(AppRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = LoginViewModel.factory(
                    authRepository = appContainer.authRepository,
                    sessionManager = appContainer.sessionManager,
                )
            )
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(AppRoutes.MAIN) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(AppRoutes.MAIN) {
            MainScreen(
                appContainer = appContainer,
                onLogout = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.MAIN) { inclusive = true }
                    }
                },
            )
        }
    }
}
