package com.my.retailbankingapp.domain.model

data class BankAccount(
    val type: String,
    val maskedNumber: String,
    val balance: String,
)
