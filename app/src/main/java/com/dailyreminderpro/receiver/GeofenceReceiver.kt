package com.dailyreminderpro.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.dailyreminderpro.data.local.db.ReminderDatabase
import com.dailyreminderpro.data.repository.ReminderRepository
import com.dailyreminderpro.notification.NotificationHelper
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver for handling geofence transitions.
 * Triggers location-based reminders when user enters a geofenced area.
 */
class GeofenceReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "GeofenceReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        
        if (geofencingEvent == null) {
            Log.e(TAG, "GeofencingEvent is null")
            return
        }
        
        if (geofencingEvent.hasError()) {
            val errorMessage = GeofenceStatusCodes.getStatusCodeString(geofencingEvent.errorCode)
            Log.e(TAG, "Geofence error: $errorMessage")
            return
        }
        
        val geofenceTransition = geofencingEvent.geofenceTransition
        
        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER ||
            geofenceTransition == Geofence.GEOFENCE_TRANSITION_DWELL) {
            
            val triggeringGeofences = geofencingEvent.triggeringGeofences
            
            triggeringGeofences?.forEach { geofence ->
                val reminderId = geofence.requestId.toLongOrNull()
                if (reminderId != null) {
                    showLocationReminder(context, reminderId)
                }
            }
        }
    }
    
    /**
     * Show notification for a location-based reminder.
     */
    private fun showLocationReminder(context: Context, reminderId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = ReminderDatabase.getInstance(context)
                val repository = ReminderRepository(
                    database.reminderDao(),
                    database.historyDao()
                )
                
                val reminder = repository.getReminderById(reminderId)
                if (reminder != null && reminder.isEnabled) {
                    val notificationHelper = NotificationHelper(context)
                    
                    val title = "📍 ${reminder.title}"
                    val description = "You're near ${reminder.locationName ?: "your reminder location"}"
                    
                    notificationHelper.showReminderNotification(
                        reminderId = reminderId,
                        title = title,
                        description = description,
                        category = reminder.category
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error showing location reminder", e)
            }
        }
    }
}
