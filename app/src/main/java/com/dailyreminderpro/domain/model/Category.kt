package com.dailyreminderpro.domain.model

/**
 * Enum representing reminder categories.
 * Each category has an associated icon and color for UI display.
 */
enum class Category(val displayName: String, val iconName: String) {
    STUDY("Study", "school"),
    GYM("Gym", "fitness_center"),
    MEDICINE("Medicine", "medication"),
    PERSONAL("Personal Task", "person"),
    OTHERS("Others", "more_horiz");
    
    companion object {
        fun fromString(value: String): Category {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: OTHERS
        }
    }
}
