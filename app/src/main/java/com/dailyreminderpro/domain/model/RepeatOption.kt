package com.dailyreminderpro.domain.model

/**
 * Enum representing repeat options for reminders.
 */
enum class RepeatOption(val displayName: String) {
    ONCE("Once"),
    DAILY("Daily"),
    WEEKDAYS("Weekdays"),
    WEEKENDS("Weekends"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    CUSTOM("Custom");
    
    companion object {
        fun fromString(value: String): RepeatOption {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: ONCE
        }
    }
}
