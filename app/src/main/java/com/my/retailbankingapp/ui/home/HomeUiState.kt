package com.my.retailbankingapp.ui.home

import com.my.retailbankingapp.domain.model.BankAccount
import com.my.retailbankingapp.domain.model.Customer

data class HomeUiState(
    val isLoading: Boolean = false,
    val customer: Customer? = null,
    val accounts: List<BankAccount> = emptyList(),
    val errorMessage: String? = null,
    val selectedAccount: BankAccount? = null,
)
