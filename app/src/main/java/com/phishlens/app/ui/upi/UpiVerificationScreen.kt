package com.phishlens.app.ui.upi

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phishlens.app.model.ThreatSeverity
import com.phishlens.app.model.UpiCheckStatus
import com.phishlens.app.model.UpiPayload
import com.phishlens.app.model.UpiVerificationCheckItem
import com.phishlens.app.model.UpiVerificationResult
import com.phishlens.app.model.VerdictLevel
import com.phishlens.app.ui.theme.BrandBlue
import com.phishlens.app.ui.theme.BrandBlueContainer
import com.phishlens.app.ui.theme.OnBrandBlue
import com.phishlens.app.ui.theme.OnBrandBlueContainer
import com.phishlens.app.ui.theme.OnThreatHighRedContainer
import com.phishlens.app.ui.theme.OnThreatSafeGreenContainer
import com.phishlens.app.ui.theme.OnThreatSuspiciousAmberContainer
import com.phishlens.app.ui.theme.SecondaryContainerBlue
import com.phishlens.app.ui.theme.SurfaceVariantMuted
import com.phishlens.app.ui.theme.TextMuted
import com.phishlens.app.ui.theme.TextSecondary
import com.phishlens.app.ui.theme.ThreatHighRed
import com.phishlens.app.ui.theme.ThreatHighRedContainer
import com.phishlens.app.ui.theme.ThreatSafeGreen
import com.phishlens.app.ui.theme.ThreatSafeGreenContainer
import com.phishlens.app.ui.theme.ThreatSuspiciousAmber
import com.phishlens.app.ui.theme.ThreatSuspiciousAmberContainer
import com.phishlens.app.ui.viewmodel.AnalysisProgressState
import com.phishlens.app.ui.viewmodel.PhishLensViewModel
import com.phishlens.app.util.UpiVerificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpiVerificationScreen(
    viewModel: PhishLensViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val analysisStep by viewModel.analysisStep.collectAsStateWithLifecycle()
    val currentUpiResult by viewModel.currentUpiResult.collectAsStateWithLifecycle()
    val pendingPayload by viewModel.pendingUpiPayload.collectAsStateWithLifecycle()
    val isSubmittingReport by viewModel.isSubmittingScamReport.collectAsStateWithLifecycle()
    val reportSuccessMsg by viewModel.scamReportSuccess.collectAsStateWithLifecycle()

    var vpaInput by remember { mutableStateOf("") }
    var payeeNameInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var contextInput by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }

    // Prepopulate from pending payload if routed from QR Scanner
    LaunchedEffect(pendingPayload) {
        pendingPayload?.let { payload ->
            vpaInput = payload.vpa
            payeeNameInput = payload.payeeName ?: ""
            amountInput = payload.amount ?: ""
            contextInput = payload.transactionNote ?: ""
        }
    }

    LaunchedEffect(reportSuccessMsg) {
        reportSuccessMsg?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    ScaffoldWrapper(
        onNavigateBack = {
            if (currentUpiResult != null) {
                viewModel.resetAnalysisState()
            }
            onNavigateBack()
        }
    ) { paddingModifier ->
        LazyColumn(
            modifier = paddingModifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Dynamic view: If result is present, display rich verdict breakdown; otherwise show input form
            if (currentUpiResult != null) {
                item {
                    UpiResultContent(
                        result = currentUpiResult!!,
                        onReportScamClick = { showReportDialog = true },
                        onCheckAnotherClick = {
                            viewModel.resetAnalysisState()
                            vpaInput = ""
                            payeeNameInput = ""
                            amountInput = ""
                            contextInput = ""
                        }
                    )
                }
            } else {
                // Input Mode: Analysis In-Progress Indicator
                if (isAnalyzing) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp)),
                            color = BrandBlueContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = BrandBlue,
                                    modifier = Modifier.size(36.dp),
                                    strokeWidth = 3.dp
                                )
                                Text(
                                    text = "Verifying UPI ID & Recipient...",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = OnBrandBlueContainer
                                )
                                Text(
                                    text = analysisStep.ifEmpty { "Evaluating handle structure and community threat intelligence..." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnBrandBlueContainer
                                )
                            }
                        }
                    }
                }

                // Input Header Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp)),
                        color = Color.White,
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(BrandBlueContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CurrencyRupee,
                                        contentDescription = null,
                                        tint = BrandBlue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Verify UPI ID",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Screen VPAs against scam databases before paying",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            // VPA Input Field
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = vpaInput,
                                    onValueChange = { vpaInput = it },
                                    label = { Text("UPI ID / VPA (e.g. name@bank)") },
                                    placeholder = { Text("merchant@okhdfcbank") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("upi_vpa_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandBlue,
                                        unfocusedBorderColor = Color(0xFFE2E8F0),
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC)
                                    ),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalance,
                                            contentDescription = null,
                                            tint = BrandBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (vpaInput.isNotBlank()) {
                                                IconButton(onClick = { vpaInput = "" }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Clear,
                                                        contentDescription = "Clear",
                                                        tint = TextMuted
                                                    )
                                                }
                                            } else {
                                                IconButton(
                                                    onClick = {
                                                        clipboardManager.getText()?.text?.let { clip ->
                                                            vpaInput = clip.trim()
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ContentPaste,
                                                        contentDescription = "Paste",
                                                        tint = BrandBlue
                                                    )
                                                }
                                            }
                                        }
                                    }
                                )

                                // Live format helper indicator
                                if (vpaInput.isNotBlank()) {
                                    val check = remember(vpaInput) {
                                        UpiVerificationHelper.validateVpaFormat(vpaInput)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = when (check.status) {
                                                UpiCheckStatus.PASS -> Icons.Default.CheckCircle
                                                UpiCheckStatus.WARN -> Icons.Default.Warning
                                                UpiCheckStatus.FAIL -> Icons.Default.Cancel
                                            },
                                            contentDescription = null,
                                            tint = when (check.status) {
                                                UpiCheckStatus.PASS -> ThreatSafeGreen
                                                UpiCheckStatus.WARN -> ThreatSuspiciousAmber
                                                UpiCheckStatus.FAIL -> ThreatHighRed
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = check.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (check.status) {
                                                UpiCheckStatus.PASS -> ThreatSafeGreen
                                                UpiCheckStatus.WARN -> ThreatSuspiciousAmber
                                                UpiCheckStatus.FAIL -> ThreatHighRed
                                            }
                                        )
                                    }
                                }
                            }

                            // Optional Payee Name Field
                            OutlinedTextField(
                                value = payeeNameInput,
                                onValueChange = { payeeNameInput = it },
                                label = { Text("Payee Name (Optional)") },
                                placeholder = { Text("e.g. Maharashtra State Electricity") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upi_payee_name_input"),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandBlue,
                                    unfocusedBorderColor = Color(0xFFE2E8F0),
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC)
                                )
                            )

                            // Optional Amount & Note row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = amountInput,
                                    onValueChange = { amountInput = it },
                                    label = { Text("Amount ₹") },
                                    placeholder = { Text("500") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.4f)
                                        .testTag("upi_amount_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandBlue,
                                        unfocusedBorderColor = Color(0xFFE2E8F0),
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC)
                                    )
                                )

                                OutlinedTextField(
                                    value = contextInput,
                                    onValueChange = { contextInput = it },
                                    label = { Text("Note / Context") },
                                    placeholder = { Text("e.g. Overdue bill payment") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.6f)
                                        .testTag("upi_context_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandBlue,
                                        unfocusedBorderColor = Color(0xFFE2E8F0),
                                        focusedContainerColor = Color(0xFFF8FAFC),
                                        unfocusedContainerColor = Color(0xFFF8FAFC)
                                    )
                                )
                            }

                            // Verify Button
                            Button(
                                onClick = {
                                    if (vpaInput.isNotBlank()) {
                                        val payload = UpiPayload(
                                            vpa = vpaInput.trim(),
                                            payeeName = payeeNameInput.trim().ifEmpty { null },
                                            amount = amountInput.trim().ifEmpty { null },
                                            transactionNote = contextInput.trim().ifEmpty { null },
                                            contextMessage = contextInput.trim().ifEmpty { null }
                                        )
                                        viewModel.verifyUpi(payload)
                                    }
                                },
                                enabled = vpaInput.isNotBlank() && !isAnalyzing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("verify_upi_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandBlue,
                                    contentColor = OnBrandBlue
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Verify UPI ID & Recipient",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Test Scenarios (1-Tap Demos)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "TRY QUICK TEST SCENARIOS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        UpiScenarioCard(
                            title = "🚨 Fake Electricity Bill VPA",
                            vpa = "electricity.bill.desk@ybl",
                            payee = "Ramesh Kumar (Personal Account)",
                            note = "URGENT MSEB Power Cut Bill Payment",
                            threatBadge = "18 Scam Reports",
                            badgeColor = ThreatHighRed,
                            onClick = {
                                vpaInput = "electricity.bill.desk@ybl"
                                payeeNameInput = "Ramesh Kumar"
                                amountInput = "840"
                                contextInput = "Urgent electricity bill clearance"
                            }
                        )

                        UpiScenarioCard(
                            title = "⚠️ OLX 'Scan to Receive' Trap",
                            vpa = "olx.buyer.advance@ibl",
                            payee = "Buyer Advance Payment",
                            note = "Scan QR & enter PIN to receive ₹5000",
                            threatBadge = "Reverse Debit Trap",
                            badgeColor = ThreatSuspiciousAmber,
                            onClick = {
                                vpaInput = "olx.buyer.advance@ibl"
                                payeeNameInput = "Buyer Advance Payment"
                                amountInput = "5000"
                                contextInput = "Scan QR to receive money into account"
                            }
                        )

                        UpiScenarioCard(
                            title = "🛡️ Legitimate Bank Handle",
                            vpa = "support@okhdfcbank",
                            payee = "Verified Payment Support",
                            note = "Subscription renewal",
                            threatBadge = "Clean Record",
                            badgeColor = ThreatSafeGreen,
                            onClick = {
                                vpaInput = "support@okhdfcbank"
                                payeeNameInput = "Verified Payment Support"
                                amountInput = "299"
                                contextInput = "Subscription payment"
                            }
                        )
                    }
                }

                // Educational Security Guidelines Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp)),
                        color = Color(0xFFF1F5F9)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = BrandBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Golden Rules of UPI Security",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            UpiRuleRow("1. UPI PIN is ONLY entered to SEND money, never to receive money or refunds.")
                            UpiRuleRow("2. Scanning a QR code ALWAYS debits money from your account.")
                            UpiRuleRow("3. Always inspect the bank-registered payee name displayed inside your UPI app before approving.")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Scam Reporting BottomSheet / Modal Dialog
    if (showReportDialog && currentUpiResult != null) {
        ReportUpiScamDialog(
            vpa = currentUpiResult!!.payload.vpa,
            isSubmitting = isSubmittingReport,
            onDismiss = { showReportDialog = false },
            onSubmit = { category, notes ->
                viewModel.reportUpiScam(
                    vpa = currentUpiResult!!.payload.vpa,
                    category = category,
                    notes = notes
                ) {
                    showReportDialog = false
                }
            }
        )
    }
}

