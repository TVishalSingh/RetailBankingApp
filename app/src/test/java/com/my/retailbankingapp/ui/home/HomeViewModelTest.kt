package com.my.retailbankingapp.ui.home

import com.my.retailbankingapp.MainDispatcherRule
import com.my.retailbankingapp.data.repository.AccountsRepository
import com.my.retailbankingapp.data.repository.CustomerRepository
import com.my.retailbankingapp.domain.model.Customer
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val customerRepository: CustomerRepository = mockk()
    private val accountsRepository = AccountsRepository()

    @Test
    fun `loadCustomer populates customer and mock accounts on success`() = runTest {
        coEvery { customerRepository.fetchLoggedInCustomer() } returns Result.success(
            Customer(id = 1, name = "Leanne Graham", username = "Bret", email = "leanne@example.com")
        )

        val viewModel = HomeViewModel(customerRepository, accountsRepository)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("Leanne Graham", state.customer?.name)
        assertEquals(3, state.accounts.size)
        assertEquals("**** 1234", state.accounts[0].maskedNumber)
    }

    @Test
    fun `loadCustomer exposes error message on failure`() = runTest {
        coEvery { customerRepository.fetchLoggedInCustomer() } returns Result.failure(
            RuntimeException("Network error")
        )

        val viewModel = HomeViewModel(customerRepository, accountsRepository)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Network error", state.errorMessage)
        assertNull(state.customer)
        assertTrue(state.accounts.isEmpty())
    }
}
