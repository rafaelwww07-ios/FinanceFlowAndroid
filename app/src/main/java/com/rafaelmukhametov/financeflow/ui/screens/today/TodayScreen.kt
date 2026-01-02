package com.rafaelmukhametov.financeflow.ui.screens.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import androidx.navigation.NavController
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.CategoryViewModel
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    
    val transactionViewModel: TransactionViewModel = viewModel(factory = factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = factory)
    
    val transactions by transactionViewModel.transactions.collectAsState()
    val totalBalance by remember { derivedStateOf { transactionViewModel.totalBalance } }
    val monthlyIncome by remember { derivedStateOf { transactionViewModel.monthlyIncome } }
    val monthlyExpense by remember { derivedStateOf { transactionViewModel.monthlyExpense } }
    
    var showingAddTransaction by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<com.rafaelmukhametov.financeflow.data.entity.TransactionEntity?>(null) }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today") },
                actions = {
                    IconButton(onClick = { /* Voice input - TODO */ }) {
                        Icon(Icons.Default.Add, contentDescription = "Voice Input")
                    }
                    IconButton(onClick = { 
                        navController.navigate("search")
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { showingAddTransaction = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                    }
                }
            )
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
                BalanceCard(
                    totalBalance = totalBalance,
                    monthlyIncome = monthlyIncome,
                    monthlyExpense = monthlyExpense
                )
            }
            
            item {
                QuickActionsRow(
                    onIncomeClick = { showingAddTransaction = true },
                    onExpenseClick = { showingAddTransaction = true }
                )
            }
            
            item {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (transactions.isEmpty()) {
                item {
                    EmptyTransactionsView()
                }
            } else {
                items(transactions.take(10)) { transaction ->
                    TransactionRow(
                        transaction = transaction,
                        onEdit = { editingTransaction = transaction },
                        onDelete = {
                            scope.launch {
                                transactionViewModel.deleteTransaction(transaction)
                            }
                        }
                    )
                }
            }
        }
    }
    
    if (showingAddTransaction) {
        AddTransactionDialog(
            onDismiss = { showingAddTransaction = false },
            transactionViewModel = transactionViewModel,
            categoryViewModel = categoryViewModel
        )
    }
    
    editingTransaction?.let { transaction ->
        EditTransactionDialog(
            transaction = transaction,
            onDismiss = { editingTransaction = null },
            transactionViewModel = transactionViewModel,
            categoryViewModel = categoryViewModel
        )
    }
}

@Composable
fun BalanceCard(
    totalBalance: Double,
    monthlyIncome: Double,
    monthlyExpense: Double
) {
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.getDefault())
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Total Balance",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Text(
                text = currencyFormat.format(totalBalance),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = if (totalBalance >= 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Income",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(monthlyIncome),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                Column {
                    Text(
                        text = "Expense",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(monthlyExpense),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onIncomeClick: () -> Unit,
    onExpenseClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onIncomeClick,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text("Income")
        }
        
        Button(
            onClick = onExpenseClick,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Text("Expense")
        }
    }
}

@Composable
fun TransactionRow(
    transaction: com.rafaelmukhametov.financeflow.data.entity.TransactionEntity,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.getDefault())
    }
    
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.note ?: "Transaction",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = java.text.SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                        .format(transaction.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = currencyFormat.format(transaction.amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (transaction.type == "income") {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

@Composable
fun EmptyTransactionsView() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "No transactions yet",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tap + to add your first transaction",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

