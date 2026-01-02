package com.rafaelmukhametov.financeflow.data.repository

import com.rafaelmukhametov.financeflow.data.dao.TransactionDao
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

class TransactionRepository(private val transactionDao: TransactionDao) {
    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    
    suspend fun getTransactionById(id: String): TransactionEntity? = transactionDao.getTransactionById(id)
    
    fun getTransactionsByDateRange(startDate: Date, endDate: Date): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByDateRange(startDate, endDate)
    
    fun getTransactionsByCategory(categoryId: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByCategory(categoryId)
    
    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByType(type)
    
    fun searchTransactions(query: String): Flow<List<TransactionEntity>> =
        transactionDao.searchTransactions(query)
    
    suspend fun insertTransaction(transaction: TransactionEntity) = transactionDao.insertTransaction(transaction)
    
    suspend fun updateTransaction(transaction: TransactionEntity) = transactionDao.updateTransaction(transaction)
    
    suspend fun deleteTransaction(transaction: TransactionEntity) = transactionDao.deleteTransaction(transaction)
    
    suspend fun deleteTransactionById(id: String) = transactionDao.deleteTransactionById(id)
}


