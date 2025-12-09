package com.dailyreminderpro.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dailyreminderpro.data.local.entity.ReminderHistoryEntity
import com.dailyreminderpro.data.repository.ReminderRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * ViewModel for the history screen.
 */
class HistoryViewModel(
    private val repository: ReminderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()
    
    init {
        loadHistory()
    }
    
    private fun loadHistory() {
        viewModelScope.launch {
            repository.getAllHistory()
                .collect { history ->
                    _uiState.update {
                        it.copy(
                            allHistory = history,
                            filteredHistory = filterHistory(history, it.filter),
                            isLoading = false
                        )
                    }
                }
        }
    }
    
    fun setFilter(filter: HistoryFilter) {
        _uiState.update {
            it.copy(
                filter = filter,
                filteredHistory = filterHistory(it.allHistory, filter)
            )
        }
    }
    
    private fun filterHistory(
        history: List<ReminderHistoryEntity>,
        filter: HistoryFilter
    ): List<ReminderHistoryEntity> {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        
        return when (filter) {
            HistoryFilter.ALL -> history
            HistoryFilter.TODAY -> history.filter { 
                it.date == today.format(formatter)
            }
            HistoryFilter.THIS_WEEK -> history.filter { 
                val date = LocalDate.parse(it.date, formatter)
                date.isAfter(today.minusDays(7))
            }
            HistoryFilter.THIS_MONTH -> history.filter {
                val date = LocalDate.parse(it.date, formatter)
                date.isAfter(today.minusDays(30))
            }
            HistoryFilter.COMPLETED -> history.filter { 
                it.status == "COMPLETED"
            }
            HistoryFilter.MISSED -> history.filter { 
                it.status == "MISSED"
            }
        }
    }
}

data class HistoryUiState(
    val allHistory: List<ReminderHistoryEntity> = emptyList(),
    val filteredHistory: List<ReminderHistoryEntity> = emptyList(),
    val filter: HistoryFilter = HistoryFilter.ALL,
    val isLoading: Boolean = true
)

enum class HistoryFilter(val displayName: String) {
    ALL("All"),
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    COMPLETED("Completed"),
    MISSED("Missed")
}

class HistoryViewModelFactory(
    private val repository: ReminderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            return HistoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
