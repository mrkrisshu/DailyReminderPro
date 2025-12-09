package com.dailyreminderpro

import android.app.Application
import com.dailyreminderpro.notification.NotificationHelper

/**
 * Application class for Daily Reminder Pro.
 * Initializes app-wide components like notification channels.
 */
class DailyReminderApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize notification channel
        NotificationHelper(this)
    }
}
