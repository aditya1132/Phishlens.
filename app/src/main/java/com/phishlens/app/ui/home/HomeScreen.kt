package com.phishlens.app.ui.home

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.data.local.ScanVerdictEntity
import com.phishlens.app.model.ScamTrendItem
import com.phishlens.app.model.WeeklyScamDigest
import com.phishlens.app.ui.components.DefaultBrowserInstructionDialog
import com.phishlens.app.ui.components.DefaultBrowserPromptCard
import com.phishlens.app.ui.components.IntakeOptionCard
import com.phishlens.app.ui.components.PhishLensHeader
import com.phishlens.app.ui.components.ThreatRadarCard
import com.phishlens.app.ui.theme.AccentTeal
import com.phishlens.app.ui.theme.AccentTealContainer
import com.phishlens.app.ui.theme.BorderOutline
import com.phishlens.app.ui.theme.InterFontFamily
import com.phishlens.app.ui.theme.LightBackground
import com.phishlens.app.ui.theme.LightCardSurface
import com.phishlens.app.ui.theme.OnPrimaryNavy
import com.phishlens.app.ui.theme.OnThreatHighRedContainer
import com.phishlens.app.ui.theme.OnThreatSafeGreenContainer
import com.phishlens.app.ui.theme.OnThreatSuspiciousAmberContainer
import com.phishlens.app.ui.theme.PrimaryNavy
import com.phishlens.app.ui.theme.PrimaryNavyContainer
import com.phishlens.app.ui.theme.TextMuted
import com.phishlens.app.ui.theme.TextPrimary
import com.phishlens.app.ui.theme.TextSecondary
import com.phishlens.app.ui.theme.ThreatHighRed
import com.phishlens.app.ui.theme.ThreatHighRedContainer
import com.phishlens.app.ui.theme.ThreatSafeGreen
import com.phishlens.app.ui.theme.ThreatSafeGreenContainer
import com.phishlens.app.ui.theme.ThreatSuspiciousAmber
import com.phishlens.app.ui.theme.ThreatSuspiciousAmberContainer
import com.phishlens.app.ui.viewmodel.PhishLensViewModel
import com.phishlens.app.util.DefaultBrowserHelper
import com.phishlens.app.util.GovernmentReportPdfGenerator
import com.phishlens.app.util.SampleThreats
import com.phishlens.app.util.ThreatSample

