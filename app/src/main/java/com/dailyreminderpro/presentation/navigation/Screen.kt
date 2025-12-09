package com.dailyreminderpro.presentation.navigation

/**
 * Sealed class defining all navigation destinations in the app.
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddReminder : Screen("add_reminder")
    object EditReminder : Screen("edit_reminder/{reminderId}") {
        fun createRoute(reminderId: Long) = "edit_reminder/$reminderId"
    }
    object Checklist : Screen("checklist")
    object Analytics : Screen("analytics")
    object History : Screen("history")
    object Settings : Screen("settings")
}
