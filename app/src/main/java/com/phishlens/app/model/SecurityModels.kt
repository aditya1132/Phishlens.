package com.phishlens.app.model

enum class VerdictLevel {
    HIGH_RISK,   // Phishing / Scam / Malicious
    SUSPICIOUS,  // Anomalous, unverified, spoofing indicators
    SAFE,        // Legitimate, verified sender/domain, low risk
    INFORMATIONAL // Neutral advisory / educational
}

enum class ThreatSeverity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW
}

enum class ScanSource {
    TEXT_INPUT,
    SHARED_TEXT,
    SHARED_IMAGE,
    SCREENSHOT,
    QR_CODE,
    DEFAULT_BROWSER_INTERCEPT,
    UPI_VERIFICATION,
    VOICE_CALL_TRANSCRIPT,
    APK_FILE
}

enum class CheckStatus {
    PASS,    // Clear / Safe
    WARN,    // Suspicious / Alert
    FAIL,    // High Risk / Flagged
    SKIPPED  // Not Run / Offline
}

data class CheckIndicator(
    val name: String,
    val status: CheckStatus,
    val detail: String
)

data class SourceCheckBreakdown(
    val localHeuristics: CheckIndicator,
    val safeBrowsing: CheckIndicator,
    val aiReasoning: CheckIndicator,
    val urlDetonation: CheckIndicator
)

data class RedFlagItem(
    val title: String,
    val description: String,
    val severity: ThreatSeverity
)

data class SafeBrowsingCheckResult(
    val url: String,
    val isFlaggedThreat: Boolean,
    val threatType: String? = null, // e.g. MALWARE, SOCIAL_ENGINEERING, UNWANTED_SOFTWARE
    val platformType: String? = null,
    val lookupSource: String = "Google Safe Browsing v4"
)

data class DetonationResult(
    val originalUrl: String,
    val finalResolvedUrl: String,
    val pageTitle: String,
    val redirectChain: List<String>,
    val screenshotBase64: String? = null,
    val hasPasswordField: Boolean = false,
    val hasOtpOrCardFields: Boolean = false,
    val autoDownloadTriggered: Boolean = false,
    val triggeredDownloadInfo: String? = null,
    val formInputSummary: List<String> = emptyList(),
    val isCached: Boolean = false,
    val detonationTimestamp: Long = System.currentTimeMillis()
)

data class SecurityScanResult(
    val id: String = java.util.UUID.randomUUID().toString(),
    val verdict: VerdictLevel,
    val confidenceScore: Int, // 0 - 100%
    val threatCategory: String, // e.g. "Banking Credential Harvest", "USPS Smishing", "Cryptocurrency Scam"
    val summaryTitle: String,
    val briefExplanation: String,
    val chainOfThoughtReasoning: String, // Deep explanation
    val redFlags: List<RedFlagItem>,
    val extractedDomains: List<String>,
    val safeBrowsingResults: List<SafeBrowsingCheckResult>,
    val detonationResult: DetonationResult? = null,
    val recommendedActions: List<String>,
    val targetSenderOrContext: String? = null,
    val scanSource: ScanSource = ScanSource.TEXT_INPUT,
    val isOfflineFallback: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun computeSourceCheckBreakdown(): SourceCheckBreakdown {
        // 1. Local Heuristics
        val hasCriticalOrHighFlags = redFlags.any { it.severity == ThreatSeverity.CRITICAL || it.severity == ThreatSeverity.HIGH }
        val hasMediumOrLowFlags = redFlags.any { it.severity == ThreatSeverity.MEDIUM || it.severity == ThreatSeverity.LOW }
        val localStatus = when {
            hasCriticalOrHighFlags -> CheckStatus.FAIL
            hasMediumOrLowFlags || verdict == VerdictLevel.SUSPICIOUS -> CheckStatus.WARN
            else -> CheckStatus.PASS
        }
        val localDetail = when (localStatus) {
            CheckStatus.FAIL -> "${redFlags.size} Red Flag(s) Caught"
            CheckStatus.WARN -> "Suspicious Pattern Flagged"
            CheckStatus.PASS -> "No Red Flags Found"
            CheckStatus.SKIPPED -> "Skipped"
        }

        // 2. Safe Browsing
        val sbStatus = when {
            safeBrowsingResults.isEmpty() -> CheckStatus.SKIPPED
            safeBrowsingResults.any { it.isFlaggedThreat } -> CheckStatus.FAIL
            else -> CheckStatus.PASS
        }
        val sbDetail = when (sbStatus) {
            CheckStatus.FAIL -> "Flagged Threat URL"
            CheckStatus.PASS -> "Verified Safe Domain"
            CheckStatus.WARN -> "Suspicious URL"
            CheckStatus.SKIPPED -> "No External Link"
        }

        // 3. AI Reasoning
        val aiStatus = when {
            isOfflineFallback -> CheckStatus.SKIPPED
            verdict == VerdictLevel.HIGH_RISK -> CheckStatus.FAIL
            verdict == VerdictLevel.SUSPICIOUS -> CheckStatus.WARN
            else -> CheckStatus.PASS
        }
        val aiDetail = when {
            isOfflineFallback -> "Offline / Full AI Check Unavailable"
            aiStatus == CheckStatus.FAIL -> "High Risk AI Verdict"
            aiStatus == CheckStatus.WARN -> "Suspicious AI Signals"
            else -> "AI Clear Verdict"
        }

        // 4. URL Detonation
        val detStatus = when {
            detonationResult == null -> CheckStatus.SKIPPED
            detonationResult.autoDownloadTriggered || detonationResult.hasOtpOrCardFields || detonationResult.hasPasswordField -> CheckStatus.FAIL
            detonationResult.redirectChain.size > 2 -> CheckStatus.WARN
            else -> CheckStatus.PASS
        }
        val detDetail = when (detStatus) {
            CheckStatus.SKIPPED -> "Not Run (No URL)"
            CheckStatus.FAIL -> "Sandbox Form Trap"
            CheckStatus.WARN -> "Multiple Redirects"
            CheckStatus.PASS -> "Sandbox Visited Clean"
        }

        return SourceCheckBreakdown(
            localHeuristics = CheckIndicator("Local Heuristics", localStatus, localDetail),
            safeBrowsing = CheckIndicator("Safe Browsing", sbStatus, sbDetail),
            aiReasoning = CheckIndicator("AI Reasoning", aiStatus, aiDetail),
            urlDetonation = CheckIndicator("URL Detonation", detStatus, detDetail)
        )
    }
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: String, // "user" or "assistant"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class ThreatRadarStats(
    val threatStatus: String = "Elevated",
    val regionalAlertHeadline: String = "High volume of 'Bank Reward' & 'Toll Fee' SMS scams detected today.",
    val totalScansCount: Int = 0,
    val threatsBlockedCount: Int = 0,
    val suspiciousCount: Int = 0,
    val safeCount: Int = 0
)

data class ScamTrendItem(
    val title: String,
    val category: String,
    val percentageChange: String,
    val urgencyLevel: ThreatSeverity = ThreatSeverity.HIGH,
    val description: String,
    val targetVector: String
)

data class WeeklyScamDigest(
    val weekLabel: String = "Week of Aug 18 – Aug 25",
    val totalCommunityReports: Int = 14280,
    val topTrends: List<ScamTrendItem> = emptyList()
)

