package com.phishlens.app.ui.guardian

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.model.GuardianAlertLog
import com.phishlens.app.model.GuardianContact
import com.phishlens.app.ui.theme.BorderOutline
import com.phishlens.app.ui.theme.InterFontFamily
import com.phishlens.app.ui.theme.LightBackground
import com.phishlens.app.ui.theme.LightCardSurface
import com.phishlens.app.ui.theme.OnPrimaryNavy
import com.phishlens.app.ui.theme.OnThreatHighRedContainer
import com.phishlens.app.ui.theme.PrimaryNavy
import com.phishlens.app.ui.theme.PrimaryNavyContainer
import com.phishlens.app.ui.theme.TextMuted
import com.phishlens.app.ui.theme.TextPrimary
import com.phishlens.app.ui.theme.TextSecondary
import com.phishlens.app.ui.theme.ThreatHighRed
import com.phishlens.app.ui.theme.ThreatHighRedContainer
import com.phishlens.app.ui.theme.ThreatSafeGreen
import com.phishlens.app.ui.theme.ThreatSafeGreenContainer
import com.phishlens.app.ui.viewmodel.PhishLensViewModel
import com.phishlens.app.util.GuardianAlertHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GuardianSetupScreen(
    viewModel: PhishLensViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val guardianState by viewModel.guardianState.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showManualAddDialog by remember { mutableStateOf(false) }

    // Contact Picker Launcher (Play Store compliant: no broad READ_CONTACTS permission needed)
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        if (uri != null) {
            val contactInfo = GuardianAlertHelper.resolveContactFromUri(context, uri)
            if (contactInfo != null) {
                val (name, phone) = contactInfo
                viewModel.addGuardian(name = name, phone = phone, relationship = "Family/Guardian")
                Toast.makeText(context, "Added $name to Guardian Contacts", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not resolve phone number from contact.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = LightCardSurface,
            border = BorderStroke(1.dp, BorderOutline),
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                    text = "Guardian Protection",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = TextPrimary
                )

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryNavyContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Tab Navigation
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = LightCardSurface,
            contentColor = PrimaryNavy,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = PrimaryNavy,
                    height = 2.dp
                )
            },
            divider = {
                HorizontalDivider(color = BorderOutline)
            }
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = {
                    Text(
                        "My Guardians",
                        fontFamily = InterFontFamily,
                        fontWeight = if (selectedTabIndex == 0) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = {
                    Text(
                        "Protect Family",
                        fontFamily = InterFontFamily,
                        fontWeight = if (selectedTabIndex == 1) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            )
            Tab(
                selected = selectedTabIndex == 2,
                onClick = { selectedTabIndex = 2 },
                text = {
                    Text(
                        "Alert Log",
                        fontFamily = InterFontFamily,
                        fontWeight = if (selectedTabIndex == 2) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            )
        }

        when (selectedTabIndex) {
            0 -> MyGuardiansTab(
                guardianState = guardianState,
                onToggleGuardianMode = { viewModel.toggleGuardianMode(it) },
                onAddFromContacts = { contactPickerLauncher.launch(null) },
                onAddManually = { showManualAddDialog = true },
                onToggleGuardian = { id, enabled -> viewModel.toggleGuardianEnabled(id, enabled) },
                onDeleteGuardian = { id -> viewModel.deleteGuardian(id) },
                onSendTestAlert = { guardian ->
                    val testAlert = GuardianAlertHelper.formatPrivacySafeAlert(
                        threatCategory = "Test Safety Check",
                        timestamp = System.currentTimeMillis()
                    )
                    val intent = GuardianAlertHelper.createSmsIntent(guardian.phoneNumber, testAlert)
                    context.startActivity(intent)
                }
            )
            1 -> ReverseModeTab(
                guardianState = guardianState,
                onToggleReverseMode = { active, name -> viewModel.toggleReverseMode(active, name) }
            )
            2 -> AlertLogTab(
                alertLogs = guardianState.alertLogs,
                onClearLogs = { viewModel.clearGuardianAlertLogs() }
            )
        }
    }

    if (showManualAddDialog) {
        ManualAddGuardianDialog(
            onDismiss = { showManualAddDialog = false },
            onConfirm = { name, phone, relationship ->
                viewModel.addGuardian(name, phone, relationship)
                showManualAddDialog = false
            }
        )
    }
}

@Composable
private fun MyGuardiansTab(
    guardianState: com.phishlens.app.model.GuardianModeState,
    onToggleGuardianMode: (Boolean) -> Unit,
    onAddFromContacts: () -> Unit,
    onAddManually: () -> Unit,
    onToggleGuardian: (id: String, enabled: Boolean) -> Unit,
    onDeleteGuardian: (id: String) -> Unit,
    onSendTestAlert: (GuardianContact) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Master Toggle Card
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Enable Guardian Mode",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = if (guardianState.isGuardianModeEnabled) "Active: Ready to alert trusted contacts on high-risk scams." else "Disabled: No alerts will be prepared.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                            color = if (guardianState.isGuardianModeEnabled) ThreatSafeGreen else TextSecondary
                        )
                    }

                    Switch(
                        checked = guardianState.isGuardianModeEnabled,
                        onCheckedChange = onToggleGuardianMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PrimaryNavy
                        ),
                        modifier = Modifier.testTag("guardian_mode_master_switch")
                    )
                }
            }
        }

        // Privacy Guarantee Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp)),
                color = ThreatSafeGreenContainer,
                border = BorderStroke(1.dp, ThreatSafeGreen.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = ThreatSafeGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Privacy-First Alert Policy",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = ThreatSafeGreen
                        )
                    }

                    Text(
                        text = "🔒 What gets shared: Only the threat level (\"Dangerous\"), the scam category, and a timestamp.\n\n🛡️ What is NEVER shared: Raw message text, photos, sender numbers, or full URLs are strictly never transmitted. Alerts open in your SMS app for explicit review.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 18.sp
                        ),
                        color = Color(0xFF14532D)
                    )
                }
            }
        }

        // Add Contacts Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddFromContacts,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_contact_picker_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryNavy,
                        contentColor = OnPrimaryNavy
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Contacts,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Contact", style = MaterialTheme.typography.labelMedium.copy(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold))
                }

                OutlinedButton(
                    onClick = onAddManually,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_manual_guardian_button"),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderOutline)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Manual", color = PrimaryNavy, style = MaterialTheme.typography.labelMedium.copy(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold))
                }
            }
        }

        // Guardians List Header
        item {
            Text(
                text = "CONFIGURED GUARDIANS (${guardianState.guardians.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    fontSize = 11.sp
                ),
                color = TextMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (guardianState.guardians.isEmpty()) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryNavyContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupervisorAccount,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = "No Guardians Added Yet",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "Add a trusted family member or close friend who can be notified if an active dangerous scam is intercepted on this phone.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(guardianState.guardians, key = { it.id }) { guardian ->
                GuardianContactItem(
                    guardian = guardian,
                    onToggle = { enabled -> onToggleGuardian(guardian.id, enabled) },
                    onDelete = { onDeleteGuardian(guardian.id) },
                    onTestAlert = { onSendTestAlert(guardian) }
                )
            }
        }
    }
}

