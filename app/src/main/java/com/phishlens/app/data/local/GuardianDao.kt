package com.phishlens.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GuardianDao {
    @Query("SELECT * FROM guardian_contacts ORDER BY addedTimestamp DESC")
    fun getAllGuardians(): Flow<List<GuardianContactEntity>>

    @Query("SELECT * FROM guardian_contacts WHERE isEnabled = 1 ORDER BY addedTimestamp DESC")
    fun getActiveGuardians(): Flow<List<GuardianContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuardian(contact: GuardianContactEntity)

    @Update
    suspend fun updateGuardian(contact: GuardianContactEntity)

    @Query("UPDATE guardian_contacts SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun setGuardianEnabled(id: String, isEnabled: Boolean)

    @Query("DELETE FROM guardian_contacts WHERE id = :id")
    suspend fun deleteGuardianById(id: String)

    @Query("SELECT * FROM guardian_alert_logs ORDER BY timestamp DESC")
    fun getAllAlertLogs(): Flow<List<GuardianAlertLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlertLog(log: GuardianAlertLogEntity)

    @Query("DELETE FROM guardian_alert_logs")
    suspend fun clearAllAlertLogs()
}
