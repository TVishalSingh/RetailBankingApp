package com.my.retailbankingapp.data.repository

import com.my.retailbankingapp.domain.model.Customer

interface CustomerRepository {
    suspend fun fetchLoggedInCustomer(): Result<Customer>
}
