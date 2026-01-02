package com.rafaelmukhametov.financeflow.data.repository

import com.rafaelmukhametov.financeflow.data.dao.CategoryDao
import com.rafaelmukhametov.financeflow.data.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val categoryDao: CategoryDao) {
    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    
    suspend fun getCategoryById(id: String): CategoryEntity? = categoryDao.getCategoryById(id)
    
    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>> = categoryDao.getCategoriesByType(type)
    
    suspend fun insertCategory(category: CategoryEntity) = categoryDao.insertCategory(category)
    
    suspend fun insertCategories(categories: List<CategoryEntity>) = categoryDao.insertCategories(categories)
    
    suspend fun updateCategory(category: CategoryEntity) = categoryDao.updateCategory(category)
    
    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.deleteCategory(category)
    
    suspend fun deleteCategoryById(id: String) = categoryDao.deleteCategoryById(id)
}


