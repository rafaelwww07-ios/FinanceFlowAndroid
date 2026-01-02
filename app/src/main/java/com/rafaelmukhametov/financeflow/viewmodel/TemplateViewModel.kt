package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.TransactionTemplateEntity
import com.rafaelmukhametov.financeflow.data.repository.TemplateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TemplateViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TemplateRepository = (application as FinanceFlowApplication).templateRepository
    
    private val _templates = MutableStateFlow<List<TransactionTemplateEntity>>(emptyList())
    val templates: StateFlow<List<TransactionTemplateEntity>> = _templates.asStateFlow()
    
    val isLoading = MutableStateFlow(false)
    
    init {
        fetchTemplates()
    }
    
    fun fetchTemplates() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllTemplates().collect { templateList ->
                _templates.value = templateList
            }
            isLoading.value = false
        }
    }
    
    suspend fun addTemplate(
        name: String,
        amount: Double,
        type: String,
        categoryId: String?,
        note: String?
    ) {
        val template = TransactionTemplateEntity(
            name = name,
            amount = amount,
            type = type,
            categoryId = categoryId,
            note = note
        )
        repository.insertTemplate(template)
    }
    
    suspend fun updateTemplate(template: TransactionTemplateEntity) {
        repository.updateTemplate(template)
    }
    
    suspend fun deleteTemplate(template: TransactionTemplateEntity) {
        repository.deleteTemplate(template)
    }
}