@Composable
fun HomeScreen(
    viewModel: PhishLensViewModel,
    onNavigateToText: () -> Unit,
    onNavigateToScreenshot: () -> Unit,
    onNavigateToQr: () -> Unit,
    onNavigateToUpi: () -> Unit = {},
    onNavigateToVoice: () -> Unit = {},
    onNavigateToApk: () -> Unit = {},
    onNavigateToDeviceScan: () -> Unit = {},
    onNavigateToResult: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToGuardian: () -> Unit = {},
    onNavigateToNetworkProtection: () -> Unit = {},
    onNavigateToWhyFree: () -> Unit = {},
    onNavigateToEmergency: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val radarStats by viewModel.threatRadarStats.collectAsStateWithLifecycle()
    val recentVerdicts by viewModel.allVerdicts.collectAsStateWithLifecycle()
    val sharedText by viewModel.sharedIntakeText.collectAsStateWithLifecycle()
    val sharedBitmap by viewModel.sharedIntakeBitmap.collectAsStateWithLifecycle()
    val sharedApkUri by viewModel.sharedApkUri.collectAsStateWithLifecycle()
    val showDefaultBrowserPrompt by viewModel.showDefaultBrowserPrompt.collectAsStateWithLifecycle()
    val guardianState by viewModel.guardianState.collectAsStateWithLifecycle()
    val networkProtectionState by viewModel.networkProtectionState.collectAsStateWithLifecycle()
    val messageProtectionState by viewModel.messageProtectionState.collectAsStateWithLifecycle()
    val hasSeenWhyFreeOnboarding by viewModel.hasSeenWhyFreeOnboarding.collectAsStateWithLifecycle()
    val isSeniorModeEnabled by viewModel.isSeniorModeEnabled.collectAsStateWithLifecycle()
    val weeklyScamDigest by viewModel.weeklyScamDigest.collectAsStateWithLifecycle()

    var showInstructionDialog by remember { mutableStateOf(false) }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }

    // Re-verify default browser status & message listener status when returning from System Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkDefaultBrowserStatus()
                viewModel.refreshNotificationProtectionState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle shared intake landing automatically
    LaunchedEffect(sharedText) {
        if (!sharedText.isNullOrBlank()) {
            onNavigateToText()
        }
    }
    LaunchedEffect(sharedBitmap) {
        if (sharedBitmap != null) {
            onNavigateToScreenshot()
        }
    }
    LaunchedEffect(sharedApkUri) {
        if (sharedApkUri != null) {
            onNavigateToApk()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // App Header
        item {
            PhishLensHeader(
                title = "PhishLens",
                onSettingsClick = onNavigateToSettings,
                onEmergencyClick = onNavigateToEmergency,
                onAboutClick = onNavigateToWhyFree
            )
        }

        // Persistent 1-Tap Emergency Scam Help Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onNavigateToEmergency() }
                    .testTag("home_emergency_banner"),
                color = ThreatHighRedContainer,
                border = BorderStroke(1.dp, ThreatHighRed.copy(alpha = 0.3f)),
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThreatHighRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Emergency Fraud Help",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = ThreatHighRed
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ThreatHighRed
                            ) {
                                Text(
                                    text = "1930 HELPLINE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Lost funds or compromised accounts? Tap for cybercrime helpline & bank contacts",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = TextSecondary
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = ThreatHighRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Transparency Onboarding Banner (shown once until dismissed or viewed)
        if (!hasSeenWhyFreeOnboarding) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    color = LightCardSurface,
                    border = BorderStroke(1.dp, BorderOutline),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = PrimaryNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Why PhishLens Is Free",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                            }

                            IconButton(
                                onClick = { viewModel.dismissWhyFreeOnboarding() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Text(
                            text = "PhishLens is a 100% free security utility funded through research grants. Zero ads, zero user data sales, and zero paywalls.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                lineHeight = 18.sp
                            ),
                            color = TextSecondary
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    viewModel.dismissWhyFreeOnboarding()
                                    onNavigateToWhyFree()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrimaryNavy,
                                    contentColor = OnPrimaryNavy
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "Read Transparency Model",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }

                            TextButton(
                                onClick = { viewModel.dismissWhyFreeOnboarding() }
                            ) {
                                Text(
                                    "Dismiss",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = InterFontFamily),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // One-time prompt card after first successful scan
        if (showDefaultBrowserPrompt) {
            item {
                DefaultBrowserPromptCard(
                    onEnableClick = {
                        showInstructionDialog = true
                    },
                    onDismissClick = {
                        viewModel.dismissDefaultBrowserPrompt()
                    }
                )
            }
        }

        // Shared Intake Floating Banner (If coming from system Share sheet)
        if (!sharedText.isNullOrBlank() || sharedBitmap != null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (!sharedText.isNullOrBlank()) onNavigateToText() else onNavigateToScreenshot()
                        },
                    color = PrimaryNavyContainer,
                    border = BorderStroke(1.dp, PrimaryNavy.copy(alpha = 0.2f)),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Shared Content Ready for Scan",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = if (!sharedText.isNullOrBlank()) "Tap to scan shared text or link" else "Tap to scan shared screenshot",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (isSeniorModeEnabled) {
            // Senior-Friendly Mode Layout
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    color = LightCardSurface,
                    border = BorderStroke(1.dp, BorderOutline),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryNavyContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Accessibility,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Senior Safety Shield Active",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "High-contrast plain language mode enabled",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = onNavigateToGuardian,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryNavy,
                                contentColor = OnPrimaryNavy
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Guardian", style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
            }

            item {
                Text(
                    text = "VERIFY SAFETY (TAP TO CHECK)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        fontSize = 11.sp
                    ),
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Emergency: Call 1930 / Bank Helplines",
                    actionSubtitle = "Direct access to official 1930 cybercrime helpline and emergency fraud numbers",
                    icon = Icons.Default.PhoneInTalk,
                    testTag = "senior_intake_emergency",
                    onClick = onNavigateToEmergency
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Is this message safe?",
                    actionSubtitle = "Check SMS messages, WhatsApp alerts, and suspicious links",
                    icon = Icons.Default.ContentPaste,
                    testTag = "senior_intake_text",
                    onClick = onNavigateToText
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Is this photo or receipt safe?",
                    actionSubtitle = "Check payment screenshots, QR codes, and bank alerts",
                    icon = Icons.Default.AddPhotoAlternate,
                    testTag = "senior_intake_photo",
                    onClick = onNavigateToScreenshot
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Is this QR code safe?",
                    actionSubtitle = "Scan printed or digital QR codes before opening",
                    icon = Icons.Default.QrCodeScanner,
                    testTag = "senior_intake_qr",
                    onClick = onNavigateToQr
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Is this phone call safe?",
                    actionSubtitle = "Check suspicious caller claims & digital arrest notices",
                    icon = Icons.Default.Call,
                    testTag = "senior_intake_voice",
                    onClick = onNavigateToVoice
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Is this UPI ID safe?",
                    actionSubtitle = "Check UPI handles and payee identity before entering PIN",
                    icon = Icons.Default.CurrencyRupee,
                    testTag = "senior_intake_upi",
                    onClick = onNavigateToUpi
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Is this downloaded app safe?",
                    actionSubtitle = "Inspect downloaded .apk files for malicious permissions",
                    icon = Icons.Default.Android,
                    testTag = "senior_intake_apk",
                    onClick = onNavigateToApk
                )
            }

            item {
                SeniorFriendlyActionCard(
                    questionTitle = "Scan My Phone for Risky Apps",
                    actionSubtitle = "Check every app installed on this device for dangerous permissions and fake apps",
                    icon = Icons.Default.PhonelinkLock,
                    testTag = "senior_intake_device_scan",
                    onClick = onNavigateToDeviceScan
                )
            }

            item {
                WeeklyScamTrendsDigestCard(digest = weeklyScamDigest)
            }

        } else {
            // Standard PhishLens Mode Layout

            // Threat Radar Summary Card
            item {
                ThreatRadarCard(stats = radarStats)
            }

            // Quick AI Scanner Search Bar
            item {
                QuickAiScannerBar(
                    onScanClick = onNavigateToText
                )
            }

            // Government Presentation PDF Report Export Banner Card
            item {
                GovernmentPdfReportCard()
            }

            // About PhishLens AI Banner Card
            item {
                AboutAppBannerCard(
                    onAboutClick = onNavigateToWhyFree
                )
            }

            // Real-Time Network Protection Shield Status Card
            item {
                val isShieldActive = networkProtectionState.isEnabled
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onNavigateToNetworkProtection() }
                        .testTag("home_network_protection_card"),
                    color = LightCardSurface,
                    border = BorderStroke(1.dp, BorderOutline),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isShieldActive) ThreatSafeGreenContainer else PrimaryNavyContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (isShieldActive) ThreatSafeGreen else PrimaryNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Real-Time Shield & Message Guard",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (isShieldActive || messageProtectionState.isNotificationListenerEnabled) ThreatSafeGreenContainer else ThreatSuspiciousAmberContainer
                                ) {
                                    Text(
                                        text = if (isShieldActive && messageProtectionState.isNotificationListenerEnabled) {
                                            "ACTIVE"
                                        } else if (isShieldActive || messageProtectionState.isNotificationListenerEnabled) {
                                            "PARTIAL"
                                        } else {
                                            "INACTIVE"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = InterFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = if (isShieldActive || messageProtectionState.isNotificationListenerEnabled) OnThreatSafeGreenContainer else OnThreatSuspiciousAmberContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (messageProtectionState.isNotificationListenerEnabled) {
                                    "Scanning messaging apps and SMS alerts in background"
                                } else {
                                    "Tap to enable real-time messaging protection"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = InterFontFamily,
                                    lineHeight = 16.sp
                                ),
                                color = TextSecondary
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Guardian Mode Protection Status Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onNavigateToGuardian() }
                        .testTag("home_guardian_mode_card"),
                    color = LightCardSurface,
                    border = BorderStroke(1.dp, BorderOutline),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (guardianState.isGuardianModeEnabled) ThreatSafeGreenContainer else PrimaryNavyContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (guardianState.isGuardianModeEnabled) ThreatSafeGreen else PrimaryNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Guardian Mode",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                if (guardianState.isGuardianModeEnabled) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = ThreatSafeGreenContainer
                                    ) {
                                        Text(
                                            text = "ACTIVE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = InterFontFamily,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = OnThreatSafeGreenContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (guardianState.isGuardianModeEnabled) {
                                    val activeCount = guardianState.guardians.count { it.isEnabled }
                                    "$activeCount trusted ${if (activeCount == 1) "contact" else "contacts"} configured for alerts"
                                } else {
                                    "Configure trusted contacts to notify on severe threats"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = InterFontFamily,
                                    lineHeight = 16.sp
                                ),
                                color = TextSecondary
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Weekly Scam Trends Digest Card
            item {
                WeeklyScamTrendsDigestCard(digest = weeklyScamDigest)
            }

            // Security Scanners Category Filter Bar
            item {
                SecurityCategoryFilterRow(
                    selectedCategoryIndex = selectedCategoryIndex,
                    onCategorySelected = { selectedCategoryIndex = it }
                )
            }

            // Category 1: Messages & Links
            if (selectedCategoryIndex == 0 || selectedCategoryIndex == 1) {
                if (selectedCategoryIndex == 0) {
                    item {
                        CategoryHeaderLabel(title = "MESSAGES & LINKS", countText = "2 Scanners")
                    }
                }

                item {
                    IntakeOptionCard(
                        title = "Paste or Share Message",
                        subtitle = "Detect deceptive SMS alerts, delivery scams, and fake banking warnings",
                        icon = Icons.Default.ContentPaste,
                        categoryTag = "SMS & Chat",
                        iconContainerColor = PrimaryNavyContainer,
                        iconColor = PrimaryNavy,
                        testTag = "intake_text_card",
                        onClick = onNavigateToText
                    )
                }

                item {
                    IntakeOptionCard(
                        title = "QR Code Lens Scanner",
                        subtitle = "Inspects physical poster QR codes and verifies destination domain before opening",
                        icon = Icons.Default.QrCodeScanner,
                        categoryTag = "QR Code",
                        iconContainerColor = AccentTealContainer,
                        iconColor = AccentTeal,
                        testTag = "intake_qr_card",
                        onClick = onNavigateToQr
                    )
                }
            }

            // Category 2: Payments & Financial Security
            if (selectedCategoryIndex == 0 || selectedCategoryIndex == 2) {
                if (selectedCategoryIndex == 0) {
                    item {
                        CategoryHeaderLabel(title = "PAYMENTS & FINANCIAL SECURITY", countText = "2 Scanners")
                    }
                }

                item {
                    IntakeOptionCard(
                        title = "Verify UPI Payment ID",
                        subtitle = "Verify VPA handles, payee identity, and community fraud flags before entering PIN",
                        icon = Icons.Default.CurrencyRupee,
                        categoryTag = "UPI Handles",
                        iconContainerColor = ThreatSafeGreenContainer,
                        iconColor = ThreatSafeGreen,
                        testTag = "intake_upi_card",
                        onClick = onNavigateToUpi
                    )
                }

                item {
                    IntakeOptionCard(
                        title = "Screenshot Analyzer",
                        subtitle = "Multimodal inspection of spoofed portals, fake transaction receipts, and logos",
                        icon = Icons.Default.AddPhotoAlternate,
                        categoryTag = "Screenshots",
                        iconContainerColor = PrimaryNavyContainer,
                        iconColor = PrimaryNavy,
                        testTag = "intake_screenshot_card",
                        onClick = onNavigateToScreenshot
                    )
                }
            }

            // Category 3: Voice & Calls
            if (selectedCategoryIndex == 0 || selectedCategoryIndex == 3) {
                if (selectedCategoryIndex == 0) {
                    item {
                        CategoryHeaderLabel(title = "VOICE & POLICE CALLS", countText = "1 Scanner")
                    }
                }

                item {
                    IntakeOptionCard(
                        title = "Check a Call (Voice Scam)",
                        subtitle = "Verify caller scripts, fake bank verification calls, and police arrest threats",
                        icon = Icons.Default.Call,
                        categoryTag = "Voice Vishing",
                        iconContainerColor = ThreatSuspiciousAmberContainer,
                        iconColor = ThreatSuspiciousAmber,
                        testTag = "intake_voice_card",
                        onClick = onNavigateToVoice
                    )
                }
            }

            // Category 4: Apps & Sideload Security
            if (selectedCategoryIndex == 0 || selectedCategoryIndex == 4) {
                if (selectedCategoryIndex == 0) {
                    item {
                        CategoryHeaderLabel(title = "APP & SIDELOAD SECURITY", countText = "2 Scanners")
                    }
                }

                item {
                    IntakeOptionCard(
                        title = "Scan My Phone for Risky Apps",
                        subtitle = "Check every app installed on this device for dangerous permissions and fake apps",
                        icon = Icons.Default.PhonelinkLock,
                        categoryTag = "Device Scan",
                        iconContainerColor = PrimaryNavyContainer,
                        iconColor = PrimaryNavy,
                        testTag = "intake_device_scan_card",
                        onClick = onNavigateToDeviceScan
                    )
                }

                item {
                    IntakeOptionCard(
                        title = "APK Sideload Inspector",
                        subtitle = "Inspect downloaded .apk packages for suspicious permissions and brand imitation",
                        icon = Icons.Default.Android,
                        categoryTag = "Package Analysis",
                        iconContainerColor = PrimaryNavyContainer,
                        iconColor = PrimaryNavy,
                        testTag = "intake_apk_card",
                        onClick = onNavigateToApk
                    )
                }
            }
        }

        // Sample Threat Scenarios
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SAMPLE THREAT SCENARIOS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        fontSize = 11.sp
                    ),
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(SampleThreats.samples, key = { it.title }) { sample ->
                        SampleScenarioPill(
                            sample = sample,
                            onClick = {
                                viewModel.setSharedIntakeText(sample.body)
                                onNavigateToText()
                            }
                        )
                    }
                }
            }
        }

        // Recent Verdicts Section
        if (recentVerdicts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT VERDICTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            fontSize = 11.sp
                        ),
                        color = TextMuted
                    )
                    Text(
                        text = "View History",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = PrimaryNavy,
                        modifier = Modifier.clickable(onClick = onNavigateToHistory)
                    )
                }
            }

            items(recentVerdicts.take(3), key = { it.id }) { verdict ->
                RecentVerdictCard(
                    verdict = verdict,
                    onClick = onNavigateToHistory
                )
            }
        }

        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "PhishLens AI Security Platform",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextSecondary
                )
                Text(
                    text = "On-device processing & privacy preserved",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp
                    ),
                    color = TextMuted
                )
            }
        }
    }

    if (showInstructionDialog) {
        DefaultBrowserInstructionDialog(
            onDismissRequest = {
                showInstructionDialog = false
                viewModel.dismissDefaultBrowserPrompt()
            },
            onOpenSettingsClick = {
                val intent = DefaultBrowserHelper.createDefaultBrowserRequestIntent(context)
                context.startActivity(intent)
            }
        )
    }
}

