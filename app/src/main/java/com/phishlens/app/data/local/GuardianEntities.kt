package com.phishlens.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "guardian_contacts")
data class GuardianContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phoneNumber: String,
    val isEnabled: Boolean,
    val relationshipLabel: String,
    val addedTimestamp: Long
)

@Entity(tableName = "guardian_alert_logs")
data class GuardianAlertLogEntity(
    @PrimaryKey val id: String,
    val recipientName: String,
    val recipientPhone: String,
    val threatCategory: String,
    val verdictLevel: String,
    val alertTextSummary: String,
    val timestamp: Long
)
