package com.my.retailbankingapp.data.remote

import com.my.retailbankingapp.data.remote.dto.UserDto
import retrofit2.http.GET

interface JsonPlaceholderApi {
    @GET("users")
    suspend fun getUsers(): List<UserDto>
}
