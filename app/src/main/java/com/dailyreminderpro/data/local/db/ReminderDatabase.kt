package com.dailyreminderpro.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dailyreminderpro.data.local.entity.ReminderEntity
import com.dailyreminderpro.data.local.entity.ReminderHistoryEntity

/**
 * Room database for Daily Reminder Pro.
 * Contains tables for reminders and history.
 */
@Database(
    entities = [
        ReminderEntity::class,
        ReminderHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ReminderDatabase : RoomDatabase() {
    
    abstract fun reminderDao(): ReminderDao
    abstract fun historyDao(): HistoryDao
    
    companion object {
        private const val DATABASE_NAME = "daily_reminder_pro.db"
        
        @Volatile
        private var INSTANCE: ReminderDatabase? = null
        
        /**
         * Get singleton instance of the database.
         */
        fun getInstance(context: Context): ReminderDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReminderDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
