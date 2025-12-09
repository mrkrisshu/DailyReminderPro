package com.dailyreminderpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.dailyreminderpro.data.repository.SettingsRepository
import com.dailyreminderpro.presentation.navigation.NavGraph
import com.dailyreminderpro.presentation.ui.theme.DailyReminderProTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Main activity for Daily Reminder Pro.
 */
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val settingsRepository = SettingsRepository(this)
        
        setContent {
            val navController = rememberNavController()
            
            // Observe dark mode preference
            val darkModePreference by settingsRepository.darkModeFlow.collectAsState(
                initial = runBlocking { settingsRepository.darkModeFlow.first() }
            )
            
            val isDarkTheme = when (darkModePreference) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            
            DailyReminderProTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph(navController = navController)
                }
            }
        }
    }
}
