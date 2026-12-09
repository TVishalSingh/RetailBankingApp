package com.my.retailbankingapp.data.repository

import com.my.retailbankingapp.domain.model.BankAccount

class AccountsRepository {
    fun getAccounts(): List<BankAccount> = listOf(
        BankAccount(type = "Current Account", maskedNumber = "**** 1234", balance = "£5,250.00"),
        BankAccount(type = "Savings Account", maskedNumber = "**** 5678", balance = "£12,750.00"),
        BankAccount(type = "Credit Card", maskedNumber = "**** 9012", balance = "£1,200.00"),
    )
}
