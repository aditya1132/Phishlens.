package com.phishlens.app.ui.result

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.model.CheckIndicator
import com.phishlens.app.model.CheckStatus
import com.phishlens.app.model.SourceCheckBreakdown
import com.phishlens.app.model.VerdictLevel
import com.phishlens.app.ui.components.DefaultBrowserInstructionDialog
import com.phishlens.app.ui.components.DefaultBrowserPromptCard
import com.phishlens.app.ui.components.DetonationPreviewCard
import com.phishlens.app.ui.components.GuardianAlertCard
import com.phishlens.app.ui.components.OfflineFallbackBadge
import com.phishlens.app.ui.components.RedFlagCard
import com.phishlens.app.ui.components.VerdictBadge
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

@Composable
fun ResultScreen(
    viewModel: PhishLensViewModel,
    onNavigateHome: () -> Unit,
    onNavigateToEmergency: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scanResult by viewModel.currentScanResult.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val showDefaultBrowserPrompt by viewModel.showDefaultBrowserPrompt.collectAsStateWithLifecycle()
    val guardianState by viewModel.guardianState.collectAsStateWithLifecycle()
    val activeGuardians by viewModel.activeGuardians.collectAsStateWithLifecycle()

    var isReasoningExpanded by remember { mutableStateOf(false) }
    var showChatDialog by remember { mutableStateOf(false) }
    var showInstructionDialog by remember { mutableStateOf(false) }
    var chatInput by remember { mutableStateOf("") }

    if (scanResult == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(LightBackground)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "No scan assessment available.",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = InterFontFamily),
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNavigateHome,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = OnPrimaryNavy
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Return to Dashboard",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
        return
    }

    val result = scanResult!!
    val targetUrl = remember(result) { DefaultBrowserHelper.findTargetUrl(null, result) }

    // Fast haptic feedback on verdict reveal
    LaunchedEffect(result.verdict) {
        when (result.verdict) {
            VerdictLevel.HIGH_RISK, VerdictLevel.SUSPICIOUS -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            VerdictLevel.SAFE, VerdictLevel.INFORMATIONAL -> {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onNavigateHome,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LightCardSurface)
                        .border(BorderStroke(1.dp, BorderOutline), RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "Security Assessment",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp
                    ),
                    color = TextPrimary
                )

                IconButton(
                    onClick = { showChatDialog = true },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryNavyContainer)
                        .testTag("chat_advisor_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Security Advisor",
                        tint = PrimaryNavy,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Offline / Degraded Mode Banner (if fallback active)
        if (result.isOfflineFallback) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    color = ThreatSuspiciousAmberContainer,
                    border = BorderStroke(1.dp, ThreatSuspiciousAmber.copy(alpha = 0.3f)),
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Degraded Mode",
                            tint = ThreatSuspiciousAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Offline Heuristic Mode",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = OnThreatSuspiciousAmberContainer
                            )
                            Text(
                                text = "Local heuristic checks active — cloud intelligence unavailable",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                color = OnThreatSuspiciousAmberContainer
                            )
                        }
                    }
                }
            }
        }

        // Hero Verdict Card with Fast, Restrained Fade/Slide Transition
        item {
            val (heroBg, heroAccent, heroTextColor) = when (result.verdict) {
                VerdictLevel.HIGH_RISK -> Triple(ThreatHighRedContainer, ThreatHighRed, OnThreatHighRedContainer)
                VerdictLevel.SUSPICIOUS -> Triple(ThreatSuspiciousAmberContainer, ThreatSuspiciousAmber, OnThreatSuspiciousAmberContainer)
                VerdictLevel.SAFE -> Triple(ThreatSafeGreenContainer, ThreatSafeGreen, OnThreatSafeGreenContainer)
                VerdictLevel.INFORMATIONAL -> Triple(PrimaryNavyContainer, PrimaryNavy, PrimaryNavy)
            }

            val verdictTitle = when (result.verdict) {
                VerdictLevel.HIGH_RISK -> "HIGH RISK"
                VerdictLevel.SUSPICIOUS -> "SUSPICIOUS"
                VerdictLevel.SAFE -> "VERIFIED SAFE"
                VerdictLevel.INFORMATIONAL -> "INFORMATIONAL"
            }

            AnimatedContent(
                targetState = result,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.96f)).togetherWith(fadeOut())
                },
                label = "VerdictRevealTransition"
            ) { targetResult ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    color = LightCardSurface,
                    border = BorderStroke(1.dp, BorderOutline),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VerdictBadge(verdict = targetResult.verdict)

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LightBackground,
                                border = BorderStroke(1.dp, BorderOutline)
                            ) {
                                Text(
                                    text = "${targetResult.confidenceScore}% Confidence",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (targetResult.isOfflineFallback) {
                            OfflineFallbackBadge()
                        }

                        Text(
                            text = verdictTitle,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 34.sp,
                                lineHeight = 38.sp,
                                letterSpacing = (-0.5).sp
                            ),
                            color = heroAccent
                        )

                        Text(
                            text = targetResult.summaryTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                lineHeight = 22.sp
                            ),
                            color = TextPrimary
                        )

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp)),
                            color = heroBg,
                            border = BorderStroke(1.dp, heroAccent.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = targetResult.briefExplanation,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 22.sp
                                ),
                                color = heroTextColor,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        if (targetResult.targetSenderOrContext != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Target / Sender:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                    color = TextMuted
                                )
                                Text(
                                    text = targetResult.targetSenderOrContext,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Per-Source Verdict Breakdown Card
        item {
            SourceVerdictBreakdownCard(breakdown = result.computeSourceCheckBreakdown())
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

        // Sandboxed URL Detonation Visual & Telemetry Card
        if (result.detonationResult != null) {
            item {
                DetonationPreviewCard(
                    detonation = result.detonationResult!!
                )
            }
        }

        // Guardian Mode Alert Dispatch Card
        if (result.verdict == VerdictLevel.HIGH_RISK && guardianState.isGuardianModeEnabled && activeGuardians.isNotEmpty()) {
            item {
                GuardianAlertCard(
                    scanResult = result,
                    activeGuardians = activeGuardians,
                    onAlertDispatched = { name, phone, threatCat, verdictLvl, alertText ->
                        viewModel.logGuardianAlert(
                            recipientName = name,
                            recipientPhone = phone,
                            threatCategory = threatCat,
                            verdictLevel = verdictLvl,
                            alertTextSummary = alertText
                        )
                    }
                )
            }
        }

        // Expandable "Why This Result" Chain-of-Thought Technical Breakdown
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { isReasoningExpanded = !isReasoningExpanded },
                color = LightCardSurface,
                border = BorderStroke(1.dp, BorderOutline),
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Technical AI Threat Reasoning",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary
                            )
                        }
                        Icon(
                            imageVector = if (isReasoningExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(visible = isReasoningExpanded) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp)),
                            color = LightBackground,
                            border = BorderStroke(1.dp, BorderOutline)
                        ) {
                            Text(
                                text = result.chainOfThoughtReasoning,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = InterFontFamily,
                                    lineHeight = 20.sp
                                ),
                                color = TextSecondary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Identified Red Flags Section
        if (result.redFlags.isNotEmpty()) {
            item {
                Text(
                    text = "IDENTIFIED RED FLAGS (${result.redFlags.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        fontSize = 11.sp
                    ),
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            items(result.redFlags, key = { it.title }) { flag ->
                RedFlagCard(item = flag)
            }
        }

        // Safe Browsing Status & Destination Inspection
        if (result.extractedDomains.isNotEmpty() || result.safeBrowsingResults.isNotEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Safe Browsing & Domain Inspection",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary
                            )
                        }

                        if (result.safeBrowsingResults.isNotEmpty()) {
                            result.safeBrowsingResults.forEach { check ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (check.isFlaggedThreat) ThreatHighRedContainer else ThreatSafeGreenContainer)
                                        .border(BorderStroke(1.dp, if (check.isFlaggedThreat) ThreatHighRed.copy(alpha = 0.25f) else ThreatSafeGreen.copy(alpha = 0.25f)), RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (check.isFlaggedThreat) Icons.Default.Error else Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (check.isFlaggedThreat) ThreatHighRed else ThreatSafeGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = check.url,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = if (check.isFlaggedThreat) OnThreatHighRedContainer else OnThreatSafeGreenContainer,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (check.isFlaggedThreat) {
                                                "Flagged: ${check.threatType ?: "Threat"} (${check.lookupSource})"
                                            } else {
                                                "Verified Clear (${check.lookupSource})"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                            color = if (check.isFlaggedThreat) OnThreatHighRedContainer else OnThreatSafeGreenContainer
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "No external URLs or QR redirect links detected in this payload.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Recommended Remediation Actions
        if (result.recommendedActions.isNotEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Recommended Safety Steps",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )

                        result.recommendedActions.forEach { action ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryNavyContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = PrimaryNavy,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = action,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = InterFontFamily,
                                        lineHeight = 20.sp
                                    ),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Safe Link Launch Button or Threat Block Notice
        val isSafeVerdict = result.verdict == VerdictLevel.SAFE || result.verdict == VerdictLevel.INFORMATIONAL

        if (isSafeVerdict && !targetUrl.isNullOrBlank()) {
            item {
                Button(
                    onClick = {
                        DefaultBrowserHelper.forwardUrlToBrowser(context, targetUrl)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThreatSafeGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_safe_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Open Safe Original Link",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        } else if (result.verdict == VerdictLevel.HIGH_RISK || result.verdict == VerdictLevel.SUSPICIOUS) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    color = ThreatHighRedContainer,
                    border = BorderStroke(1.dp, ThreatHighRed.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Threat Blocked",
                            tint = ThreatHighRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Dangerous Link Access Blocked: PhishLens prevented direct opening to protect your credentials and device.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 18.sp
                            ),
                            color = OnThreatHighRedContainer
                        )
                    }
                }
            }
        }

        // Emergency Help Button for High Risk or Suspicious Threats
        if (result.verdict == VerdictLevel.HIGH_RISK || result.verdict == VerdictLevel.SUSPICIOUS) {
            item {
                Button(
                    onClick = onNavigateToEmergency,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThreatHighRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("result_emergency_help_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneInTalk,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Emergency 1930 & Bank Helplines",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Interactive "Ask Security Advisor" Quick Prompt Button
        item {
            Button(
                onClick = { showChatDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavyContainer,
                    contentColor = PrimaryNavy
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Chat With Security Advisor",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }

        // Back to Dashboard
        item {
            Button(
                onClick = onNavigateHome,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryNavy,
                    contentColor = OnPrimaryNavy
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    "Done / Return to Dashboard",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Interactive Follow-up Chat Dialog
    if (showChatDialog) {
        Dialog(onDismissRequest = { showChatDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
                    .clip(RoundedCornerShape(10.dp)),
                color = LightCardSurface,
                border = BorderStroke(1.dp, BorderOutline),
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header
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
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Security Advisor",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${result.verdict.name} incident assistance",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                    color = TextSecondary
                                )
                            }
                        }

                        IconButton(onClick = { showChatDialog = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }

                    // Conversation List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp)),
                                color = PrimaryNavyContainer
                            ) {
                                Text(
                                    text = "I've analyzed this threat (${result.threatCategory}). Ask me questions like 'What if I clicked it?' or 'How do I block this sender?'.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFontFamily,
                                        lineHeight = 18.sp
                                    ),
                                    color = PrimaryNavy,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        items(chatMessages, key = { it.text.hashCode().toString() + "_" + it.role }) { msg ->
                            val isUser = msg.role == "user"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = if (isUser) PrimaryNavy else LightBackground,
                                    border = BorderStroke(1.dp, if (isUser) PrimaryNavy else BorderOutline)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = InterFontFamily,
                                            lineHeight = 18.sp
                                        ),
                                        color = if (isUser) Color.White else TextPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }

                        if (isChatLoading) {
                            item {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = PrimaryNavy
                                    )
                                    Text(
                                        "Synthesizing security advice...",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Input Box
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("Ask advice...", fontSize = 13.sp, fontFamily = InterFontFamily) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryNavy,
                                unfocusedBorderColor = BorderOutline,
                                focusedContainerColor = LightBackground,
                                unfocusedContainerColor = LightBackground
                            ),
                            singleLine = true
                        )

                        IconButton(
                            onClick = {
                                if (chatInput.isNotBlank()) {
                                    val query = chatInput
                                    chatInput = ""
                                    viewModel.sendChatMessage(query)
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryNavy)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = OnPrimaryNavy,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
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
fun SourceVerdictBreakdownCard(
    breakdown: SourceCheckBreakdown,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    text = "Per-Source Verdict Breakdown",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SourceIndicatorRow(breakdown.localHeuristics)
                SourceIndicatorRow(breakdown.safeBrowsing)
                SourceIndicatorRow(breakdown.aiReasoning)
                SourceIndicatorRow(breakdown.urlDetonation)
            }
        }
    }
}

@Composable
private fun SourceIndicatorRow(indicator: CheckIndicator) {
    val (bg, textCol, statusText, icon) = when (indicator.status) {
        CheckStatus.PASS -> Quadruple(ThreatSafeGreenContainer, ThreatSafeGreen, "PASS", Icons.Default.Check)
        CheckStatus.WARN -> Quadruple(ThreatSuspiciousAmberContainer, ThreatSuspiciousAmber, "WARN", Icons.Default.Warning)
        CheckStatus.FAIL -> Quadruple(ThreatHighRedContainer, ThreatHighRed, "FAIL", Icons.Default.Error)
        CheckStatus.SKIPPED -> Quadruple(LightBackground, TextMuted, "SKIPPED", Icons.Default.Close)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(LightBackground)
            .border(BorderStroke(1.dp, BorderOutline), RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textCol,
                    modifier = Modifier.size(13.dp)
                )
            }

            Column {
                Text(
                    text = indicator.name,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = indicator.detail,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                    color = TextSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(4.dp),
            color = bg
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.5.sp
                ),
                color = textCol,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
