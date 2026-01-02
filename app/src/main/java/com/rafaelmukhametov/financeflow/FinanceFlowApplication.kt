package com.rafaelmukhametov.financeflow

import android.app.Application
import com.rafaelmukhametov.financeflow.data.DefaultCategories
import com.rafaelmukhametov.financeflow.data.database.FinanceFlowDatabase
import com.rafaelmukhametov.financeflow.data.repository.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FinanceFlowApplication : Application() {
    val database by lazy { FinanceFlowDatabase.getDatabase(this) }
    
    val transactionRepository by lazy { TransactionRepository(database.transactionDao()) }
    val categoryRepository by lazy { CategoryRepository(database.categoryDao()) }
    val accountRepository by lazy { AccountRepository(database.accountDao()) }
    val tagRepository by lazy { TagRepository(database.tagDao()) }
    val budgetRepository by lazy { BudgetRepository(database.budgetDao()) }
    val goalRepository by lazy { GoalRepository(database.goalDao()) }
    val templateRepository by lazy { TemplateRepository(database.templateDao()) }
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    
    override fun onCreate() {
        super.onCreate()
        initializeDefaultCategories()
        initializeDefaultAccount()
    }
    
    private fun initializeDefaultCategories() {
        applicationScope.launch {
            val categories = categoryRepository.getAllCategories()
            categories.collect { existingCategories ->
                if (existingCategories.isEmpty()) {
                    categoryRepository.insertCategories(DefaultCategories.categories)
                    return@collect
                }
            }
        }
    }
    
    private fun initializeDefaultAccount() {
        applicationScope.launch {
            val accounts = accountRepository.getAllAccounts()
            accounts.collect { existingAccounts ->
                if (existingAccounts.isEmpty()) {
                    accountRepository.insertAccount(
                        com.rafaelmukhametov.financeflow.data.entity.AccountEntity(
                            name = "Main Account",
                            balance = 0.0,
                            icon = "creditcard.fill",
                            colorHex = "#2196F3"
                        )
                    )
                    return@collect
                }
            }
        }
    }
}

