package com.rafaelmukhametov.financeflow.data.dao

import androidx.room.*
import com.rafaelmukhametov.financeflow.data.entity.TransactionTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {
    @Query("SELECT * FROM transaction_templates ORDER BY name ASC")
    fun getAllTemplates(): Flow<List<TransactionTemplateEntity>>
    
    @Query("SELECT * FROM transaction_templates WHERE id = :id")
    suspend fun getTemplateById(id: String): TransactionTemplateEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: TransactionTemplateEntity)
    
    @Update
    suspend fun updateTemplate(template: TransactionTemplateEntity)
    
    @Delete
    suspend fun deleteTemplate(template: TransactionTemplateEntity)
}