@Composable
private fun GuardianContactItem(
    guardian: GuardianContact,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onTestAlert: () -> Unit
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
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                        Text(
                            text = guardian.name.take(2).uppercase(),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PrimaryNavy
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = guardian.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "${guardian.relationshipLabel} • ${guardian.phoneNumber}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary
                        )
                    }
                }

                Switch(
                    checked = guardian.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PrimaryNavy
                    )
                )
            }

            HorizontalDivider(color = BorderOutline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onTestAlert,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = PrimaryNavy,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Test SMS", color = PrimaryNavy, style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold))
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = ThreatHighRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReverseModeTab(
    guardianState: com.phishlens.app.model.GuardianModeState,
    onToggleReverseMode: (Boolean, String) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryNavyContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FamilyRestroom,
                                contentDescription = null,
                                tint = PrimaryNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Protect Family Members",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = "Set up PhishLens on an elderly parent or family member's device so that you receive an automated SMS notice whenever a dangerous phishing link or scam is caught on their phone.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 18.sp
                        ),
                        color = TextSecondary
                    )
                }
            }
        }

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
                        text = "3-Step Setup Instructions",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )

                    SetupStepRow(
                        number = "1",
                        title = "Install PhishLens on their phone",
                        description = "Download and open PhishLens on your parent/relative's Android phone."
                    )

                    SetupStepRow(
                        number = "2",
                        title = "Enable Guardian Mode on their device",
                        description = "Open Guardian Mode and add YOUR phone number as their trusted guardian."
                    )

                    SetupStepRow(
                        number = "3",
                        title = "Automatic Scam Protection",
                        description = "When a dangerous smishing or toll scam is intercepted, PhishLens prompts them with a 1-tap SMS to notify you immediately."
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            val shareText = "Hi! I recommend installing PhishLens for anti-phishing protection on your phone. In the app settings, you can add me as your Guardian so I can help protect you from scam links."
                            val shareIntent = GuardianAlertHelper.createShareAlertIntent(shareText)
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = OnPrimaryNavy
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share Setup Instructions via SMS", style = MaterialTheme.typography.labelMedium.copy(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupStepRow(
    number: String,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = PrimaryNavyContainer,
            modifier = Modifier.size(22.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = PrimaryNavy
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    lineHeight = 16.sp
                ),
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun AlertLogTab(
    alertLogs: List<GuardianAlertLog>,
    onClearLogs: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TRANSPARENCY LOG (${alertLogs.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        fontSize = 11.sp
                    ),
                    color = TextMuted
                )

                if (alertLogs.isNotEmpty()) {
                    TextButton(onClick = onClearLogs) {
                        Text("Clear Log", color = ThreatHighRed, style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }

        if (alertLogs.isEmpty()) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No Alerts Dispatched Yet",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "When Guardian Mode prepares an alert for your trusted contacts, a local record will appear here for full audit transparency.",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(alertLogs, key = { it.id }) { log ->
                AlertLogItem(log = log)
            }
        }
    }
}

