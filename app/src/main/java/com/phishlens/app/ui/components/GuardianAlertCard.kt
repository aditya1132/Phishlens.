package com.phishlens.app.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.phishlens.app.model.GuardianContact
import com.phishlens.app.model.SecurityScanResult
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
import com.phishlens.app.util.GuardianAlertHelper

@Composable
fun GuardianAlertCard(
    scanResult: SecurityScanResult,
    activeGuardians: List<GuardianContact>,
    onAlertDispatched: (recipientName: String, recipientPhone: String, threatCategory: String, verdictLevel: String, alertText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var sentContacts by remember { mutableStateOf(setOf<String>()) }

    val alertMessage = remember(scanResult) {
        GuardianAlertHelper.formatPrivacySafeAlert(
            threatCategory = scanResult.threatCategory,
            timestamp = scanResult.timestamp
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .testTag("guardian_alert_card"),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ThreatHighRedContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = ThreatHighRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Guardian Protection Active",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "${activeGuardians.size} trusted ${if (activeGuardians.size == 1) "contact" else "contacts"} ready",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PrimaryNavyContainer
                ) {
                    Text(
                        text = "SMS ALERT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            fontSize = 9.sp
                        ),
                        color = PrimaryNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Keep your trusted contact informed about this intercepted threat via privacy-safe alert.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFontFamily,
                    lineHeight = 18.sp
                ),
                color = TextSecondary
            )

            // Privacy Payload Preview
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp)),
                color = LightBackground,
                border = BorderStroke(1.dp, BorderOutline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Privacy-Safe Payload (SMS Preview)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PrimaryNavy
                        )
                    }

                    Text(
                        text = alertMessage,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            fontFamily = InterFontFamily
                        ),
                        color = TextSecondary
                    )
                }
            }

            // Guardian Recipients Dispatch Buttons
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeGuardians.forEach { guardian ->
                    val isSent = sentContacts.contains(guardian.id)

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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryNavyContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = PrimaryNavy,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${guardian.name} (${guardian.relationshipLabel})",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = guardian.phoneNumber,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                    color = TextSecondary
                                )
                            }
                        }

                        Button(
                            onClick = {
                                sentContacts = sentContacts + guardian.id
                                onAlertDispatched(
                                    guardian.name,
                                    guardian.phoneNumber,
                                    scanResult.threatCategory,
                                    scanResult.verdict.name,
                                    alertMessage
                                )
                                val smsIntent = GuardianAlertHelper.createSmsIntent(
                                    phoneNumber = guardian.phoneNumber,
                                    messageText = alertMessage
                                )
                                context.startActivity(smsIntent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSent) BorderOutline else PrimaryNavy,
                                contentColor = if (isSent) TextSecondary else OnPrimaryNavy
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("send_guardian_sms_${guardian.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = if (isSent) "Sent" else "Send Alert",
                                style = MaterialTheme.typography.labelSmall.copy(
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
