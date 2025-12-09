package com.dailyreminderpro.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import com.dailyreminderpro.domain.model.Reminder
import com.dailyreminderpro.domain.model.RepeatOption
import com.dailyreminderpro.receiver.AlarmReceiver
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Calendar

/**
 * Scheduler for setting up alarms for reminders using AlarmManager.
 */
class AlarmScheduler(private val context: Context) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    companion object {
        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_REMINDER_TITLE = "reminder_title"
        const val EXTRA_REMINDER_DESCRIPTION = "reminder_description"
        const val EXTRA_REMINDER_CATEGORY = "reminder_category"
    }
    
    /**
     * Schedule an alarm for a reminder.
     */
    @SuppressLint("ScheduleExactAlarm")
    fun scheduleAlarm(reminder: Reminder) {
        if (!reminder.isEnabled) return
        
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(EXTRA_REMINDER_DESCRIPTION, reminder.description)
            putExtra(EXTRA_REMINDER_CATEGORY, reminder.category.name)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Calculate trigger time
        val triggerTime = calculateNextTriggerTime(reminder)
        
        if (triggerTime <= System.currentTimeMillis()) {
            // If time has passed, schedule for next occurrence
            val nextTime = calculateNextOccurrence(reminder, triggerTime)
            if (nextTime != null) {
                scheduleExactAlarm(nextTime, pendingIntent, reminder.repeatOption)
            }
        } else {
            scheduleExactAlarm(triggerTime, pendingIntent, reminder.repeatOption)
        }
    }
    
    /**
     * Schedule exact alarm based on Android version.
     */
    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleExactAlarm(triggerTime: Long, pendingIntent: PendingIntent, repeatOption: RepeatOption) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                } else {
                    // Fall back to inexact alarm
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Fall back to inexact alarm
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
    }
    
    /**
     * Calculate the trigger time in millis.
     */
    private fun calculateNextTriggerTime(reminder: Reminder): Long {
        val now = LocalDateTime.now()
        var reminderTime = reminder.time
        
        // If the time is in the past for today, move to tomorrow for repeating reminders
        if (reminderTime.isBefore(now) && reminder.repeatOption != RepeatOption.ONCE) {
            reminderTime = reminderTime.plusDays(1)
        }
        
        return reminderTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    
    /**
     * Calculate next occurrence based on repeat option.
     */
    private fun calculateNextOccurrence(reminder: Reminder, currentTrigger: Long): Long? {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply { timeInMillis = currentTrigger }
        
        when (reminder.repeatOption) {
            RepeatOption.ONCE -> return null // No next occurrence
            
            RepeatOption.DAILY -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            
            RepeatOption.WEEKDAYS -> {
                while (calendar.timeInMillis <= now || 
                       calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                       calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            
            RepeatOption.WEEKENDS -> {
                while (calendar.timeInMillis <= now ||
                       (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY &&
                        calendar.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            
            RepeatOption.WEEKLY -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.WEEK_OF_YEAR, 1)
                }
            }
            
            RepeatOption.MONTHLY -> {
                while (calendar.timeInMillis <= now) {
                    calendar.add(Calendar.MONTH, 1)
                }
            }
            
            RepeatOption.CUSTOM -> {
                if (reminder.customDays.isEmpty()) return null
                
                val dayMapping = mapOf(
                    1 to Calendar.MONDAY,
                    2 to Calendar.TUESDAY,
                    3 to Calendar.WEDNESDAY,
                    4 to Calendar.THURSDAY,
                    5 to Calendar.FRIDAY,
                    6 to Calendar.SATURDAY,
                    7 to Calendar.SUNDAY
                )
                val targetDays = reminder.customDays.mapNotNull { dayMapping[it] }.toSet()
                
                while (calendar.timeInMillis <= now || 
                       calendar.get(Calendar.DAY_OF_WEEK) !in targetDays) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }
        
        return calendar.timeInMillis
    }
    
    /**
     * Cancel an alarm for a reminder.
     */
    fun cancelAlarm(reminderId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
    
    /**
     * Schedule snooze alarm.
     */
    @SuppressLint("ScheduleExactAlarm")
    fun scheduleSnooze(reminder: Reminder, snoozeDurationMinutes: Int) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(EXTRA_REMINDER_DESCRIPTION, reminder.description)
            putExtra(EXTRA_REMINDER_CATEGORY, reminder.category.name)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.toInt() + 10000, // Offset to avoid conflict with regular alarm
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val triggerTime = System.currentTimeMillis() + (snoozeDurationMinutes * 60 * 1000L)
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
    }
    
    /**
     * Re-schedule all enabled reminders.
     * Called after device reboot.
     */
    fun rescheduleAllAlarms(reminders: List<Reminder>) {
        reminders.filter { it.isEnabled }.forEach { reminder ->
            scheduleAlarm(reminder)
        }
    }
    
    /**
     * Check if exact alarms can be scheduled.
     */
    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }
    
    /**
     * Get intent to open exact alarm settings.
     */
    fun getExactAlarmSettingsIntent(): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        } else {
            null
        }
    }
}
