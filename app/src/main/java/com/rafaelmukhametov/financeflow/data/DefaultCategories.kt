package com.rafaelmukhametov.financeflow.data

import com.rafaelmukhametov.financeflow.data.entity.CategoryEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import java.util.UUID

object DefaultCategories {
    val categories = listOf(
        // Income categories
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Salary",
            icon = "dollarsign.circle.fill",
            colorHex = "#4CAF50",
            isDefault = true,
            transactionType = TransactionType.INCOME.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Freelance",
            icon = "briefcase.fill",
            colorHex = "#2196F3",
            isDefault = true,
            transactionType = TransactionType.INCOME.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Investment",
            icon = "chart.line.uptrend.xyaxis",
            colorHex = "#9C27B0",
            isDefault = true,
            transactionType = TransactionType.INCOME.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Gift",
            icon = "gift.fill",
            colorHex = "#E91E63",
            isDefault = true,
            transactionType = TransactionType.INCOME.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Other Income",
            icon = "plus.circle.fill",
            colorHex = "#9E9E9E",
            isDefault = true,
            transactionType = TransactionType.INCOME.value
        ),
        
        // Expense categories
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Food",
            icon = "fork.knife",
            colorHex = "#FF9800",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Transport",
            icon = "car.fill",
            colorHex = "#2196F3",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Entertainment",
            icon = "tv.fill",
            colorHex = "#9C27B0",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Shopping",
            icon = "bag.fill",
            colorHex = "#E91E63",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Bills",
            icon = "doc.text.fill",
            colorHex = "#F44336",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Health",
            icon = "heart.fill",
            colorHex = "#F44336",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Education",
            icon = "book.fill",
            colorHex = "#3F51B5",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Travel",
            icon = "airplane",
            colorHex = "#00BCD4",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        ),
        CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = "Other Expense",
            icon = "minus.circle.fill",
            colorHex = "#9E9E9E",
            isDefault = true,
            transactionType = TransactionType.EXPENSE.value
        )
    )
}


