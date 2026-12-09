package com.my.retailbankingapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.my.retailbankingapp.AppContainer
import com.my.retailbankingapp.ui.cards.CardsScreen
import com.my.retailbankingapp.ui.home.HomeScreen
import com.my.retailbankingapp.ui.home.HomeViewModel
import com.my.retailbankingapp.ui.payments.PaymentsScreen
import com.my.retailbankingapp.ui.profile.ProfileScreen

private data class BottomNavItem(
    val tab: MainTab,
    val icon: ImageVector,
)

@Composable
fun MainScreen(
    appContainer: AppContainer,
    onLogout: () -> Unit,
) {
    val tabNavController = rememberNavController()
    val items = listOf(
        BottomNavItem(MainTab.HOME, Icons.Filled.Home),
        BottomNavItem(MainTab.PAYMENTS, Icons.Filled.Payments),
        BottomNavItem(MainTab.CARDS, Icons.Filled.CreditCard),
        BottomNavItem(MainTab.PROFILE, Icons.Filled.Person),
    )

    // Scoped to MainScreen so data is fetched once and shared (e.g. Profile) without repeats.
    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(
            customerRepository = appContainer.customerRepository,
            accountsRepository = appContainer.accountsRepository,
        )
    )
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val loggedInUsername by appContainer.sessionManager.username.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.tab.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            tabNavController.navigate(item.tab.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.tab.label) },
                        label = { Text(item.tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = MainTab.HOME.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(MainTab.HOME.route) {
                HomeScreen(viewModel = homeViewModel)
            }
            composable(MainTab.PAYMENTS.route) {
                PaymentsScreen()
            }
            composable(MainTab.CARDS.route) {
                CardsScreen()
            }
            composable(MainTab.PROFILE.route) {
                ProfileScreen(
                    customer = homeUiState.customer,
                    loggedInUsername = loggedInUsername,
                    onLogout = {
                        appContainer.sessionManager.clear()
                        onLogout()
                    },
                )
            }
        }
    }
}
