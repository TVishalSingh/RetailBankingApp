package com.my.retailbankingapp.data.auth

interface AuthRepository {
    fun login(username: String, password: String): Result<Unit>
}
