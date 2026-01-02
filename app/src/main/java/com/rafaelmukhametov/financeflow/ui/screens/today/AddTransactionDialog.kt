package com.rafaelmukhametov.financeflow.ui.screens.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.data.model.RecurringPattern
import com.rafaelmukhametov.financeflow.data.model.TransactionType
import com.rafaelmukhametov.financeflow.util.ColorUtils
import com.rafaelmukhametov.financeflow.viewmodel.AccountViewModel
import com.rafaelmukhametov.financeflow.viewmodel.CategoryViewModel
import com.rafaelmukhametov.financeflow.viewmodel.TagViewModel
import com.rafaelmukhametov.financeflow.viewmodel.TransactionViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    transactionViewModel: TransactionViewModel,
    categoryViewModel: CategoryViewModel,
    initialType: TransactionType = TransactionType.EXPENSE
) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val accountViewModel: AccountViewModel = viewModel(factory = factory)
    val tagViewModel: TagViewModel = viewModel(factory = factory)
    
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(initialType) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(Date()) }
    var isRecurring by remember { mutableStateOf(false) }
    var recurringPattern by remember { mutableStateOf(RecurringPattern.MONTHLY) }
    var selectedAccountId by remember { mutableStateOf<String?>(null) }
    var selectedTagIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val scope = rememberCoroutineScope()
    
    val categories by categoryViewModel.categories.collectAsState()
    val filteredCategories = categories.filter { it.transactionType == selectedType.value }
    val accounts by accountViewModel.accounts.collectAsState()
    val tags by tagViewModel.tags.collectAsState()
    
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
                    text = "Add Transaction",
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
                    FilterChip(
                        selected = selectedType == TransactionType.INCOME,
                        onClick = { selectedType = TransactionType.INCOME },
                        label = { Text("Income") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedType == TransactionType.EXPENSE,
                        onClick = { selectedType = TransactionType.EXPENSE },
                        label = { Text("Expense") },
                        modifier = Modifier.weight(1f)
                    )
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
                            verticalAlignment = Alignment.CenterVertically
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
                
                // Account
                if (accounts.isNotEmpty()) {
                    var expandedAccount by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = accounts.find { it.id == selectedAccountId }?.name ?: "None",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Account") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedAccount = true },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null
                                )
                            }
                        )
                        DropdownMenu(
                            expanded = expandedAccount,
                            onDismissRequest = { expandedAccount = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("None") },
                                onClick = {
                                    selectedAccountId = null
                                    expandedAccount = false
                                }
                            )
                            accounts.forEach { account ->
                                DropdownMenuItem(
                                    text = { Text(account.name) },
                                    onClick = {
                                        selectedAccountId = account.id
                                        expandedAccount = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Tags
                if (tags.isNotEmpty()) {
                    Text(
                        text = "Tags",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tags.forEach { tag ->
                            FilterChip(
                                selected = selectedTagIds.contains(tag.id),
                                onClick = {
                                    selectedTagIds = if (selectedTagIds.contains(tag.id)) {
                                        selectedTagIds - tag.id
                                    } else {
                                        selectedTagIds + tag.id
                                    }
                                },
                                label = { Text(tag.name) }
                            )
                        }
                    }
                }
                
                // Recurring
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Make this recurring")
                    Switch(
                        checked = isRecurring,
                        onCheckedChange = { isRecurring = it }
                    )
                }
                
                if (isRecurring) {
                    var expandedPattern by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = recurringPattern.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Repeat") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedPattern = true },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null
                                )
                            }
                        )
                        DropdownMenu(
                            expanded = expandedPattern,
                            onDismissRequest = { expandedPattern = false }
                        ) {
                            RecurringPattern.values().forEach { pattern ->
                                DropdownMenuItem(
                                    text = { Text(pattern.name) },
                                    onClick = {
                                        recurringPattern = pattern
                                        expandedPattern = false
                                    }
                                )
                            }
                        }
                    }
                }
                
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
                                    transactionViewModel.addTransaction(
                                        amount = amount,
                                        type = selectedType,
                                        categoryId = selectedCategoryId!!,
                                        date = date,
                                        note = note.ifEmpty { null },
                                        isRecurring = isRecurring,
                                        recurringPattern = if (isRecurring) recurringPattern.value else null,
                                        accountId = selectedAccountId,
                                        tagIds = selectedTagIds.toList()
                                    )
                                    onDismiss()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = amountText.toDoubleOrNull() != null && selectedCategoryId != null
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

