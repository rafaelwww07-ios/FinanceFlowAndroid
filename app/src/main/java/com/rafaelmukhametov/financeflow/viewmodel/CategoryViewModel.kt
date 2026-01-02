package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.CategoryEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import com.rafaelmukhametov.financeflow.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CategoryRepository = (application as FinanceFlowApplication).categoryRepository
    
    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val categories: StateFlow<List<CategoryEntity>> = _categories.asStateFlow()
    
    val isLoading = MutableStateFlow(false)
    
    init {
        fetchCategories()
    }
    
    fun fetchCategories() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllCategories().collect { categoryList ->
                _categories.value = categoryList
            }
            isLoading.value = false
        }
    }
    
    fun getCategoriesForType(type: TransactionType): List<CategoryEntity> {
        return _categories.value.filter { it.transactionType == type.value }
    }
    
    suspend fun addCategory(
        name: String,
        icon: String,
        colorHex: String,
        transactionType: TransactionType
    ) {
        val category = CategoryEntity(
            name = name,
            icon = icon,
            colorHex = colorHex,
            isDefault = false,
            transactionType = transactionType.value
        )
        repository.insertCategory(category)
    }
    
    suspend fun updateCategory(
        category: CategoryEntity,
        name: String,
        icon: String,
        colorHex: String
    ) {
        val updatedCategory = category.copy(
            name = name,
            icon = icon,
            colorHex = colorHex
        )
        repository.updateCategory(updatedCategory)
    }
    
    suspend fun deleteCategory(category: CategoryEntity) {
        if (!category.isDefault) {
            repository.deleteCategory(category)
        }
    }
}


