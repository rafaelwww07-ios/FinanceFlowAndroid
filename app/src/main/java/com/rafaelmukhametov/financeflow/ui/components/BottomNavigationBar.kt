package com.rafaelmukhametov.financeflow.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.rafaelmukhametov.financeflow.ui.navigation.Screen

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Today.route, "Today", Icons.Default.Home),
    BottomNavItem(Screen.Statistics.route, "Statistics", Icons.Default.Home), // TODO: Replace with chart icon
    BottomNavItem(Screen.Insights.route, "Insights", Icons.Default.Home), // TODO: Replace with insights icon
    BottomNavItem(Screen.Budgets.route, "Budgets", Icons.Default.AccountCircle),
    BottomNavItem(Screen.Settings.route, "Settings", Icons.Default.Settings)
)

@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route
    
    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

