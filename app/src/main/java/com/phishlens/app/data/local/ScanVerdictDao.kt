package com.phishlens.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanVerdictDao {
    @Query("SELECT * FROM scan_verdicts ORDER BY timestamp DESC")
    fun getAllVerdicts(): Flow<List<ScanVerdictEntity>>

    @Query("SELECT * FROM scan_verdicts WHERE verdict = :verdict ORDER BY timestamp DESC")
    fun getVerdictsByLevel(verdict: String): Flow<List<ScanVerdictEntity>>

    @Query("SELECT COUNT(*) FROM scan_verdicts")
    fun getTotalScanCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scan_verdicts WHERE verdict = 'HIGH_RISK'")
    fun getHighRiskCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scan_verdicts WHERE verdict = 'SUSPICIOUS'")
    fun getSuspiciousCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scan_verdicts WHERE verdict = 'SAFE'")
    fun getSafeCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerdict(entity: ScanVerdictEntity)

    @Query("DELETE FROM scan_verdicts WHERE id = :id")
    suspend fun deleteVerdictById(id: String)

    @Query("DELETE FROM scan_verdicts")
    suspend fun clearAllVerdicts()
}
