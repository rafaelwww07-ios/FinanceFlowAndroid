package com.rafaelmukhametov.financeflow.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val balance: Double = 0.0,
    val icon: String? = null,
    val colorHex: String? = null
)


