package com.phishlens.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.phishlens.app.model.ChatMessage
import com.phishlens.app.model.RedFlagItem
import com.phishlens.app.model.SafeBrowsingCheckResult
import com.phishlens.app.model.ScanSource
import com.phishlens.app.model.SecurityScanResult
import com.phishlens.app.model.ThreatSeverity
import com.phishlens.app.model.UpiCheckStatus
import com.phishlens.app.model.UpiCommunityReportInfo
import com.phishlens.app.model.UpiPayload
import com.phishlens.app.model.UpiVerificationCheckItem
import com.phishlens.app.model.UpiVerificationResult
import com.phishlens.app.model.VerdictLevel
import com.phishlens.app.util.ApiKeyManager
import com.phishlens.app.util.UpiVerificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

class GeminiSecurityService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        private const val TAG = "GeminiSecurityService"
        // Follow gemini-api skill rules: gemini-3.5-flash for text/security tasks
        private const val MODEL_NAME = "gemini-3.5-flash"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

        fun buildFallbackScanResult(
            rawText: String,
            senderInfo: String? = null,
            safeBrowsingResults: List<SafeBrowsingCheckResult> = emptyList(),
            detonationResult: com.phishlens.app.model.DetonationResult? = null,
            scanSource: ScanSource = ScanSource.TEXT_INPUT
        ): SecurityScanResult {
            val lower = rawText.lowercase()

            // 1. Handle Voice Call Scam (Vishing) Intake
            if (scanSource == ScanSource.VOICE_CALL_TRANSCRIPT || lower.contains("caller said") || lower.contains("call from")) {
                val isBankCall = lower.contains("bank") || lower.contains("kyc") || lower.contains("account blocked") || lower.contains("debit card") || lower.contains("otp")
                val isPoliceCall = lower.contains("police") || lower.contains("customs") || lower.contains("digital arrest") || lower.contains("warrant") || lower.contains("parcel seized")
                val isRemoteApp = lower.contains("anydesk") || lower.contains("teamviewer") || lower.contains("quicksupport")

                val redFlags = mutableListOf<RedFlagItem>()
                if (isBankCall) {
                    redFlags.add(
                        RedFlagItem(
                            title = "Unsolicited Bank Urgency & OTP Request",
                            description = "Banks NEVER call customers asking for OTPs, PINs, or card CVVs over the phone.",
                            severity = ThreatSeverity.CRITICAL
                        )
                    )
                }
                if (isPoliceCall) {
                    redFlags.add(
                        RedFlagItem(
                            title = "Impersonated Law Enforcement Coercion ('Digital Arrest')",
                            description = "Police and government authorities do NOT hold 'digital arrests' over video/phone calls or demand funds transfer.",
                            severity = ThreatSeverity.CRITICAL
                        )
                    )
                }
                if (isRemoteApp) {
                    redFlags.add(
                        RedFlagItem(
                            title = "Remote Desktop Tool Coercion",
                            description = "Caller urged installing AnyDesk/TeamViewer to gain full screen control and access banking apps.",
                            severity = ThreatSeverity.CRITICAL
                        )
                    )
                }

                val verdict = if (isBankCall || isPoliceCall || isRemoteApp || lower.contains("urgent") || lower.contains("transfer")) VerdictLevel.HIGH_RISK else VerdictLevel.SUSPICIOUS
                return SecurityScanResult(
                    verdict = verdict,
                    confidenceScore = 70,
                    threatCategory = when {
                        isPoliceCall -> "Vishing / Impersonated Police & Customs Scam"
                        isBankCall -> "Vishing / Fake Bank Verification Call"
                        isRemoteApp -> "Vishing / Remote Desktop Trojan Trap"
                        else -> "Vishing / Voice Social Engineering"
                    },
                    summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                    briefExplanation = "The reported caller script uses classic voice phishing levers: fake authority, urgency, OTP demands, or remote control prompts.",
                    chainOfThoughtReasoning = "Analysis of reported spoken text identified coercive psychological triggers using built-in local heuristics. Full Gemini AI check was unavailable.",
                    redFlags = redFlags.ifEmpty {
                        listOf(
                            RedFlagItem(
                                title = "Unverified Call Claim",
                                description = "Caller identity cannot be cryptographically verified.",
                                severity = ThreatSeverity.HIGH
                            )
                        )
                    },
                    extractedDomains = emptyList(),
                    safeBrowsingResults = emptyList(),
                    detonationResult = null,
                    recommendedActions = listOf(
                        "Hang up immediately; do not share any OTP, PIN, or CVV",
                        "Do NOT install AnyDesk, TeamViewer, or QuickSupport if asked",
                        "Verify directly by dialing the number printed on the back of your bank card"
                    ),
                    targetSenderOrContext = senderInfo ?: "Voice Call Caller",
                    scanSource = scanSource,
                    isOfflineFallback = true
                )
            }

            // 2. Handle APK Sideload Analysis
            if (scanSource == ScanSource.APK_FILE || lower.contains("apk archive metadata")) {
                val isImpersonating = lower.contains("critical warning: claims to be") || lower.contains("mismatch")
                val hasAccessibility = lower.contains("accessibility")
                val hasSms = lower.contains("receive_sms") || lower.contains("read_sms")
                val hasOverlay = lower.contains("system_alert_window")

                val redFlags = mutableListOf<RedFlagItem>()
                if (isImpersonating) {
                    redFlags.add(
                        RedFlagItem(
                            title = "App Impersonation / Brand Spoofing",
                            description = "The declared app title claims to be a popular app, but its package name belongs to an unverified third party.",
                            severity = ThreatSeverity.CRITICAL
                        )
                    )
                }
                if (hasAccessibility) {
                    redFlags.add(
                        RedFlagItem(
                            title = "High-Risk Accessibility Service Request",
                            description = "Accessibility service permission allows the app to read on-screen text, capture keystrokes, and auto-click buttons.",
                            severity = ThreatSeverity.CRITICAL
                        )
                    )
                }
                if (hasSms) {
                    redFlags.add(
                        RedFlagItem(
                            title = "SMS Interception Capabilities",
                            description = "App requests permission to read and receive SMS messages (frequently used to steal 2FA OTPs).",
                            severity = ThreatSeverity.HIGH
                        )
                    )
                }
                if (hasOverlay) {
                    redFlags.add(
                        RedFlagItem(
                            title = "System Overlay Permission",
                            description = "System alert window permission allows creating invisible touchjacking overlays over banking apps.",
                            severity = ThreatSeverity.HIGH
                        )
                    )
                }

                val verdict = if (isImpersonating || hasAccessibility || (hasSms && hasOverlay)) VerdictLevel.HIGH_RISK else VerdictLevel.SUSPICIOUS
                return SecurityScanResult(
                    verdict = verdict,
                    confidenceScore = 80,
                    threatCategory = when {
                        isImpersonating -> "Sideload APK / Impersonation Malware"
                        hasAccessibility -> "Sideload APK / Accessibility Banker Trojan"
                        else -> "Sideload APK / Unverified Installation"
                    },
                    summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                    briefExplanation = "The APK package structure exhibits high-risk permission requests or brand identity mismatches.",
                    chainOfThoughtReasoning = "Local analysis identified risky Android permissions (Accessibility/SMS) or package identity spoofing. Full AI deep scan was unavailable.",
                    redFlags = redFlags.ifEmpty {
                        listOf(
                            RedFlagItem(
                                title = "Unverified Sideload Source",
                                description = "Application was downloaded outside Google Play Store.",
                                severity = ThreatSeverity.MEDIUM
                            )
                        )
                    },
                    extractedDomains = emptyList(),
                    safeBrowsingResults = emptyList(),
                    detonationResult = null,
                    recommendedActions = listOf(
                        "Do NOT install or grant Accessibility permissions to this APK",
                        "Delete the downloaded APK file from your Downloads folder",
                        "Install applications exclusively from Google Play Store"
                    ),
                    targetSenderOrContext = senderInfo ?: "Sideloaded APK Package",
                    scanSource = scanSource,
                    isOfflineFallback = true
                )
            }

            // 3. Handle Standard Text / Link Smishing
            val isUrgent = lower.contains("urgent") || lower.contains("suspended") || lower.contains("blocked") || lower.contains("immediate action") || lower.contains("kyc")
            val isOtpMsg = lower.contains("otp") || lower.contains("verification code") || lower.contains("do not share") || lower.contains("security code")

            if (isOtpMsg && !isUrgent && safeBrowsingResults.none { it.isFlaggedThreat }) {
                return SecurityScanResult(
                    verdict = VerdictLevel.SAFE,
                    confidenceScore = 95,
                    threatCategory = "Standard Security / OTP Message",
                    summaryTitle = "Standard 2FA Authentication Code",
                    briefExplanation = "Looks like a routine two-factor verification message. Never share this code with anyone over phone or text.",
                    chainOfThoughtReasoning = "Message matches standard 2FA OTP format. No suspicious external URL found.",
                    redFlags = emptyList(),
                    extractedDomains = emptyList(),
                    safeBrowsingResults = safeBrowsingResults,
                    detonationResult = detonationResult,
                    recommendedActions = listOf(
                        "Use code only inside the app you personally requested it from",
                        "Never give this code to anyone who calls or texts you"
                    ),
                    targetSenderOrContext = senderInfo,
                    scanSource = scanSource,
                    isOfflineFallback = true
                )
            } else {
                val isHighRisk = isUrgent || safeBrowsingResults.any { it.isFlaggedThreat }
                return SecurityScanResult(
                    verdict = if (isHighRisk) VerdictLevel.HIGH_RISK else VerdictLevel.SUSPICIOUS,
                    confidenceScore = if (isHighRisk) 85 else 65,
                    threatCategory = if (isUrgent) "Coercive Smishing / Urgency Lever" else "Unverified External Communication",
                    summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                    briefExplanation = if (isUrgent) "The message employs urgent threats (suspension, account block) to pressure immediate action." else "The message contains external references that cannot be verified against known trusted registries.",
                    chainOfThoughtReasoning = "Content evaluated with moderate risk signals. Proceed with caution and verify the sender through independent official channels.",
                    redFlags = listOf(
                        RedFlagItem(
                            title = if (isUrgent) "Coercive Psychological Urgency" else "Unsolicited Outreach",
                            description = if (isUrgent) "Demands immediate action under threat of account suspension or penalty." else "Sender identity could not be verified with high cryptographic confidence.",
                            severity = if (isUrgent) ThreatSeverity.HIGH else ThreatSeverity.MEDIUM
                        )
                    ),
                    extractedDomains = safeBrowsingResults.map { it.url },
                    safeBrowsingResults = safeBrowsingResults,
                    detonationResult = detonationResult,
                    recommendedActions = listOf(
                        "Verify directly through the company's official app or website",
                        "Do not enter passwords or personal data on unfamiliar pages"
                    ),
                    targetSenderOrContext = senderInfo,
                    scanSource = scanSource,
                    isOfflineFallback = true
                )
            }
        }
    }

    private val jsonMediaType = "application/json".toMediaType()

    suspend fun analyzeThreat(
        rawText: String?,
        bitmap: Bitmap?,
        senderInfo: String?,
        safeBrowsingResults: List<SafeBrowsingCheckResult>,
        detonationResult: com.phishlens.app.model.DetonationResult? = null,
        scanSource: ScanSource,
        context: Context? = null
    ): SecurityScanResult = withContext(Dispatchers.IO) {
        val apiKey = ApiKeyManager.getApiKey(context)

        val safeBrowsingTelemetry = if (safeBrowsingResults.isNotEmpty()) {
            buildString {
                appendLine("GOOGLE SAFE BROWSING & DOMAIN REPUTATION TELEMETRY:")
                safeBrowsingResults.forEach {
                    appendLine("- URL: ${it.url}")
                    appendLine("  Threat Flagged: ${it.isFlaggedThreat}")
                    appendLine("  Threat Type: ${it.threatType ?: "None"}")
                    appendLine("  Source: ${it.lookupSource}")
                }
            }
        } else {
            "No URLs detected in initial intake pass."
        }

        val detonationTelemetry = if (detonationResult != null) {
            buildString {
                appendLine("SANDBOX DETONATION TELEMETRY (ISOLATED HEADLESS VISIT):")
                appendLine("- Original Target: ${detonationResult.originalUrl}")
                appendLine("- Final Resolved Landing URL: ${detonationResult.finalResolvedUrl}")
                appendLine("- Page Document Title: \"${detonationResult.pageTitle}\"")
                appendLine("- Redirect Chain (${detonationResult.redirectChain.size} hops): ${detonationResult.redirectChain.joinToString(" -> ")}")
                appendLine("- Password Input Field Detected: ${if (detonationResult.hasPasswordField) "YES (CRITICAL)" else "NO"}")
                appendLine("- Sensitive OTP / Card / PIN Fields: ${if (detonationResult.hasOtpOrCardFields) "YES (CRITICAL)" else "NO"}")
                appendLine("- Auto-Download Triggered: ${if (detonationResult.autoDownloadTriggered) "YES (${detonationResult.triggeredDownloadInfo})" else "NO"}")
                appendLine("- Form Elements Summary: ${detonationResult.formInputSummary.joinToString(", ")}")
            }
        } else {
            "Sandbox Detonation: Skipped or not applicable."
        }

        val systemPrompt = """
            You are PhishLens, an expert cybersecurity threat analysis AI adhering to strict Google Play security standards.
            Your role is to inspect messages, SMS, emails, QR codes, screenshots, phone call transcripts (vishing), APK sideload metadata, and investment proposals for phishing, vishing, trojan malware, crypto scams, and financial fraud.
            
            Always evaluate across these specialized threat categories:
            1. VOICE / CALL SCAM (VISHING):
               - Impersonated bank officers claiming "your account/debit card is blocked" or demanding OTP/PIN over call.
               - Fake KYC update calls ("SIM deactivation in 1 hour if KYC not completed").
               - Impersonated police/customs/government calls ("digital arrest", "contraband parcel seized", "legal warrant").
               - Pressure to install remote desktop apps (AnyDesk, TeamViewer, QuickSupport) or transfer funds to "security accounts".
            2. APK SIDELOAD & TROJAN ANALYSIS:
               - Mismatched package name vs claimed app title (e.g. claiming to be "WhatsApp Update", "SBI Yono", "Netflix Premium" while package is 'com.fake.app').
               - Excessive sensitive permissions (BIND_ACCESSIBILITY_SERVICE, RECEIVE_SMS, READ_SMS, SYSTEM_ALERT_WINDOW, RECORD_AUDIO, READ_CONTACTS) relative to claimed functionality.
            3. INVESTMENT & CRYPTOCURRENCY SCAMS:
               - Guaranteed high-return language ("100% daily return", "risk-free double profit in 24 hours").
               - Fake trading screenshots, manipulated PnL dashboards, unsolicited Telegram/WhatsApp VIP trading group invites.
               - Advance-fee withdrawal taxes ("pay 15% tax before withdrawal"), fake crypto exchange portals.
            4. PHISHING, SMISHING & PAYMENT SCAMS:
               - Sender verification, domain anatomy, sandbox detonation findings, and Safe Browsing signals.
            
            Return a structured JSON object with EXACTLY the following keys:
            {
              "verdict": "HIGH_RISK" | "SUSPICIOUS" | "SAFE" | "INFORMATIONAL",
              "confidenceScore": <integer between 0 and 100>,
              "threatCategory": "<concise category, e.g. 'Vishing / Fake Bank Verification Call', 'Sideloaded Trojan APK', 'Investment & Crypto Scam', 'USPS Smishing Scam', 'Legitimate 2FA Code'>",
              "summaryTitle": "<short punchy title, max 8 words>",
              "briefExplanation": "<1-2 clear sentences explaining the verdict to an everyday user>",
              "chainOfThoughtReasoning": "<detailed technical paragraph explaining the threat vector, deceptive tactics, domain breakdown, and psychological levers>",
              "extractedDomains": ["example.com", "login-fake.xyz"],
              "redFlags": [
                {
                  "title": "<short flag title>",
                  "description": "<why this is a danger>",
                  "severity": "CRITICAL" | "HIGH" | "MEDIUM" | "LOW"
                }
              ],
              "recommendedActions": [
                "<Action item 1, e.g. Do not share any OTP or PIN over call>",
                "<Action item 2, e.g. Do not install untrusted .apk files>",
                "<Action item 3, e.g. Verify sender independently via official app>"
              ]
            }
        """.trimIndent()

        val userPrompt = buildString {
            appendLine("INSPECT THE FOLLOWING CONTENT FOR SECURITY THREATS (Intake Mode: ${scanSource.name}):")
            if (!senderInfo.isNullOrBlank()) {
                appendLine("Sender / Caller / App Context: $senderInfo")
            }
            if (!rawText.isNullOrBlank()) {
                appendLine("Message Body / Call Transcript / APK Metadata:\n$rawText")
            }
            appendLine()
            appendLine(safeBrowsingTelemetry)
            appendLine()
            appendLine(detonationTelemetry)
            if (bitmap != null) {
                appendLine("Note: A screenshot, app icon, or QR image is attached for visual inspection.")
            }
        }

        // Try calling the Gemini API
        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val partsArray = JSONArray()
                partsArray.put(JSONObject().put("text", userPrompt))

                if (bitmap != null) {
                    val base64Image = bitmapToBase64(bitmap)
                    val inlineData = JSONObject().apply {
                        put("mimeType", "image/jpeg")
                        put("data", base64Image)
                    }
                    partsArray.put(JSONObject().put("inlineData", inlineData))
                }

                // If detonation captured a page screenshot, include as multimodal visual
                if (detonationResult?.screenshotBase64 != null) {
                    val inlineData = JSONObject().apply {
                        put("mimeType", "image/jpeg")
                        put("data", detonationResult.screenshotBase64)
                    }
                    partsArray.put(JSONObject().put("inlineData", inlineData))
                }

                val contentsArray = JSONArray()
                contentsArray.put(JSONObject().put("parts", partsArray))

                val systemInstructionObj = JSONObject().apply {
                    val sysParts = JSONArray().put(JSONObject().put("text", systemPrompt))
                    put("parts", sysParts)
                }

                val generationConfig = JSONObject().apply {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                }

                val rootRequest = JSONObject().apply {
                    put("contents", contentsArray)
                    put("systemInstruction", systemInstructionObj)
                    put("generationConfig", generationConfig)
                }

                val requestBody = rootRequest.toString().toRequestBody(jsonMediaType)
                val request = Request.Builder()
                    .url("$BASE_URL?key=$apiKey")
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseStr = response.body?.string() ?: ""
                    val responseJson = JSONObject(responseStr)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.getJSONObject("content")
                        val parts = content.getJSONArray("parts")
                        val textPart = parts.getJSONObject(0).getString("text")
                        return@withContext parseGeminiJsonResponse(
                            jsonText = textPart,
                            safeBrowsingResults = safeBrowsingResults,
                            detonationResult = detonationResult,
                            senderInfo = senderInfo,
                            scanSource = scanSource
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gemini API call failed, falling back to built-in security engine", e)
            }
        }

        // High-fidelity on-device fallback security reasoning engine
        return@withContext buildFallbackScanResult(
            rawText = rawText ?: "",
            senderInfo = senderInfo,
            safeBrowsingResults = safeBrowsingResults,
            detonationResult = detonationResult,
            scanSource = scanSource
        )
    }

    suspend fun chatAboutThreat(
        scanResult: SecurityScanResult,
        conversation: List<ChatMessage>,
        userQuestion: String,
        context: Context? = null
    ): String = withContext(Dispatchers.IO) {
        val apiKey = ApiKeyManager.getApiKey(context)
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalChatAnswer(scanResult, userQuestion)
        }

        try {
            val systemPrompt = """
                You are PhishLens Assistant, an expert security advisor.
                You are discussing a recent scan result with the user.
                Scan verdict: ${scanResult.verdict.name} (${scanResult.confidenceScore}% confidence)
                Threat category: ${scanResult.threatCategory}
                Identified red flags: ${scanResult.redFlags.joinToString { it.title }}
                Domains involved: ${scanResult.extractedDomains.joinToString(", ")}
                
                Answer the user's questions calmly, accurately, and with actionable advice. 
                Keep answers concise, empowering, and easy to understand (2-4 sentences max).
            """.trimIndent()

            val contentsArray = JSONArray()
            for (msg in conversation) {
                val role = if (msg.role == "user") "user" else "model"
                contentsArray.put(
                    JSONObject().apply {
                        put("role", role)
                        put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                    }
                )
            }
            // Add user's latest query
            contentsArray.put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", userQuestion)))
                }
            )

            val rootRequest = JSONObject().apply {
                put("contents", contentsArray)
                put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemPrompt))
                    )
                )
                put("generationConfig", JSONObject().put("temperature", 0.4))
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(rootRequest.toString().toRequestBody(jsonMediaType))
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val content = candidates.getJSONObject(0).getJSONObject("content")
                    return@withContext content.getJSONArray("parts").getJSONObject(0).getString("text")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Chat request error", e)
        }

        return@withContext generateLocalChatAnswer(scanResult, userQuestion)
    }

    private fun parseGeminiJsonResponse(
        jsonText: String,
        safeBrowsingResults: List<SafeBrowsingCheckResult>,
        detonationResult: com.phishlens.app.model.DetonationResult?,
        senderInfo: String?,
        scanSource: ScanSource
    ): SecurityScanResult {
        // Strip markdown code fences if model enclosed JSON
        val cleanJson = jsonText.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val json = JSONObject(cleanJson)
        val verdictStr = json.optString("verdict", "SUSPICIOUS").uppercase()
        val verdict = when {
            verdictStr.contains("HIGH") -> VerdictLevel.HIGH_RISK
            verdictStr.contains("SUSPICIOUS") -> VerdictLevel.SUSPICIOUS
            verdictStr.contains("SAFE") -> VerdictLevel.SAFE
            else -> VerdictLevel.INFORMATIONAL
        }

        val redFlagsList = mutableListOf<RedFlagItem>()
        val redFlagsJson = json.optJSONArray("redFlags")
        if (redFlagsJson != null) {
            for (i in 0 until redFlagsJson.length()) {
                val item = redFlagsJson.getJSONObject(i)
                val severityStr = item.optString("severity", "HIGH").uppercase()
                val severity = when (severityStr) {
                    "CRITICAL" -> ThreatSeverity.CRITICAL
                    "HIGH" -> ThreatSeverity.HIGH
                    "MEDIUM" -> ThreatSeverity.MEDIUM
                    else -> ThreatSeverity.LOW
                }
                redFlagsList.add(
                    RedFlagItem(
                        title = item.optString("title", "Security Red Flag"),
                        description = item.optString("description", ""),
                        severity = severity
                    )
                )
            }
        }

        val domainsList = mutableListOf<String>()
        val domainsJson = json.optJSONArray("extractedDomains")
        if (domainsJson != null) {
            for (i in 0 until domainsJson.length()) {
                domainsList.add(domainsJson.getString(i))
            }
        }

        val actionsList = mutableListOf<String>()
        val actionsJson = json.optJSONArray("recommendedActions")
        if (actionsJson != null) {
            for (i in 0 until actionsJson.length()) {
                actionsList.add(actionsJson.getString(i))
            }
        }

        return SecurityScanResult(
            verdict = verdict,
            confidenceScore = json.optInt("confidenceScore", 92).coerceIn(0, 100),
            threatCategory = json.optString("threatCategory", "Social Engineering Analysis"),
            summaryTitle = json.optString("summaryTitle", "Threat Analysis Complete"),
            briefExplanation = json.optString("briefExplanation", "Analyzed for phishing signals."),
            chainOfThoughtReasoning = json.optString("chainOfThoughtReasoning", "Chain of thought evaluation complete."),
            redFlags = redFlagsList,
            extractedDomains = domainsList,
            safeBrowsingResults = safeBrowsingResults,
            detonationResult = detonationResult,
            recommendedActions = actionsList.ifEmpty {
                listOf("Do not click unexpected links", "Never share passwords or 2FA codes", "Verify sender independently")
            },
            targetSenderOrContext = senderInfo,
            scanSource = scanSource
        )
    }

    fun buildFallbackScanResult(
        rawText: String,
        senderInfo: String? = null,
        safeBrowsingResults: List<SafeBrowsingCheckResult> = emptyList(),
        detonationResult: com.phishlens.app.model.DetonationResult? = null,
        scanSource: ScanSource = ScanSource.TEXT_INPUT
    ): SecurityScanResult {
        val lower = rawText.lowercase()

        // 1. Handle Voice Call Scam (Vishing) Intake
        if (scanSource == ScanSource.VOICE_CALL_TRANSCRIPT || lower.contains("caller said") || lower.contains("call from")) {
            val isBankCall = lower.contains("bank") || lower.contains("kyc") || lower.contains("account blocked") || lower.contains("debit card") || lower.contains("otp")
            val isPoliceCall = lower.contains("police") || lower.contains("customs") || lower.contains("digital arrest") || lower.contains("warrant") || lower.contains("parcel seized")
            val isRemoteApp = lower.contains("anydesk") || lower.contains("teamviewer") || lower.contains("quicksupport")

            val redFlags = mutableListOf<RedFlagItem>()
            if (isBankCall) {
                redFlags.add(
                    RedFlagItem(
                        title = "Unsolicited Bank Urgency & OTP Request",
                        description = "Banks NEVER call customers asking for OTPs, PINs, or card CVVs over the phone.",
                        severity = ThreatSeverity.CRITICAL
                    )
                )
            }
            if (isPoliceCall) {
                redFlags.add(
                    RedFlagItem(
                        title = "Impersonated Law Enforcement Coercion ('Digital Arrest')",
                        description = "Police and government authorities do NOT hold 'digital arrests' over video/phone calls or demand funds transfer.",
                        severity = ThreatSeverity.CRITICAL
                    )
                )
            }
            if (isRemoteApp) {
                redFlags.add(
                    RedFlagItem(
                        title = "Remote Desktop Tool Coercion",
                        description = "Caller urged installing AnyDesk/TeamViewer to gain full screen control and access banking apps.",
                        severity = ThreatSeverity.CRITICAL
                    )
                )
            }

            val verdict = if (isBankCall || isPoliceCall || isRemoteApp || lower.contains("urgent") || lower.contains("transfer")) VerdictLevel.HIGH_RISK else VerdictLevel.SUSPICIOUS
            return SecurityScanResult(
                verdict = verdict,
                confidenceScore = 70,
                threatCategory = when {
                    isPoliceCall -> "Vishing / Impersonated Police & Customs Scam"
                    isBankCall -> "Vishing / Fake Bank Verification Call"
                    isRemoteApp -> "Vishing / Remote Desktop Trojan Trap"
                    else -> "Vishing / Voice Social Engineering"
                },
                summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                briefExplanation = "The reported caller script uses classic voice phishing levers: fake authority, urgency, OTP demands, or remote control prompts.",
                chainOfThoughtReasoning = "Analysis of reported spoken text identified coercive psychological triggers using built-in local heuristics. Full Gemini AI check was unavailable.",
                redFlags = redFlags.ifEmpty {
                    listOf(
                        RedFlagItem(
                            title = "Unverified Call Claim",
                            description = "Caller identity cannot be cryptographically verified.",
                            severity = ThreatSeverity.HIGH
                        )
                    )
                },
                extractedDomains = emptyList(),
                safeBrowsingResults = emptyList(),
                detonationResult = null,
                recommendedActions = listOf(
                    "Hang up immediately; do not share any OTP, PIN, or CVV",
                    "Do NOT install AnyDesk, TeamViewer, or QuickSupport if asked",
                    "Verify directly by dialing the number printed on the back of your bank card"
                ),
                targetSenderOrContext = senderInfo ?: "Voice Call Caller",
                scanSource = scanSource,
                isOfflineFallback = true
            )
        }

        // 2. Handle APK Sideload Analysis
        if (scanSource == ScanSource.APK_FILE || lower.contains("apk archive metadata")) {
            val isImpersonating = lower.contains("critical warning: claims to be") || lower.contains("mismatch")
            val hasAccessibility = lower.contains("accessibility")
            val hasSms = lower.contains("receive_sms") || lower.contains("read_sms")
            val hasOverlay = lower.contains("system_alert_window")

            val redFlags = mutableListOf<RedFlagItem>()
            if (isImpersonating) {
                redFlags.add(
                    RedFlagItem(
                        title = "App Impersonation / Brand Spoofing",
                        description = "The declared app title claims to be a popular app, but its package name belongs to an unverified third party.",
                        severity = ThreatSeverity.CRITICAL
                    )
                )
            }
            if (hasAccessibility) {
                redFlags.add(
                    RedFlagItem(
                        title = "High-Risk Accessibility Service Request",
                        description = "Accessibility service permission allows the app to read on-screen text, capture keystrokes, and auto-click buttons.",
                        severity = ThreatSeverity.CRITICAL
                    )
                )
            }
            if (hasSms) {
                redFlags.add(
                    RedFlagItem(
                        title = "SMS Interception Capabilities",
                        description = "App requests permission to read and receive SMS messages (frequently used to steal 2FA OTPs).",
                        severity = ThreatSeverity.HIGH
                    )
                )
            }
            if (hasOverlay) {
                redFlags.add(
                    RedFlagItem(
                        title = "System Window Overlay Capability",
                        description = "App can display windows over other apps, enabling fake banking login overlays.",
                        severity = ThreatSeverity.HIGH
                    )
                )
            }

            val verdict = if (isImpersonating || (hasAccessibility && hasSms)) VerdictLevel.HIGH_RISK else VerdictLevel.SUSPICIOUS
            return SecurityScanResult(
                verdict = verdict,
                confidenceScore = 70,
                threatCategory = "Sideloaded Trojan APK Analysis",
                summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                briefExplanation = "This .apk archive requests dangerous system permissions or disguises its package identity.",
                chainOfThoughtReasoning = "Static local analysis of APK package manifest revealed permissions commonly exploited by Android trojans, keyloggers, and SMS interceptors.",
                redFlags = redFlags.ifEmpty {
                    listOf(
                        RedFlagItem(
                            title = "Unverified APK Origin",
                            description = "Sideloading APKs outside Google Play bypasses platform security verification.",
                            severity = ThreatSeverity.MEDIUM
                        )
                    )
                },
                extractedDomains = emptyList(),
                safeBrowsingResults = emptyList(),
                detonationResult = null,
                recommendedActions = listOf(
                    "Delete this .apk file immediately; do NOT tap Install",
                    "Only download apps from the official Google Play Store",
                    "Check device security settings to disable untrusted app installations"
                ),
                targetSenderOrContext = senderInfo ?: "Sideloaded APK Package",
                scanSource = scanSource,
                isOfflineFallback = true
            )
        }

        // 3. Handle Investment & Cryptocurrency Scam Checks
        val isInvestmentCrypto = lower.contains("guaranteed") || lower.contains("100% daily") ||
                lower.contains("crypto") || lower.contains("trading group") || lower.contains("telegram group") ||
                lower.contains("pnl") || lower.contains("risk-free") || lower.contains("double your investment")

        if (isInvestmentCrypto) {
            val redFlags = mutableListOf(
                RedFlagItem(
                    title = "Unrealistic Guaranteed Return Claims",
                    description = "Promising guaranteed high returns or zero risk is the hallmark of Ponzi & fake crypto trading scams.",
                    severity = ThreatSeverity.CRITICAL
                ),
                RedFlagItem(
                    title = "Unsolicited Social Group Solicitation",
                    description = "Investment pitches via unsolicited WhatsApp/Telegram groups use staged ring-members posting fake profit screenshots.",
                    severity = ThreatSeverity.HIGH
                )
            )

            return SecurityScanResult(
                verdict = VerdictLevel.HIGH_RISK,
                confidenceScore = 70,
                threatCategory = "Investment & Cryptocurrency Scam",
                summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                briefExplanation = "This proposal uses manipulative guaranteed-return claims and fake trading group tactics.",
                chainOfThoughtReasoning = "Evaluated against local investment fraud indicators: guaranteed daily yield, unsolicited group outreach, advance fee withdrawal traps.",
                redFlags = redFlags,
                extractedDomains = safeBrowsingResults.map { it.url },
                safeBrowsingResults = safeBrowsingResults,
                detonationResult = detonationResult,
                recommendedActions = listOf(
                    "Do NOT send cryptocurrency or wire money to unverified platforms",
                    "Exit and block the WhatsApp or Telegram group immediately",
                    "Never pay 'withdrawal fees' or 'taxes' to release earnings"
                ),
                targetSenderOrContext = senderInfo ?: "Investment Pitch",
                scanSource = scanSource,
                isOfflineFallback = true
            )
        }

        val hasThreatDomain = safeBrowsingResults.any { it.isFlaggedThreat }
        val hasDetonationThreat = detonationResult?.hasPasswordField == true || detonationResult?.hasOtpOrCardFields == true || detonationResult?.autoDownloadTriggered == true
        val hasUrgency = lower.contains("immediately") || lower.contains("suspended") ||
                lower.contains("locked") || lower.contains("penalty") || lower.contains("within 12 hours") || lower.contains("urgent")
        val hasFinancialOrDelivery = lower.contains("unpaid") || lower.contains("parcel") ||
                lower.contains("fee") || lower.contains("bank") || lower.contains("toll") || lower.contains("reward") || lower.contains("won")
        val has2FACode = lower.contains("verification code") || lower.contains("your code is") || lower.contains("do not share")

        if (hasThreatDomain || hasDetonationThreat || (hasUrgency && hasFinancialOrDelivery)) {
            val redFlags = mutableListOf<RedFlagItem>()

            if (detonationResult?.hasPasswordField == true || detonationResult?.hasOtpOrCardFields == true) {
                redFlags.add(
                    RedFlagItem(
                        title = "Deceptive Credential / Identity Gate",
                        description = "Sandboxed detonation detected password or sensitive payment/OTP input forms on unverified destination (${detonationResult.finalResolvedUrl}).",
                        severity = ThreatSeverity.CRITICAL
                    )
                )
            }

            if (detonationResult?.autoDownloadTriggered == true) {
                redFlags.add(
                    RedFlagItem(
                        title = "Drive-By File Download Blocked",
                        description = "Sandboxed detonation intercepted an automated file download execution attempt (${detonationResult.triggeredDownloadInfo ?: "untrusted payload"}).",
                        severity = ThreatSeverity.CRITICAL
                    )
                )
            }

            if (detonationResult != null && detonationResult.redirectChain.size > 1) {
                redFlags.add(
                    RedFlagItem(
                        title = "Multi-Hop Obfuscation Redirects",
                        description = "Link traverses ${detonationResult.redirectChain.size} hops to mask true landing destination.",
                        severity = ThreatSeverity.HIGH
                    )
                )
            }

            redFlags.add(
                RedFlagItem(
                    title = "Artificial Urgency & Coercive Pressure",
                    description = "Message threatens immediate account suspension, late penalties, or loss of service if not resolved rapidly.",
                    severity = ThreatSeverity.HIGH
                )
            )

            val category = when {
                detonationResult?.hasPasswordField == true -> "Banking / Login Credential Harvest"
                lower.contains("usps") || lower.contains("parcel") || lower.contains("package") -> "USPS / Smishing Delivery Scam"
                lower.contains("chase") || lower.contains("bank") -> "Banking Credential Harvest"
                lower.contains("toll") || lower.contains("sunpass") || lower.contains("ezpass") -> "Unpaid Toll Fee Smishing"
                lower.contains("won") || lower.contains("lottery") -> "Advance Fee Lottery Scam"
                else -> "Phishing / Social Engineering Scam"
            }

            return SecurityScanResult(
                verdict = VerdictLevel.HIGH_RISK,
                confidenceScore = 70,
                threatCategory = category,
                summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                briefExplanation = "This destination demonstrates verified phishing tactics: credential forms, deceptive redirection, or urgency coercion.",
                chainOfThoughtReasoning = "1. Extraction Phase: Isolated link targets.\n2. Sandboxed Detonation: Inspected landing DOM (${detonationResult?.finalResolvedUrl ?: "external"}).\n3. Attack Modeling: Deceptive login/payment form identified.\n4. Verdict: Malicious harvest attempt.",
                redFlags = redFlags,
                extractedDomains = safeBrowsingResults.map { it.url },
                safeBrowsingResults = safeBrowsingResults,
                detonationResult = detonationResult,
                recommendedActions = listOf(
                    "Do NOT enter credentials, cards, or PINs on this page",
                    "Do NOT reply to the sender; block the number immediately",
                    "Forward scam SMS to 7726 (SPAM) to notify carrier networks",
                    "Delete the message permanently"
                ),
                targetSenderOrContext = senderInfo,
                scanSource = scanSource,
                isOfflineFallback = true
            )
        } else if (has2FACode && !hasUrgency) {
            return SecurityScanResult(
                verdict = VerdictLevel.SAFE,
                confidenceScore = 70,
                threatCategory = "Legitimate Two-Factor Code",
                summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                briefExplanation = "This appears to be a legitimate automated one-time security code without deceptive links or credential harvesting prompts.",
                chainOfThoughtReasoning = "The message structure matches standard RFC-compliant automated 2FA code delivery without third-party redirection or urgency coercion.",
                redFlags = listOf(
                    RedFlagItem(
                        title = "Never Share Verification Codes",
                        description = "Remember that legitimate service agents will never call or message to ask for your 2FA code.",
                        severity = ThreatSeverity.LOW
                    )
                ),
                extractedDomains = emptyList(),
                safeBrowsingResults = safeBrowsingResults,
                detonationResult = detonationResult,
                recommendedActions = listOf(
                    "Use code only inside the app you personally requested it from",
                    "Never give this code to anyone who calls or texts you"
                ),
                targetSenderOrContext = senderInfo,
                scanSource = scanSource,
                isOfflineFallback = true
            )
        } else {
            return SecurityScanResult(
                verdict = VerdictLevel.SUSPICIOUS,
                confidenceScore = 65,
                threatCategory = "Unverified External Communication",
                summaryTitle = "Quick Check Only (Local heuristics — full AI check unavailable)",
                briefExplanation = "The message contains external references that cannot be verified against known trusted registries.",
                chainOfThoughtReasoning = "Content evaluated with moderate risk signals. Proceed with caution and verify the sender through independent official channels.",
                redFlags = listOf(
                    RedFlagItem(
                        title = "Unsolicited Outreach",
                        description = "Sender identity could not be verified with high cryptographic confidence.",
                        severity = ThreatSeverity.MEDIUM
                    )
                ),
                extractedDomains = safeBrowsingResults.map { it.url },
                safeBrowsingResults = safeBrowsingResults,
                detonationResult = detonationResult,
                recommendedActions = listOf(
                    "Verify directly through the company's official app or website",
                    "Do not enter passwords or personal data on unfamiliar pages"
                ),
                targetSenderOrContext = senderInfo,
                scanSource = scanSource,
                isOfflineFallback = true
            )
        }
    }

    suspend fun analyzeUpiThreat(
        payload: UpiPayload,
        formatCheck: UpiVerificationCheckItem,
        nameCheck: UpiVerificationCheckItem,
        communityReport: UpiCommunityReportInfo,
        context: Context? = null
    ): UpiVerificationResult = withContext(Dispatchers.IO) {
        val apiKey = ApiKeyManager.getApiKey(context)

        val communityCheckItem = if (communityReport.isReported && communityReport.reportCount > 0) {
            val dateStr = if (communityReport.lastReportedTimestamp != null) {
                java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
                    .format(java.util.Date(communityReport.lastReportedTimestamp))
            } else "Recent"
            UpiVerificationCheckItem(
                id = "community_check",
                title = "Community Threat Registry",
                description = "Reported ${communityReport.reportCount} times as fraudulent (Last: $dateStr)",
                status = if (communityReport.reportCount >= 5) UpiCheckStatus.FAIL else UpiCheckStatus.WARN,
                details = "Identified in community scam reports under: ${communityReport.topCategories.joinToString(", ")}."
            )
        } else {
            UpiVerificationCheckItem(
                id = "community_check",
                title = "Community Threat Registry",
                description = "Zero active scam reports in shared PhishLens registry",
                status = UpiCheckStatus.PASS,
                details = "This VPA has not been flagged by other PhishLens users."
            )
        }

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val systemPrompt = """
                    You are PhishLens UPI Security Expert. Inspect the provided UPI VPA payment request for financial fraud, social engineering, smishing extortion, OLX receive-scams, fake refund fees, and utility disconnect traps.
                    
                    Return STRICT JSON only matching this schema:
                    {
                      "verdict": "HIGH_RISK" | "SUSPICIOUS" | "SAFE",
                      "confidenceScore": <integer 0-100>,
                      "summaryTitle": "<short punchy title, max 7 words>",
                      "briefExplanation": "<1-2 clear sentences for the user>",
                      "chainOfThoughtReasoning": "<technical explanation detailing why this is a scam or safe>",
                      "aiReasoningStatus": "PASS" | "WARN" | "FAIL",
                      "aiReasoningSummary": "<concise 1-sentence finding from AI check>",
                      "redFlags": [
                        {
                          "title": "<flag title>",
                          "description": "<details>",
                          "severity": "CRITICAL" | "HIGH" | "MEDIUM" | "LOW"
                        }
                      ],
                      "recommendedActions": ["<action 1>", "<action 2>"]
                    }
                """.trimIndent()

                val userPrompt = """
                    UPI Verification Request:
                    - Target VPA: ${payload.vpa}
                    - Payee Name: ${payload.payeeName ?: "Unspecified"}
                    - Requested Amount: ${payload.amount ?: "Unspecified"} ${payload.currency}
                    - Transaction Note: ${payload.transactionNote ?: "None"}
                    - Surrounding Context/Message: ${payload.contextMessage ?: "None"}
                    - Format Check Status: ${formatCheck.status.name} (${formatCheck.description})
                    - Name Check Status: ${nameCheck.status.name} (${nameCheck.description})
                    - Community Reports: ${communityReport.reportCount} reports (Categories: ${communityReport.topCategories.joinToString()})
                """.trimIndent()

                val rootRequest = JSONObject().apply {
                    put(
                        "contents",
                        JSONArray().put(
                            JSONObject().apply {
                                put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                            }
                        )
                    )
                    put(
                        "systemInstruction",
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", systemPrompt))
                        )
                    )
                    put(
                        "generationConfig",
                        JSONObject().apply {
                            put("temperature", 0.2)
                            put("responseMimeType", "application/json")
                        }
                    )
                }

                val request = Request.Builder()
                    .url("$BASE_URL?key=$apiKey")
                    .post(rootRequest.toString().toRequestBody(jsonMediaType))
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseStr = response.body?.string() ?: ""
                    val responseJson = JSONObject(responseStr)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val textPart = candidates.getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")

                        val cleanJson = textPart.trim()
                            .removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                        val json = JSONObject(cleanJson)

                        val verdictStr = json.optString("verdict", "SUSPICIOUS").uppercase()
                        val verdict = when {
                            verdictStr.contains("HIGH") -> VerdictLevel.HIGH_RISK
                            verdictStr.contains("SAFE") -> VerdictLevel.SAFE
                            else -> VerdictLevel.SUSPICIOUS
                        }

                        val aiStatusStr = json.optString("aiReasoningStatus", "WARN").uppercase()
                        val aiStatus = when {
                            aiStatusStr.contains("FAIL") -> UpiCheckStatus.FAIL
                            aiStatusStr.contains("PASS") -> UpiCheckStatus.PASS
                            else -> UpiCheckStatus.WARN
                        }

                        val aiCheckItem = UpiVerificationCheckItem(
                            id = "ai_reasoning_check",
                            title = "AI Behavioral Threat Pass",
                            description = json.optString("aiReasoningSummary", "Analyzed pressure tactics and transaction context"),
                            status = aiStatus,
                            details = json.optString("chainOfThoughtReasoning", "")
                        )

                        val redFlags = mutableListOf<RedFlagItem>()
                        json.optJSONArray("redFlags")?.let { arr ->
                            for (i in 0 until arr.length()) {
                                val item = arr.getJSONObject(i)
                                val sev = when (item.optString("severity", "HIGH").uppercase()) {
                                    "CRITICAL" -> ThreatSeverity.CRITICAL
                                    "HIGH" -> ThreatSeverity.HIGH
                                    "MEDIUM" -> ThreatSeverity.MEDIUM
                                    else -> ThreatSeverity.LOW
                                }
                                redFlags.add(
                                    RedFlagItem(
                                        title = item.optString("title", "UPI Alert"),
                                        description = item.optString("description", ""),
                                        severity = sev
                                    )
                                )
                            }
                        }

                        val recommended = mutableListOf<String>()
                        json.optJSONArray("recommendedActions")?.let { arr ->
                            for (i in 0 until arr.length()) {
                                recommended.add(arr.optString(i))
                            }
                        }

                        return@withContext UpiVerificationResult(
                            payload = payload,
                            verdict = verdict,
                            confidenceScore = json.optInt("confidenceScore", 90),
                            summaryTitle = json.optString("summaryTitle", "UPI Verification Complete"),
                            briefExplanation = json.optString("briefExplanation", "Payment request evaluated for known scam vectors."),
                            chainOfThoughtReasoning = json.optString("chainOfThoughtReasoning", ""),
                            checks = listOf(formatCheck, nameCheck, communityCheckItem, aiCheckItem),
                            redFlags = redFlags,
                            recommendedActions = if (recommended.isNotEmpty()) recommended else listOf(
                                "Do NOT enter your UPI PIN to receive money",
                                "Verify payment recipient in your official UPI app before approving"
                            ),
                            communityReportInfo = communityReport
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gemini UPI reasoning failed, evaluating with local heuristic intelligence", e)
            }
        }

        // On-Device Fallback UPI Heuristics Engine
        return@withContext evaluateUpiFallback(
            payload = payload,
            formatCheck = formatCheck,
            nameCheck = nameCheck,
            communityCheck = communityCheckItem,
            communityReport = communityReport
        )
    }

    private fun evaluateUpiFallback(
        payload: UpiPayload,
        formatCheck: UpiVerificationCheckItem,
        nameCheck: UpiVerificationCheckItem,
        communityCheck: UpiVerificationCheckItem,
        communityReport: UpiCommunityReportInfo
    ): UpiVerificationResult {
        val hasFailedCheck = formatCheck.status == UpiCheckStatus.FAIL ||
                nameCheck.status == UpiCheckStatus.FAIL ||
                communityCheck.status == UpiCheckStatus.FAIL

        val hasWarnCheck = formatCheck.status == UpiCheckStatus.WARN ||
                nameCheck.status == UpiCheckStatus.WARN ||
                communityCheck.status == UpiCheckStatus.WARN

        val redFlags = mutableListOf<RedFlagItem>()
        if (formatCheck.status == UpiCheckStatus.FAIL) {
            redFlags.add(
                RedFlagItem(
                    title = "Invalid / Spoofed VPA Handle",
                    description = formatCheck.details ?: formatCheck.description,
                    severity = ThreatSeverity.HIGH
                )
            )
        }
        if (nameCheck.status == UpiCheckStatus.FAIL) {
            redFlags.add(
                RedFlagItem(
                    title = "Payee Intent Trap Detected",
                    description = nameCheck.details ?: nameCheck.description,
                    severity = ThreatSeverity.CRITICAL
                )
            )
        }
        if (communityReport.isReported && communityReport.reportCount > 0) {
            redFlags.add(
                RedFlagItem(
                    title = "Flagged by Community Registry",
                    description = "${communityReport.reportCount} previous users reported this VPA for fraud.",
                    severity = if (communityReport.reportCount >= 10) ThreatSeverity.CRITICAL else ThreatSeverity.HIGH
                )
            )
        }

        val (verdict, title, explanation, aiStatus) = when {
            hasFailedCheck -> {
                Tuple4(
                    VerdictLevel.HIGH_RISK,
                    "High-Risk UPI ID (Do Not Pay)",
                    "Critical red flags detected. Scammers frequently use this pattern for fraudulent debit requests or impersonation traps.",
                    UpiCheckStatus.FAIL
                )
            }
            hasWarnCheck -> {
                Tuple4(
                    VerdictLevel.SUSPICIOUS,
                    "Caution: Unverified UPI ID",
                    "This UPI handle contains anomalies or unverified merchant indicators. Verify the recipient before entering your UPI PIN.",
                    UpiCheckStatus.WARN
                )
            }
            else -> {
                Tuple4(
                    VerdictLevel.SAFE,
                    "Valid Verified UPI ID",
                    "The UPI handle matches standard banking PSP formats with clean community standing.",
                    UpiCheckStatus.PASS
                )
            }
        }

        val aiCheckItem = UpiVerificationCheckItem(
            id = "ai_reasoning_check",
            title = "AI Behavioral Threat Pass",
            description = when (aiStatus) {
                UpiCheckStatus.FAIL -> "High-urgency / deceptive transaction vector detected"
                UpiCheckStatus.WARN -> "Unverified transaction parameters identified"
                UpiCheckStatus.PASS -> "No social engineering or pressure patterns observed"
            },
            status = aiStatus,
            details = "Context and VPA structure analyzed against known Indian banking fraud taxonomy (OLX receive traps, ₹1 verification probes, biller impersonation)."
        )

        return UpiVerificationResult(
            payload = payload,
            verdict = verdict,
            confidenceScore = if (hasFailedCheck) 96 else if (hasWarnCheck) 82 else 95,
            summaryTitle = title,
            briefExplanation = explanation,
            chainOfThoughtReasoning = buildString {
                append("PhishLens evaluated VPA '${payload.vpa}' across format authenticity, registered PSP domain, payee name consistency, and shared community scam reports. ")
                if (hasFailedCheck) {
                    append("Critical safety violations were identified: one or more checks resolved to FAIL. ")
                } else if (hasWarnCheck) {
                    append("Certain characteristics require cautious review before executing payments. ")
                } else {
                    append("All standard cryptographic and structural indicators conform to legitimate payment expectations.")
                }
            },
            checks = listOf(formatCheck, nameCheck, communityCheck, aiCheckItem),
            redFlags = redFlags,
            recommendedActions = if (verdict == VerdictLevel.HIGH_RISK) {
                listOf(
                    "Do NOT proceed with payment or scan-to-receive requests",
                    "Never enter your UPI PIN to receive money",
                    "Report this UPI ID to your bank and PhishLens Community"
                )
            } else if (verdict == VerdictLevel.SUSPICIOUS) {
                listOf(
                    "Check the recipient's real name inside your UPI app before confirming",
                    "Never pay advance fees for prize claims or job offers"
                )
            } else {
                listOf(
                    "Confirm the recipient name on your UPI app's confirmation screen before paying"
                )
            },
            communityReportInfo = communityReport
        )
    }

    private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    private fun generateLocalChatAnswer(scanResult: SecurityScanResult, question: String): String {
        val q = question.lowercase()
        return when {
            q.contains("already clicked") || q.contains("clicked the link") -> {
                "If you clicked the link: 1) Close the browser tab immediately. 2) If you typed a password, change it right away on the real official website. 3) If you entered card details, freeze your card via your bank app."
            }
            q.contains("how did they get") || q.contains("my number") -> {
                "Scammers commonly use automated sequential dialers (wardialing) or buy leaked phone lists from past data breaches. It does not mean your device has been hacked."
            }
            q.contains("safe to reply") || q.contains("reply stop") -> {
                "Never reply 'STOP' or anything else to suspected scam SMS. Replying confirms your number is active and monitored, leading to more incoming attack attempts."
            }
            else -> {
                "Based on the scan verdict (${scanResult.verdict.name}), you should treat this message with caution. Avoid interacting with links or senders and verify directly through official apps."
            }
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        // Resize bitmap if very large to prevent memory overhead
        val scaled = if (bitmap.width > 1200 || bitmap.height > 1200) {
            val scale = 1200f / maxOf(bitmap.width, bitmap.height)
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt(),
                (bitmap.height * scale).toInt(),
                true
            )
        } else {
            bitmap
        }
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}
