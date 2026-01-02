package com.rafaelmukhametov.financeflow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rafaelmukhametov.financeflow.ui.screens.today.TodayScreen
import com.rafaelmukhametov.financeflow.ui.screens.statistics.StatisticsScreen
import com.rafaelmukhametov.financeflow.ui.screens.settings.SettingsScreen
import com.rafaelmukhametov.financeflow.ui.screens.budgets.BudgetsScreen
import com.rafaelmukhametov.financeflow.ui.screens.goals.GoalsScreen
import com.rafaelmukhametov.financeflow.ui.screens.accounts.AccountsScreen
import com.rafaelmukhametov.financeflow.ui.screens.categories.CategoriesScreen
import com.rafaelmukhametov.financeflow.ui.screens.insights.InsightsScreen
import com.rafaelmukhametov.financeflow.ui.screens.heatmap.HeatmapScreen
import com.rafaelmukhametov.financeflow.ui.screens.forecast.ForecastScreen
import com.rafaelmukhametov.financeflow.ui.screens.calendar.CalendarScreen
import com.rafaelmukhametov.financeflow.ui.screens.social.SocialScreen
import com.rafaelmukhametov.financeflow.ui.screens.achievements.AchievementsScreen
import com.rafaelmukhametov.financeflow.ui.screens.tags.TagsScreen
import com.rafaelmukhametov.financeflow.ui.screens.templates.TemplatesScreen
import com.rafaelmukhametov.financeflow.ui.screens.search.SearchTransactionsScreen

sealed class Screen(val route: String) {
    object Today : Screen("today")
    object Statistics : Screen("statistics")
    object Insights : Screen("insights")
    object Heatmap : Screen("heatmap")
    object Forecast : Screen("forecast")
    object Budgets : Screen("budgets")
    object Goals : Screen("goals")
    object Accounts : Screen("accounts")
    object Calendar : Screen("calendar")
    object Categories : Screen("categories")
    object Social : Screen("social")
    object Achievements : Screen("achievements")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Today.route
    ) {
        composable(Screen.Today.route) {
            TodayScreen(navController = navController)
        }
        composable(Screen.Statistics.route) {
            StatisticsScreen(navController = navController)
        }
        composable(Screen.Insights.route) {
            InsightsScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Budgets.route) {
            BudgetsScreen(navController = navController)
        }
        composable(Screen.Goals.route) {
            GoalsScreen(navController = navController)
        }
        composable(Screen.Accounts.route) {
            AccountsScreen(navController = navController)
        }
        composable(Screen.Categories.route) {
            CategoriesScreen(navController = navController)
        }
        composable(Screen.Heatmap.route) {
            HeatmapScreen(navController = navController)
        }
        composable(Screen.Forecast.route) {
            ForecastScreen(navController = navController)
        }
        composable(Screen.Calendar.route) {
            CalendarScreen(navController = navController)
        }
        composable(Screen.Social.route) {
            SocialScreen(navController = navController)
        }
        composable(Screen.Achievements.route) {
            AchievementsScreen(navController = navController)
        }
        composable("tags") {
            TagsScreen(navController = navController)
        }
        composable("templates") {
            TemplatesScreen(navController = navController)
        }
        composable("search") {
            SearchTransactionsScreen(navController = navController)
        }
    }
}

