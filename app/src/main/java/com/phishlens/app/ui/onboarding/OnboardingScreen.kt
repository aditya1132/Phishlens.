package com.phishlens.app.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.phishlens.app.ui.theme.ThreatSafeGreen
import com.phishlens.app.ui.theme.ThreatSafeGreenContainer

data class OnboardingPageData(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val badges: List<String>
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pages = remember {
        listOf(
            OnboardingPageData(
                title = "Zero-Friction Link Shield",
                subtitle = "Sub-Second Automatic Phishing Defense",
                description = "When you tap links in WhatsApp, Telegram, SMS, or emails, PhishLens inspects destination domains using Google Safe Browsing and Gemini AI before allowing them to open.",
                icon = Icons.Default.Link,
                badges = listOf("Google Safe Browsing v4", "Sub-Second Response", "Zero Ads")
            ),
            OnboardingPageData(
                title = "Real-Time Message Guard",
                subtitle = "In-Memory Anti-Fraud Intelligence",
                description = "Catch impersonation scams, urgent bank alerts, and malicious payment links sent to your notification tray. PhishLens never stores or transmits your raw message text.",
                icon = Icons.Default.NotificationsActive,
                badges = listOf("In-Memory Processing", "Zero Raw Retention", "WhatsApp & SMS")
            ),
            OnboardingPageData(
                title = "UPI & Financial Fraud Protection",
                subtitle = "Verify QR Codes & Payment Handles",
                description = "Scan payment QR codes or verify UPI VPA IDs before transferring money. Get immediate AI threat explanations if a handle or QR code exhibits fraudulent behavior.",
                icon = Icons.Default.QrCodeScanner,
                badges = listOf("1930 Helpline Shortcut", "Guardian Mode", "100% Free & Transparent")
            )
        )
    }

    var currentPage by remember { mutableStateOf(0) }
    val page = pages[currentPage]

    Surface(
        modifier = modifier.fillMaxSize(),
        color = LightBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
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
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(PrimaryNavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "PhishLens",
                            tint = PrimaryNavy,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "PhishLens AI",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = PrimaryNavy
                    )
                }

                if (currentPage < pages.size - 1) {
                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip", color = TextSecondary, fontFamily = InterFontFamily, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Central Content Card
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PrimaryNavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = page.icon,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = page.subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            fontSize = 10.sp
                        ),
                        color = PrimaryNavy
                    )

                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp
                        ),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = InterFontFamily,
                            lineHeight = 20.sp
                        ),
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Feature highlights
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        page.badges.forEach { badge ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ThreatSafeGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Page Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pages.indices.forEach { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == currentPage) 20.dp else 6.dp, 6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (index == currentPage) PrimaryNavy else BorderOutline)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (currentPage < pages.size - 1) {
                            currentPage++
                        } else {
                            onComplete()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryNavy,
                        contentColor = OnPrimaryNavy
                    )
                ) {
                    Text(
                        text = if (currentPage < pages.size - 1) "Continue" else "Get Started",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
