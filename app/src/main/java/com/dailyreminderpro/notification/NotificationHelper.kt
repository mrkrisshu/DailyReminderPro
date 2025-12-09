package com.dailyreminderpro.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.dailyreminderpro.MainActivity
import com.dailyreminderpro.R
import com.dailyreminderpro.data.local.quotes.MotivationalQuotes
import com.dailyreminderpro.domain.model.Category
import com.dailyreminderpro.receiver.NotificationActionReceiver

/**
 * Helper class for creating and managing notifications.
 */
class NotificationHelper(private val context: Context) {
    
    companion object {
        const val CHANNEL_ID = "daily_reminder_channel"
        const val CHANNEL_NAME = "Daily Reminders"
        const val CHANNEL_DESCRIPTION = "Notifications for your daily reminders"
        
        const val ACTION_SNOOZE_5 = "com.dailyreminderpro.ACTION_SNOOZE_5"
        const val ACTION_SNOOZE_10 = "com.dailyreminderpro.ACTION_SNOOZE_10"
        const val ACTION_COMPLETE = "com.dailyreminderpro.ACTION_COMPLETE"
        const val ACTION_DISMISS = "com.dailyreminderpro.ACTION_DISMISS"
        
        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
    }
    
    init {
        createNotificationChannel()
    }
    
    /**
     * Create the notification channel for Android O and above.
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Show a reminder notification with snooze and complete actions.
     */
    fun showReminderNotification(
        reminderId: Long,
        title: String,
        description: String,
        category: Category,
        showQuote: Boolean = true
    ) {
        val notificationId = reminderId.toInt()
        
        // Content intent - opens app when notification is tapped
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Snooze 5 min action
        val snooze5Intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_5
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snooze5PendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 1,
            snooze5Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Snooze 10 min action
        val snooze10Intent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_10
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snooze10PendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 2,
            snooze10Intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Complete action
        val completeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_COMPLETE
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId * 10 + 3,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build notification text
        val contentText = buildString {
            append(description.ifEmpty { "Time for: $title" })
            if (showQuote) {
                val (quote, author) = MotivationalQuotes.getQuoteForCategory(category.name)
                append("\n\n💡 \"$quote\" - $author")
            }
        }
        
        // Get category icon
        val icon = when (category) {
            Category.STUDY -> R.drawable.ic_notification
            Category.GYM -> R.drawable.ic_notification
            Category.MEDICINE -> R.drawable.ic_notification
            Category.PERSONAL -> R.drawable.ic_notification
            Category.OTHERS -> R.drawable.ic_notification
        }
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("⏰ $title")
            .setContentText(description.ifEmpty { "Time for: $title" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(false)
            .setOngoing(false)
            .setContentIntent(contentPendingIntent)
            .addAction(R.drawable.ic_notification, "⏱️ 5 min", snooze5PendingIntent)
            .addAction(R.drawable.ic_notification, "⏱️ 10 min", snooze10PendingIntent)
            .addAction(R.drawable.ic_notification, "✅ Done", completePendingIntent)
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
            e.printStackTrace()
        }
    }
    
    /**
     * Cancel a notification.
     */
    fun cancelNotification(notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }
    
    /**
     * Cancel all notifications.
     */
    fun cancelAllNotifications() {
        NotificationManagerCompat.from(context).cancelAll()
    }
    
    /**
     * Check if notifications are enabled.
     */
    fun areNotificationsEnabled(): Boolean {
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}
