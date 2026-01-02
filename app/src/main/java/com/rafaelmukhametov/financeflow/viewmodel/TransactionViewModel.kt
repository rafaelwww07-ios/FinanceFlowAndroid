package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import com.rafaelmukhametov.financeflow.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

class TransactionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository = (application as FinanceFlowApplication).transactionRepository
    
    private val _transactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val transactions: StateFlow<List<TransactionEntity>> = _transactions.asStateFlow()
    
    private val _filteredTransactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val filteredTransactions: StateFlow<List<TransactionEntity>> = _filteredTransactions.asStateFlow()
    
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()
    
    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    private val _selectedTypeFilter = MutableStateFlow<TransactionType?>(null)
    private val _dateRangeFilter = MutableStateFlow<Pair<Date?, Date?>>(null to null)
    
    val isLoading = MutableStateFlow(false)
    
    val totalBalance: Double
        get() = _transactions.value.sumOf { transaction ->
            if (transaction.type == TransactionType.INCOME.value) {
                transaction.amount
            } else {
                -transaction.amount
            }
        }
    
    val monthlyIncome: Double
        get() {
            val calendar = Calendar.getInstance()
            val now = Date()
            calendar.time = now
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startOfMonth = calendar.time
            
            return _transactions.value
                .filter { transaction ->
                    transaction.date >= startOfMonth && 
                    transaction.type == TransactionType.INCOME.value
                }
                .sumOf { it.amount }
        }
    
    val monthlyExpense: Double
        get() {
            val calendar = Calendar.getInstance()
            val now = Date()
            calendar.time = now
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startOfMonth = calendar.time
            
            return _transactions.value
                .filter { transaction ->
                    transaction.date >= startOfMonth && 
                    transaction.type == TransactionType.EXPENSE.value
                }
                .sumOf { it.amount }
        }
    
    init {
        fetchTransactions()
        setupFilters()
    }
    
    private fun setupFilters() {
        viewModelScope.launch {
            combine(
                repository.getAllTransactions(),
                _searchText,
                _selectedCategoryFilter,
                _selectedTypeFilter,
                _dateRangeFilter
            ) { transactions, searchText, categoryFilter, typeFilter, dateRange ->
                var filtered = transactions
                
                if (searchText.isNotEmpty()) {
                    filtered = filtered.filter { transaction ->
                        transaction.note?.contains(searchText, ignoreCase = true) == true
                    }
                }
                
                if (categoryFilter != null) {
                    filtered = filtered.filter { it.categoryId == categoryFilter }
                }
                
                if (typeFilter != null) {
                    filtered = filtered.filter { it.type == typeFilter.value }
                }
                
                if (dateRange.first != null && dateRange.second != null) {
                    filtered = filtered.filter { transaction ->
                        transaction.date >= dateRange.first && transaction.date <= dateRange.second!!
                    }
                }
                
                filtered
            }.collect { filtered ->
                _transactions.value = filtered
                _filteredTransactions.value = filtered
            }
        }
    }
    
    fun fetchTransactions() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllTransactions().collect { transactionList ->
                _transactions.value = transactionList
                _filteredTransactions.value = transactionList
            }
            isLoading.value = false
        }
    }
    
    fun setSearchText(text: String) {
        _searchText.value = text
    }
    
    fun setCategoryFilter(categoryId: String?) {
        _selectedCategoryFilter.value = categoryId
    }
    
    fun setTypeFilter(type: TransactionType?) {
        _selectedTypeFilter.value = type
    }
    
    fun setDateRangeFilter(startDate: Date?, endDate: Date?) {
        _dateRangeFilter.value = startDate to endDate
    }
    
    fun clearFilters() {
        _searchText.value = ""
        _selectedCategoryFilter.value = null
        _selectedTypeFilter.value = null
        _dateRangeFilter.value = null to null
    }
    
    suspend fun addTransaction(
        amount: Double,
        type: TransactionType,
        categoryId: String,
        date: Date,
        note: String? = null,
        isRecurring: Boolean = false,
        recurringPattern: String? = null,
        accountId: String? = null,
        tagIds: List<String> = emptyList()
    ) {
        val transaction = TransactionEntity(
            amount = amount,
            type = type.value,
            categoryId = categoryId,
            accountId = accountId,
            date = date,
            note = note,
            isRecurring = isRecurring,
            recurringPattern = recurringPattern
        )
        repository.insertTransaction(transaction)
        
        // Add tags
        if (tagIds.isNotEmpty()) {
            val tagRepository = (getApplication() as FinanceFlowApplication).tagRepository
            tagIds.forEach { tagId ->
                tagRepository.insertTransactionTagCrossRef(
                    com.rafaelmukhametov.financeflow.data.entity.TransactionTagCrossRef(
                        transactionId = transaction.id,
                        tagId = tagId
                    )
                )
            }
        }
    }
    
    suspend fun updateTransaction(transaction: TransactionEntity) {
        repository.updateTransaction(transaction)
    }
    
    suspend fun deleteTransaction(transaction: TransactionEntity) {
        repository.deleteTransaction(transaction)
    }
    
    fun getTransactionsForPeriod(period: StatisticsPeriod): List<TransactionEntity> {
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
}

enum class StatisticsPeriod {
    WEEK, MONTH, YEAR, ALL
}

