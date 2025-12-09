package com.dailyreminderpro.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dailyreminderpro.data.repository.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the settings screen.
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                settingsRepository.darkModeFlow,
                settingsRepository.notificationsEnabledFlow,
                settingsRepository.snoozeDurationFlow,
                settingsRepository.showQuotesFlow,
                settingsRepository.locationRemindersEnabledFlow,
                settingsRepository.calendarSyncEnabledFlow
            ) { darkMode, notif, snooze, quotes, location, calendar ->
                SettingsUiState(
                    darkMode = darkMode,
                    notificationsEnabled = notif,
                    snoozeDuration = snooze,
                    showQuotes = quotes,
                    locationRemindersEnabled = location,
                    calendarSyncEnabled = calendar,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    fun setDarkMode(mode: String) {
        viewModelScope.launch {
            settingsRepository.setDarkMode(mode)
        }
    }
    
    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
        }
    }
    
    fun setSnoozeDuration(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setSnoozeDuration(minutes)
        }
    }
    
    fun setShowQuotes(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowQuotes(show)
        }
    }
    
    fun setLocationReminders(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setLocationRemindersEnabled(enabled)
        }
    }
    
    fun setCalendarSync(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCalendarSyncEnabled(enabled)
        }
    }
}

data class SettingsUiState(
    val darkMode: String = "system",
    val notificationsEnabled: Boolean = true,
    val snoozeDuration: Int = 5,
    val showQuotes: Boolean = true,
    val locationRemindersEnabled: Boolean = false,
    val calendarSyncEnabled: Boolean = false,
    val isLoading: Boolean = true
)

class SettingsViewModelFactory(
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            return SettingsViewModel(settingsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
