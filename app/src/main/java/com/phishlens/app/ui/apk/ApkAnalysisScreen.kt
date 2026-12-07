package com.phishlens.app.ui.apk

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.ui.theme.BorderOutline
import com.phishlens.app.ui.theme.InterFontFamily
import com.phishlens.app.ui.theme.LightBackground
import com.phishlens.app.ui.theme.LightCardSurface
import com.phishlens.app.ui.theme.OnPrimaryNavy
import com.phishlens.app.ui.theme.OnThreatHighRedContainer
import com.phishlens.app.ui.theme.OnThreatSuspiciousAmberContainer
import com.phishlens.app.ui.theme.PrimaryNavy
import com.phishlens.app.ui.theme.PrimaryNavyContainer
import com.phishlens.app.ui.theme.TextMuted
import com.phishlens.app.ui.theme.TextPrimary
import com.phishlens.app.ui.theme.TextSecondary
import com.phishlens.app.ui.theme.ThreatHighRed
import com.phishlens.app.ui.theme.ThreatHighRedContainer
import com.phishlens.app.ui.theme.ThreatSuspiciousAmber
import com.phishlens.app.ui.theme.ThreatSuspiciousAmberContainer
import com.phishlens.app.ui.viewmodel.PhishLensViewModel

@Composable
fun ApkAnalysisScreen(
    viewModel: PhishLensViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToResult: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sharedApkUri by viewModel.sharedApkUri.collectAsStateWithLifecycle()
    val apkData by viewModel.apkAnalysisData.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val analysisStep by viewModel.analysisStep.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.handleSharedApkUri(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onNavigateBack,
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
                text = "APK Sideload Inspector",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                ),
                color = TextPrimary
            )
        }

        // Explainer Banner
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = PrimaryNavy,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Inspect shared or downloaded .apk installation files before installing. Detects hidden trojans, app brand spoofing, and dangerous permission requests.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = InterFontFamily,
                        lineHeight = 16.sp
                    ),
                    color = TextSecondary
                )
            }
        }

        // File Selection Section
        if (apkData == null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, BorderOutline, RoundedCornerShape(10.dp))
                    .clickable { filePickerLauncher.launch("*/*") }
                    .testTag("apk_select_file_card"),
                color = LightCardSurface,
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryNavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileOpen,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Text(
                        text = "Select an .APK File to Inspect",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )

                    Text(
                        text = "Tap to pick an .apk file from your Downloads folder or Files app",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                        color = TextSecondary
                    )

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("*/*") },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderOutline)
                    ) {
                        Text(
                            "Browse Files",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PrimaryNavy
                        )
                    }
                }
            }
        } else {
            // Selected APK Information Card
            apkData?.let { data ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)),
                    color = LightCardSurface,
                    border = BorderStroke(1.dp, BorderOutline),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (data.appIconBitmap != null) {
                                Image(
                                    bitmap = data.appIconBitmap.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PrimaryNavyContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Android,
                                        contentDescription = null,
                                        tint = PrimaryNavy,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = data.declaredAppName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = data.packageName,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                    color = TextSecondary
                                )
                                Text(
                                    text = "Version: ${data.versionName} • ${data.fileSizeFormatted}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                    color = TextMuted
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.clearSharedIntake() },
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, BorderOutline)
                            ) {
                                Text(
                                    text = "Change",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = PrimaryNavy
                                )
                            }
                        }

                        // App Impersonation Warning Banner
                        if (data.isImpersonatingKnownApp) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ThreatHighRedContainer,
                                border = BorderStroke(1.dp, ThreatHighRed.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = ThreatHighRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "App Brand Spoofing Warning",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = OnThreatHighRedContainer
                                            )
                                        )
                                        Text(
                                            text = "Declared title claims to be ${data.impersonatedAppName ?: "official app"}, but package name is '${data.packageName}'. Common trojan vector!",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                            color = OnThreatHighRedContainer
                                        )
                                    }
                                }
                            }
                        }

                        // High-Risk Permissions Summary
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "High-Risk Permissions Requested (${data.highRiskPermissions.size}):",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary
                            )

                            if (data.highRiskPermissions.isNotEmpty()) {
                                data.highRiskPermissions.forEach { perm ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = ThreatSuspiciousAmberContainer,
                                        border = BorderStroke(1.dp, ThreatSuspiciousAmber.copy(alpha = 0.2f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = perm,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = InterFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp
                                            ),
                                            color = OnThreatSuspiciousAmberContainer,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "No critical trojan/keylogger permissions requested.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                    color = TextMuted
                                )
                            }
                        }

                        Text(
                            text = "Total permissions requested: ${data.requestedPermissions.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Error message banner
        AnimatedVisibility(visible = errorMessage != null) {
            errorMessage?.let { err ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                    color = ThreatHighRedContainer,
                    border = BorderStroke(1.dp, ThreatHighRed.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                        color = ThreatHighRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Action Button
        Button(
            onClick = {
                viewModel.analyzeApkFile(onComplete = onNavigateToResult)
            },
            enabled = (apkData != null || sharedApkUri != null) && !isAnalyzing,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("apk_analyze_button"),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryNavy,
                contentColor = OnPrimaryNavy
            )
        ) {
            if (isAnalyzing) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = OnPrimaryNavy,
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = if (analysisStep.isNotBlank()) analysisStep else "Inspecting APK...",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Scan APK with AI Security Engine",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}
