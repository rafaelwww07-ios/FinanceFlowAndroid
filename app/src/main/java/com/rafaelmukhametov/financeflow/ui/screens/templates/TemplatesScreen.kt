package com.rafaelmukhametov.financeflow.ui.screens.templates

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import com.rafaelmukhametov.financeflow.util.CurrencyFormatter
import com.rafaelmukhametov.financeflow.viewmodel.CategoryViewModel
import com.rafaelmukhametov.financeflow.viewmodel.TemplateViewModel
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val templateViewModel: TemplateViewModel = viewModel(factory = factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = factory)
    val transactionViewModel: TransactionViewModel = viewModel(factory = factory)
    
    val templates by templateViewModel.templates.collectAsState()
    var showingAddTemplate by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Templates") },
                actions = {
                    IconButton(onClick = { showingAddTemplate = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Template")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (templates.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No templates",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Create templates for frequent transactions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(templates) { template ->
                    TemplateRow(
                        template = template,
                        templateViewModel = templateViewModel,
                        transactionViewModel = transactionViewModel,
                        categoryViewModel = categoryViewModel
                    )
                }
            }
        }
    }
    
    if (showingAddTemplate) {
        AddTemplateDialog(
            onDismiss = { showingAddTemplate = false },
            templateViewModel = templateViewModel,
            categoryViewModel = categoryViewModel
        )
    }
}

@Composable
fun TemplateRow(
    template: com.rafaelmukhametov.financeflow.data.entity.TransactionTemplateEntity,
    templateViewModel: TemplateViewModel,
    transactionViewModel: TransactionViewModel,
    categoryViewModel: CategoryViewModel
) {
    val scope = rememberCoroutineScope()
    val categories by categoryViewModel.categories.collectAsState()
    val category = categories.find { it.id == template.categoryId }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (category != null) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = CurrencyFormatter.format(template.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (template.type == TransactionType.INCOME.value) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
                
                Button(
                    onClick = {
                        scope.launch {
                            val category = categories.find { it.id == template.categoryId }
                            if (category != null) {
                                transactionViewModel.addTransaction(
                                    amount = template.amount,
                                    type = TransactionType.fromString(template.type),
                                    categoryId = category.id,
                                    date = Date(),
                                    note = template.note
                                )
                            }
                        }
                    },
                    modifier = Modifier.size(width = 80.dp, height = 32.dp)
                ) {
                    Text("Use", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun AddTemplateDialog(
    onDismiss: () -> Unit,
    templateViewModel: TemplateViewModel,
    categoryViewModel: CategoryViewModel
) {
    var nameText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var noteText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    
    val categories by categoryViewModel.categories.collectAsState()
    val filteredCategories = categories.filter { it.transactionType == selectedType.value }
    
    if (selectedCategoryId == null && filteredCategories.isNotEmpty()) {
        selectedCategoryId = filteredCategories.first().id
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Template") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Template Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransactionType.values().forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.name) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                // Category picker would go here
                
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (nameText.isNotEmpty() && amount > 0 && selectedCategoryId != null) {
                        scope.launch {
                            templateViewModel.addTemplate(
                                name = nameText,
                                amount = amount,
                                type = selectedType.value,
                                categoryId = selectedCategoryId,
                                note = noteText.ifEmpty { null }
                            )
                            onDismiss()
                        }
                    }
                },
                enabled = nameText.isNotEmpty() && amountText.toDoubleOrNull() != null && selectedCategoryId != null
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


