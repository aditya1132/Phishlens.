package com.phishlens.app.model

data class GuardianContact(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val phoneNumber: String,
    val isEnabled: Boolean = true,
    val relationshipLabel: String = "Guardian",
    val addedTimestamp: Long = System.currentTimeMillis()
)

data class GuardianAlertLog(
    val id: String = java.util.UUID.randomUUID().toString(),
    val recipientName: String,
    val recipientPhone: String,
    val threatCategory: String,
    val verdictLevel: String,
    val alertTextSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class GuardianModeState(
    val isGuardianModeEnabled: Boolean = false,
    val isReverseModeActive: Boolean = false,
    val protectedPersonName: String = "",
    val guardians: List<GuardianContact> = emptyList(),
    val alertLogs: List<GuardianAlertLog> = emptyList()
)
