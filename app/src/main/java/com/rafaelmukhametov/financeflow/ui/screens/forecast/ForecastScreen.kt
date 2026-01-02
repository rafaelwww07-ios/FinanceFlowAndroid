package com.rafaelmukhametov.financeflow.ui.screens.forecast

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import com.rafaelmukhametov.financeflow.util.CurrencyFormatter
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import java.util.Calendar
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val transactionViewModel: TransactionViewModel = viewModel(factory = factory)
    
    val transactions by transactionViewModel.transactions.collectAsState()
    var forecastMonths by remember { mutableStateOf(3) }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Spending Forecast") })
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
                // Forecast Period Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 3, 6, 12).forEach { months ->
                        FilterChip(
                            selected = forecastMonths == months,
                            onClick = { forecastMonths = months },
                            label = { Text("$months Month${if (months > 1) "s" else ""}") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            
            item {
                ForecastChartView(
                    transactions = transactions,
                    months = forecastMonths
                )
            }
            
            item {
                ForecastDetailsView(
                    transactions = transactions,
                    months = forecastMonths
                )
            }
        }
    }
}

@Composable
fun ForecastChartView(
    transactions: List<TransactionEntity>,
    months: Int
) {
    val forecastData = generateForecastData(transactions, months)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Spending Forecast",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            // Simple line chart representation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                // Chart visualization would go here
                Text(
                    text = "Forecast visualization based on historical data",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ForecastDetailsView(
    transactions: List<TransactionEntity>,
    months: Int
) {
    val summary = calculateForecastSummary(transactions, months)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Forecast Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            StatRow(label = "Historical Average (3 months)", value = CurrencyFormatter.format(summary.average))
            StatRow(label = "Projected Total ($months months)", value = CurrencyFormatter.format(summary.projected))
            StatRow(label = "Monthly Projection", value = CurrencyFormatter.format(summary.average))
            
            Divider()
            
            Text(
                text = "Based on your spending patterns over the last 3 months, this forecast estimates your future expenses.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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

private fun generateForecastData(
    transactions: List<TransactionEntity>,
    months: Int
): List<ForecastDataPoint> {
    val calendar = Calendar.getInstance()
    val now = Date()
    val data = mutableListOf<ForecastDataPoint>()
    
    // Historical data (last 3 months)
    for (i in 0 until 3) {
        calendar.time = now
        calendar.add(Calendar.MONTH, -i)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val monthStart = calendar.time
        
        calendar.add(Calendar.MONTH, 1)
        val monthEnd = calendar.time
        
        val monthTransactions = transactions.filter { transaction ->
            transaction.date >= monthStart &&
            transaction.date < monthEnd &&
            transaction.type == TransactionType.EXPENSE.value
        }
        
        val total = monthTransactions.sumOf { it.amount }
        data.add(ForecastDataPoint(monthStart, total, false))
    }
    
    // Calculate average
    val historicalAverage = data.map { it.amount }.average()
    
    // Forecast data
    for (i in 1..months) {
        calendar.time = now
        calendar.add(Calendar.MONTH, i)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.time
        
        // Simple forecast: use average with trend
        val trend = if (data.size > 1) {
            (data[0].amount - data[data.size - 1].amount) / data.size
        } else {
            0.0
        }
        val forecastAmount = (historicalAverage + (trend * i)).coerceAtLeast(0.0)
        
        data.add(ForecastDataPoint(monthStart, forecastAmount, true))
    }
    
    return data.sortedBy { it.date }
}

private fun calculateForecastSummary(
    transactions: List<TransactionEntity>,
    months: Int
): ForecastSummary {
    val calendar = Calendar.getInstance()
    val now = Date()
    
    val historicalTotals = mutableListOf<Double>()
    
    for (i in 0 until 3) {
        calendar.time = now
        calendar.add(Calendar.MONTH, -i)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val monthStart = calendar.time
        
        calendar.add(Calendar.MONTH, 1)
        val monthEnd = calendar.time
        
        val monthTransactions = transactions.filter { transaction ->
            transaction.date >= monthStart &&
            transaction.date < monthEnd &&
            transaction.type == TransactionType.EXPENSE.value
        }
        
        val total = monthTransactions.sumOf { it.amount }
        historicalTotals.add(total)
    }
    
    val average = historicalTotals.average()
    val projected = average * months
    val total = historicalTotals.sum()
    
    return ForecastSummary(total, average, projected)
}

data class ForecastDataPoint(
    val date: Date,
    val amount: Double,
    val isForecast: Boolean
)

data class ForecastSummary(
    val total: Double,
    val average: Double,
    val projected: Double
)
