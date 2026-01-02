package com.rafaelmukhametov.financeflow.ui.screens.insights

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.util.CurrencyFormatter
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val transactionViewModel: TransactionViewModel = viewModel(factory = factory)
    
    val transactions by transactionViewModel.transactions.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Insights") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SpendingTrendsCard(transactions = transactions)
            }
            
            item {
                MonthlyComparisonCard(transactions = transactions)
            }
            
            item {
                InsightsCard(transactions = transactions)
            }
        }
    }
}

@Composable
fun SpendingTrendsCard(transactions: List<com.rafaelmukhametov.financeflow.data.entity.TransactionEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Spending Trends",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            // Simple trend visualization would go here
            Text(
                text = "Trend analysis based on your spending patterns",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MonthlyComparisonCard(transactions: List<com.rafaelmukhametov.financeflow.data.entity.TransactionEntity>) {
    val calendar = Calendar.getInstance()
    val now = java.util.Date()
    
    val currentMonth = getMonthlyTotal(transactions, now)
    val lastMonth = getMonthlyTotal(
        transactions,
        calendar.apply { add(Calendar.MONTH, -1) }.time
    )
    val difference = currentMonth - lastMonth
    val percentage = if (lastMonth > 0) (difference / lastMonth) * 100 else 0.0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Monthly Comparison",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "This Month",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.format(currentMonth, maximumFractionDigits = 0),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "vs Last Month",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${if (difference >= 0) "+" else ""}${CurrencyFormatter.format(difference, maximumFractionDigits = 0)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (difference >= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${String.format("%.1f", percentage)}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (difference >= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun InsightsCard(transactions: List<com.rafaelmukhametov.financeflow.data.entity.TransactionEntity>) {
    val insights = generateInsights(transactions)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Insights",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            insights.forEach { insight ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = insight,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun getMonthlyTotal(
    transactions: List<com.rafaelmukhametov.financeflow.data.entity.TransactionEntity>,
    date: java.util.Date
): Double {
    val calendar = Calendar.getInstance()
    calendar.time = date
    val monthStart = calendar.apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.time
    
    val monthEnd = calendar.apply {
        add(Calendar.MONTH, 1)
    }.time
    
    return transactions
        .filter { transaction ->
            transaction.date >= monthStart && 
            transaction.date < monthEnd && 
            transaction.type == "expense"
        }
        .sumOf { it.amount }
}

private fun generateInsights(
    transactions: List<com.rafaelmukhametov.financeflow.data.entity.TransactionEntity>
): List<String> {
    val insights = mutableListOf<String>()
    
    val calendar = Calendar.getInstance()
    val now = java.util.Date()
    val thisMonthStart = calendar.apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.time
    
    val thisMonthExpenses = transactions
        .filter { it.date >= thisMonthStart && it.type == "expense" }
        .sumOf { it.amount }
    
    val daysInMonth = calendar.get(Calendar.DAY_OF_MONTH)
    val averageDaily = thisMonthExpenses / daysInMonth
    
    insights.add("You're spending an average of ${CurrencyFormatter.format(averageDaily, maximumFractionDigits = 0)} per day this month.")
    
    return insights
}

