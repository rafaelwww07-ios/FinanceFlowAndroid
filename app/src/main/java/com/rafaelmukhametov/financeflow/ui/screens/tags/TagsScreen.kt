package com.rafaelmukhametov.financeflow.ui.screens.tags

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rafaelmukhametov.financeflow.FinanceFlowApplication
import com.rafaelmukhametov.financeflow.util.ColorUtils
import com.rafaelmukhametov.financeflow.viewmodel.TagViewModel
import com.rafaelmukhametov.financeflow.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagsScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as FinanceFlowApplication
    val factory = ViewModelFactory(application)
    val viewModel: TagViewModel = viewModel(factory = factory)
    
    val tags by viewModel.tags.collectAsState()
    var showingAddTag by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tags") },
                actions = {
                    IconButton(onClick = { showingAddTag = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Tag")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (tags.isEmpty()) {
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
                        text = "No tags",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Create tags to organize your transactions",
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
                items(tags) { tag ->
                    TagRow(tag = tag, viewModel = viewModel)
                }
            }
        }
    }
    
    if (showingAddTag) {
        AddTagDialog(
            onDismiss = { showingAddTag = false },
            viewModel = viewModel
        )
    }
}

@Composable
fun TagRow(
    tag: com.rafaelmukhametov.financeflow.data.entity.TagEntity,
    viewModel: TagViewModel
) {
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(ColorUtils.hexToColor(tag.colorHex ?: "#000000"))
                )
                
                Text(
                    text = tag.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Text(
                text = "0 transactions", // TODO: Get actual count
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AddTagDialog(
    onDismiss: () -> Unit,
    viewModel: TagViewModel
) {
    var nameText by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf("#2196F3") }
    val scope = rememberCoroutineScope()
    
    val colors = listOf(
        "#F44336", "#FF9800", "#FFEB3B", "#4CAF50", "#00BCD4",
        "#2196F3", "#3F51B5", "#9C27B0", "#E91E63", "#795548", "#9E9E9E"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Tag") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Tag Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text(
                    text = "Color",
                    style = MaterialTheme.typography.labelMedium
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colors.forEach { colorHex ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ColorUtils.hexToColor(colorHex))
                                .clickable { selectedColorHex = colorHex }
                        ) {
                            if (selectedColorHex == colorHex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (nameText.isNotEmpty()) {
                        scope.launch {
                            viewModel.addTag(nameText, selectedColorHex)
                            onDismiss()
                        }
                    }
                },
                enabled = nameText.isNotEmpty()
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

