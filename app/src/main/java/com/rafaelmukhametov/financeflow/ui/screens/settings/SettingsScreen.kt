package com.rafaelmukhametov.financeflow.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rafaelmukhametov.financeflow.security.SecurityService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    var hasPIN by remember { mutableStateOf(SecurityService.hasPIN(context)) }
    var biometricEnabled by remember { mutableStateOf(SecurityService.isBiometricEnabled(context)) }
    var canUseBiometric by remember { mutableStateOf(SecurityService.canAuthenticate(context)) }
    var showingPINSetup by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings") })
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Security",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            if (canUseBiometric) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Biometric Authentication",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = biometricEnabled,
                            onCheckedChange = {
                                biometricEnabled = it
                                SecurityService.setBiometricEnabled(context, it)
                            }
                        )
                    }
                }
            }
            
            item {
                if (hasPIN) {
                    Button(
                        onClick = {
                            SecurityService.removePIN(context)
                            hasPIN = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Remove PIN")
                    }
                } else {
                    Button(
                        onClick = { showingPINSetup = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Set PIN Code")
                    }
                }
            }
            
            item {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }
            
            item {
                Text(
                    text = "Data Management",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            item {
                ListItem(
                    headlineContent = { Text("Tags") },
                    leadingContent = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        navController.navigate("tags")
                    }
                )
            }
            
            item {
                ListItem(
                    headlineContent = { Text("Templates") },
                    leadingContent = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        navController.navigate("templates")
                    }
                )
            }
            
            item {
                ListItem(
                    headlineContent = { Text("Export Data") },
                    leadingContent = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        // TODO: Implement export
                    }
                )
            }
            
            item {
                ListItem(
                    headlineContent = { Text("Import Data") },
                    leadingContent = {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier.clickable {
                        // TODO: Implement import
                    }
                )
            }
            
            item {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }
            
            item {
                Text(
                    text = "About",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            item {
                Text(
                    text = "FinanceFlow Android",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Version 1.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    
    if (showingPINSetup) {
        // PIN Setup Dialog would go here
    }
}

