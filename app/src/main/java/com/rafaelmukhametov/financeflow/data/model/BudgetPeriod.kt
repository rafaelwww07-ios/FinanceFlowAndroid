package com.rafaelmukhametov.financeflow.data.model

enum class BudgetPeriod(val value: String) {
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly");
    
    companion object {
        fun fromString(value: String): BudgetPeriod {
            return values().find { it.value == value } ?: MONTHLY
        }
    }
}


