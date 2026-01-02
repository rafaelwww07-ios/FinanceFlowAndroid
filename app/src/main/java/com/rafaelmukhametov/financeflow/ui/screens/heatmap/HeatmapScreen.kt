package com.rafaelmukhametov.financeflow.ui.screens.heatmap

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import com.rafaelmukhametov.financeflow.util.CurrencyFormatter
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import java.util.Calendar
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeatmapScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val transactionViewModel: TransactionViewModel = viewModel(factory = factory)
    
    val transactions by transactionViewModel.transactions.collectAsState()
    var selectedYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH) + 1) }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Spending Heatmap") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                // Year/Month Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Year Picker
                    var expandedYear by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expandedYear = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("$selectedYear")
                        }
                        DropdownMenu(
                            expanded = expandedYear,
                            onDismissRequest = { expandedYear = false }
                        ) {
                            (2020..2030).forEach { year ->
                                DropdownMenuItem(
                                    text = { Text("$year") },
                                    onClick = {
                                        selectedYear = year
                                        expandedYear = false
                                    }
                                )
                            }
                        }
                    }
                    
                    // Month Picker
                    var expandedMonth by remember { mutableStateOf(false) }
                    val monthNames = arrayOf(
                        "January", "February", "March", "April", "May", "June",
                        "July", "August", "September", "October", "November", "December"
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expandedMonth = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(monthNames[selectedMonth - 1])
                        }
                        DropdownMenu(
                            expanded = expandedMonth,
                            onDismissRequest = { expandedMonth = false }
                        ) {
                            monthNames.forEachIndexed { index, month ->
                                DropdownMenuItem(
                                    text = { Text(month) },
                                    onClick = {
                                        selectedMonth = index + 1
                                        expandedMonth = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            
            item {
                ExpenseHeatmap(
                    transactions = transactions,
                    year = selectedYear,
                    month = selectedMonth
                )
            }
            
            item {
                HeatmapStatsView(
                    transactions = transactions,
                    year = selectedYear,
                    month = selectedMonth
                )
            }
        }
    }
}

@Composable
fun ExpenseHeatmap(
    transactions: List<TransactionEntity>,
    year: Int,
    month: Int
) {
    val calendar = Calendar.getInstance()
    calendar.set(year, month - 1, 1)
    val monthStart = calendar.time
    
    calendar.add(Calendar.MONTH, 1)
    val monthEnd = calendar.time
    
    calendar.set(year, month - 1, 1)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstWeekday = calendar.get(Calendar.DAY_OF_WEEK)
    
    val dailyTotals = getDailyTotals(transactions, monthStart, monthEnd)
    val maxAmount = dailyTotals.values.maxOrNull() ?: 1.0
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Daily Spending",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            // Weekday headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Calendar grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.height((6 * 50).dp)
            ) {
                // Empty cells for days before month start
                items((firstWeekday - 1).coerceAtLeast(0)) {
                    Spacer(modifier = Modifier.size(40.dp))
                }
                
                // Days of month
                items(daysInMonth) { day ->
                    val dayNumber = day + 1
                    val amount = dailyTotals[dayNumber] ?: 0.0
                    val intensity = if (maxAmount > 0) (amount / maxAmount).coerceIn(0.0, 1.0) else 0.0
                    
                    Column(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (intensity > 0) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = intensity.toFloat())
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$dayNumber",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (intensity > 0.5) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (amount > 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeatmapStatsView(
    transactions: List<TransactionEntity>,
    year: Int,
    month: Int
) {
    val stats = calculateStats(transactions, year, month)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            StatRow(label = "Total Spent", value = CurrencyFormatter.format(stats.total))
            StatRow(label = "Average per Day", value = CurrencyFormatter.format(stats.average))
            StatRow(label = "Highest Day", value = CurrencyFormatter.format(stats.highest))
            StatRow(label = "Days with Expenses", value = "${stats.daysWithExpenses}")
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun getDailyTotals(
    transactions: List<TransactionEntity>,
    monthStart: Date,
    monthEnd: Date
): Map<Int, Double> {
    val totals = mutableMapOf<Int, Double>()
    val calendar = Calendar.getInstance()
    
    transactions
        .filter { transaction ->
            transaction.date >= monthStart &&
            transaction.date < monthEnd &&
            transaction.type == TransactionType.EXPENSE.value
        }
        .forEach { transaction ->
            calendar.time = transaction.date
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            totals[day] = (totals[day] ?: 0.0) + transaction.amount
        }
    
    return totals
}

private fun calculateStats(
    transactions: List<TransactionEntity>,
    year: Int,
    month: Int
): Stats {
    val calendar = Calendar.getInstance()
    calendar.set(year, month - 1, 1)
    val monthStart = calendar.time
    
    calendar.add(Calendar.MONTH, 1)
    val monthEnd = calendar.time
    
    val monthTransactions = transactions.filter { transaction ->
        transaction.date >= monthStart &&
        transaction.date < monthEnd &&
        transaction.type == TransactionType.EXPENSE.value
    }
    
    val dailyTotals = mutableMapOf<Int, Double>()
    monthTransactions.forEach { transaction ->
        calendar.time = transaction.date
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        dailyTotals[day] = (dailyTotals[day] ?: 0.0) + transaction.amount
    }
    
    val total = dailyTotals.values.sum()
    val daysWithExpenses = dailyTotals.size
    val average = if (daysWithExpenses > 0) total / daysWithExpenses else 0.0
    val highest = dailyTotals.values.maxOrNull() ?: 0.0
    
    return Stats(total, average, highest, daysWithExpenses)
}

data class Stats(
    val total: Double,
    val average: Double,
    val highest: Double,
    val daysWithExpenses: Int
)
