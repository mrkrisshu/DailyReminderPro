package com.dailyreminderpro.presentation.screens.checklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dailyreminderpro.data.repository.ReminderRepository
import com.dailyreminderpro.domain.model.Reminder
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for the daily checklist screen.
 */
class ChecklistViewModel(
    private val repository: ReminderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ChecklistUiState())
    val uiState: StateFlow<ChecklistUiState> = _uiState.asStateFlow()
    
    init {
        loadTodayReminders()
    }
    
    private fun loadTodayReminders() {
        viewModelScope.launch {
            repository.getTodayReminders()
                .collect { reminders ->
                    val completed = reminders.count { it.isCompleted }
                    val total = reminders.size
                    _uiState.update {
                        it.copy(
                            reminders = reminders,
                            completedCount = completed,
                            totalCount = total,
                            progress = if (total > 0) completed.toFloat() / total else 0f,
                            isLoading = false
                        )
                    }
                }
        }
    }
    
    fun toggleComplete(reminder: Reminder) {
        viewModelScope.launch {
            repository.markCompleted(reminder.id, !reminder.isCompleted)
        }
    }
}

data class ChecklistUiState(
    val reminders: List<Reminder> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val progress: Float = 0f,
    val isLoading: Boolean = true
)

class ChecklistViewModelFactory(
    private val repository: ReminderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChecklistViewModel::class.java)) {
            return ChecklistViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
