package com.rafaelmukhametov.financeflow.data.model

enum class TransactionType(val value: String) {
    INCOME("income"),
    EXPENSE("expense");
    
    companion object {
        fun fromString(value: String): TransactionType {
            return values().find { it.value == value } ?: EXPENSE
        }
    }
}


