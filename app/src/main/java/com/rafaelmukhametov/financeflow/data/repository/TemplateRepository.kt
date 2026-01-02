package com.rafaelmukhametov.financeflow.data.repository

import com.rafaelmukhametov.financeflow.data.dao.TemplateDao
import com.rafaelmukhametov.financeflow.data.entity.TransactionTemplateEntity
import kotlinx.coroutines.flow.Flow

class TemplateRepository(private val templateDao: TemplateDao) {
    fun getAllTemplates(): Flow<List<TransactionTemplateEntity>> = templateDao.getAllTemplates()
    
    suspend fun getTemplateById(id: String): TransactionTemplateEntity? = templateDao.getTemplateById(id)
    
    suspend fun insertTemplate(template: TransactionTemplateEntity) = templateDao.insertTemplate(template)
    
    suspend fun updateTemplate(template: TransactionTemplateEntity) = templateDao.updateTemplate(template)
    
    suspend fun deleteTemplate(template: TransactionTemplateEntity) = templateDao.deleteTemplate(template)
}


