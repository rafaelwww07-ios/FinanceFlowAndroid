package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.CategoryEntity
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

data class ChartDataPoint(
    val date: Date,
    val income: Double,
    val expense: Double
)

data class CategoryStat(
    val category: CategoryEntity,
    val amount: Double,
    val percentage: Double
)

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {
    private val transactionRepository = (application as FinanceFlowApplication).transactionRepository
    private val categoryRepository = (application as FinanceFlowApplication).categoryRepository
    
    private val _selectedPeriod = MutableStateFlow(StatisticsPeriod.MONTH)
    val selectedPeriod: StateFlow<StatisticsPeriod> = _selectedPeriod.asStateFlow()
    
    private val _chartData = MutableStateFlow<List<ChartDataPoint>>(emptyList())
    val chartData: StateFlow<List<ChartDataPoint>> = _chartData.asStateFlow()
    
    private val _categoryStats = MutableStateFlow<List<CategoryStat>>(emptyList())
    val categoryStats: StateFlow<List<CategoryStat>> = _categoryStats.asStateFlow()
    
    private val _transactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    
    init {
        loadTransactions()
    }
    
    private fun loadTransactions() {
        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { transactions ->
                _transactions.value = transactions
                updateStatistics()
            }
        }
    }
    
    fun setPeriod(period: StatisticsPeriod) {
        _selectedPeriod.value = period
        updateStatistics()
    }
    
    fun updateStatistics() {
        viewModelScope.launch {
            val period = _selectedPeriod.value
            val transactions = getTransactionsForPeriod(period)
            
            // Update chart data
            _chartData.value = generateChartData(transactions, period)
            
            // Update category stats
            _categoryStats.value = generateCategoryStats(transactions)
        }
    }
    
    private fun getTransactionsForPeriod(period: StatisticsPeriod): List<TransactionEntity> {
        val calendar = Calendar.getInstance()
        val now = Date()
        val startDate: Date
        
        when (period) {
            StatisticsPeriod.WEEK -> {
                calendar.time = now
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                startDate = calendar.time
            }
            StatisticsPeriod.MONTH -> {
                calendar.time = now
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                startDate = calendar.time
            }
            StatisticsPeriod.YEAR -> {
                calendar.time = now
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                startDate = calendar.time
            }
            StatisticsPeriod.ALL -> return _transactions.value
        }
        
        return _transactions.value.filter { it.date >= startDate }
    }
    
    private fun generateChartData(transactions: List<TransactionEntity>, period: StatisticsPeriod): List<ChartDataPoint> {
        val calendar = Calendar.getInstance()
        val groupedData = mutableMapOf<Date, Pair<Double, Double>>()
        
        transactions.forEach { transaction ->
            val date = transaction.date
            calendar.time = date
            
            val keyDate = when (period) {
                StatisticsPeriod.WEEK -> {
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.time
                }
                StatisticsPeriod.MONTH -> {
                    calendar.set(Calendar.DAY_OF_MONTH, 1)
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.time
                }
                StatisticsPeriod.YEAR -> {
                    calendar.set(Calendar.DAY_OF_YEAR, 1)
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.time
                }
                StatisticsPeriod.ALL -> date
            }
            
            val (income, expense) = groupedData.getOrDefault(keyDate, 0.0 to 0.0)
            if (transaction.type == TransactionType.INCOME.value) {
                groupedData[keyDate] = income + transaction.amount to expense
            } else {
                groupedData[keyDate] = income to expense + transaction.amount
            }
        }
        
        return groupedData.map { (date, amounts) ->
            ChartDataPoint(date, amounts.first, amounts.second)
        }.sortedBy { it.date }
    }
    
    private suspend fun generateCategoryStats(transactions: List<TransactionEntity>): List<CategoryStat> {
        val categoryAmounts = mutableMapOf<String, Double>()
        var totalExpense = 0.0
        
        transactions.filter { it.type == TransactionType.EXPENSE.value }.forEach { transaction ->
            transaction.categoryId?.let { categoryId ->
                categoryAmounts[categoryId] = categoryAmounts.getOrDefault(categoryId, 0.0) + transaction.amount
                totalExpense += transaction.amount
            }
        }
        
        val categoryMap = mutableMapOf<String, CategoryEntity>()
        categoryRepository.getAllCategories().collect { categoryList ->
            categoryList.forEach { category ->
                categoryMap[category.id] = category
            }
            return@collect // Get first emission only
        }
        
        return categoryAmounts.mapNotNull { (categoryId, amount) ->
            categoryMap[categoryId]?.let { category ->
                CategoryStat(
                    category = category,
                    amount = amount,
                    percentage = if (totalExpense > 0) (amount / totalExpense) * 100 else 0.0
                )
            }
        }.sortedByDescending { it.amount }
    }
    
    fun exportToCSV(): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Type,Category,Amount,Note")
        
        _transactions.value.forEach { transaction ->
            sb.appendLine("${transaction.date},${transaction.type},${transaction.categoryId},${transaction.amount},${transaction.note ?: ""}")
        }
        
        return sb.toString()
    }
}

