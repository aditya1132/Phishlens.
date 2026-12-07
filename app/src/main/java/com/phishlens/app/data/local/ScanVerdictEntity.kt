package com.phishlens.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Privacy-preserving Room Entity.
 * Strictly avoids storing raw message contents or screenshots.
 * Only stores threat verdict metadata, timestamps, and confidence ratings.
 */
@Entity(tableName = "scan_verdicts")
data class ScanVerdictEntity(
    @PrimaryKey val id: String,
    val verdict: String, // HIGH_RISK, SUSPICIOUS, SAFE, INFORMATIONAL
    val confidenceScore: Int,
    val threatCategory: String,
    val summaryTitle: String,
    val scanSource: String,
    val domainsDetectedSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)
