package com.rafaelmukhametov.financeflow.services

import android.content.Context
import android.os.Environment
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import com.rafaelmukhametov.financeflow.util.CurrencyFormatter
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

object ExportService {
    fun exportToCSV(
        transactions: List<TransactionEntity>,
        currencyCode: String = "USD"
    ): String {
        val csv = StringBuilder()
        csv.appendLine("Date,Type,Category,Amount,Note,Account,Tags")
        
        transactions.sortedByDescending { it.date }.forEach { transaction ->
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(transaction.date)
            val type = transaction.type
            val category = transaction.categoryId ?: ""
            val amount = CurrencyFormatter.format(transaction.amount, currencyCode)
            val note = transaction.note ?: ""
            val account = transaction.accountId ?: ""
            val tags = "" // TODO: Get tags
            
            csv.appendLine("$date,$type,$category,$amount,$note,$account,$tags")
        }
        
        return csv.toString()
    }
    
    fun generateYearlyReport(
        transactions: List<TransactionEntity>,
        year: Int,
        currencyCode: String = "USD"
    ): String {
        val calendar = Calendar.getInstance()
        calendar.set(year, 0, 1, 0, 0, 0)
        val yearStart = calendar.time
        
        calendar.set(year, 11, 31, 23, 59, 59)
        val yearEnd = calendar.time
        
        val yearTransactions = transactions.filter { transaction ->
            transaction.date >= yearStart && transaction.date <= yearEnd
        }
        
        val totalIncome = yearTransactions
            .filter { it.type == "income" }
            .sumOf { it.amount }
        
        val totalExpense = yearTransactions
            .filter { it.type == "expense" }
            .sumOf { it.amount }
        
        val report = StringBuilder()
        report.appendLine("YEARLY FINANCIAL REPORT $year")
        report.appendLine("================================")
        report.appendLine()
        report.appendLine("Total Income: ${CurrencyFormatter.format(totalIncome, currencyCode)}")
        report.appendLine("Total Expense: ${CurrencyFormatter.format(totalExpense, currencyCode)}")
        report.appendLine("Net Balance: ${CurrencyFormatter.format(totalIncome - totalExpense, currencyCode)}")
        report.appendLine()
        
        // By category
        val categoryTotals = mutableMapOf<String, Double>()
        yearTransactions
            .filter { it.type == "expense" }
            .forEach { transaction ->
                val categoryName = transaction.categoryId ?: "Unknown"
                categoryTotals[categoryName] = (categoryTotals[categoryName] ?: 0.0) + transaction.amount
            }
        
        report.appendLine("EXPENSES BY CATEGORY:")
        report.appendLine("--------------------")
        categoryTotals.toList().sortedByDescending { it.second }.forEach { (category, amount) ->
            report.appendLine("$category: ${CurrencyFormatter.format(amount, currencyCode)}")
        }
        
        return report.toString()
    }
    
    fun generateTaxReport(
        transactions: List<TransactionEntity>,
        year: Int,
        currencyCode: String = "USD"
    ): String {
        val calendar = Calendar.getInstance()
        calendar.set(year, 0, 1, 0, 0, 0)
        val yearStart = calendar.time
        
        calendar.set(year, 11, 31, 23, 59, 59)
        val yearEnd = calendar.time
        
        val yearTransactions = transactions.filter { transaction ->
            transaction.date >= yearStart && transaction.date <= yearEnd
        }
        
        val deductibleCategories = listOf("Charity", "Medical", "Education", "Business")
        
        val report = StringBuilder()
        report.appendLine("TAX REPORT $year")
        report.appendLine("===================")
        report.appendLine()
        
        val totalIncome = yearTransactions
            .filter { it.type == "income" }
            .sumOf { it.amount }
        
        report.appendLine("TOTAL INCOME:")
        report.appendLine("${CurrencyFormatter.format(totalIncome, currencyCode)}")
        report.appendLine()
        
        report.appendLine("POTENTIAL DEDUCTIONS:")
        report.appendLine("---------------------")
        
        var deductibleTotal = 0.0
        deductibleCategories.forEach { category ->
            val categoryTotal = yearTransactions
                .filter { it.type == "expense" && it.categoryId == category }
                .sumOf { it.amount }
            
            if (categoryTotal > 0) {
                report.appendLine("$category: ${CurrencyFormatter.format(categoryTotal, currencyCode)}")
                deductibleTotal += categoryTotal
            }
        }
        
        report.appendLine()
        report.appendLine("Total Deductions: ${CurrencyFormatter.format(deductibleTotal, currencyCode)}")
        report.appendLine("Taxable Income: ${CurrencyFormatter.format(totalIncome - deductibleTotal, currencyCode)}")
        
        return report.toString()
    }
    
    fun saveToFile(context: Context, content: String, filename: String): File? {
        return try {
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), filename)
            FileWriter(file).use { it.write(content) }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}


