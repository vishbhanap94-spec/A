package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DailyIntentionEntity::class,
        GratitudeEntryEntity::class,
        AffirmationEntity::class,
        ManifestationEntity::class,
        GoalEntity::class,
        JournalEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NiViDatabase : RoomDatabase() {
    abstract fun dailyIntentionDao(): DailyIntentionDao
    abstract fun gratitudeDao(): GratitudeDao
    abstract fun affirmationDao(): AffirmationDao
    abstract fun manifestationDao(): ManifestationDao
    abstract fun goalDao(): GoalDao
    abstract fun journalDao(): JournalDao

    companion object {
        @Volatile
        private var INSTANCE: NiViDatabase? = null

        fun getInstance(context: Context): NiViDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NiViDatabase::class.java,
                    "nivi_sanctuary.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
