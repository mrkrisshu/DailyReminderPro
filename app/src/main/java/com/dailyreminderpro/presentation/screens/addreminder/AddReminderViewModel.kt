package com.dailyreminderpro.presentation.screens.addreminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dailyreminderpro.data.repository.ReminderRepository
import com.dailyreminderpro.domain.model.Category
import com.dailyreminderpro.domain.model.Reminder
import com.dailyreminderpro.domain.model.RepeatOption
import com.dailyreminderpro.notification.AlarmScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * ViewModel for Add/Edit Reminder screen.
 */
class AddReminderViewModel(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler,
    private val reminderId: Long? = null
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AddReminderUiState())
    val uiState: StateFlow<AddReminderUiState> = _uiState.asStateFlow()
    
    init {
        if (reminderId != null && reminderId > 0) {
            loadReminder(reminderId)
        }
    }
    
    private fun loadReminder(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val reminder = repository.getReminderById(id)
            if (reminder != null) {
                _uiState.update {
                    it.copy(
                        isEditing = true,
                        title = reminder.title,
                        description = reminder.description,
                        category = reminder.category,
                        time = reminder.time.toLocalTime(),
                        repeatOption = reminder.repeatOption,
                        customDays = reminder.customDays,
                        locationName = reminder.locationName ?: "",
                        locationLat = reminder.locationLat,
                        locationLng = reminder.locationLng,
                        syncToCalendar = reminder.syncToCalendar,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Reminder not found") }
            }
        }
    }
    
    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }
    
    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }
    
    fun updateCategory(category: Category) {
        _uiState.update { it.copy(category = category) }
    }
    
    fun updateTime(hour: Int, minute: Int) {
        _uiState.update { it.copy(time = LocalTime.of(hour, minute)) }
    }
    
    fun updateRepeatOption(option: RepeatOption) {
        _uiState.update { it.copy(repeatOption = option) }
    }
    
    fun updateCustomDays(days: List<Int>) {
        _uiState.update { it.copy(customDays = days) }
    }
    
    fun updateLocation(name: String, lat: Double?, lng: Double?) {
        _uiState.update { 
            it.copy(
                locationName = name,
                locationLat = lat,
                locationLng = lng
            )
        }
    }
    
    fun updateSyncToCalendar(sync: Boolean) {
        _uiState.update { it.copy(syncToCalendar = sync) }
    }
    
    fun saveReminder(onSuccess: () -> Unit) {
        val state = _uiState.value
        
        if (state.title.isBlank()) {
            _uiState.update { it.copy(error = "Title is required") }
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            
            try {
                val now = LocalDateTime.now()
                val reminderTime = LocalDateTime.of(now.toLocalDate(), state.time)
                    .let { if (it.isBefore(now)) it.plusDays(1) else it }
                
                val reminder = Reminder(
                    id = reminderId ?: 0,
                    title = state.title.trim(),
                    description = state.description.trim(),
                    category = state.category,
                    time = reminderTime,
                    repeatOption = state.repeatOption,
                    customDays = state.customDays,
                    isEnabled = true,
                    locationName = state.locationName.ifBlank { null },
                    locationLat = state.locationLat,
                    locationLng = state.locationLng,
                    syncToCalendar = state.syncToCalendar
                )
                
                val savedId = repository.saveReminder(reminder)
                alarmScheduler.scheduleAlarm(reminder.copy(id = savedId))
                
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSaving = false, 
                        error = e.message ?: "Failed to save reminder"
                    ) 
                }
            }
        }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    fun setPrefilledData(title: String, hour: Int?, minute: Int) {
        _uiState.update { 
            it.copy(
                title = title,
                time = LocalTime.of(hour ?: 9, minute)
            ) 
        }
    }
}

data class AddReminderUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val title: String = "",
    val description: String = "",
    val category: Category = Category.OTHERS,
    val time: LocalTime = LocalTime.of(9, 0),
    val repeatOption: RepeatOption = RepeatOption.ONCE,
    val customDays: List<Int> = emptyList(),
    val locationName: String = "",
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val syncToCalendar: Boolean = false
)

class AddReminderViewModelFactory(
    private val repository: ReminderRepository,
    private val alarmScheduler: AlarmScheduler,
    private val reminderId: Long? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddReminderViewModel::class.java)) {
            return AddReminderViewModel(repository, alarmScheduler, reminderId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
