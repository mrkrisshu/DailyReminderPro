package com.dailyreminderpro.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dailyreminderpro.data.local.db.ReminderDatabase
import com.dailyreminderpro.data.repository.ReminderRepository
import com.dailyreminderpro.notification.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver for handling device boot completion.
 * Reschedules all enabled alarms after device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            
            // Reschedule all alarms
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val database = ReminderDatabase.getInstance(context)
                    val repository = ReminderRepository(
                        database.reminderDao(),
                        database.historyDao()
                    )
                    val alarmScheduler = AlarmScheduler(context)
                    
                    val reminders = repository.getEnabledRemindersList()
                    alarmScheduler.rescheduleAllAlarms(reminders)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
