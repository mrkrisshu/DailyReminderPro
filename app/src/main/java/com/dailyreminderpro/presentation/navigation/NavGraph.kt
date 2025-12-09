package com.dailyreminderpro.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dailyreminderpro.data.local.db.ReminderDatabase
import com.dailyreminderpro.data.repository.ReminderRepository
import com.dailyreminderpro.data.repository.SettingsRepository
import com.dailyreminderpro.notification.AlarmScheduler
import com.dailyreminderpro.presentation.screens.addreminder.*
import com.dailyreminderpro.presentation.screens.analytics.*
import com.dailyreminderpro.presentation.screens.checklist.*
import com.dailyreminderpro.presentation.screens.history.*
import com.dailyreminderpro.presentation.screens.home.*
import com.dailyreminderpro.presentation.screens.settings.*

/**
 * Navigation graph for the app.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    prefilledTitle: String? = null,
    prefilledHour: Int? = null,
    prefilledMinute: Int = 0
) {
    val context = LocalContext.current
    
    // Create dependencies
    val database = ReminderDatabase.getInstance(context)
    val reminderRepository = ReminderRepository(database.reminderDao(), database.historyDao())
    val settingsRepository = SettingsRepository(context)
    val alarmScheduler = AlarmScheduler(context)
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(reminderRepository, alarmScheduler)
            )
            HomeScreen(
                viewModel = viewModel,
                onNavigateToAdd = { navController.navigate(Screen.AddReminder.route) },
                onNavigateToEdit = { id -> navController.navigate(Screen.EditReminder.createRoute(id)) },
                onNavigateToChecklist = { navController.navigate(Screen.Checklist.route) },
                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onVoiceInput = { title, hour, minute ->
                    navController.navigate(
                        "${Screen.AddReminder.route}?title=$title&hour=${hour ?: ""}&minute=$minute"
                    )
                }
            )
        }
        
        composable(
            route = "${Screen.AddReminder.route}?title={title}&hour={hour}&minute={minute}",
            arguments = listOf(
                navArgument("title") { defaultValue = "" },
                navArgument("hour") { defaultValue = "" },
                navArgument("minute") { defaultValue = "0" }
            )
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title") ?: ""
            val hourStr = backStackEntry.arguments?.getString("hour") ?: ""
            val hour = hourStr.toIntOrNull()
            val minute = backStackEntry.arguments?.getString("minute")?.toIntOrNull() ?: 0
            
            val viewModel: AddReminderViewModel = viewModel(
                factory = AddReminderViewModelFactory(reminderRepository, alarmScheduler)
            )
            
            // Set prefilled data if from voice input
            if (title.isNotBlank()) {
                viewModel.setPrefilledData(title, hour, minute)
            }
            
            AddReminderScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.AddReminder.route) {
            val viewModel: AddReminderViewModel = viewModel(
                factory = AddReminderViewModelFactory(reminderRepository, alarmScheduler)
            )
            AddReminderScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.EditReminder.route,
            arguments = listOf(
                navArgument("reminderId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val reminderId = backStackEntry.arguments?.getLong("reminderId") ?: 0L
            val viewModel: AddReminderViewModel = viewModel(
                factory = AddReminderViewModelFactory(reminderRepository, alarmScheduler, reminderId)
            )
            AddReminderScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Checklist.route) {
            val viewModel: ChecklistViewModel = viewModel(
                factory = ChecklistViewModelFactory(reminderRepository)
            )
            ChecklistScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Analytics.route) {
            val viewModel: AnalyticsViewModel = viewModel(
                factory = AnalyticsViewModelFactory(reminderRepository)
            )
            AnalyticsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.History.route) {
            val viewModel: HistoryViewModel = viewModel(
                factory = HistoryViewModelFactory(reminderRepository)
            )
            HistoryScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Settings.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(settingsRepository)
            )
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
