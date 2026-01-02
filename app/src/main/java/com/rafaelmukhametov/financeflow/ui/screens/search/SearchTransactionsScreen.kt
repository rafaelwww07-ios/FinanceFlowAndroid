package com.rafaelmukhametov.financeflow.ui.screens.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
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
import com.rafaelmukhametov.financeflow.viewmodel.CategoryViewModel
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTransactionsScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val transactionViewModel: TransactionViewModel = viewModel(factory = factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = factory)
    
    var searchText by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedType by remember { mutableStateOf<TransactionType?>(null) }
    
    val filteredTransactions by transactionViewModel.filteredTransactions.collectAsState()
    val categories by categoryViewModel.categories.collectAsState()
    
    LaunchedEffect(searchText) {
        transactionViewModel.setSearchText(searchText)
    }
    
    LaunchedEffect(selectedCategoryId) {
        transactionViewModel.setCategoryFilter(selectedCategoryId)
    }
    
    LaunchedEffect(selectedType) {
        transactionViewModel.setTypeFilter(selectedType)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.Clear, contentDescription = "Close")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search transactions...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true
            )
            
            // Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Category filter
                var expandedCategory by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(1f)) {
                    FilterChip(
                        selected = selectedCategoryId != null,
                        onClick = { expandedCategory = true },
                        label = {
                            Text(
                                categories.find { it.id == selectedCategoryId }?.name ?: "All Categories",
                                maxLines = 1
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Categories") },
                            onClick = {
                                selectedCategoryId = null
                                expandedCategory = false
                            }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategoryId = category.id
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }
                
                // Type filter
                var expandedType by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(1f)) {
                    FilterChip(
                        selected = selectedType != null,
                        onClick = { expandedType = true },
                        label = { Text(selectedType?.name ?: "All Types") }
                    )
                    DropdownMenu(
                        expanded = expandedType,
                        onDismissRequest = { expandedType = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Types") },
                            onClick = {
                                selectedType = null
                                expandedType = false
                            }
                        )
                        TransactionType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedType = type
                                    expandedType = false
                                }
                            )
                        }
                    }
                }
                
                // Clear filters
                if (selectedCategoryId != null || selectedType != null) {
                    TextButton(onClick = {
                        selectedCategoryId = null
                        selectedType = null
                        transactionViewModel.clearFilters()
                    }) {
                        Text("Clear")
                    }
                }
            }
            
            // Results
            if (filteredTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No transactions found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredTransactions) { transaction ->
                        TransactionRow(transaction = transaction)
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRow(transaction: TransactionEntity) {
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
                    text = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(transaction.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Text(
                text = CurrencyFormatter.format(transaction.amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (transaction.type == TransactionType.INCOME.value) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

