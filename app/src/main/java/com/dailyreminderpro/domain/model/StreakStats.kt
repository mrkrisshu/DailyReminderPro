package com.dailyreminderpro.domain.model

/**
 * Data class for habit tracking analytics.
 */
data class StreakStats(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val weeklyCompleted: Int = 0,
    val weeklyMissed: Int = 0,
    val monthlyCompleted: Int = 0,
    val monthlyMissed: Int = 0,
    val totalCompleted: Int = 0,
    val totalMissed: Int = 0,
    val completionRate: Float = 0f,
    val dailyStats: List<DailyStat> = emptyList()
)

/**
 * Stats for a single day.
 */
data class DailyStat(
    val date: String, // Format: yyyy-MM-dd
    val completed: Int,
    val missed: Int,
    val total: Int
)
