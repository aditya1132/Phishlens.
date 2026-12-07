package com.phishlens.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ScanVerdictEntity::class,
        GuardianContactEntity::class,
        GuardianAlertLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PhishLensDatabase : RoomDatabase() {
    abstract fun scanVerdictDao(): ScanVerdictDao
    abstract fun guardianDao(): GuardianDao

    companion object {
        @Volatile
        private var INSTANCE: PhishLensDatabase? = null

        fun getDatabase(context: Context): PhishLensDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PhishLensDatabase::class.java,
                    "phishlens_security.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
