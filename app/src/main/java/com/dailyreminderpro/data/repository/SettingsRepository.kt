package com.dailyreminderpro.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Extension property for DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings"
)

/**
 * Repository for app settings using DataStore.
 */
class SettingsRepository(private val context: Context) {
    
    private object PreferencesKeys {
        val DARK_MODE = stringPreferencesKey("dark_mode") // "system", "light", "dark"
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val SNOOZE_DURATION = intPreferencesKey("snooze_duration") // default 5 minutes
        val SHOW_QUOTES = booleanPreferencesKey("show_quotes")
        val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
        val LOCATION_REMINDERS_ENABLED = booleanPreferencesKey("location_reminders_enabled")
        val CALENDAR_SYNC_ENABLED = booleanPreferencesKey("calendar_sync_enabled")
        val SELECTED_CALENDAR_ID = stringPreferencesKey("selected_calendar_id")
    }
    
    /**
     * Get dark mode preference.
     */
    val darkModeFlow: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.DARK_MODE] ?: "system"
        }
    
    /**
     * Get notifications enabled preference.
     */
    val notificationsEnabledFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true
        }
    
    /**
     * Get snooze duration preference.
     */
    val snoozeDurationFlow: Flow<Int> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.SNOOZE_DURATION] ?: 5
        }
    
    /**
     * Get show quotes preference.
     */
    val showQuotesFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.SHOW_QUOTES] ?: true
        }
    
    /**
     * Check if this is the first launch.
     */
    val isFirstLaunchFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.FIRST_LAUNCH] ?: true
        }
    
    /**
     * Get location reminders enabled preference.
     */
    val locationRemindersEnabledFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.LOCATION_REMINDERS_ENABLED] ?: false
        }
    
    /**
     * Get calendar sync enabled preference.
     */
    val calendarSyncEnabledFlow: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[PreferencesKeys.CALENDAR_SYNC_ENABLED] ?: false
        }
    
    // ==================== SETTERS ====================
    
    suspend fun setDarkMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE] = mode
        }
    }
    
    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }
    
    suspend fun setSnoozeDuration(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SNOOZE_DURATION] = minutes
        }
    }
    
    suspend fun setShowQuotes(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SHOW_QUOTES] = show
        }
    }
    
    suspend fun setFirstLaunchComplete() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FIRST_LAUNCH] = false
        }
    }
    
    suspend fun setLocationRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOCATION_REMINDERS_ENABLED] = enabled
        }
    }
    
    suspend fun setCalendarSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CALENDAR_SYNC_ENABLED] = enabled
        }
    }
    
    suspend fun setSelectedCalendarId(calendarId: String?) {
        context.dataStore.edit { preferences ->
            if (calendarId != null) {
                preferences[PreferencesKeys.SELECTED_CALENDAR_ID] = calendarId
            } else {
                preferences.remove(PreferencesKeys.SELECTED_CALENDAR_ID)
            }
        }
    }
}
