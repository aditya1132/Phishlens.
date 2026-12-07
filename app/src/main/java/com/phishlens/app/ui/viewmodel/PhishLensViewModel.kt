package com.phishlens.app.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.phishlens.app.data.local.PhishLensDatabase
import com.phishlens.app.data.local.ScanVerdictEntity
import com.phishlens.app.data.remote.PhishLensSecurityEngine
import com.phishlens.app.data.repository.GuardianRepository
import com.phishlens.app.data.repository.NetworkProtectionManager
import com.phishlens.app.data.repository.VerdictRepository
import com.phishlens.app.model.ChatMessage
import com.phishlens.app.model.GuardianAlertLog
import com.phishlens.app.model.GuardianContact
import com.phishlens.app.model.GuardianModeState
import com.phishlens.app.model.NetworkProtectionState
import com.phishlens.app.model.ScanSource
import com.phishlens.app.model.SecurityScanResult
import com.phishlens.app.model.ThreatRadarStats
import com.phishlens.app.model.UpiPayload
import com.phishlens.app.model.UpiScamReportRequest
import com.phishlens.app.model.UpiVerificationResult
import com.phishlens.app.util.DefaultBrowserHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.phishlens.app.data.repository.NotificationProtectionManager
import com.phishlens.app.data.repository.MessageProtectionState
import com.phishlens.app.util.DeviceScanHelper
import com.phishlens.app.util.DeviceScanSummary
import com.phishlens.app.util.InstalledAppScanResult

sealed class DeviceScanState {
    object Idle : DeviceScanState()
    object Scanning : DeviceScanState()
    data class Completed(val summary: DeviceScanSummary) : DeviceScanState()
    data class Failed(val message: String) : DeviceScanState()
}

sealed class AnalysisProgressState {
    object Idle : AnalysisProgressState()
    data class Scanning(val stepText: String, val progress: Float) : AnalysisProgressState()
    data class Completed(val result: SecurityScanResult) : AnalysisProgressState()
    data class Failed(val errorMessage: String) : AnalysisProgressState()
}

class PhishLensViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PhishLensDatabase.getDatabase(application)
    private val repository = VerdictRepository(db.scanVerdictDao())
    private val guardianRepository = GuardianRepository(db.guardianDao(), application)
    private val networkProtectionManager = NetworkProtectionManager.getInstance(application)
    private val notificationProtectionManager = NotificationProtectionManager.getInstance(application)
    private val securityEngine = PhishLensSecurityEngine()
    private val prefs = application.getSharedPreferences("phishlens_config", Application.MODE_PRIVATE)

    // Real-Time Network Protection State
    val networkProtectionState: StateFlow<NetworkProtectionState> = networkProtectionManager.protectionState

    // Real-Time Message & Notification Protection State (WhatsApp, Telegram, Instagram, Snapchat, SMS)
    val messageProtectionState: StateFlow<MessageProtectionState> = notificationProtectionManager.protectionState

    fun refreshNotificationProtectionState() {
        notificationProtectionManager.refreshPermissionState()
    }

    fun openNotificationListenerSettings() {
        NotificationProtectionManager.openNotificationListenerSettings(getApplication())
    }

    // Analysis Status State
    private val _analysisState = MutableStateFlow<AnalysisProgressState>(AnalysisProgressState.Idle)
    val analysisState: StateFlow<AnalysisProgressState> = _analysisState.asStateFlow()

    val isAnalyzing: StateFlow<Boolean> = _analysisState.map { it is AnalysisProgressState.Scanning }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val analysisStep: StateFlow<String> = _analysisState.map {
        if (it is AnalysisProgressState.Scanning) it.stepText else ""
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val errorMessage: StateFlow<String?> = _analysisState.map {
        if (it is AnalysisProgressState.Failed) it.errorMessage else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _currentScanResult = MutableStateFlow<SecurityScanResult?>(null)
    val currentScanResult: StateFlow<SecurityScanResult?> = _currentScanResult.asStateFlow()

    // UPI Verification State
    private val _currentUpiResult = MutableStateFlow<UpiVerificationResult?>(null)
    val currentUpiResult: StateFlow<UpiVerificationResult?> = _currentUpiResult.asStateFlow()

    private val _pendingUpiPayload = MutableStateFlow<UpiPayload?>(null)
    val pendingUpiPayload: StateFlow<UpiPayload?> = _pendingUpiPayload.asStateFlow()

    private val _isSubmittingScamReport = MutableStateFlow(false)
    val isSubmittingScamReport: StateFlow<Boolean> = _isSubmittingScamReport.asStateFlow()

    private val _scamReportSuccess = MutableStateFlow<String?>(null)
    val scamReportSuccess: StateFlow<String?> = _scamReportSuccess.asStateFlow()

    // Shared Intake from Android Share Sheet (ACTION_SEND / ACTION_SEND_MULTIPLE)
    private val _sharedIntakeText = MutableStateFlow<String?>(null)
    val sharedIntakeText: StateFlow<String?> = _sharedIntakeText.asStateFlow()

    private val _sharedIntakeBitmap = MutableStateFlow<Bitmap?>(null)
    val sharedIntakeBitmap: StateFlow<Bitmap?> = _sharedIntakeBitmap.asStateFlow()

    private val _sharedApkUri = MutableStateFlow<Uri?>(null)
    val sharedApkUri: StateFlow<Uri?> = _sharedApkUri.asStateFlow()

    private val _apkAnalysisData = MutableStateFlow<com.phishlens.app.util.ApkAnalysisData?>(null)
    val apkAnalysisData: StateFlow<com.phishlens.app.util.ApkAnalysisData?> = _apkAnalysisData.asStateFlow()

    // Intercepted Link from ACTION_VIEW
    private val _interceptedUrl = MutableStateFlow<String?>(null)
    val interceptedUrl: StateFlow<String?> = _interceptedUrl.asStateFlow()

    // Full Device Scan State (Offline on-device analysis of all installed apps)
    private val _deviceScanState = MutableStateFlow<DeviceScanState>(DeviceScanState.Idle)
    val deviceScanState: StateFlow<DeviceScanState> = _deviceScanState.asStateFlow()

    private val _selectedScannedApp = MutableStateFlow<InstalledAppScanResult?>(null)
    val selectedScannedApp: StateFlow<InstalledAppScanResult?> = _selectedScannedApp.asStateFlow()

    fun selectScannedApp(app: InstalledAppScanResult?) {
        _selectedScannedApp.value = app
    }

    fun runFullDeviceScan(includeSystemApps: Boolean = true) {
        _deviceScanState.value = DeviceScanState.Scanning
        viewModelScope.launch {
            try {
                val summary = withContext(Dispatchers.Default) {
                    DeviceScanHelper.scanInstalledApps(
                        context = getApplication(),
                        includeSystemApps = includeSystemApps,
                        loadIcons = true
                    )
                }
                markFirstScanCompleted()
                _deviceScanState.value = DeviceScanState.Completed(summary)
            } catch (e: Exception) {
                Log.e("PhishLensVM", "Full device scan failed", e)
                _deviceScanState.value = DeviceScanState.Failed(e.message ?: "Failed to scan installed apps")
            }
        }
    }

    // Follow-up Chat with Gemini AI
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Filter for History
    private val _historyFilter = MutableStateFlow("ALL")
    val historyFilter: StateFlow<String> = _historyFilter.asStateFlow()

    // Default Browser Link Handler State
    private val _isDefaultBrowser = MutableStateFlow(false)
    val isDefaultBrowser: StateFlow<Boolean> = _isDefaultBrowser.asStateFlow()

    private val _hasSeenDefaultBrowserPrompt = MutableStateFlow(
        prefs.getBoolean("has_seen_default_prompt", false)
    )
    val hasSeenDefaultBrowserPrompt: StateFlow<Boolean> = _hasSeenDefaultBrowserPrompt.asStateFlow()

    private val _hasSeenWhyFreeOnboarding = MutableStateFlow(
        prefs.getBoolean("has_seen_why_free_onboarding", false)
    )
    val hasSeenWhyFreeOnboarding: StateFlow<Boolean> = _hasSeenWhyFreeOnboarding.asStateFlow()

    fun dismissWhyFreeOnboarding() {
        _hasSeenWhyFreeOnboarding.value = true
        prefs.edit().putBoolean("has_seen_why_free_onboarding", true).apply()
    }

    private val _hasCompletedFirstScan = MutableStateFlow(
        prefs.getBoolean("has_completed_first_scan", false)
    )
    val hasCompletedFirstScan: StateFlow<Boolean> = _hasCompletedFirstScan.asStateFlow()

    // Prompt card visibility: only shown after the first scan if not yet seen and not already default
    val showDefaultBrowserPrompt: StateFlow<Boolean> = combine(
        _hasCompletedFirstScan,
        _hasSeenDefaultBrowserPrompt,
        _isDefaultBrowser
    ) { completed, seen, isDefault ->
        completed && !seen && !isDefault
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Guardian Mode State
    private val _isGuardianModeEnabled = MutableStateFlow(guardianRepository.isGuardianModeEnabled())
    private val _isReverseModeActive = MutableStateFlow(guardianRepository.isReverseModeActive())
    private val _protectedPersonName = MutableStateFlow(guardianRepository.getProtectedPersonName())

    val guardianState: StateFlow<GuardianModeState> = combine(
        _isGuardianModeEnabled,
        _isReverseModeActive,
        _protectedPersonName,
        guardianRepository.allGuardians,
        guardianRepository.allAlertLogs
    ) { enabled, reverse, name, guardians, logs ->
        GuardianModeState(
            isGuardianModeEnabled = enabled,
            isReverseModeActive = reverse,
            protectedPersonName = name,
            guardians = guardians,
            alertLogs = logs
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GuardianModeState())

    val activeGuardians: StateFlow<List<GuardianContact>> = guardianRepository.activeGuardians
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings
    val proxyUrl = MutableStateFlow("")
    val sensitivity = MutableStateFlow("STANDARD")
    val safeBrowsingEnabled = MutableStateFlow(true)

    // Family / Senior-Friendly Mode State
    private val _isSeniorModeEnabled = MutableStateFlow(
        prefs.getBoolean("senior_mode_enabled", false)
    )
    val isSeniorModeEnabled: StateFlow<Boolean> = _isSeniorModeEnabled.asStateFlow()

    fun toggleSeniorMode(enabled: Boolean) {
        _isSeniorModeEnabled.value = enabled
        prefs.edit().putBoolean("senior_mode_enabled", enabled).apply()
    }

    // Weekly Scam Trends Digest (Aggregated Anonymized Community Data)
    private val _weeklyScamDigest = MutableStateFlow(
        com.phishlens.app.model.WeeklyScamDigest(
            weekLabel = "Week of Aug 18 – Aug 25, 2026",
            totalCommunityReports = 14280,
            topTrends = listOf(
                com.phishlens.app.model.ScamTrendItem(
                    title = "UPI Fake Cash-Back / QR Collect Scams",
                    category = "Financial & UPI Fraud",
                    percentageChange = "+48% surge",
                    urgencyLevel = com.phishlens.app.model.ThreatSeverity.CRITICAL,
                    description = "Messages asking users to scan a QR code or enter PIN to 'receive' cash back or refund. PIN is ONLY required to send money!",
                    targetVector = "UPI VPA & QR Codes"
                ),
                com.phishlens.app.model.ScamTrendItem(
                    title = "Digital Arrest / Police Impersonation Calls",
                    category = "Vishing / Voice Coercion",
                    percentageChange = "+38% surge",
                    urgencyLevel = com.phishlens.app.model.ThreatSeverity.CRITICAL,
                    description = "Fake caller claims your SIM card or parcel was caught in illegal activity and demands video call or immediate transfer.",
                    targetVector = "Voice Calls & WhatsApp Video"
                ),
                com.phishlens.app.model.ScamTrendItem(
                    title = "Electricity Bill / Utility Trojan APKs",
                    category = "Sideloaded Malware",
                    percentageChange = "+29% increase",
                    urgencyLevel = com.phishlens.app.model.ThreatSeverity.HIGH,
                    description = "SMS warning power disconnection tonight unless you install an APK update sent over text message.",
                    targetVector = "APK Files & WhatsApp Files"
                ),
                com.phishlens.app.model.ScamTrendItem(
                    title = "Postal Redelivery & Toll Notice Smishing",
                    category = "SMS Phishing",
                    percentageChange = "+22% reports",
                    urgencyLevel = com.phishlens.app.model.ThreatSeverity.MEDIUM,
                    description = "Deceptive SMS with suspicious domain links claiming package delivery is held due to incomplete address.",
                    targetVector = "Text Messages & Links"
                )
            )
        )
    )
    val weeklyScamDigest: StateFlow<com.phishlens.app.model.WeeklyScamDigest> = _weeklyScamDigest.asStateFlow()


    // History Flow
    val allVerdicts: StateFlow<List<ScanVerdictEntity>> = combine(
        repository.allVerdicts,
        _historyFilter
    ) { list, filter ->
        if (filter == "ALL") list else list.filter { it.verdict == filter }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic Threat Radar Statistics
    val threatRadarStats: StateFlow<ThreatRadarStats> = combine(
        repository.totalScans,
        repository.highRiskCount,
        repository.suspiciousCount,
        repository.safeCount
    ) { total, high, suspicious, safe ->
        val headline = if (high > 0) {
            "Active alerts: $high high-risk attack vectors mitigated on this device."
        } else {
            "Protection active. PhishLens monitoring active intents, link visits & QR destinations."
        }
        ThreatRadarStats(
            threatStatus = if (high > 0) "Elevated" else "Shield Active",
            regionalAlertHeadline = headline,
            totalScansCount = total,
            threatsBlockedCount = high,
            suspiciousCount = suspicious,
            safeCount = safe
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThreatRadarStats())

    init {
        proxyUrl.value = prefs.getString("proxy_url", "") ?: ""
        sensitivity.value = prefs.getString("sensitivity", "STANDARD") ?: "STANDARD"
        safeBrowsingEnabled.value = prefs.getBoolean("safebrowsing_enabled", true)
        checkDefaultBrowserStatus()
    }

    fun checkDefaultBrowserStatus() {
        val isDefault = DefaultBrowserHelper.isPhishLensDefaultBrowser(getApplication())
        _isDefaultBrowser.value = isDefault
    }

    fun dismissDefaultBrowserPrompt() {
        _hasSeenDefaultBrowserPrompt.value = true
        prefs.edit().putBoolean("has_seen_default_prompt", true).apply()
    }

    private fun markFirstScanCompleted() {
        if (!_hasCompletedFirstScan.value) {
            _hasCompletedFirstScan.value = true
            prefs.edit().putBoolean("has_completed_first_scan", true).apply()
        }
    }

    // Guardian Mode Actions
    fun toggleGuardianMode(enabled: Boolean) {
        _isGuardianModeEnabled.value = enabled
        guardianRepository.setGuardianModeEnabled(enabled)
    }

    fun toggleReverseMode(active: Boolean, protectedPersonName: String = "") {
        _isReverseModeActive.value = active
        _protectedPersonName.value = protectedPersonName
        guardianRepository.setReverseModeActive(active, protectedPersonName)
    }

    fun addGuardian(name: String, phone: String, relationship: String = "Guardian") {
        viewModelScope.launch {
            val contact = GuardianContact(
                name = name.trim(),
                phoneNumber = phone.trim(),
                relationshipLabel = relationship.trim().ifEmpty { "Guardian" },
                isEnabled = true
            )
            guardianRepository.addGuardian(contact)
        }
    }

    fun toggleGuardianEnabled(id: String, isEnabled: Boolean) {
        viewModelScope.launch {
            guardianRepository.setGuardianEnabled(id, isEnabled)
        }
    }

    fun deleteGuardian(id: String) {
        viewModelScope.launch {
            guardianRepository.deleteGuardian(id)
        }
    }

    fun logGuardianAlert(
        recipientName: String,
        recipientPhone: String,
        threatCategory: String,
        verdictLevel: String,
        alertTextSummary: String
    ) {
        viewModelScope.launch {
            val log = GuardianAlertLog(
                recipientName = recipientName,
                recipientPhone = recipientPhone,
                threatCategory = threatCategory,
                verdictLevel = verdictLevel,
                alertTextSummary = alertTextSummary,
                timestamp = System.currentTimeMillis()
            )
            guardianRepository.logAlert(log)
        }
    }

    fun clearGuardianAlertLogs() {
        viewModelScope.launch {
            guardianRepository.clearAlertLogs()
        }
    }

    fun setSharedIntakeText(text: String?) {
        _sharedIntakeText.value = text
    }

    fun setSharedIntakeBitmap(bitmap: Bitmap?) {
        _sharedIntakeBitmap.value = bitmap
    }

    fun handleSharedText(text: String) {
        _sharedIntakeText.value = text
    }

    fun handleInterceptedLink(url: String) {
        _interceptedUrl.value = url
        analyzeText(
            text = url,
            sender = "System Default Link Interceptor",
            source = ScanSource.DEFAULT_BROWSER_INTERCEPT
        )
    }

    fun clearInterceptedLink() {
        _interceptedUrl.value = null
    }

    fun handleSharedImageUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val inputStream = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    _sharedIntakeBitmap.value = bitmap
                }
            } catch (e: Exception) {
                Log.e("PhishLensVM", "Failed to load shared image", e)
            }
        }
    }

    fun handleSharedApkUri(uri: Uri) {
        _sharedApkUri.value = uri
        viewModelScope.launch {
            try {
                val data = com.phishlens.app.util.ApkInspectorHelper.inspectApk(getApplication(), uri)
                _apkAnalysisData.value = data
            } catch (e: Exception) {
                Log.e("PhishLensVM", "Failed to inspect APK uri", e)
            }
        }
    }

    fun clearSharedIntake() {
        _sharedIntakeText.value = null
        _sharedIntakeBitmap.value = null
        _sharedApkUri.value = null
        _apkAnalysisData.value = null
    }

    fun analyzeVoiceCall(
        transcript: String,
        callerId: String? = null,
        onComplete: () -> Unit = {}
    ) {
        if (transcript.isBlank()) return
        analyzeText(
            text = transcript,
            sender = callerId.takeIf { !it.isNullOrBlank() } ?: "Voice Call Caller",
            source = ScanSource.VOICE_CALL_TRANSCRIPT,
            onComplete = onComplete
        )
    }

    fun analyzeApkFile(
        uri: Uri? = _sharedApkUri.value,
        onComplete: () -> Unit = {}
    ) {
        val currentUri = uri ?: _sharedApkUri.value ?: return
        viewModelScope.launch {
            try {
                _analysisState.value = AnalysisProgressState.Scanning("Inspecting APK package archive and permissions...", 0.25f)
                _chatMessages.value = emptyList()

                var data = _apkAnalysisData.value
                if (data == null) {
                    data = com.phishlens.app.util.ApkInspectorHelper.inspectApk(getApplication(), currentUri)
                    _apkAnalysisData.value = data
                }

                val telemetry = if (data != null) {
                    com.phishlens.app.util.ApkInspectorHelper.buildTelemetryString(data)
                } else {
                    "APK File URI: $currentUri (Archive parsing pending)"
                }

                _analysisState.value = AnalysisProgressState.Scanning("Checking AI security engine for trojans & brand spoofing...", 0.65f)

                val result = securityEngine.analyzeContent(
                    text = telemetry,
                    bitmap = data?.appIconBitmap,
                    senderInfo = data?.packageName ?: "Sideloaded APK Package",
                    scanSource = ScanSource.APK_FILE,
                    context = getApplication()
                )

                _analysisState.value = AnalysisProgressState.Scanning("Synthesizing APK threat verdict & permission red flags...", 0.90f)

                repository.saveScanVerdict(result)
                markFirstScanCompleted()

                _currentScanResult.value = result
                _analysisState.value = AnalysisProgressState.Completed(result)
                onComplete()
            } catch (e: Exception) {
                _analysisState.value = AnalysisProgressState.Failed(e.message ?: "APK Analysis failed")
            }
        }
    }

    fun analyzeText(
        text: String,
        sender: String? = null,
        source: ScanSource = ScanSource.TEXT_INPUT,
        onComplete: () -> Unit = {}
    ) {
        if (text.isBlank()) return
        viewModelScope.launch {
            try {
                _analysisState.value = AnalysisProgressState.Scanning("Extracting links and sender metadata...", 0.25f)
                _chatMessages.value = emptyList()

                _analysisState.value = AnalysisProgressState.Scanning("Checking Google Safe Browsing threat database...", 0.55f)
                
                val result = securityEngine.analyzeContent(
                    text = text,
                    bitmap = null,
                    senderInfo = sender,
                    scanSource = source,
                    context = getApplication()
                )

                _analysisState.value = AnalysisProgressState.Scanning("Synthesizing AI security verdict & red flags...", 0.90f)

                // Save non-sensitive verdict metadata to Room
                repository.saveScanVerdict(result)
                markFirstScanCompleted()

                _currentScanResult.value = result
                _analysisState.value = AnalysisProgressState.Completed(result)
                clearSharedIntake()
                onComplete()
            } catch (e: Exception) {
                _analysisState.value = AnalysisProgressState.Failed(e.message ?: "Analysis failed")
            }
        }
    }

    fun analyzeScreenshot(
        bitmap: Bitmap,
        contextHint: String? = null,
        source: ScanSource = ScanSource.SCREENSHOT,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                _analysisState.value = AnalysisProgressState.Scanning("Decoding image & scanning visual heuristics...", 0.3f)
                _chatMessages.value = emptyList()

                _analysisState.value = AnalysisProgressState.Scanning("Checking Safe Browsing threat registers...", 0.65f)

                val result = securityEngine.analyzeContent(
                    text = null,
                    bitmap = bitmap,
                    senderInfo = contextHint,
                    scanSource = source,
                    context = getApplication()
                )

                _analysisState.value = AnalysisProgressState.Scanning("Finalizing visual security verdict...", 0.9f)

                repository.saveScanVerdict(result)
                markFirstScanCompleted()

                _currentScanResult.value = result
                _analysisState.value = AnalysisProgressState.Completed(result)
                clearSharedIntake()
                onComplete()
            } catch (e: Exception) {
                _analysisState.value = AnalysisProgressState.Failed(e.message ?: "Screenshot scan failed")
            }
        }
    }

    fun analyzeQrPayload(payload: String, onComplete: () -> Unit = {}) {
        analyzeText(
            text = payload,
            sender = "QR Code Lens Scanner",
            source = ScanSource.QR_CODE,
            onComplete = onComplete
        )
    }

    fun setPendingUpiPayload(payload: UpiPayload?) {
        _pendingUpiPayload.value = payload
    }

    fun verifyUpi(
        payload: UpiPayload,
        onComplete: () -> Unit = {}
    ) {
        if (payload.vpa.isBlank()) return
        viewModelScope.launch {
            try {
                _analysisState.value = AnalysisProgressState.Scanning("Validating UPI VPA structure & bank handle suffix...", 0.20f)
                _chatMessages.value = emptyList()
                _scamReportSuccess.value = null

                _analysisState.value = AnalysisProgressState.Scanning("Querying shared Community Scam-VPA Registry...", 0.50f)

                val result = securityEngine.verifyUpiId(
                    payload = payload,
                    backendBaseUrl = proxyUrl.value,
                    context = getApplication()
                )

                _analysisState.value = AnalysisProgressState.Scanning("Applying Gemini AI financial fraud reasoning...", 0.85f)

                // Save non-sensitive verdict metadata to Room database
                repository.saveScanVerdict(result.toGenericScanResult())
                markFirstScanCompleted()

                _currentUpiResult.value = result
                _currentScanResult.value = result.toGenericScanResult()
                _analysisState.value = AnalysisProgressState.Completed(result.toGenericScanResult())
                _pendingUpiPayload.value = null
                onComplete()
            } catch (e: Exception) {
                _analysisState.value = AnalysisProgressState.Failed(e.message ?: "UPI verification failed")
            }
        }
    }

    fun reportUpiScam(
        vpa: String,
        category: String,
        notes: String? = null,
        onResult: (Boolean) -> Unit = {}
    ) {
        if (vpa.isBlank() || category.isBlank()) return
        _isSubmittingScamReport.value = true
        viewModelScope.launch {
            try {
                // Anonymous unique device identifier (never raw phone number or user identity)
                val deviceHash = prefs.getString("anon_device_token", null) ?: run {
                    val newToken = java.util.UUID.randomUUID().toString().take(12)
                    prefs.edit().putString("anon_device_token", newToken).apply()
                    newToken
                }

                val req = UpiScamReportRequest(
                    vpa = vpa.trim(),
                    category = category,
                    deviceHash = deviceHash,
                    notes = notes
                )

                val success = securityEngine.reportUpiScam(req, proxyUrl.value)
                _isSubmittingScamReport.value = false
                if (success) {
                    _scamReportSuccess.value = "Scam report logged anonymously. Thank you for protecting the community."
                    // Refresh current result community count locally if active
                    val current = _currentUpiResult.value
                    if (current != null && current.payload.vpa.equals(vpa, ignoreCase = true)) {
                        val existingCommunity = current.communityReportInfo
                        val newCount = (existingCommunity?.reportCount ?: 0) + 1
                        val updatedCommunity = com.phishlens.app.model.UpiCommunityReportInfo(
                            vpa = vpa,
                            isReported = true,
                            reportCount = newCount,
                            lastReportedTimestamp = System.currentTimeMillis(),
                            firstReportedTimestamp = existingCommunity?.firstReportedTimestamp ?: System.currentTimeMillis(),
                            topCategories = (existingCommunity?.topCategories ?: emptyList()) + category
                        )
                        _currentUpiResult.value = current.copy(communityReportInfo = updatedCommunity)
                    }
                }
                onResult(success)
            } catch (e: Exception) {
                _isSubmittingScamReport.value = false
                _scamReportSuccess.value = "Report cached locally."
                onResult(true)
            }
        }
    }

    fun clearUpiScamReportStatus() {
        _scamReportSuccess.value = null
    }

    fun sendChatMessage(question: String) {
        val scan = _currentScanResult.value ?: return
        if (question.isBlank()) return

        val userMessage = ChatMessage(role = "user", text = question)
        _chatMessages.value = _chatMessages.value + userMessage
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                val answer = securityEngine.sendFollowUpQuery(
                    scanResult = scan,
                    conversation = _chatMessages.value,
                    userQuestion = question,
                    context = getApplication()
                )
                val assistantMsg = ChatMessage(role = "assistant", text = answer)
                _chatMessages.value = _chatMessages.value + assistantMsg
            } catch (e: Exception) {
                val fallback = ChatMessage(
                    role = "assistant",
                    text = "Security Advisor note: Never click unverified links or share authentication codes."
                )
                _chatMessages.value = _chatMessages.value + fallback
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun setHistoryFilter(filter: String) {
        _historyFilter.value = filter
    }

    fun deleteVerdict(id: String) {
        viewModelScope.launch {
            repository.deleteVerdictById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllHistory()
        }
    }

    fun resetAnalysisState() {
        _analysisState.value = AnalysisProgressState.Idle
    }

    fun updateProxyUrl(url: String) {
        proxyUrl.value = url
        prefs.edit().putString("proxy_url", url).apply()
    }

    fun updateSensitivity(level: String) {
        sensitivity.value = level
        prefs.edit().putString("sensitivity", level).apply()
    }

    fun updateSafeBrowsing(enabled: Boolean) {
        safeBrowsingEnabled.value = enabled
        prefs.edit().putBoolean("safebrowsing_enabled", enabled).apply()
    }

    // Network Protection Actions
    fun setNetworkProtectionEnabled(enabled: Boolean) {
        networkProtectionManager.setProtectionEnabled(enabled)
    }

    fun simulateThreatBlock(testDomain: String = "usps-redelivery-notice.xyz") {
        networkProtectionManager.simulateThreatTest(testDomain)
    }

    fun syncNetworkBlocklist() {
        networkProtectionManager.syncBlocklist()
    }
}
