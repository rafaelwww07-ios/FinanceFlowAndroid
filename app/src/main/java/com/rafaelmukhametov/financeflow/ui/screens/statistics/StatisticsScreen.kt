package com.rafaelmukhametov.financeflow.ui.screens.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.CategoryEntity
import com.rafaelmukhametov.financeflow.util.CurrencyFormatter
import com.rafaelmukhametov.financeflow.util.ColorUtils
import com.rafaelmukhametov.financeflow.viewmodel.StatisticsViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import com.rafaelmukhametov.financeflow.viewmodel.StatisticsPeriod
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val viewModel: StatisticsViewModel = viewModel(factory = factory)
    
    val selectedPeriod by viewModel.selectedPeriod.collectAsState()
    val chartData by viewModel.chartData.collectAsState()
    val categoryStats by viewModel.categoryStats.collectAsState()
    
    var showingExport by remember { mutableStateOf(false) }
    var exportData by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) {
        viewModel.updateStatistics()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Statistics") })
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
                PeriodPicker(
                    selectedPeriod = selectedPeriod,
                    onPeriodSelected = { viewModel.setPeriod(it) }
                )
            }
            
            item {
                ChartCard(chartData = chartData)
            }
            
            item {
                Text(
                    text = "By Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (categoryStats.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No category data",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(categoryStats) { stat ->
                    CategoryStatRow(stat = stat)
                }
            }
            
            item {
                Button(
                    onClick = {
                        exportData = viewModel.exportToCSV()
                        showingExport = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export to CSV")
                }
            }
        }
    }
    
    if (showingExport) {
        // Export dialog would go here
    }
}

@Composable
fun PeriodPicker(
    selectedPeriod: StatisticsPeriod,
    onPeriodSelected: (StatisticsPeriod) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatisticsPeriod.values().forEach { period ->
            FilterChip(
                selected = selectedPeriod == period,
                onClick = { onPeriodSelected(period) },
                label = { Text(period.name) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ChartCard(chartData: List<com.rafaelmukhametov.financeflow.viewmodel.ChartDataPoint>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Income vs Expense",
                style = MaterialTheme.typography.titleMedium
            )
            
            if (chartData.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No data available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Simple bar chart representation
                SimpleBarChart(chartData = chartData)
            }
        }
    }
}

@Composable
fun SimpleBarChart(chartData: List<com.rafaelmukhametov.financeflow.viewmodel.ChartDataPoint>) {
    val maxAmount = chartData.maxOfOrNull { maxOf(it.income, it.expense) } ?: 1.0
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        chartData.take(7).forEach { point ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Income bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (point.income > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((point.income.toFloat() / maxAmount.toFloat() * 150f).dp.coerceAtLeast(4.dp))
                                .clip(MaterialTheme.shapes.small),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = CurrencyFormatter.format(point.income, maximumFractionDigits = 0),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
                
                // Expense bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (point.expense > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((point.expense.toFloat() / maxAmount.toFloat() * 150f).dp.coerceAtLeast(4.dp))
                                .clip(MaterialTheme.shapes.small),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = CurrencyFormatter.format(point.expense, maximumFractionDigits = 0),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryStatRow(stat: com.rafaelmukhametov.financeflow.viewmodel.CategoryStat) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val categoryColor = ColorUtils.hexToColor(stat.category.colorHex ?: "#000000")
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stat.category.icon?.take(1)?.uppercase() ?: "?",
                            style = MaterialTheme.typography.titleSmall,
                            color = categoryColor
                        )
                    }
                }
                
                Text(
                    text = stat.category.name,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = CurrencyFormatter.format(stat.amount, maximumFractionDigits = 0),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${String.format("%.1f", stat.percentage)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp)
                .clip(MaterialTheme.shapes.small)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(MaterialTheme.shapes.small),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((stat.percentage.toFloat() / 100f))
                        .fillMaxHeight()
                        .clip(MaterialTheme.shapes.small),
                )
            }
        }
    }
}
