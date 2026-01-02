package com.rafaelmukhametov.financeflow.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val icon: String? = null,
    val colorHex: String? = null,
    val isDefault: Boolean = false,
    val transactionType: String // "income" or "expense"
)


