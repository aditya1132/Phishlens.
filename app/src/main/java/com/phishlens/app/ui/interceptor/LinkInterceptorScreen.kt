package com.phishlens.app.ui.interceptor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.model.VerdictLevel
import com.phishlens.app.ui.components.RadarScanAnimation
import com.phishlens.app.ui.components.RedFlagCard
import com.phishlens.app.ui.theme.BorderOutline
import com.phishlens.app.ui.theme.InterFontFamily
import com.phishlens.app.ui.theme.LightBackground
import com.phishlens.app.ui.theme.LightCardSurface
import com.phishlens.app.ui.theme.OnPrimaryNavy
import com.phishlens.app.ui.theme.OnThreatHighRed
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
import com.phishlens.app.ui.viewmodel.AnalysisProgressState
import com.phishlens.app.ui.viewmodel.PhishLensViewModel
import com.phishlens.app.util.DefaultBrowserHelper
import com.phishlens.app.util.UrlDomainExtractor
import kotlinx.coroutines.delay

@Composable
fun LinkInterceptorScreen(
    viewModel: PhishLensViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val interceptedUrl by viewModel.interceptedUrl.collectAsStateWithLifecycle()
    val analysisStep by viewModel.analysisStep.collectAsStateWithLifecycle()

    var showOpenAnywayDialog by remember { mutableStateOf(false) }
    var isReasoningExpanded by remember { mutableStateOf(false) }

    val domain = remember(interceptedUrl) {
        interceptedUrl?.let { UrlDomainExtractor.extractDomain(it) } ?: "Web Destination"
    }

    // Auto-forward for Safe Links after brief non-blocking confirmation (under 1 second)
    LaunchedEffect(analysisState) {
        if (analysisState is AnalysisProgressState.Completed) {
            val result = (analysisState as AnalysisProgressState.Completed).result
            if (result.verdict == VerdictLevel.SAFE || result.verdict == VerdictLevel.INFORMATIONAL) {
                delay(750) // Non-blocking sub-second HUD display
                val urlToLaunch = DefaultBrowserHelper.findTargetUrl(interceptedUrl, result)
                if (!urlToLaunch.isNullOrBlank()) {
                    DefaultBrowserHelper.forwardUrlToBrowser(context, urlToLaunch)
                }
                viewModel.clearInterceptedLink()
                onDismiss()
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = LightBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = analysisState) {
                is AnalysisProgressState.Idle, is AnalysisProgressState.Scanning -> {
                    val currentProgress = (state as? AnalysisProgressState.Scanning)?.progress ?: 0.5f
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp)),
                        color = LightCardSurface,
                        border = BorderStroke(1.dp, BorderOutline),
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = domain,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            RadarScanAnimation(
                                stepText = analysisStep.ifBlank { "Inspecting destination link reputation..." },
                                progress = currentProgress,
                                modifier = Modifier.size(180.dp)
                            )
                        }
                    }
                }

                is AnalysisProgressState.Completed -> {
                    val result = state.result
                    val isSafe = result.verdict == VerdictLevel.SAFE || result.verdict == VerdictLevel.INFORMATIONAL

                    if (isSafe) {
                        // Brief Non-blocking Safe HUD (< 1s auto-forwarding)
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + scaleIn(initialScale = 0.96f)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp)),
                                color = LightCardSurface,
                                border = BorderStroke(1.dp, BorderOutline),
                                tonalElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(ThreatSafeGreenContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Safe",
                                            tint = ThreatSafeGreen,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }

                                    Text(
                                        text = "Link Verified Safe",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 20.sp
                                        ),
                                        color = ThreatSafeGreen
                                    )

                                    Text(
                                        text = domain,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = "Forwarding to your browser...",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        // Threat Warning Screen for Suspicious / High Risk Links
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))

                            // Warning Header Card
                            val containerColor = if (result.verdict == VerdictLevel.HIGH_RISK) ThreatHighRedContainer else ThreatSuspiciousAmberContainer
                            val textColor = if (result.verdict == VerdictLevel.HIGH_RISK) OnThreatHighRedContainer else OnThreatSuspiciousAmberContainer
                            val badgeColor = if (result.verdict == VerdictLevel.HIGH_RISK) ThreatHighRed else ThreatSuspiciousAmber

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp)),
                                color = containerColor,
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.3f)),
                                tonalElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(badgeColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Threat Detected",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }

                                    Text(
                                        text = if (result.verdict == VerdictLevel.HIGH_RISK) "MALICIOUS LINK BLOCKED" else "SUSPICIOUS LINK DETECTED",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp
                                        ),
                                        color = textColor,
                                        textAlign = TextAlign.Center
                                    )

                                    Text(
                                        text = result.summaryTitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = textColor,
                                        textAlign = TextAlign.Center
                                    )

                                    Surface(
                                        modifier = Modifier.clip(RoundedCornerShape(6.dp)),
                                        color = LightCardSurface,
                                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.2f))
                                    ) {
                                        Text(
                                            text = domain,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = InterFontFamily
                                            ),
                                            color = textColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Brief Explanation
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
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Security Assessment",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = TextMuted
                                    )
                                    Text(
                                        text = result.briefExplanation,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = InterFontFamily,
                                            lineHeight = 20.sp
                                        ),
                                        color = TextSecondary
                                    )
                                }
                            }

                            // Red Flags Section
                            if (result.redFlags.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "IDENTIFIED THREAT FACTORS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.8.sp,
                                            fontSize = 11.sp
                                        ),
                                        color = TextMuted,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    )
                                    result.redFlags.forEach { flag ->
                                        RedFlagCard(item = flag)
                                    }
                                }
                            }

                            // Chain of Thought Technical Breakdown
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
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "AI Threat Reasoning Breakdown",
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
                                                    lineHeight = 18.sp
                                                ),
                                                color = TextSecondary,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Action Buttons
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.clearInterceptedLink()
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimaryNavy,
                                        contentColor = OnPrimaryNavy
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Don't Open (Keep Me Safe)",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showOpenAnywayDialog = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ThreatHighRed),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, BorderOutline),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                ) {
                                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Open Anyway (Unsafe)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = InterFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                is AnalysisProgressState.Failed -> {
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
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Analysis Incomplete",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = ThreatHighRed
                            )
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.clearInterceptedLink()
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, BorderOutline),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Close", fontFamily = InterFontFamily)
                                }
                                Button(
                                    onClick = {
                                        val targetUrl = DefaultBrowserHelper.findTargetUrl(interceptedUrl) ?: interceptedUrl
                                        if (!targetUrl.isNullOrBlank()) {
                                            DefaultBrowserHelper.forwardUrlToBrowser(context, targetUrl)
                                            viewModel.clearInterceptedLink()
                                            onDismiss()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimaryNavy,
                                        contentColor = OnPrimaryNavy
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Open Link", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation Alert Dialog when user taps "Open anyway" on dangerous links
    if (showOpenAnywayDialog) {
        AlertDialog(
            onDismissRequest = { showOpenAnywayDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = ThreatHighRed,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Proceed to Flagged Site?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "This destination was flagged by security intelligence for phishing or deceptive practices. Entering credentials or personal data on this site is dangerous.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = InterFontFamily),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showOpenAnywayDialog = false
                        val completedResult = (analysisState as? AnalysisProgressState.Completed)?.result
                        val targetUrl = DefaultBrowserHelper.findTargetUrl(interceptedUrl, completedResult) ?: interceptedUrl
                        if (!targetUrl.isNullOrBlank()) {
                            DefaultBrowserHelper.forwardUrlToBrowser(context, targetUrl)
                            viewModel.clearInterceptedLink()
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThreatHighRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Proceed Anyway", color = OnThreatHighRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOpenAnywayDialog = false }) {
                    Text("Cancel (Stay Safe)", fontFamily = InterFontFamily, color = PrimaryNavy)
                }
            },
            shape = RoundedCornerShape(10.dp),
            containerColor = LightCardSurface
        )
    }
}
