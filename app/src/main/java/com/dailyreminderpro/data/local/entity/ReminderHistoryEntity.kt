package com.dailyreminderpro.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for storing reminder completion/miss history.
 * Used for habit tracking analytics.
 */
@Entity(
    tableName = "reminder_history",
    foreignKeys = [
        ForeignKey(
            entity = ReminderEntity::class,
            parentColumns = ["id"],
            childColumns = ["reminderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("reminderId"), Index("date")]
)
data class ReminderHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val reminderId: Long,
    val date: String, // Format: yyyy-MM-dd
    val scheduledTimeMillis: Long,
    val actionTimeMillis: Long? = null,
    val status: String, // COMPLETED, MISSED, SNOOZED
    val snoozeCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Status enum for history entries.
 */
enum class HistoryStatus {
    COMPLETED,
    MISSED,
    SNOOZED;
    
    companion object {
        fun fromString(value: String): HistoryStatus {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: MISSED
        }
    }
}