@Composable
fun SampleScenarioPill(
    sample: ThreatSample,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (sample.isKnownScam) ThreatHighRed else ThreatSafeGreen)
                )
                Text(
                    text = sample.type,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = TextPrimary
                )
            }
            Text(
                text = sample.title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 15.sp
                ),
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RecentVerdictCard(
    verdict: ScanVerdictEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (containerColor, textColor, badgeText) = when (verdict.verdict) {
        "HIGH_RISK" -> Triple(ThreatHighRedContainer, ThreatHighRed, "HIGH RISK")
        "SUSPICIOUS" -> Triple(ThreatSuspiciousAmberContainer, ThreatSuspiciousAmber, "SUSPICIOUS")
        "INFORMATIONAL" -> Triple(PrimaryNavyContainer, PrimaryNavy, "INFO")
        else -> Triple(ThreatSafeGreenContainer, ThreatSafeGreen, "SAFE")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.clip(RoundedCornerShape(6.dp)),
                color = containerColor,
                border = BorderStroke(1.dp, textColor.copy(alpha = 0.25f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                        fontSize = 10.sp
                    ),
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = verdict.threatCategory.ifBlank { "Security Assessment" },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${verdict.scanSource.replace('_', ' ')} • ${verdict.confidenceScore}% confidence",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun WeeklyScamTrendsDigestCard(
    digest: WeeklyScamDigest,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .testTag("weekly_scam_digest_card"),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ThreatSuspiciousAmberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = ThreatSuspiciousAmber,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "COMMUNITY RADAR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 9.sp
                            ),
                            color = ThreatSuspiciousAmber
                        )
                        Text(
                            text = "Weekly Scam Trends",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LightBackground,
                    border = BorderStroke(1.dp, BorderOutline)
                ) {
                    Text(
                        text = "${digest.totalCommunityReports} reports",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp
                        ),
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Refreshed from anonymized community scan patterns (${digest.weekLabel}).",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    lineHeight = 16.sp
                ),
                color = TextSecondary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                digest.topTrends.forEach { trend ->
                    ScamTrendRowItem(trend = trend)
                }
            }
        }
    }
}

