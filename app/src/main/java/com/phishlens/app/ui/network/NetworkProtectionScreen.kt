package com.phishlens.app.ui.network

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.data.repository.MessageProtectionState
import com.phishlens.app.model.NetworkBlockEvent
import com.phishlens.app.ui.theme.AccentTeal
import com.phishlens.app.ui.theme.AccentTealContainer
import com.phishlens.app.ui.theme.BorderOutline
import com.phishlens.app.ui.theme.InterFontFamily
import com.phishlens.app.ui.theme.LightBackground
import com.phishlens.app.ui.theme.LightCardSurface
import com.phishlens.app.ui.theme.OnPrimaryNavy
import com.phishlens.app.ui.theme.OnThreatHighRedContainer
import com.phishlens.app.ui.theme.OnThreatSafeGreenContainer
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkProtectionScreen(
    viewModel: PhishLensViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val protectionState by viewModel.networkProtectionState.collectAsStateWithLifecycle()
    val messageState by viewModel.messageProtectionState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.refreshNotificationProtectionState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Real-Time Network Shield",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "On-Device Safe Link Protection",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp
                            ),
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("network_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.syncNetworkBlocklist() },
                        modifier = Modifier.testTag("sync_blocklist_button")
                    ) {
                        if (protectionState.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = PrimaryNavy
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Sync Threat Blocklist",
                                tint = PrimaryNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightBackground
                )
            )
        },
        containerColor = LightBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Explainer Banner
            item {
                ExplainerBanner()
            }

            // 2. Master Hero Toggle Card
            item {
                ProtectionMasterCard(
                    isEnabled = protectionState.isEnabled,
                    onToggle = { enable ->
                        viewModel.setNetworkProtectionEnabled(enable)
                    }
                )
            }

            // 3. Messaging App Scam Guard Card
            item {
                MessagingAppProtectionCard(
                    state = messageState,
                    onEnableNotificationAccess = {
                        viewModel.openNotificationListenerSettings()
                    }
                )
            }

            // 4. Live Protection Stats Grid
            item {
                LiveStatsDashboard(
                    stats = protectionState.stats,
                    blocklistCount = protectionState.blocklistCount
                )
            }

            // 5. Most Recently Blocked Threat Card
            if (!protectionState.stats.lastBlockedDomain.isNullOrBlank()) {
                item {
                    RecentBlockedThreatCard(
                        domain = protectionState.stats.lastBlockedDomain ?: "",
                        category = protectionState.stats.lastBlockedCategory ?: "Phishing Threat",
                        timestamp = protectionState.stats.lastBlockedTimestamp ?: System.currentTimeMillis()
                    )
                }
            }

            // 6. Interactive Live Test Tool
            item {
                LiveThreatTestCard(
                    onRunTest = { domain ->
                        viewModel.simulateThreatBlock(domain)
                    }
                )
            }

            // 7. Live Network Inspection Feed Header
            item {
                Text(
                    text = "LIVE CONNECTION ACTIVITY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        fontSize = 11.sp
                    ),
                    color = TextMuted,
                    modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                )
            }

            if (protectionState.recentEvents.isEmpty()) {
                item {
                    EmptyActivityCard(isEnabled = protectionState.isEnabled)
                }
            } else {
                items(
                    items = protectionState.recentEvents.take(15),
                    key = { it.id }
                ) { event ->
                    ConnectionEventRow(event = event)
                }
            }

            // 8. Privacy & Battery Transparency Note
            item {
                PrivacyTransparencyCard()
            }
        }
    }
}

