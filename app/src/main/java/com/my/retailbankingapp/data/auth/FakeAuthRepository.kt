package com.my.retailbankingapp.data.auth

class FakeAuthRepository : AuthRepository {

    override fun login(username: String, password: String): Result<Unit> {
        return if (username == VALID_USERNAME && password == VALID_PASSWORD) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Invalid username or password"))
        }
    }

    companion object {
        const val VALID_USERNAME = "testuser"
        const val VALID_PASSWORD = "Password123"
    }
}
