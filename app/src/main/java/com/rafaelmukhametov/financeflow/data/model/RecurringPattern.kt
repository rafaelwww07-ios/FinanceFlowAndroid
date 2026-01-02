package com.rafaelmukhametov.financeflow.data.model

enum class RecurringPattern(val value: String) {
    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly");
    
    companion object {
        fun fromString(value: String): RecurringPattern {
            return values().find { it.value == value } ?: MONTHLY
        }
    }
}


