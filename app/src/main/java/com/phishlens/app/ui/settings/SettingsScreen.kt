package com.phishlens.app.ui.settings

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.ui.components.DefaultBrowserInstructionDialog
import com.phishlens.app.ui.theme.BorderOutline
import com.phishlens.app.ui.theme.InterFontFamily
import com.phishlens.app.ui.theme.LightBackground
import com.phishlens.app.ui.theme.LightCardSurface
import com.phishlens.app.ui.theme.OnPrimaryNavy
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
fun SettingsScreen(
    viewModel: PhishLensViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToGuardian: () -> Unit = {},
    onNavigateToNetworkProtection: () -> Unit = {},
    onNavigateToWhyFree: () -> Unit = {},
    onNavigateToEmergency: () -> Unit = {},
    onNavigateToOnboarding: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val isDefaultBrowser by viewModel.isDefaultBrowser.collectAsStateWithLifecycle()
    val guardianState by viewModel.guardianState.collectAsStateWithLifecycle()
    val networkProtectionState by viewModel.networkProtectionState.collectAsStateWithLifecycle()
    val isSeniorModeEnabled by viewModel.isSeniorModeEnabled.collectAsStateWithLifecycle()
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showInstructionDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showDataRetentionDialog by remember { mutableStateOf(false) }

    // Re-check status on resume when user comes back from system Default Apps screen
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkDefaultBrowserStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = "Privacy & Settings",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                ),
                color = TextPrimary
            )
        }

        // Section: Default Link Protection Status & Controls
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDefaultBrowser) ThreatSafeGreenContainer else PrimaryNavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDefaultBrowser) Icons.Default.Shield else Icons.Default.Link,
                            contentDescription = null,
                            tint = if (isDefaultBrowser) ThreatSafeGreen else PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "AUTOMATIC LINK PROTECTION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = if (isDefaultBrowser) ThreatSafeGreen else PrimaryNavy
                        )
                        Text(
                            text = if (isDefaultBrowser) "PhishLens is your default link handler" else "PhishLens is not your default link handler",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }
                }

                Surface(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)),
                    color = LightBackground,
                    border = BorderStroke(1.dp, BorderOutline)
                ) {
                    Text(
                        text = if (isDefaultBrowser) {
                            "Protection Active: When you tap links across WhatsApp, SMS, or other apps, PhishLens performs a sub-second reputation check. Safe links open immediately in your browser; dangerous links are blocked before loading."
                        } else {
                            "When enabled, PhishLens intercepts links you tap anywhere on your phone, checks them with Google Safe Browsing and Gemini AI, and forwards safe sites to your preferred browser without delay."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 18.sp
                        ),
                        color = TextSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Button(
                    onClick = {
                        showInstructionDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryNavy,
                        contentColor = OnPrimaryNavy
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDefaultBrowser) "Change in System Default Apps" else "Set as Default Link Handler",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Section: Real-Time Network Protection Shield
        val isNetworkShieldActive = networkProtectionState.isEnabled
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigateToNetworkProtection() }
                .testTag("settings_network_protection_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isNetworkShieldActive) ThreatSafeGreenContainer else PrimaryNavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (isNetworkShieldActive) ThreatSafeGreen else PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "NETWORK PROTECTION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = if (isNetworkShieldActive) ThreatSafeGreen else PrimaryNavy
                        )
                        Text(
                            text = if (isNetworkShieldActive) "Real-Time Firewall Active" else "Firewall Protection Paused",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isNetworkShieldActive) ThreatSafeGreenContainer else LightBackground,
                        border = BorderStroke(1.dp, if (isNetworkShieldActive) ThreatSafeGreen.copy(alpha = 0.3f) else BorderOutline)
                    ) {
                        Text(
                            text = if (isNetworkShieldActive) "ACTIVE" else "CONFIGURE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                                fontSize = 10.sp
                            ),
                            color = if (isNetworkShieldActive) ThreatSafeGreen else TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = LightBackground,
                    border = BorderStroke(1.dp, BorderOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isNetworkShieldActive)
                            "Local DNS filter active. ${networkProtectionState.stats.connectionsCheckedToday} connections checked today, ${networkProtectionState.stats.threatsBlockedToday} threats blocked."
                        else
                            "Filter outbound connections locally on-device. Zero traffic routed to external servers.",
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

        // Section: Guardian Mode Settings & Management
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigateToGuardian() }
                .testTag("settings_guardian_mode_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "GUARDIAN PROTECTION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = if (guardianState.isGuardianModeEnabled) ThreatSafeGreen else PrimaryNavy
                        )
                        Text(
                            text = if (guardianState.isGuardianModeEnabled) "Guardian Mode Active" else "Guardian Mode Disabled",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (guardianState.isGuardianModeEnabled) ThreatSafeGreenContainer else LightBackground,
                        border = BorderStroke(1.dp, if (guardianState.isGuardianModeEnabled) ThreatSafeGreen.copy(alpha = 0.3f) else BorderOutline)
                    ) {
                        Text(
                            text = if (guardianState.isGuardianModeEnabled) "${guardianState.guardians.size} Contacts" else "Off",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                                fontSize = 10.sp
                            ),
                            color = if (guardianState.isGuardianModeEnabled) ThreatSafeGreen else TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = "Notify trusted contacts via privacy-safe pre-filled SMS when a dangerous scam is caught on this phone. Or configure reverse protection for family members.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 18.sp
                    ),
                    color = TextSecondary
                )

                OutlinedButton(
                    onClick = onNavigateToGuardian,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Manage Guardians & Alert Logs",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryNavy
                    )
                }
            }
        }

        // Section: Family & Senior-Friendly Mode Toggle Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .testTag("settings_senior_mode_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSeniorModeEnabled) PrimaryNavyContainer else LightBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Accessibility,
                            contentDescription = null,
                            tint = if (isSeniorModeEnabled) PrimaryNavy else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "ACCESSIBILITY & SIMPLIFIED UI",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = PrimaryNavy
                        )
                        Text(
                            text = "Family & Senior-Friendly Mode",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Switch(
                        checked = isSeniorModeEnabled,
                        onCheckedChange = { viewModel.toggleSeniorMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PrimaryNavy
                        ),
                        modifier = Modifier.testTag("senior_mode_switch")
                    )
                }

                Text(
                    text = "Switches the app UI to high-contrast display buttons, plain-language prompts (\"Is this safe?\" instead of technical terminology), and direct one-tap help actions. Perfect for less tech-savvy family members and pairs seamlessly with Guardian Mode.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 18.sp
                    ),
                    color = TextSecondary
                )
            }
        }

        // Emergency Fraud Helplines Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigateToEmergency() }
                .testTag("settings_emergency_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThreatHighRedContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = null,
                            tint = ThreatHighRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "EMERGENCY SCAM RECOVERY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = ThreatHighRed
                        )
                        Text(
                            text = "1930 Helpline & Bank Directory",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "Pre-loaded direct-dial shortcuts for major Indian bank fraud desks, National Cybercrime Helpline (1930), cybercrime.gov.in link, and immediate 6-step action checklist.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 18.sp
                    ),
                    color = TextSecondary
                )
            }
        }

        // Why We're Free & Transparency Model Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onNavigateToWhyFree() }
                .testTag("settings_why_free_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "TRANSPARENCY LAYER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = PrimaryNavy
                        )
                        Text(
                            text = "About PhishLens AI & Transparency Model",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = PrimaryNavyContainer
                    ) {
                        Text(
                            text = "VIEW MODEL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                                fontSize = 10.sp
                            ),
                            color = PrimaryNavy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = "Plain-language explanation of our funding model (self-funded infra, zero ads, zero data sale) so you can trust PhishLens without worrying about a hidden catch.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 18.sp
                    ),
                    color = TextSecondary
                )
            }
        }

        // Security Engine Integration Card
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Security Architecture",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = ThreatSafeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Google Safe Browsing v4",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "Real-time lookup for malware and deceptive links",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Gemini 2.5 Flash Threat Intelligence",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "Deep multimodal chain-of-thought social engineering reasoning",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Cloud Run Proxy Compatible",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "API key isolation architecture with zero-logging guarantee",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Data Storage & Privacy Controls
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
                    text = "Local Storage & Data Controls",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )

                Text(
                    text = "On-device Room database stores only lightweight verdict summaries (verdict level, confidence rating, timestamp). You can wipe all history anytime.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 18.sp
                    ),
                    color = TextSecondary
                )

                OutlinedButton(
                    onClick = { showClearConfirmDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = ThreatHighRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Clear All Local Verdict Records", color = ThreatHighRed, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Legal, Privacy, Compliance & Support Section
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
                    text = "Legal, Privacy & Support",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPrivacyPolicyDialog = true }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Privacy Policy & Zero-Tracking",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTermsDialog = true }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Policy,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Terms of Use & Disclaimer",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDataRetentionDialog = true }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Data Retention Statement",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                                    data = android.net.Uri.parse("mailto:support@phishlens.app")
                                    putExtra(android.content.Intent.EXTRA_SUBJECT, "PhishLens App Support / Feedback")
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Support & Feedback",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "support@phishlens.app",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedButton(
                    onClick = onNavigateToOnboarding,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Replay Feature Walkthrough", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, color = PrimaryNavy)
                }
            }
        }

        // Version Info & Copyright Notice
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "PhishLens AI v1.0.0 Pro",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimary
            )
            Text(
                text = "© 2026 PhishLens AI. All rights reserved.",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                color = TextSecondary
            )
            Text(
                text = "Built with Jetpack Compose & On-Device Anti-Fraud Protection",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily, fontSize = 10.sp),
                color = TextMuted
            )
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(
                    "Clear All Stored Records?",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = { Text("All local verdict logs and statistics will be wiped.", fontFamily = InterFontFamily, color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThreatHighRed),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Confirm Wipe", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary, fontFamily = InterFontFamily)
                }
            },
            shape = RoundedCornerShape(10.dp),
            containerColor = LightCardSurface
        )
    }

    if (showInstructionDialog) {
        DefaultBrowserInstructionDialog(
            onDismissRequest = { showInstructionDialog = false },
            onOpenSettingsClick = {
                val intent = DefaultBrowserHelper.createDefaultBrowserRequestIntent(context)
                context.startActivity(intent)
            }
        )
    }

    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            title = {
                Text(
                    "Privacy Policy & Zero-Tracking",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    "PhishLens is engineered from the ground up for strict privacy compliance:\n\n" +
                    "1. On-Device Processing: Domain extraction, heuristic pattern matching, and URL sanitization occur locally on your device.\n" +
                    "2. In-Memory AI Inspection: Text messages and screenshots shared with PhishLens are processed in ephemeral memory and discarded immediately after analysis.\n" +
                    "3. Zero Data Monetization: We do NOT track users, sell behavioral telemetry, or display advertisements.\n" +
                    "4. Minimal Permissions: No READ_SMS or Call Log permissions requested.",
                    fontFamily = InterFontFamily,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyPolicyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy, contentColor = OnPrimaryNavy),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Close", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            shape = RoundedCornerShape(10.dp),
            containerColor = LightCardSurface
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = {
                Text(
                    "Terms of Use & Disclaimer",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    "PhishLens provides automated threat intelligence and AI-powered risk scoring to assist in identifying phishing and fraud attempts.\n\n" +
                    "• Intelligence Purpose: PhishLens is designed as an advisory shield. Users should remain cautious when acting on financial or personal credentials.\n" +
                    "• Non-Liability: PhishLens and its creators are not liable for direct or indirect losses incurred from cyber fraud or unverified transactions.\n" +
                    "• Emergency Protocol: For active financial scams, immediately contact your bank fraud line and National Cybercrime Helpline 1930.",
                    fontFamily = InterFontFamily,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showTermsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy, contentColor = OnPrimaryNavy),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("I Understand", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            shape = RoundedCornerShape(10.dp),
            containerColor = LightCardSurface
        )
    }

    if (showDataRetentionDialog) {
        AlertDialog(
            onDismissRequest = { showDataRetentionDialog = false },
            title = {
                Text(
                    "Data Retention Statement",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    "• Local Storage Only: Only scan verdicts (verdict category, confidence score, timestamp, domain) are saved in your local Room SQLite database on this device.\n\n" +
                    "• Zero Cloud Database: PhishLens operates without cloud user accounts, remote telemetry databases, or centralized logging.\n\n" +
                    "• User Control: You can clear all local scan history anytime using the 'Clear All Local Verdict Records' button.",
                    fontFamily = InterFontFamily,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showDataRetentionDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNavy, contentColor = OnPrimaryNavy),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Close", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                }
            },
            shape = RoundedCornerShape(10.dp),
            containerColor = LightCardSurface
        )
    }
}
