package com.phishlens.app.model

import java.util.UUID

data class UpiPayload(
    val vpa: String,
    val payeeName: String? = null,
    val amount: String? = null,
    val currency: String = "INR",
    val transactionNote: String? = null,
    val merchantCode: String? = null,
    val transactionRef: String? = null,
    val rawUri: String? = null,
    val contextMessage: String? = null
)

enum class UpiCheckStatus {
    PASS,
    WARN,
    FAIL
}

data class UpiVerificationCheckItem(
    val id: String,
    val title: String,
    val description: String,
    val status: UpiCheckStatus,
    val details: String? = null
)

data class UpiCommunityReportInfo(
    val vpa: String,
    val isReported: Boolean,
    val reportCount: Int,
    val lastReportedTimestamp: Long? = null,
    val firstReportedTimestamp: Long? = null,
    val topCategories: List<String> = emptyList()
)

data class UpiScamReportRequest(
    val vpa: String,
    val category: String, // e.g. "fake_refund", "fake_delivery_fee", "olx_receive_trap", "electricity_kyc", "investment_scam", "impersonation"
    val deviceHash: String,
    val notes: String? = null
)

data class UpiVerificationResult(
    val id: String = UUID.randomUUID().toString(),
    val payload: UpiPayload,
    val verdict: VerdictLevel,
    val confidenceScore: Int,
    val summaryTitle: String,
    val briefExplanation: String,
    val chainOfThoughtReasoning: String,
    val checks: List<UpiVerificationCheckItem>,
    val redFlags: List<RedFlagItem>,
    val recommendedActions: List<String>,
    val communityReportInfo: UpiCommunityReportInfo? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val scanSource: ScanSource = ScanSource.UPI_VERIFICATION
) {
    fun toGenericScanResult(): SecurityScanResult {
        return SecurityScanResult(
            id = id,
            verdict = verdict,
            confidenceScore = confidenceScore,
            threatCategory = "UPI Payment Security",
            summaryTitle = summaryTitle,
            briefExplanation = briefExplanation,
            chainOfThoughtReasoning = chainOfThoughtReasoning,
            redFlags = redFlags,
            extractedDomains = listOf(payload.vpa),
            safeBrowsingResults = emptyList(),
            detonationResult = null,
            recommendedActions = recommendedActions,
            targetSenderOrContext = payload.payeeName ?: payload.vpa,
            scanSource = scanSource,
            timestamp = timestamp
        )
    }
}