@Composable
private fun ExplainerBanner() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)),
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
                    text = "100% Local On-Device Inspection",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "Destination domains are verified against threat databases locally without remote VPN routing.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun ProtectionMasterCard(
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val isActive = isEnabled
    val shieldColor by animateColorAsState(
        targetValue = if (isActive) ThreatSafeGreen else TextMuted,
        animationSpec = tween(200), label = "shieldColor"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .testTag("protection_master_card"),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) ThreatSafeGreenContainer else PrimaryNavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Default.Shield else Icons.Default.Block,
                            contentDescription = null,
                            tint = shieldColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Real-Time Protection",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) ThreatSafeGreen else TextMuted)
                            )
                            Text(
                                text = if (isActive) "Active & Shielding" else "Protection Paused",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (isActive) ThreatSafeGreen else TextMuted
                            )
                        }
                    }
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryNavy,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = BorderOutline
                    ),
                    modifier = Modifier.testTag("protection_toggle_switch")
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp)),
                color = LightBackground,
                border = BorderStroke(1.dp, BorderOutline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isActive)
                            "Local DNS filter is active. Outbound connections are matched against safe browsing lists."
                        else
                            "Turn on real-time protection to block malicious connections before your phone sends data.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 16.sp
                        ),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveStatsDashboard(
    stats: com.phishlens.app.model.NetworkStats,
    blocklistCount: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard(
                modifier = Modifier.weight(1f),
                title = "Checked Today",
                value = "${stats.connectionsCheckedToday}",
                icon = Icons.Default.CheckCircle,
                tint = PrimaryNavy,
                containerColor = PrimaryNavyContainer
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                title = "Blocked Today",
                value = "${stats.threatsBlockedToday}",
                icon = Icons.Default.Block,
                tint = ThreatHighRed,
                containerColor = ThreatHighRedContainer
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                title = "All-Time Blocked",
                value = "${stats.threatsBlockedAllTime}",
                icon = Icons.Default.Shield,
                tint = ThreatSafeGreen,
                containerColor = ThreatSafeGreenContainer
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp)),
            color = LightCardSurface,
            border = BorderStroke(1.dp, BorderOutline),
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Threat Blocklist Database",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )
                }
                Text(
                    text = "$blocklistCount signatures",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = PrimaryNavy
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    containerColor: Color
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(10.dp)),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                ),
                color = TextPrimary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                ),
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RecentBlockedThreatCard(
    domain: String,
    category: String,
    timestamp: Long
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)),
        color = ThreatHighRedContainer,
        border = BorderStroke(1.dp, ThreatHighRed.copy(alpha = 0.3f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = ThreatHighRed,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Most Recent Interception",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = ThreatHighRed
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp)),
                color = LightCardSurface,
                border = BorderStroke(1.dp, ThreatHighRed.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = domain,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp
                        ),
                        color = ThreatHighRed
                    )
                    Text(
                        text = "Flagged: $category",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 16.sp
                        ),
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Blocked by On-Device Domain Shield",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                    color = ThreatHighRed
                )
                Text(
                    text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp)),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    ),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun LiveThreatTestCard(onRunTest: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Simulate Threat Block",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )
            }

            Text(
                text = "Simulate outbound requests to known phishing domains to verify real-time interception and alerts.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    lineHeight = 16.sp
                ),
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onRunTest("usps-redelivery-notice.xyz") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, BorderOutline)
                ) {
                    Text(
                        "Test USPS Smishing",
                        fontSize = 11.sp,
                        fontFamily = InterFontFamily,
                        color = TextPrimary
                    )
                }

                OutlinedButton(
                    onClick = { onRunTest("chase-security-restore.vip") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, BorderOutline)
                ) {
                    Text(
                        "Test Bank Phishing",
                        fontSize = 11.sp,
                        fontFamily = InterFontFamily,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectionEventRow(event: NetworkBlockEvent) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (event.isBlocked) ThreatHighRed else ThreatSafeGreen)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = event.domain,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = if (event.isBlocked) event.category else "Safe / Allowed Connection",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 14.sp
                        ),
                        color = if (event.isBlocked) ThreatHighRed else TextSecondary,
                        maxLines = 1
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (event.isBlocked) ThreatHighRedContainer else ThreatSafeGreenContainer
                ) {
                    Text(
                        text = if (event.isBlocked) "BLOCKED" else "PASSED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                            fontSize = 9.sp
                        ),
                        color = if (event.isBlocked) ThreatHighRed else ThreatSafeGreen,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(event.timestamp)),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun EmptyActivityCard(isEnabled: Boolean) {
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = if (isEnabled) ThreatSafeGreen else TextMuted,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = if (isEnabled) "Shield is actively listening..." else "Protection is currently paused",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimary
            )
            Text(
                text = if (isEnabled)
                    "Connection requests and link analysis events will be inspected and logged here in real time."
                else
                    "Enable Real-Time Protection above to start filtering suspicious links and domains.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    lineHeight = 16.sp
                ),
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun PrivacyTransparencyCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Privacy & Technical Design",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimary
            )

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "100% On-Device Protection: Destination links and message content are evaluated locally on your device with zero remote proxy servers.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = null,
                    tint = ThreatSafeGreen,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Zero Battery & Network Friction: Lightweight heuristic checks without continuous VPN loops maintain full system performance.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun MessagingAppProtectionCard(
    state: MessageProtectionState,
    onEnableNotificationAccess: () -> Unit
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (state.isNotificationListenerEnabled) ThreatSafeGreenContainer else PrimaryNavyContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = if (state.isNotificationListenerEnabled) ThreatSafeGreen else PrimaryNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Messaging App Scam Guard",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "WhatsApp • Telegram • Instagram • SMS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp
                        ),
                        color = PrimaryNavy
                    )
                }
            }

            Text(
                text = "Android delivers messaging notifications for preview. Enable Notification Access so PhishLens can inspect incoming links and scam alerts in real-time.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    lineHeight = 16.sp
                ),
                color = TextSecondary
            )

            if (state.isNotificationListenerEnabled) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                    color = ThreatSafeGreenContainer,
                    border = BorderStroke(1.dp, ThreatSafeGreen.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = ThreatSafeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Active & Inspecting Incoming Messages",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = ThreatSafeGreen
                            )
                            Text(
                                text = "Scanned Today: ${state.messagesScannedToday} • Threats Blocked: ${state.threatsDetectedToday}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = InterFontFamily,
                                    lineHeight = 15.sp
                                ),
                                color = OnThreatSafeGreenContainer
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                    color = ThreatSuspiciousAmberContainer,
                    border = BorderStroke(1.dp, ThreatSuspiciousAmber.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ThreatSuspiciousAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Notification Access Required",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = ThreatSuspiciousAmber
                            )
                        }
                        Text(
                            text = "To protect messages arriving in WhatsApp, Telegram, and SMS, enable 'PhishLens Message Guard' in Android Settings.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                lineHeight = 16.sp
                            ),
                            color = TextSecondary
                        )
                        Button(
                            onClick = onEnableNotificationAccess,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryNavy,
                                contentColor = OnPrimaryNavy
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("enable_notification_access_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "Enable Notification Access",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
