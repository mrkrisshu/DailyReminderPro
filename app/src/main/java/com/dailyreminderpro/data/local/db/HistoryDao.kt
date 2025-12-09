package com.dailyreminderpro.data.local.db

import androidx.room.*
import com.dailyreminderpro.data.local.entity.ReminderHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for reminder history operations.
 * Used for habit tracking and analytics.
 */
@Dao
interface HistoryDao {
    
    // ==================== INSERT ====================
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ReminderHistoryEntity): Long
    
    // ==================== UPDATE ====================
    
    @Update
    suspend fun updateHistory(history: ReminderHistoryEntity)
    
    @Query("UPDATE reminder_history SET status = :status, actionTimeMillis = :actionTime WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, actionTime: Long = System.currentTimeMillis())
    
    @Query("UPDATE reminder_history SET snoozeCount = snoozeCount + 1 WHERE id = :id")
    suspend fun incrementSnoozeCount(id: Long)
    
    // ==================== DELETE ====================
    
    @Delete
    suspend fun deleteHistory(history: ReminderHistoryEntity)
    
    @Query("DELETE FROM reminder_history WHERE reminderId = :reminderId")
    suspend fun deleteHistoryByReminderId(reminderId: Long)
    
    @Query("DELETE FROM reminder_history")
    suspend fun deleteAllHistory()
    
    // ==================== QUERIES ====================
    
    @Query("SELECT * FROM reminder_history WHERE id = :id")
    suspend fun getHistoryById(id: Long): ReminderHistoryEntity?
    
    @Query("SELECT * FROM reminder_history ORDER BY createdAt DESC")
    fun getAllHistoryFlow(): Flow<List<ReminderHistoryEntity>>
    
    @Query("SELECT * FROM reminder_history WHERE reminderId = :reminderId ORDER BY createdAt DESC")
    fun getHistoryByReminderId(reminderId: Long): Flow<List<ReminderHistoryEntity>>
    
    @Query("SELECT * FROM reminder_history WHERE date = :date ORDER BY scheduledTimeMillis ASC")
    fun getHistoryByDate(date: String): Flow<List<ReminderHistoryEntity>>
    
    @Query("SELECT * FROM reminder_history WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, scheduledTimeMillis ASC")
    fun getHistoryBetweenDates(startDate: String, endDate: String): Flow<List<ReminderHistoryEntity>>
    
    @Query("SELECT * FROM reminder_history WHERE status = :status ORDER BY createdAt DESC")
    fun getHistoryByStatus(status: String): Flow<List<ReminderHistoryEntity>>
    
    // ==================== ANALYTICS ====================
    
    // Weekly stats
    @Query("""
        SELECT COUNT(*) FROM reminder_history 
        WHERE status = 'COMPLETED' 
        AND date >= date('now', '-7 days')
    """)
    suspend fun getWeeklyCompletedCount(): Int
    
    @Query("""
        SELECT COUNT(*) FROM reminder_history 
        WHERE status = 'MISSED' 
        AND date >= date('now', '-7 days')
    """)
    suspend fun getWeeklyMissedCount(): Int
    
    // Monthly stats
    @Query("""
        SELECT COUNT(*) FROM reminder_history 
        WHERE status = 'COMPLETED' 
        AND date >= date('now', '-30 days')
    """)
    suspend fun getMonthlyCompletedCount(): Int
    
    @Query("""
        SELECT COUNT(*) FROM reminder_history 
        WHERE status = 'MISSED' 
        AND date >= date('now', '-30 days')
    """)
    suspend fun getMonthlyMissedCount(): Int
    
    // Total stats
    @Query("SELECT COUNT(*) FROM reminder_history WHERE status = 'COMPLETED'")
    suspend fun getTotalCompletedCount(): Int
    
    @Query("SELECT COUNT(*) FROM reminder_history WHERE status = 'MISSED'")
    suspend fun getTotalMissedCount(): Int
    
    // Daily breakdown for charts
    @Query("""
        SELECT date, 
               SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) as completed,
               SUM(CASE WHEN status = 'MISSED' THEN 1 ELSE 0 END) as missed,
               COUNT(*) as total
        FROM reminder_history 
        WHERE date >= date('now', :daysAgo)
        GROUP BY date 
        ORDER BY date ASC
    """)
    suspend fun getDailyStats(daysAgo: String): List<DailyStatResult>
    
    // Current streak calculation
    @Query("""
        SELECT date FROM reminder_history 
        WHERE status = 'COMPLETED' 
        GROUP BY date 
        HAVING COUNT(*) > 0 
        ORDER BY date DESC
    """)
    suspend fun getCompletedDates(): List<String>
    
    // Check if reminder was completed today
    @Query("SELECT * FROM reminder_history WHERE reminderId = :reminderId AND date = :date LIMIT 1")
    suspend fun getHistoryForReminderOnDate(reminderId: Long, date: String): ReminderHistoryEntity?
}

/**
 * Result class for daily stats query.
 */
data class DailyStatResult(
    val date: String,
    val completed: Int,
    val missed: Int,
    val total: Int
)
