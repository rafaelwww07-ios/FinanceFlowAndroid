package com.rafaelmukhametov.financeflow.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.GoalEntity
import com.rafaelmukhametov.financeflow.data.repository.GoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

class GoalViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GoalRepository = (application as FinanceFlowApplication).goalRepository
    
    private val _goals = MutableStateFlow<List<GoalEntity>>(emptyList())
    val goals: StateFlow<List<GoalEntity>> = _goals.asStateFlow()
    
    val isLoading = MutableStateFlow(false)
    
    init {
        fetchGoals()
    }
    
    fun fetchGoals() {
        viewModelScope.launch {
            isLoading.value = true
            repository.getAllGoals().collect { goalList ->
                _goals.value = goalList
            }
            isLoading.value = false
        }
    }
    
    suspend fun addGoal(
        name: String,
        targetAmount: Double,
        deadline: Date? = null
    ) {
        val goal = GoalEntity(
            name = name,
            targetAmount = targetAmount,
            currentAmount = 0.0,
            deadline = deadline
        )
        repository.insertGoal(goal)
    }
    
    suspend fun updateGoal(goal: GoalEntity) {
        repository.updateGoal(goal)
    }
    
    suspend fun deleteGoal(goal: GoalEntity) {
        repository.deleteGoal(goal)
    }
    
    fun getProgress(goal: GoalEntity): Float {
        return if (goal.targetAmount > 0) {
            (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    
    fun getDaysRemaining(goal: GoalEntity): Int {
        val deadline = goal.deadline ?: return 0
        val calendar = Calendar.getInstance()
        val now = Date()
        val deadlineCal = Calendar.getInstance()
        deadlineCal.time = deadline
        
        val diff = deadlineCal.timeInMillis - calendar.timeInMillis
        return (diff / (1000 * 60 * 60 * 24)).toInt().coerceAtLeast(0)
    }
    
    suspend fun addAmountToGoal(goal: GoalEntity, amount: Double) {
        val updatedGoal = goal.copy(
            currentAmount = (goal.currentAmount + amount).coerceAtMost(goal.targetAmount)
        )
        repository.updateGoal(updatedGoal)
    }
}