@Composable
fun ScamTrendRowItem(trend: ScamTrendItem) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        color = LightBackground,
        border = BorderStroke(1.dp, BorderOutline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trend.title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = ThreatHighRedContainer
                ) {
                    Text(
                        text = trend.percentageChange,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = ThreatHighRed,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = trend.description,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = InterFontFamily,
                    lineHeight = 15.sp
                ),
                color = TextSecondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = "Vector: ${trend.targetVector}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = PrimaryNavy
                )
            }
        }
    }
}

@Composable
fun SeniorFriendlyActionCard(
    questionTitle: String,
    actionSubtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryNavyContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = questionTitle,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = TextPrimary
                )
                Text(
                    text = actionSubtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = PrimaryNavy
            ) {
                Text(
                    text = "CHECK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun SecurityCategoryFilterRow(
    selectedCategoryIndex: Int,
    onCategorySelected: (Int) -> Unit
) {
    val categories = remember {
        listOf(
            Triple("All Tools", Icons.Default.Grid3x3, 0),
            Triple("Messages & Links", Icons.Default.Chat, 1),
            Triple("Payments & UPI", Icons.Default.CurrencyRupee, 2),
            Triple("Voice & Calls", Icons.Default.Call, 3),
            Triple("Apps & APKs", Icons.Default.Android, 4)
        )
    }

    Column(
        modifier = Modifier.padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SECURITY MODULES",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    fontSize = 11.sp
                ),
                color = TextMuted
            )
            Surface(
                color = PrimaryNavyContainer,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = if (selectedCategoryIndex == 0) "7 tools active" else "Filtered",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp
                    ),
                    color = PrimaryNavy,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories, key = { it.first }) { (name, icon, index) ->
                val isSelected = selectedCategoryIndex == index
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCategorySelected(index) },
                    color = if (isSelected) PrimaryNavy else LightCardSurface,
                    border = BorderStroke(1.dp, if (isSelected) PrimaryNavy else BorderOutline),
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 12.sp
                            ),
                            color = if (isSelected) Color.White else TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryHeaderLabel(
    title: String,
    countText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                fontSize = 11.sp
            ),
            color = PrimaryNavy
        )
        Text(
            text = countText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = InterFontFamily,
                fontSize = 10.sp
            ),
            color = TextMuted
        )
    }
}

