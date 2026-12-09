package com.my.retailbankingapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.my.retailbankingapp.data.auth.FakeAuthRepository
import com.my.retailbankingapp.data.session.SessionManager
import com.my.retailbankingapp.ui.login.LoginScreen
import com.my.retailbankingapp.ui.login.LoginViewModel
import com.my.retailbankingapp.ui.theme.RetailBankingAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_showsValidationErrorsWhenFieldsAreBlank() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sessionManager = SessionManager(context)
        sessionManager.clear()

        val viewModel = LoginViewModel(
            authRepository = FakeAuthRepository(),
            sessionManager = sessionManager,
        )

        composeTestRule.setContent {
            RetailBankingAppTheme {
                LoginScreen(viewModel = viewModel, onLoginSuccess = {})
            }
        }

        composeTestRule.onNodeWithText("Login").performClick()

        composeTestRule.onNodeWithText("Username is required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Password is required").assertIsDisplayed()
    }
}
