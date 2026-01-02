package com.rafaelmukhametov.financeflow.data.repository

import com.rafaelmukhametov.financeflow.data.dao.BudgetDao
import com.rafaelmukhametov.financeflow.data.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val budgetDao: BudgetDao) {
    fun getAllBudgets(): Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()
    
    suspend fun getBudgetById(id: String): BudgetEntity? = budgetDao.getBudgetById(id)
    
    fun getBudgetsByCategory(categoryId: String): Flow<List<BudgetEntity>> = 
        budgetDao.getBudgetsByCategory(categoryId)
    
    suspend fun insertBudget(budget: BudgetEntity) = budgetDao.insertBudget(budget)
    
    suspend fun updateBudget(budget: BudgetEntity) = budgetDao.updateBudget(budget)
    
    suspend fun deleteBudget(budget: BudgetEntity) = budgetDao.deleteBudget(budget)
}


