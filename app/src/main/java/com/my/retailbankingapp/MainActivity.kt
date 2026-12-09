package com.my.retailbankingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.my.retailbankingapp.ui.navigation.AppNavGraph
import com.my.retailbankingapp.ui.theme.RetailBankingAppTheme

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        appContainer = AppContainer(applicationContext)
        enableEdgeToEdge()
        setContent {
            RetailBankingAppTheme {
                AppNavGraph(appContainer = appContainer)
            }
        }
    }
}
