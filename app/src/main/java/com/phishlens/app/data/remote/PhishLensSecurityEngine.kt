package com.phishlens.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import com.phishlens.app.model.ChatMessage
import com.phishlens.app.model.DetonationResult
import com.phishlens.app.model.ScanSource
import com.phishlens.app.model.SecurityScanResult
import com.phishlens.app.model.UpiPayload
import com.phishlens.app.model.UpiScamReportRequest
import com.phishlens.app.model.UpiVerificationResult
import com.phishlens.app.model.VerdictLevel
import com.phishlens.app.util.UpiVerificationHelper
import com.phishlens.app.util.UrlDomainExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * High-performance orchestrator for PhishLens.
 * Pipeline:
 * 1. Extraction (URLs, Domains, Sender Metadata, OCR markers, UPI VPAs)
 * 2. Domain Reputation & Community Scam Registry Check (Safe Browsing v4, Shared Scam-VPA Registry)
 * 3. Sandboxed URL Detonation Service (Isolated headless inspection, redirect hops, form harvest detection, auto-download blocker)
 * 4. Gemini 3.5 Flash Multimodal Chain-of-Thought Reasoning & Structured Verdict
 * 5. Privacy Guarantee: Zero retention of raw message/screenshot data.
 */
class PhishLensSecurityEngine(
    private val safeBrowsingService: SafeBrowsingService = SafeBrowsingService(),
    private val detonationService: DetonationService = DetonationService(),
    private val geminiSecurityService: GeminiSecurityService = GeminiSecurityService(),
    private val upiCommunityService: UpiCommunityService = UpiCommunityService()
) {
    suspend fun analyzeContent(
        text: String?,
        bitmap: Bitmap?,
        senderInfo: String?,
        scanSource: ScanSource,
        context: Context? = null
    ): SecurityScanResult = withContext(Dispatchers.IO) {
        // Step 1: Extract URLs & Domains from provided text
        val extractedUrls = if (!text.isNullOrBlank()) {
            UrlDomainExtractor.extractUrls(text)
        } else {
            emptyList()
        }

        // Step 2: Query Google Safe Browsing API v4
        val safeBrowsingResults = safeBrowsingService.checkUrls(extractedUrls, context)

        // Step 3: Sandboxed URL Detonation (Cost-controlled & isolated)
        var detonationResult: DetonationResult? = null
        if (extractedUrls.isNotEmpty()) {
            val primaryUrl = extractedUrls.first()
            val isKnownMalicious = safeBrowsingResults.any { it.isFlaggedThreat }
            val preVerdict = if (isKnownMalicious) VerdictLevel.HIGH_RISK else VerdictLevel.SUSPICIOUS
            
            detonationResult = detonationService.detonate(
                url = primaryUrl,
                preVerdict = preVerdict
            )
        }

        // Step 4: Run Multimodal AI Security Reasoning Pipeline
        val scanResult = geminiSecurityService.analyzeThreat(
            rawText = text,
            bitmap = bitmap,
            senderInfo = senderInfo,
            safeBrowsingResults = safeBrowsingResults,
            detonationResult = detonationResult,
            scanSource = scanSource,
            context = context
        )

        scanResult
    }

    suspend fun verifyUpiId(
        payload: UpiPayload,
        backendBaseUrl: String? = null,
        context: Context? = null
    ): UpiVerificationResult = withContext(Dispatchers.IO) {
        // Check 1: Format & Bank Handle Suffix (Local, instant)
        val formatCheck = UpiVerificationHelper.validateVpaFormat(payload.vpa)

        // Check 2: Payee Name & Intent Match
        val nameCheck = UpiVerificationHelper.checkPayeeNameMatch(
            vpa = payload.vpa,
            payeeName = payload.payeeName,
            transactionNote = payload.transactionNote,
            amount = payload.amount
        )

        // Check 3: Community Scam-VPA Registry Query
        val communityReport = upiCommunityService.checkVpaReports(
            vpa = payload.vpa,
            backendBaseUrl = backendBaseUrl
        )

        // Check 4 & Final Verdict: Gemini AI Behavioral Reasoning Pass
        geminiSecurityService.analyzeUpiThreat(
            payload = payload,
            formatCheck = formatCheck,
            nameCheck = nameCheck,
            communityReport = communityReport,
            context = context
        )
    }

    suspend fun reportUpiScam(
        request: UpiScamReportRequest,
        backendBaseUrl: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        upiCommunityService.submitScamReport(request, backendBaseUrl)
    }

    suspend fun sendFollowUpQuery(
        scanResult: SecurityScanResult,
        conversation: List<ChatMessage>,
        userQuestion: String,
        context: Context? = null
    ): String = withContext(Dispatchers.IO) {
        geminiSecurityService.chatAboutThreat(
            scanResult = scanResult,
            conversation = conversation,
            userQuestion = userQuestion,
            context = context
        )
    }
}
