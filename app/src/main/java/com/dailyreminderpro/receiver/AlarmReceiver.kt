package com.dailyreminderpro.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dailyreminderpro.domain.model.Category
import com.dailyreminderpro.notification.AlarmScheduler
import com.dailyreminderpro.notification.NotificationHelper

/**
 * BroadcastReceiver for handling alarm triggers.
 * Shows notification when an alarm fires.
 */
class AlarmReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1)
        val title = intent.getStringExtra(AlarmScheduler.EXTRA_REMINDER_TITLE) ?: "Reminder"
        val description = intent.getStringExtra(AlarmScheduler.EXTRA_REMINDER_DESCRIPTION) ?: ""
        val categoryName = intent.getStringExtra(AlarmScheduler.EXTRA_REMINDER_CATEGORY) ?: Category.OTHERS.name
        
        if (reminderId == -1L) return
        
        val category = Category.fromString(categoryName)
        val notificationHelper = NotificationHelper(context)
        
        notificationHelper.showReminderNotification(
            reminderId = reminderId,
            title = title,
            description = description,
            category = category
        )
    }
}
