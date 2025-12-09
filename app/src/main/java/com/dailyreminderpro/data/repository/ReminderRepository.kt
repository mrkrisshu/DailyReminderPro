package com.dailyreminderpro.data.repository

import com.dailyreminderpro.data.local.db.DailyStatResult
import com.dailyreminderpro.data.local.db.HistoryDao
import com.dailyreminderpro.data.local.db.ReminderDao
import com.dailyreminderpro.data.local.entity.ReminderEntity
import com.dailyreminderpro.data.local.entity.ReminderHistoryEntity
import com.dailyreminderpro.domain.model.DailyStat
import com.dailyreminderpro.domain.model.Reminder
import com.dailyreminderpro.domain.model.StreakStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Repository for reminder operations.
 * Acts as a single source of truth for reminder data.
 */
class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val historyDao: HistoryDao
) {
    
    // ==================== REMINDERS ====================
    
    /**
     * Get all reminders as Flow.
     */
    fun getAllReminders(): Flow<List<Reminder>> {
        return reminderDao.getAllRemindersFlow().map { entities ->
            entities.map { it.toReminder() }
        }
    }
    
    /**
     * Get enabled reminders as Flow.
     */
    fun getEnabledReminders(): Flow<List<Reminder>> {
        return reminderDao.getEnabledRemindersFlow().map { entities ->
            entities.map { it.toReminder() }
        }
    }
    
    /**
     * Get today's reminders for the checklist.
     */
    fun getTodayReminders(): Flow<List<Reminder>> {
        return reminderDao.getTodayRemindersFlow().map { entities ->
            entities.map { it.toReminder() }
        }
    }
    
    /**
     * Get pending (not completed) reminders.
     */
    fun getPendingReminders(): Flow<List<Reminder>> {
        return reminderDao.getPendingRemindersFlow().map { entities ->
            entities.map { it.toReminder() }
        }
    }
    
    /**
     * Get completed reminders.
     */
    fun getCompletedReminders(): Flow<List<Reminder>> {
        return reminderDao.getCompletedRemindersFlow().map { entities ->
            entities.map { it.toReminder() }
        }
    }
    
    /**
     * Get reminder by ID.
     */
    suspend fun getReminderById(id: Long): Reminder? {
        return reminderDao.getReminderById(id)?.toReminder()
    }
    
    /**
     * Get reminder by ID as Flow.
     */
    fun getReminderByIdFlow(id: Long): Flow<Reminder?> {
        return reminderDao.getReminderByIdFlow(id).map { it?.toReminder() }
    }
    
    /**
     * Get reminders by category.
     */
    fun getRemindersByCategory(category: String): Flow<List<Reminder>> {
        return reminderDao.getRemindersByCategory(category).map { entities ->
            entities.map { it.toReminder() }
        }
    }
    
    /**
     * Search reminders.
     */
    fun searchReminders(query: String): Flow<List<Reminder>> {
        return reminderDao.searchReminders(query).map { entities ->
            entities.map { it.toReminder() }
        }
    }
    
    /**
     * Get all enabled reminders (non-flow, for AlarmScheduler).
     */
    suspend fun getEnabledRemindersList(): List<Reminder> {
        return reminderDao.getEnabledReminders().map { it.toReminder() }
    }
    
    /**
     * Get location-based reminders.
     */
    suspend fun getLocationReminders(): List<Reminder> {
        return reminderDao.getLocationReminders().map { it.toReminder() }
    }
    
    /**
     * Insert or update a reminder.
     */
    suspend fun saveReminder(reminder: Reminder): Long {
        val entity = ReminderEntity.fromReminder(reminder)
        return reminderDao.insertReminder(entity)
    }
    
    /**
     * Toggle reminder enabled state.
     */
    suspend fun toggleEnabled(id: Long, isEnabled: Boolean) {
        reminderDao.updateEnabled(id, isEnabled)
    }
    
    /**
     * Mark reminder as completed.
     */
    suspend fun markCompleted(id: Long, isCompleted: Boolean) {
        reminderDao.updateCompleted(id, isCompleted)
        
        // Also log to history
        if (isCompleted) {
            val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            val existing = historyDao.getHistoryForReminderOnDate(id, today)
            if (existing == null) {
                historyDao.insertHistory(
                    ReminderHistoryEntity(
                        reminderId = id,
                        date = today,
                        scheduledTimeMillis = System.currentTimeMillis(),
                        actionTimeMillis = System.currentTimeMillis(),
                        status = "COMPLETED"
                    )
                )
            } else {
                historyDao.updateStatus(existing.id, "COMPLETED")
            }
        }
    }
    
    /**
     * Delete a reminder.
     */
    suspend fun deleteReminder(id: Long) {
        reminderDao.deleteReminderById(id)
    }
    
    /**
     * Update calendar event ID.
     */
    suspend fun updateCalendarEventId(id: Long, eventId: String?) {
        reminderDao.updateCalendarEventId(id, eventId)
    }
    
    /**
     * Reset daily reminders (called at midnight).
     */
    suspend fun resetDailyReminders() {
        reminderDao.resetDailyReminders()
    }
    
    // ==================== HISTORY ====================
    
    /**
     * Get all history.
     */
    fun getAllHistory(): Flow<List<ReminderHistoryEntity>> {
        return historyDao.getAllHistoryFlow()
    }
    
    /**
     * Get history between dates.
     */
    fun getHistoryBetweenDates(startDate: String, endDate: String): Flow<List<ReminderHistoryEntity>> {
        return historyDao.getHistoryBetweenDates(startDate, endDate)
    }
    
    /**
     * Get history by status.
     */
    fun getHistoryByStatus(status: String): Flow<List<ReminderHistoryEntity>> {
        return historyDao.getHistoryByStatus(status)
    }
    
    /**
     * Log a reminder as missed.
     */
    suspend fun logMissedReminder(reminderId: Long) {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val existing = historyDao.getHistoryForReminderOnDate(reminderId, today)
        if (existing == null) {
            historyDao.insertHistory(
                ReminderHistoryEntity(
                    reminderId = reminderId,
                    date = today,
                    scheduledTimeMillis = System.currentTimeMillis(),
                    status = "MISSED"
                )
            )
        }
    }
    
    /**
     * Log a snooze action.
     */
    suspend fun logSnooze(reminderId: Long) {
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val existing = historyDao.getHistoryForReminderOnDate(reminderId, today)
        if (existing != null) {
            historyDao.incrementSnoozeCount(existing.id)
        } else {
            historyDao.insertHistory(
                ReminderHistoryEntity(
                    reminderId = reminderId,
                    date = today,
                    scheduledTimeMillis = System.currentTimeMillis(),
                    status = "SNOOZED"
                )
            )
        }
    }
    
    // ==================== ANALYTICS ====================
    
    /**
     * Get habit tracking statistics.
     */
    suspend fun getStreakStats(): StreakStats {
        val weeklyCompleted = historyDao.getWeeklyCompletedCount()
        val weeklyMissed = historyDao.getWeeklyMissedCount()
        val monthlyCompleted = historyDao.getMonthlyCompletedCount()
        val monthlyMissed = historyDao.getMonthlyMissedCount()
        val totalCompleted = historyDao.getTotalCompletedCount()
        val totalMissed = historyDao.getTotalMissedCount()
        
        // Calculate streaks
        val completedDates = historyDao.getCompletedDates()
        val currentStreak = calculateCurrentStreak(completedDates)
        val longestStreak = calculateLongestStreak(completedDates)
        
        // Get daily stats for chart
        val dailyStatsRaw = historyDao.getDailyStats("-30 days")
        val dailyStats = dailyStatsRaw.map { 
            DailyStat(it.date, it.completed, it.missed, it.total) 
        }
        
        val total = totalCompleted + totalMissed
        val completionRate = if (total > 0) totalCompleted.toFloat() / total else 0f
        
        return StreakStats(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            weeklyCompleted = weeklyCompleted,
            weeklyMissed = weeklyMissed,
            monthlyCompleted = monthlyCompleted,
            monthlyMissed = monthlyMissed,
            totalCompleted = totalCompleted,
            totalMissed = totalMissed,
            completionRate = completionRate,
            dailyStats = dailyStats
        )
    }
    
    /**
     * Calculate current streak from completed dates.
     */
    private fun calculateCurrentStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val today = LocalDate.now()
        var streak = 0
        var checkDate = today
        
        val dateSet = dates.map { LocalDate.parse(it, formatter) }.toSet()
        
        while (dateSet.contains(checkDate) || (streak == 0 && dateSet.contains(checkDate.minusDays(1)))) {
            if (dateSet.contains(checkDate)) {
                streak++
            } else if (streak == 0) {
                checkDate = checkDate.minusDays(1)
                continue
            }
            checkDate = checkDate.minusDays(1)
        }
        
        return streak
    }
    
    /**
     * Calculate longest streak from completed dates.
     */
    private fun calculateLongestStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val sortedDates = dates.map { LocalDate.parse(it, formatter) }.sorted()
        
        var longest = 1
        var current = 1
        
        for (i in 1 until sortedDates.size) {
            val daysBetween = ChronoUnit.DAYS.between(sortedDates[i - 1], sortedDates[i])
            if (daysBetween == 1L) {
                current++
                longest = maxOf(longest, current)
            } else {
                current = 1
            }
        }
        
        return longest
    }
}
