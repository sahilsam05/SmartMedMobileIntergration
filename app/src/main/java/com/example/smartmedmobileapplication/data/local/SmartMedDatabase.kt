package com.example.smartmedmobileapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database for offline caching of temperature readings.
 */
@Database(entities = [ReadingEntity::class], version = 1, exportSchema = false)
abstract class SmartMedDatabase : RoomDatabase() {

    abstract fun readingDao(): ReadingDao

    companion object {
        @Volatile
        private var Instance: SmartMedDatabase? = null

        fun getDatabase(context: Context): SmartMedDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    SmartMedDatabase::class.java,
                    "smartmed_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { Instance = it }
            }
        }
    }
}
