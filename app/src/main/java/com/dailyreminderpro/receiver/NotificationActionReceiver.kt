package com.dailyreminderpro.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dailyreminderpro.data.local.db.ReminderDatabase
import com.dailyreminderpro.data.repository.ReminderRepository
import com.dailyreminderpro.notification.AlarmScheduler
import com.dailyreminderpro.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver for handling notification action buttons.
 * Handles snooze (5/10 min) and complete actions.
 */
class NotificationActionReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(NotificationHelper.EXTRA_REMINDER_ID, -1)
        val notificationId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIFICATION_ID, -1)
        
        if (reminderId == -1L) return
        
        val notificationHelper = NotificationHelper(context)
        
        when (intent.action) {
            NotificationHelper.ACTION_SNOOZE_5 -> {
                handleSnooze(context, reminderId, 5)
                notificationHelper.cancelNotification(notificationId)
            }
            
            NotificationHelper.ACTION_SNOOZE_10 -> {
                handleSnooze(context, reminderId, 10)
                notificationHelper.cancelNotification(notificationId)
            }
            
            NotificationHelper.ACTION_COMPLETE -> {
                handleComplete(context, reminderId)
                notificationHelper.cancelNotification(notificationId)
            }
            
            NotificationHelper.ACTION_DISMISS -> {
                notificationHelper.cancelNotification(notificationId)
            }
        }
    }
    
    /**
     * Handle snooze action - schedule alarm for later.
     */
    private fun handleSnooze(context: Context, reminderId: Long, minutes: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = ReminderDatabase.getInstance(context)
                val repository = ReminderRepository(
                    database.reminderDao(),
                    database.historyDao()
                )
                val alarmScheduler = AlarmScheduler(context)
                
                val reminder = repository.getReminderById(reminderId)
                if (reminder != null) {
                    alarmScheduler.scheduleSnooze(reminder, minutes)
                    repository.logSnooze(reminderId)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Handle complete action - mark reminder as done.
     */
    private fun handleComplete(context: Context, reminderId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = ReminderDatabase.getInstance(context)
                val repository = ReminderRepository(
                    database.reminderDao(),
                    database.historyDao()
                )
                
                repository.markCompleted(reminderId, true)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
