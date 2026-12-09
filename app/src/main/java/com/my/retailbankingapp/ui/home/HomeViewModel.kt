package com.my.retailbankingapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.my.retailbankingapp.data.repository.AccountsRepository
import com.my.retailbankingapp.data.repository.CustomerRepository
import com.my.retailbankingapp.domain.model.BankAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val customerRepository: CustomerRepository,
    private val accountsRepository: AccountsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadCustomer()
    }

    fun loadCustomer() {
        // Avoid duplicate in-flight requests.
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = customerRepository.fetchLoggedInCustomer()
            result.fold(
                onSuccess = { customer ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            customer = customer,
                            accounts = accountsRepository.getAccounts(),
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message
                                ?: "Unable to load account information. Please try again.",
                        )
                    }
                },
            )
        }
    }

    fun onAccountSelected(account: BankAccount) {
        _uiState.update { it.copy(selectedAccount = account) }
    }

    fun dismissAccountDetails() {
        _uiState.update { it.copy(selectedAccount = null) }
    }

    companion object {
        fun factory(
            customerRepository: CustomerRepository,
            accountsRepository: AccountsRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(customerRepository, accountsRepository) as T
            }
        }
    }
}