@Composable
private fun QuickAiScannerBar(
    onScanClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onScanClick),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Paste text, link, UPI ID or caller script...",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp
                ),
                color = TextSecondary,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = PrimaryNavy
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Scan",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun GovernmentPdfReportCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isGenerating by remember { androidx.compose.runtime.mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                if (!isGenerating) {
                    isGenerating = true
                    val file = GovernmentReportPdfGenerator.generateAndSharePdf(context)
                    isGenerating = false
                    if (file != null) {
                        GovernmentReportPdfGenerator.sharePdf(context, file)
                    } else {
                        Toast.makeText(context, "Could not generate PDF report", Toast.LENGTH_SHORT).show()
                    }
                }
            },
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryNavyContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Executive Briefing Report",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = TextPrimary
                    )
                    Surface(
                        color = PrimaryNavyContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "PDF",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = PrimaryNavy,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Generate and share formal incident documentation",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = LightBackground,
                border = BorderStroke(1.dp, BorderOutline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Export",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = PrimaryNavy
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutAppBannerCard(
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onAboutClick() }
            .testTag("home_about_card"),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryNavyContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "About PhishLens Security",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = TextPrimary
                    )
                    Surface(
                        color = PrimaryNavyContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "INFO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp
                            ),
                            color = PrimaryNavy,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Learn about our privacy architecture and threat detection engine",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