@Composable
private fun AlertLogItem(log: GuardianAlertLog) {
    val dateStr = remember(log.timestamp) {
        SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault()).format(Date(log.timestamp))
    }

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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = ThreatHighRedContainer
                ) {
                    Text(
                        text = log.verdictLevel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = OnThreatHighRedContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = TextMuted
                )
            }

            Text(
                text = "Recipient: ${log.recipientName} (${log.recipientPhone})",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = TextPrimary
            )

            Text(
                text = "Category: ${log.threatCategory}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                color = TextSecondary
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp)),
                color = LightBackground,
                border = BorderStroke(1.dp, BorderOutline)
            ) {
                Text(
                    text = log.alertTextSummary,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = TextSecondary,
                    modifier = Modifier.padding(8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ManualAddGuardianDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, phone: String, relationship: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("Family") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
            color = LightCardSurface,
            border = BorderStroke(1.dp, BorderOutline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Add Trusted Guardian",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Contact Name", fontFamily = InterFontFamily) },
                    placeholder = { Text("e.g. Sarah (Daughter)", fontFamily = InterFontFamily) },
                    modifier = Modifier.fillMaxWidth().testTag("guardian_name_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderOutline,
                        focusedBorderColor = PrimaryNavy
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number", fontFamily = InterFontFamily) },
                    placeholder = { Text("e.g. +1 555-0199", fontFamily = InterFontFamily) },
                    modifier = Modifier.fillMaxWidth().testTag("guardian_phone_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderOutline,
                        focusedBorderColor = PrimaryNavy
                    )
                )

                OutlinedTextField(
                    value = relationship,
                    onValueChange = { relationship = it },
                    label = { Text("Relationship Tag", fontFamily = InterFontFamily) },
                    placeholder = { Text("e.g. Parent, Child, Spouse, Friend", fontFamily = InterFontFamily) },
                    modifier = Modifier.fillMaxWidth().testTag("guardian_relationship_input"),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderOutline,
                        focusedBorderColor = PrimaryNavy
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary, fontFamily = InterFontFamily)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank() && phone.isNotBlank()) {
                                onConfirm(name, phone, relationship)
                            }
                        },
                        enabled = name.isNotBlank() && phone.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryNavy,
                            contentColor = OnPrimaryNavy
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("save_guardian_button")
                    ) {
                        Text("Save Guardian", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
