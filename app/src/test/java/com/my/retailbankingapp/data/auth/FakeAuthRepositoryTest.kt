package com.my.retailbankingapp.data.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAuthRepositoryTest {

    private val repository = FakeAuthRepository()

    @Test
    fun `login succeeds with valid mock credentials`() {
        val result = repository.login(username = "testuser", password = "Password123")

        assertTrue(result.isSuccess)
    }

    @Test
    fun `login fails with invalid credentials`() {
        val result = repository.login(username = "testuser", password = "wrong")

        assertTrue(result.isFailure)
        assertEquals("Invalid username or password", result.exceptionOrNull()?.message)
    }

    @Test
    fun `login fails when username is unknown`() {
        val result = repository.login(username = "someone", password = "Password123")

        assertTrue(result.isFailure)
    }
}
