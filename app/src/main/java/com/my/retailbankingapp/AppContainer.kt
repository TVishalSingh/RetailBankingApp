package com.my.retailbankingapp

import android.content.Context
import com.my.retailbankingapp.data.auth.AuthRepository
import com.my.retailbankingapp.data.auth.FakeAuthRepository
import com.my.retailbankingapp.data.remote.JsonPlaceholderApi
import com.my.retailbankingapp.data.repository.AccountsRepository
import com.my.retailbankingapp.data.repository.CustomerRepository
import com.my.retailbankingapp.data.repository.DefaultCustomerRepository
import com.my.retailbankingapp.data.session.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Simple manual dependency container. Keeps construction explicit and makes dependencies
 * easy to replace in tests (ViewModels take interfaces/fakes via constructor).
 */
class AppContainer(context: Context) {
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api: JsonPlaceholderApi = retrofit.create(JsonPlaceholderApi::class.java)

    val sessionManager: SessionManager = SessionManager(context)
    val authRepository: AuthRepository = FakeAuthRepository()
    val customerRepository: CustomerRepository = DefaultCustomerRepository(api)
    val accountsRepository: AccountsRepository = AccountsRepository()
}
