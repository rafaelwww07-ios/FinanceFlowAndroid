package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.BudgetEntity
import com.rafaelmukhametov.financeflow.data.model.BudgetPeriod
import com.rafaelmukhametov.financeflow.data.repository.BudgetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import java.util.Calendar
import java.util.Date

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BudgetRepository = (application as FinanceFlowApplication).budgetRepository
    private val transactionRepository = (application as FinanceFlowApplication).transactionRepository
    
    private val _budgets = MutableStateFlow<List<BudgetEntity>>(emptyList())
    val budgets: StateFlow<List<BudgetEntity>> = _budgets.asStateFlow()
    
    val isLoading = MutableStateFlow(false)
    
    init {
        fetchBudgets()
    }
    
    fun fetchBudgets() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllBudgets().collect { budgetList ->
                _budgets.value = budgetList
            }
            isLoading.value = false
        }
    }
    
    suspend fun addBudget(
        categoryId: String,
        amount: Double,
        period: BudgetPeriod
    ) {
        val budget = BudgetEntity(
            categoryId = categoryId,
            amount = amount,
            period = period.value
        )
        repository.insertBudget(budget)
    }
    
    suspend fun updateBudget(
        budget: BudgetEntity,
        amount: Double,
        period: BudgetPeriod
    ) {
        val updatedBudget = budget.copy(
            amount = amount,
            period = period.value
        )
        repository.updateBudget(updatedBudget)
    }
    
    suspend fun deleteBudget(budget: BudgetEntity) {
        repository.deleteBudget(budget)
    }
    
    suspend fun getSpentAmount(budget: BudgetEntity): Double {
        val calendar = Calendar.getInstance()
        val now = Date()
        val startDate: Date
        
        val period = BudgetPeriod.fromString(budget.period)
        when (period) {
            BudgetPeriod.WEEKLY -> {
                calendar.time = now
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                startDate = calendar.time
            }
            BudgetPeriod.MONTHLY -> {
                calendar.time = now
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                startDate = calendar.time
            }
            BudgetPeriod.YEARLY -> {
                calendar.time = now
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                startDate = calendar.time
            }
        }
        
        return transactionRepository.getAllTransactions().first()
            .filter { transaction ->
                transaction.date >= startDate &&
                transaction.categoryId == budget.categoryId &&
                transaction.type == "expense"
            }
            .sumOf { it.amount }
    }
    
    suspend fun getProgress(budget: BudgetEntity): Float {
        val spent = getSpentAmount(budget)
        return if (budget.amount > 0) {
            (spent / budget.amount).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    
    suspend fun getRemainingAmount(budget: BudgetEntity): Double {
        val spent = getSpentAmount(budget)
        return budget.amount - spent
    }
}

