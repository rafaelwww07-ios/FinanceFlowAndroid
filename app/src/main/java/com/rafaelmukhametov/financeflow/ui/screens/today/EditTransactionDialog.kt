package com.rafaelmukhametov.financeflow.ui.screens.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.entity.TransactionEntity
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import com.rafaelmukhametov.financeflow.viewmodel.CategoryViewModel
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionDialog(
    transaction: TransactionEntity,
    onDismiss: () -> Unit,
    transactionViewModel: TransactionViewModel,
    categoryViewModel: CategoryViewModel
) {
    var amountText by remember { mutableStateOf(transaction.amount.toString()) }
    var selectedType by remember { mutableStateOf(TransactionType.fromString(transaction.type)) }
    var selectedCategoryId by remember { mutableStateOf(transaction.categoryId) }
    var note by remember { mutableStateOf(transaction.note ?: "") }
    var date by remember { mutableStateOf(transaction.date) }
    val scope = rememberCoroutineScope()
    
    val categories by categoryViewModel.categories.collectAsState()
    val filteredCategories = categories.filter { it.transactionType == selectedType.value }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Edit Transaction",
                    style = MaterialTheme.typography.headlineMedium
                )
                
                // Amount
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // Type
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
                
                // Category
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleSmall
                )
                
                if (filteredCategories.isNotEmpty()) {
                    if (selectedCategoryId == null) {
                        selectedCategoryId = filteredCategories.first().id
                    }
                    
                    filteredCategories.forEach { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Text(category.name)
                            RadioButton(
                                selected = selectedCategoryId == category.id,
                                onClick = { selectedCategoryId = category.id }
                            )
                        }
                    }
                }
                
                // Note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                
                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = {
                            val amount = amountText.toDoubleOrNull() ?: 0.0
                            if (amount > 0 && selectedCategoryId != null) {
                                scope.launch {
                                    val updatedTransaction = transaction.copy(
                                        amount = amount,
                                        type = selectedType.value,
                                        categoryId = selectedCategoryId,
                                        date = date,
                                        note = note.ifEmpty { null }
                                    )
                                    transactionViewModel.updateTransaction(updatedTransaction)
                                    onDismiss()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = amountText.toDoubleOrNull() != null && selectedCategoryId != null
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}


