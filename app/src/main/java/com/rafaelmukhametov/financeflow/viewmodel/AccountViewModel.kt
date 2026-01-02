package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.AccountEntity
import com.rafaelmukhametov.financeflow.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AccountViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AccountRepository = (application as FinanceFlowApplication).accountRepository
    
    private val _accounts = MutableStateFlow<List<AccountEntity>>(emptyList())
    val accounts: StateFlow<List<AccountEntity>> = _accounts.asStateFlow()
    
    private val _selectedAccount = MutableStateFlow<AccountEntity?>(null)
    val selectedAccount: StateFlow<AccountEntity?> = _selectedAccount.asStateFlow()
    
    val isLoading = MutableStateFlow(false)
    
    init {
        fetchAccounts()
    }
    
    fun fetchAccounts() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllAccounts().collect { accountList ->
                _accounts.value = accountList
                if (_selectedAccount.value == null && accountList.isNotEmpty()) {
                    _selectedAccount.value = accountList.first()
                }
            }
            isLoading.value = false
        }
    }
    
    fun selectAccount(account: AccountEntity) {
        _selectedAccount.value = account
    }
    
    suspend fun addAccount(
        name: String,
        balance: Double,
        icon: String,
        colorHex: String
    ) {
        val account = AccountEntity(
            name = name,
            balance = balance,
            icon = icon,
            colorHex = colorHex
        )
        repository.insertAccount(account)
    }
    
    suspend fun updateAccount(
        account: AccountEntity,
        name: String,
        icon: String,
        colorHex: String
    ) {
        val updatedAccount = account.copy(
            name = name,
            icon = icon,
            colorHex = colorHex
        )
        repository.updateAccount(updatedAccount)
    }
    
    suspend fun deleteAccount(account: AccountEntity) {
        repository.deleteAccount(account)
    }
    
    fun getTotalBalance(): Double {
        return _accounts.value.sumOf { it.balance }
    }
}


