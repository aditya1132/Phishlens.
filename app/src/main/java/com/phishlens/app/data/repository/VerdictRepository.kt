package com.phishlens.app.data.repository

import com.phishlens.app.data.local.ScanVerdictDao
import com.phishlens.app.data.local.ScanVerdictEntity
import com.phishlens.app.model.SecurityScanResult
import kotlinx.coroutines.flow.Flow

class VerdictRepository(private val dao: ScanVerdictDao) {
    val allVerdicts: Flow<List<ScanVerdictEntity>> = dao.getAllVerdicts()
    val totalScans: Flow<Int> = dao.getTotalScanCount()
    val highRiskCount: Flow<Int> = dao.getHighRiskCount()
    val suspiciousCount: Flow<Int> = dao.getSuspiciousCount()
    val safeCount: Flow<Int> = dao.getSafeCount()

    fun getVerdictsByFilter(filter: String?): Flow<List<ScanVerdictEntity>> {
        return if (filter == null || filter == "ALL") {
            dao.getAllVerdicts()
        } else {
            dao.getVerdictsByLevel(filter)
        }
    }

    suspend fun saveScanVerdict(result: SecurityScanResult) {
        val entity = ScanVerdictEntity(
            id = result.id,
            verdict = result.verdict.name,
            confidenceScore = result.confidenceScore,
            threatCategory = result.threatCategory,
            summaryTitle = result.summaryTitle,
            scanSource = result.scanSource.name,
            domainsDetectedSummary = result.extractedDomains.joinToString(", ").ifEmpty { "None detected" },
            timestamp = result.timestamp
        )
        dao.insertVerdict(entity)
    }

    suspend fun deleteVerdictById(id: String) {
        dao.deleteVerdictById(id)
    }

    suspend fun clearAllHistory() {
        dao.clearAllVerdicts()
    }
}
