package com.dailyreminderpro.domain.model

import java.time.LocalDateTime

/**
 * Domain model for a reminder.
 * Represents the core data structure used throughout the app.
 */
data class Reminder(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: Category = Category.OTHERS,
    val time: LocalDateTime,
    val repeatOption: RepeatOption = RepeatOption.ONCE,
    val customDays: List<Int> = emptyList(), // 1=Mon, 7=Sun for custom repeat
    val isEnabled: Boolean = true,
    val isCompleted: Boolean = false,
    val locationName: String? = null,
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val locationRadius: Float = 100f, // meters
    val syncToCalendar: Boolean = false,
    val calendarEventId: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
