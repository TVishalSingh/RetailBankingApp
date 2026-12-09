package com.my.retailbankingapp.data.repository

import com.my.retailbankingapp.data.remote.JsonPlaceholderApi
import com.my.retailbankingapp.data.remote.dto.UserDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultCustomerRepositoryTest {

    private val api: JsonPlaceholderApi = mockk()
    private val repository = DefaultCustomerRepository(api)

    @Test
    fun `fetchLoggedInCustomer returns first user mapped to domain model`() = runTest {
        coEvery { api.getUsers() } returns listOf(
            UserDto(id = 1, name = "Leanne Graham", username = "Bret", email = "leanne@example.com"),
            UserDto(id = 2, name = "Ervin Howell", username = "Antonette", email = "ervin@example.com"),
        )

        val result = repository.fetchLoggedInCustomer()

        assertTrue(result.isSuccess)
        val customer = result.getOrThrow()
        assertEquals(1, customer.id)
        assertEquals("Leanne Graham", customer.name)
        assertEquals("Bret", customer.username)
        assertEquals("leanne@example.com", customer.email)
    }

    @Test
    fun `fetchLoggedInCustomer returns failure when api call fails`() = runTest {
        coEvery { api.getUsers() } throws RuntimeException("Network error")

        val result = repository.fetchLoggedInCustomer()

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `fetchLoggedInCustomer returns failure when api returns no users`() = runTest {
        coEvery { api.getUsers() } returns emptyList()

        val result = repository.fetchLoggedInCustomer()

        assertTrue(result.isFailure)
        assertEquals("No customer data returned", result.exceptionOrNull()?.message)
    }
}
