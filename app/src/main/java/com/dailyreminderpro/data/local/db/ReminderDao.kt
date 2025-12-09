package com.dailyreminderpro.data.local.db

import androidx.room.*
import com.dailyreminderpro.data.local.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for reminder operations.
 */
@Dao
interface ReminderDao {
    
    // ==================== INSERT ====================
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderEntity>)
    
    // ==================== UPDATE ====================
    
    @Update
    suspend fun updateReminder(reminder: ReminderEntity)
    
    @Query("UPDATE reminders SET isEnabled = :isEnabled, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateEnabled(id: Long, isEnabled: Boolean, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE reminders SET isCompleted = :isCompleted, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateCompleted(id: Long, isCompleted: Boolean, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE reminders SET calendarEventId = :eventId, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateCalendarEventId(id: Long, eventId: String?, timestamp: Long = System.currentTimeMillis())
    
    // Reset all reminders for a new day
    @Query("UPDATE reminders SET isCompleted = 0, updatedAt = :timestamp WHERE repeatOption != 'ONCE'")
    suspend fun resetDailyReminders(timestamp: Long = System.currentTimeMillis())
    
    // ==================== DELETE ====================
    
    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)
    
    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)
    
    @Query("DELETE FROM reminders")
    suspend fun deleteAllReminders()
    
    // ==================== QUERIES ====================
    
    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): ReminderEntity?
    
    @Query("SELECT * FROM reminders WHERE id = :id")
    fun getReminderByIdFlow(id: Long): Flow<ReminderEntity?>
    
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun getAllRemindersFlow(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    suspend fun getAllReminders(): List<ReminderEntity>
    
    @Query("SELECT * FROM reminders WHERE isEnabled = 1 ORDER BY hour ASC, minute ASC")
    fun getEnabledRemindersFlow(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE isEnabled = 1 ORDER BY hour ASC, minute ASC")
    suspend fun getEnabledReminders(): List<ReminderEntity>
    
    @Query("SELECT * FROM reminders WHERE category = :category ORDER BY hour ASC, minute ASC")
    fun getRemindersByCategory(category: String): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE isCompleted = 0 AND isEnabled = 1 ORDER BY hour ASC, minute ASC")
    fun getPendingRemindersFlow(): Flow<List<ReminderEntity>>
    
    @Query("SELECT * FROM reminders WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    fun getCompletedRemindersFlow(): Flow<List<ReminderEntity>>
    
    // For today's checklist
    @Query("""
        SELECT * FROM reminders 
        WHERE isEnabled = 1 
        AND (repeatOption = 'DAILY' 
            OR repeatOption = 'ONCE' 
            OR (repeatOption = 'WEEKDAYS' AND strftime('%w', 'now') BETWEEN '1' AND '5')
            OR (repeatOption = 'WEEKENDS' AND strftime('%w', 'now') IN ('0', '6'))
        )
        ORDER BY hour ASC, minute ASC
    """)
    fun getTodayRemindersFlow(): Flow<List<ReminderEntity>>
    
    // Location-based reminders
    @Query("SELECT * FROM reminders WHERE locationLat IS NOT NULL AND isEnabled = 1")
    suspend fun getLocationReminders(): List<ReminderEntity>
    
    // Calendar sync reminders
    @Query("SELECT * FROM reminders WHERE syncToCalendar = 1")
    suspend fun getCalendarSyncReminders(): List<ReminderEntity>
    
    // Search
    @Query("SELECT * FROM reminders WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchReminders(query: String): Flow<List<ReminderEntity>>
    
    // Count
    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun getRemindersCount(): Int
    
    @Query("SELECT COUNT(*) FROM reminders WHERE isCompleted = 1")
    suspend fun getCompletedCount(): Int
}
