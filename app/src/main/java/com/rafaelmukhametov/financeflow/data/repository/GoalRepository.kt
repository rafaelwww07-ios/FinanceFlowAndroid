package com.rafaelmukhametov.financeflow.data.repository

import com.rafaelmukhametov.financeflow.data.dao.GoalDao
import com.rafaelmukhametov.financeflow.data.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

class GoalRepository(private val goalDao: GoalDao) {
    fun getAllGoals(): Flow<List<GoalEntity>> = goalDao.getAllGoals()
    
    suspend fun getGoalById(id: String): GoalEntity? = goalDao.getGoalById(id)
    
    suspend fun insertGoal(goal: GoalEntity) = goalDao.insertGoal(goal)
    
    suspend fun updateGoal(goal: GoalEntity) = goalDao.updateGoal(goal)
    
    suspend fun deleteGoal(goal: GoalEntity) = goalDao.deleteGoal(goal)
}


