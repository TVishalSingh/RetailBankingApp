package com.my.retailbankingapp.ui.login

import com.my.retailbankingapp.data.auth.FakeAuthRepository
import com.my.retailbankingapp.data.session.SessionManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {

    private val sessionManager = SessionManager()
    private val viewModel = LoginViewModel(
        authRepository = FakeAuthRepository(),
        sessionManager = sessionManager,
    )

    @Test
    fun `login shows validation errors when fields are blank`() {
        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals("Username is required", state.usernameError)
        assertEquals("Password is required", state.passwordError)
        assertFalse(state.isLoginSuccessful)
    }

    @Test
    fun `login succeeds for valid credentials and updates session`() {
        viewModel.onUsernameChanged("testuser")
        viewModel.onPasswordChanged("Password123")

        viewModel.login()

        val state = viewModel.uiState.value
        assertTrue(state.isLoginSuccessful)
        assertNull(state.generalError)
        assertTrue(sessionManager.isLoggedIn.value)
        assertEquals("testuser", sessionManager.username.value)
    }

    @Test
    fun `login shows error for invalid credentials`() {
        viewModel.onUsernameChanged("testuser")
        viewModel.onPasswordChanged("bad-password")

        viewModel.login()

        val state = viewModel.uiState.value
        assertFalse(state.isLoginSuccessful)
        assertEquals("Invalid username or password", state.generalError)
        assertFalse(sessionManager.isLoggedIn.value)
    }
}
