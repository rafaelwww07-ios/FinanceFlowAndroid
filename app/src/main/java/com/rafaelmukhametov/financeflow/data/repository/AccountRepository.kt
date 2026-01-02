package com.rafaelmukhametov.financeflow.data.repository

import com.rafaelmukhametov.financeflow.data.dao.AccountDao
import com.rafaelmukhametov.financeflow.data.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val accountDao: AccountDao) {
    fun getAllAccounts(): Flow<List<AccountEntity>> = accountDao.getAllAccounts()
    
    suspend fun getAccountById(id: String): AccountEntity? = accountDao.getAccountById(id)
    
    suspend fun insertAccount(account: AccountEntity) = accountDao.insertAccount(account)
    
    suspend fun updateAccount(account: AccountEntity) = accountDao.updateAccount(account)
    
    suspend fun deleteAccount(account: AccountEntity) = accountDao.deleteAccount(account)
}


