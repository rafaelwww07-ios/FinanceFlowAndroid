package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.TagEntity
import com.rafaelmukhametov.financeflow.data.repository.TagRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TagViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TagRepository = (application as FinanceFlowApplication).tagRepository
    
    private val _tags = MutableStateFlow<List<TagEntity>>(emptyList())
    val tags: StateFlow<List<TagEntity>> = _tags.asStateFlow()
    
    val isLoading = MutableStateFlow(false)
    
    init {
        fetchTags()
    }
    
    fun fetchTags() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllTags().collect { tagList ->
                _tags.value = tagList
            }
            isLoading.value = false
        }
    }
    
    suspend fun addTag(name: String, colorHex: String) {
        val tag = TagEntity(
            name = name,
            colorHex = colorHex
        )
        repository.insertTag(tag)
    }
    
    suspend fun updateTag(tag: TagEntity, name: String, colorHex: String) {
        val updatedTag = tag.copy(
            name = name,
            colorHex = colorHex
        )
        repository.updateTag(updatedTag)
    }
    
    suspend fun deleteTag(tag: TagEntity) {
        repository.deleteTag(tag)
    }
}


