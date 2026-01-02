package com.rafaelmukhametov.financeflow.services

import android.content.Context
import android.net.Uri
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.*

data class CSVTransaction(
    val date: Date,
    val type: TransactionType,
    val category: String,
    val amount: Double,
    val note: String?
)

object ImportService {
    suspend fun parseCSV(context: Context, uri: Uri): List<CSVTransaction> {
        val transactions = mutableListOf<CSVTransaction>()
        
        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    val lines = reader.readLines()
                    
                    if (lines.isEmpty()) return emptyList()
                    
                    val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    
                    // Skip header
                    lines.drop(1).forEach { line ->
                        val components = line.split(",")
                        if (components.size >= 4) {
                            try {
                                val dateString = components[0].trim()
                                val typeString = components[1].trim()
                                val category = components[2].trim()
                                val amountString = components[3].trim()
                                val note = if (components.size > 4) components[4].trim() else null
                                
                                val date = dateFormatter.parse(dateString) ?: Date()
                                val amount = amountString.toDoubleOrNull() ?: 0.0
                                val type = TransactionType.fromString(typeString.lowercase())
                                
                                if (amount > 0) {
                                    transactions.add(
                                        CSVTransaction(
                                            date = date,
                                            type = type,
                                            category = category,
                                            amount = amount,
                                            note = note
                                        )
                                    )
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return transactions
    }
}


