package com.dailyreminderpro.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dailyreminderpro.data.repository.ReminderRepository
import com.dailyreminderpro.domain.model.Reminder
import com.dailyreminderpro.notification.AlarmScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home screen.
 * Manages the list of reminders and user interactions.
 */
class HomeViewModel(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadReminders()
    }
    
    private fun loadReminders() {
        viewModelScope.launch {
            repository.getAllReminders()
                .catch { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
                .collect { reminders ->
                    _uiState.update { 
                        it.copy(
                            reminders = reminders,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }
    
    fun toggleReminderEnabled(reminder: Reminder) {
        viewModelScope.launch {
            val newState = !reminder.isEnabled
            repository.toggleEnabled(reminder.id, newState)
            
            if (newState) {
                alarmScheduler.scheduleAlarm(reminder.copy(isEnabled = true))
            } else {
                alarmScheduler.cancelAlarm(reminder.id)
            }
        }
    }
    
    fun markReminderComplete(reminder: Reminder) {
        viewModelScope.launch {
            repository.markCompleted(reminder.id, !reminder.isCompleted)
        }
    }
    
    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm(reminder.id)
            repository.deleteReminder(reminder.id)
        }
    }
    
    fun searchReminders(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            loadReminders()
        } else {
            viewModelScope.launch {
                repository.searchReminders(query)
                    .collect { reminders ->
                        _uiState.update { it.copy(reminders = reminders) }
                    }
            }
        }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

data class HomeUiState(
    val reminders: List<Reminder> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val searchQuery: String = ""
)

/**
 * Factory for creating HomeViewModel with dependencies.
 */
class HomeViewModelFactory(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repository, alarmScheduler) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
