package com.phishlens.app.ui.emergency

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

data class BankHelpline(
    val name: String,
    val number: String,
    val category: String,
    val hours: String = "24x7 Fraud Hotline"
)

object EmergencyDirectory {
    val nationalCyberHelpline = BankHelpline(
        name = "National Cyber Crime Helpline",
        number = "1930",
        category = "Govt Emergency",
        hours = "24x7 Immediate Freeze Hotline"
    )

    val officialPortalUrl = "https://cybercrime.gov.in"

    val bankHelplines = listOf(
        BankHelpline("State Bank of India (SBI)", "1800112211", "Public Sector Bank"),
        BankHelpline("SBI Alternate Fraud Line", "18004253800", "Public Sector Bank"),
        BankHelpline("HDFC Bank Fraud Helpline", "18001600", "Private Sector Bank"),
        BankHelpline("HDFC Alternate Fraud Line", "18002664060", "Private Sector Bank"),
        BankHelpline("ICICI Bank Cyber Helpline", "18001080", "Private Sector Bank"),
        BankHelpline("Axis Bank Cyber Fraud Line", "18004195959", "Private Sector Bank"),
        BankHelpline("Punjab National Bank (PNB)", "18001802222", "Public Sector Bank"),
        BankHelpline("Bank of Baroda (BoB)", "18005700", "Public Sector Bank"),
        BankHelpline("Kotak Mahindra Bank", "18602662666", "Private Sector Bank"),
        BankHelpline("Canara Bank Fraud Desk", "18001030", "Public Sector Bank"),
        BankHelpline("Union Bank of India", "1800222244", "Public Sector Bank"),
        BankHelpline("Paytm Payments Bank Fraud", "01204456456", "UPI & Payments App"),
        BankHelpline("PhonePe Cyber Safety Help", "08068727374", "UPI & Payments App"),
        BankHelpline("Google Pay Customer Desk", "18004190157", "UPI & Payments App"),
        BankHelpline("NPCI UPI Incident Cell", "18001201740", "National Payments Corp")
    )

    val actionSteps = listOf(
        "Step 1: Call National Cybercrime Helpline 1930 within the 'Golden Hour' (first 2 hours) to freeze recipient accounts.",
        "Step 2: Block your UPI ID & mobile banking app via your bank customer care or banking app settings.",
        "Step 3: Freeze/Block all active Debit & Credit Cards to prevent unauthorized auto-debits.",
        "Step 4: Change Netbanking passwords, UPI PINs, and passwords of linked Email & WhatsApp accounts.",
        "Step 5: File an official complaint on cybercrime.gov.in attaching UTR/transaction IDs, phone numbers & screenshots.",
        "Step 6: Notify your trusted Guardian contact so they can assist you with local bank/police follow-ups."
    )
}

@Composable
fun EmergencyHelpScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val stepCheckStates = remember { mutableStateMapOf<Int, Boolean>() }

    val filteredBanks = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            EmergencyDirectory.bankHelplines
        } else {
            EmergencyDirectory.bankHelplines.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.number.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        // Top App Bar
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThreatHighRedContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = ThreatHighRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Emergency Scam Help",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            color = ThreatHighRed
                        )
                        Text(
                            text = "Immediate Helplines & Response Guide",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontSize = 11.sp
                            ),
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Hero 1930 National Helpline Direct-Dial Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("emergency_hero_1930_card"),
                    color = ThreatHighRedContainer,
                    border = BorderStroke(1.dp, ThreatHighRed.copy(alpha = 0.3f)),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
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
                                Icon(
                                    imageVector = Icons.Default.PhoneInTalk,
                                    contentDescription = null,
                                    tint = ThreatHighRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "NATIONAL CYBER CRIME HELPLINE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.8.sp,
                                        fontSize = 11.sp
                                    ),
                                    color = ThreatHighRed
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ThreatHighRed
                            ) {
                                Text(
                                    text = "24x7 FREEZE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = "Dial 1930 Immediately",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 24.sp
                            ),
                            color = ThreatHighRed
                        )

                        Text(
                            text = "Reporting within 2 hours of money transfer gives police the best chance to freeze fraudulent recipient accounts before cash-out.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                lineHeight = 18.sp
                            ),
                            color = OnThreatHighRedContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { dialNumber(context, "1930") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ThreatHighRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("dial_1930_button")
                            ) {
                                Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call 1930 Now", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = { openWebUrl(context, EmergencyDirectory.officialPortalUrl) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LightCardSurface,
                                    contentColor = TextPrimary
                                ),
                                border = BorderStroke(1.dp, BorderOutline),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("open_cybercrime_gov_button")
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("cybercrime.gov.in", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Step-by-Step Immediate Action Checklist Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("emergency_action_checklist_card"),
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryNavyContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = PrimaryNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "Immediate Response Checklist",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Step-by-step actions if credentials or money were compromised",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                    color = TextSecondary
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EmergencyDirectory.actionSteps.forEachIndexed { index, step ->
                                val isChecked = stepCheckStates[index] ?: false
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { stepCheckStates[index] = !isChecked },
                                    color = if (isChecked) ThreatHighRedContainer.copy(alpha = 0.4f) else LightBackground,
                                    border = BorderStroke(1.dp, if (isChecked) ThreatHighRed.copy(alpha = 0.2f) else BorderOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { stepCheckStates[index] = it },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = PrimaryNavy,
                                                uncheckedColor = TextMuted
                                            )
                                        )

                                        Text(
                                            text = step,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = InterFontFamily,
                                                fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal,
                                                lineHeight = 18.sp
                                            ),
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bank Fraud Helplines Direct-Dial Directory
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("emergency_bank_helplines_card"),
                    color = LightCardSurface,
                    border = BorderStroke(1.dp, BorderOutline),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                    imageVector = Icons.Default.PhoneInTalk,
                                    contentDescription = null,
                                    tint = PrimaryNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = "Bank Fraud Helplines",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Direct-dial verified bank fraud desks",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                    color = TextSecondary
                                )
                            }
                        }

                        // Search Field
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search your bank (e.g. SBI, HDFC, Paytm)", style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily)) },
                            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp)) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emergency_bank_search_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = BorderOutline,
                                focusedBorderColor = PrimaryNavy,
                                unfocusedContainerColor = LightBackground,
                                focusedContainerColor = LightBackground
                            ),
                            singleLine = true
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredBanks.forEach { bank ->
                                BankHelplineRow(bank = bank, onDial = { dialNumber(context, bank.number) }, onCopy = { copyToClipboard(context, bank.number) })
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun BankHelplineRow(
    bank: BankHelpline,
    onDial: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        color = LightBackground,
        border = BorderStroke(1.dp, BorderOutline)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = bank.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "${bank.number} • ${bank.category}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                    color = TextSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy Number", tint = TextSecondary, modifier = Modifier.size(16.dp))
                }

                Button(
                    onClick = onDial,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThreatHighRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call", style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold))
                }
            }
        }
    }
}

private fun dialNumber(context: Context, number: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open dialer for $number", Toast.LENGTH_SHORT).show()
    }
}

private fun openWebUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open $url", Toast.LENGTH_SHORT).show()
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText("Bank Helpline", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied $text to clipboard", Toast.LENGTH_SHORT).show()
}
