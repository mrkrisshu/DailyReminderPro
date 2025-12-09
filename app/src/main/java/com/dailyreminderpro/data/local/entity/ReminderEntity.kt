package com.dailyreminderpro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dailyreminderpro.domain.model.Category
import com.dailyreminderpro.domain.model.Reminder
import com.dailyreminderpro.domain.model.RepeatOption
import java.time.LocalDateTime

/**
 * Room entity for storing reminders in the database.
 */
@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = Category.OTHERS.name,
    val timeMillis: Long, // Stored as epoch millis for easier querying
    val hour: Int,
    val minute: Int,
    val repeatOption: String = RepeatOption.ONCE.name,
    val customDays: String = "", // Comma-separated: "1,3,5" for Mon,Wed,Fri
    val isEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val locationName: String? = null,
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val locationRadius: Float = 100f,
    val syncToCalendar: Boolean = false,
    val calendarEventId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Convert entity to domain model.
     */
    fun toReminder(): Reminder {
        val dateTime = LocalDateTime.of(
            java.time.Instant.ofEpochMilli(timeMillis)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate(),
            java.time.LocalTime.of(hour, minute)
        )
        
        return Reminder(
            id = id,
            title = title,
            description = description,
            category = Category.fromString(category),
            time = dateTime,
            repeatOption = RepeatOption.fromString(repeatOption),
            customDays = if (customDays.isBlank()) emptyList() 
                        else customDays.split(",").map { it.toInt() },
            isEnabled = isEnabled,
            isCompleted = isCompleted,
            locationName = locationName,
            locationLat = locationLat,
            locationLng = locationLng,
            locationRadius = locationRadius,
            syncToCalendar = syncToCalendar,
            calendarEventId = calendarEventId,
            createdAt = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(createdAt),
                java.time.ZoneId.systemDefault()
            ),
            updatedAt = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(updatedAt),
                java.time.ZoneId.systemDefault()
            )
        )
    }
    
    companion object {
        /**
         * Convert domain model to entity.
         */
        fun fromReminder(reminder: Reminder): ReminderEntity {
            return ReminderEntity(
                id = reminder.id,
                title = reminder.title,
                description = reminder.description,
                category = reminder.category.name,
                timeMillis = reminder.time.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(),
                hour = reminder.time.hour,
                minute = reminder.time.minute,
                repeatOption = reminder.repeatOption.name,
                customDays = reminder.customDays.joinToString(","),
                isEnabled = reminder.isEnabled,
                isCompleted = reminder.isCompleted,
                locationName = reminder.locationName,
                locationLat = reminder.locationLat,
                locationLng = reminder.locationLng,
                locationRadius = reminder.locationRadius,
                syncToCalendar = reminder.syncToCalendar,
                calendarEventId = reminder.calendarEventId,
                createdAt = reminder.createdAt.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(),
                updatedAt = System.currentTimeMillis()
            )
        }
    }
}