@Composable
private fun UpiResultContent(
    result: UpiVerificationResult,
    onReportScamClick: () -> Unit,
    onCheckAnotherClick: () -> Unit
) {
    var isReasoningExpanded by remember { mutableStateOf(false) }

    val verdictColor = when (result.verdict) {
        VerdictLevel.HIGH_RISK -> ThreatHighRed
        VerdictLevel.SUSPICIOUS -> ThreatSuspiciousAmber
        VerdictLevel.SAFE -> ThreatSafeGreen
        VerdictLevel.INFORMATIONAL -> BrandBlue
    }

    val verdictContainerColor = when (result.verdict) {
        VerdictLevel.HIGH_RISK -> ThreatHighRedContainer
        VerdictLevel.SUSPICIOUS -> ThreatSuspiciousAmberContainer
        VerdictLevel.SAFE -> ThreatSafeGreenContainer
        VerdictLevel.INFORMATIONAL -> BrandBlueContainer
    }

    val onVerdictContainerColor = when (result.verdict) {
        VerdictLevel.HIGH_RISK -> OnThreatHighRedContainer
        VerdictLevel.SUSPICIOUS -> OnThreatSuspiciousAmberContainer
        VerdictLevel.SAFE -> OnThreatSafeGreenContainer
        VerdictLevel.INFORMATIONAL -> OnBrandBlueContainer
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // Big Verdict Hero Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .testTag("upi_verdict_banner"),
            color = verdictContainerColor
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = verdictColor
                    ) {
                        Text(
                            text = when (result.verdict) {
                                VerdictLevel.HIGH_RISK -> "DO NOT PAY"
                                VerdictLevel.SUSPICIOUS -> "CAUTION"
                                VerdictLevel.SAFE -> "VERIFIED"
                                VerdictLevel.INFORMATIONAL -> "INFORMATIONAL"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = "${result.confidenceScore}% Confidence",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = onVerdictContainerColor
                    )
                }

                Text(
                    text = result.summaryTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        lineHeight = 28.sp
                    ),
                    color = onVerdictContainerColor
                )

                Text(
                    text = result.briefExplanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = onVerdictContainerColor
                )
            }
        }

        // Target VPA & Payee Summary Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = Color.White,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "TARGET UPI DETAILS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = TextMuted
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SecondaryContainerBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = result.payload.vpa,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!result.payload.payeeName.isNullOrBlank()) {
                            Text(
                                text = "Payee: ${result.payload.payeeName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (!result.payload.amount.isNullOrBlank() || !result.payload.transactionNote.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceVariantMuted)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (!result.payload.amount.isNullOrBlank()) {
                            Column {
                                Text("Amount", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    "₹${result.payload.amount}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (!result.payload.transactionNote.isNullOrBlank()) {
                            Column {
                                Text("Note / Ref", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    result.payload.transactionNote ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4-Point Security Checks Breakdown Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = Color.White,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "SECURITY CHECKS BREAKDOWN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = TextMuted
                )

                result.checks.forEach { check ->
                    UpiCheckRow(check = check)
                }
            }
        }

        // Red Flags List (If present)
        if (result.redFlags.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                color = Color.White,
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = ThreatHighRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Identified Threat Red Flags",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    result.redFlags.forEach { flag ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ThreatHighRedContainer)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReportProblem,
                                contentDescription = null,
                                tint = ThreatHighRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = flag.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = OnThreatHighRedContainer
                                )
                                Text(
                                    text = flag.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnThreatHighRedContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expandable Technical Reasoning Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { isReasoningExpanded = !isReasoningExpanded },
            color = Color.White,
            tonalElevation = 1.dp
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "AI Threat Reasoning & Forensics",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = if (isReasoningExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = TextMuted
                    )
                }

                AnimatedVisibility(
                    visible = isReasoningExpanded,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = result.chainOfThoughtReasoning,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recommended Actions Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = Color.White,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "RECOMMENDED SAFE ACTIONS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = TextMuted
                )

                result.recommendedActions.forEach { action ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(top = 2.dp)
                        )
                        Text(
                            text = action,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Action Buttons Row: "Report as Scam" & "Check Another UPI ID"
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Report Button (Always accessible for community protection)
            OutlinedButton(
                onClick = onReportScamClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("report_upi_scam_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ThreatHighRed
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(ThreatHighRed.copy(alpha = 0.5f))
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Report This UPI ID as a Scam",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Primary Check Another Button
            Button(
                onClick = onCheckAnotherClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("check_another_upi_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text(
                    text = "Verify Another UPI ID",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun UpiCheckRow(check: UpiVerificationCheckItem) {
    val statusColor = when (check.status) {
        UpiCheckStatus.PASS -> ThreatSafeGreen
        UpiCheckStatus.WARN -> ThreatSuspiciousAmber
        UpiCheckStatus.FAIL -> ThreatHighRed
    }

    val statusIcon = when (check.status) {
        UpiCheckStatus.PASS -> Icons.Default.CheckCircle
        UpiCheckStatus.WARN -> Icons.Default.Warning
        UpiCheckStatus.FAIL -> Icons.Default.Cancel
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariantMuted)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = statusIcon,
            contentDescription = check.status.name,
            tint = statusColor,
            modifier = Modifier
                .size(22.dp)
                .padding(top = 2.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = check.title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = check.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (!check.details.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = check.details,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun UpiScenarioCard(
    title: String,
    vpa: String,
    payee: String,
    note: String,
    threatBadge: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = Color.White,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = threatBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$vpa • $payee",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = BrandBlueContainer
            ) {
                Text(
                    text = "Load",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = OnBrandBlueContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun UpiRuleRow(text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = BrandBlue,
            modifier = Modifier
                .size(16.dp)
                .padding(top = 2.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ReportUpiScamDialog(
    vpa: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (category: String, notes: String?) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("fake_refund") }
    var notesText by remember { mutableStateOf("") }

    val categories = remember {
        listOf(
            "fake_refund" to "Fake Refund / Cashback",
            "fake_delivery_fee" to "Fake Delivery / Customs Fee",
            "olx_receive_trap" to "OLX 'Scan to Receive' Trap",
            "electricity_kyc" to "Electricity / Utility KYC Expiry",
            "investment_scam" to "Job / Task Investment Fraud",
            "impersonation" to "Bank / Police / Gov Impersonation",
            "other_fraud" to "Other Fraudulent Scheme"
        )
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = ThreatHighRed
                )
                Text(
                    text = "Report Scam UPI ID",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Target VPA: $vpa",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Select scam category tag to warn the community:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { (id, label) ->
                        FilterChip(
                            selected = selectedCategory == id,
                            onClick = { selectedCategory = id },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlueContainer,
                                selectedLabelColor = OnBrandBlueContainer
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Optional details (e.g. Received via WhatsApp)") },
                    placeholder = { Text("Describe the context...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 3
                )

                Text(
                    text = "🔒 Privacy note: Submitted anonymously into shared community threat register. Never tied to your personal identity or account.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedCategory, notesText.ifBlank { null }) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = ThreatHighRed)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Submit Report")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ScaffoldWrapper(
    onNavigateBack: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // App Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Verify UPI ID",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        content(Modifier.weight(1f))
    }
}
