package com.my.retailbankingapp.data.repository

import com.my.retailbankingapp.data.remote.JsonPlaceholderApi
import com.my.retailbankingapp.domain.model.Customer

class DefaultCustomerRepository(
    private val api: JsonPlaceholderApi,
) : CustomerRepository {

    override suspend fun fetchLoggedInCustomer(): Result<Customer> = runCatching {
        val users = api.getUsers()
        val user = users.firstOrNull() ?: error("No customer data returned")
        Customer(
            id = user.id,
            name = user.name,
            username = user.username,
            email = user.email,
        )
    }
}
