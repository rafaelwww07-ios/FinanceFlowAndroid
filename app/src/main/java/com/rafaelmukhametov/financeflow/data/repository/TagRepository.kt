package com.rafaelmukhametov.financeflow.data.repository

import com.rafaelmukhametov.financeflow.data.dao.TagDao
import com.rafaelmukhametov.financeflow.data.entity.TagEntity
import com.rafaelmukhametov.financeflow.data.entity.TransactionTagCrossRef
import kotlinx.coroutines.flow.Flow

class TagRepository(private val tagDao: TagDao) {
    fun getAllTags(): Flow<List<TagEntity>> = tagDao.getAllTags()
    
    suspend fun getTagById(id: String): TagEntity? = tagDao.getTagById(id)
    
    suspend fun insertTag(tag: TagEntity) = tagDao.insertTag(tag)
    
    suspend fun updateTag(tag: TagEntity) = tagDao.updateTag(tag)
    
    suspend fun deleteTag(tag: TagEntity) = tagDao.deleteTag(tag)
    
    suspend fun insertTransactionTagCrossRef(crossRef: TransactionTagCrossRef) = 
        tagDao.insertTransactionTagCrossRef(crossRef)
    
    fun getTagsForTransaction(transactionId: String): Flow<List<TagEntity>> = 
        tagDao.getTagsForTransaction(transactionId)
    
    suspend fun deleteTagsForTransaction(transactionId: String) = 
        tagDao.deleteTagsForTransaction(transactionId)
}


