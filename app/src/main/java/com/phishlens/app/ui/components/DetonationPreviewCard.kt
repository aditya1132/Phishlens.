package com.phishlens.app.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.phishlens.app.model.DetonationResult
import com.phishlens.app.ui.theme.BorderOutline
import com.phishlens.app.ui.theme.InterFontFamily
import com.phishlens.app.ui.theme.LightBackground
import com.phishlens.app.ui.theme.LightCardSurface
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetonationPreviewCard(
    detonation: DetonationResult,
    modifier: Modifier = Modifier
) {
    var showFullScreenshotDialog by remember { mutableStateOf(false) }

    val decodedBitmap = remember(detonation.screenshotBase64) {
        if (!detonation.screenshotBase64.isNullOrBlank()) {
            try {
                val bytes = Base64.decode(detonation.screenshotBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .testTag("detonation_preview_card"),
        color = LightCardSurface,
        border = BorderStroke(1.dp, BorderOutline),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Isolated Sandbox Visit Badge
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
                            .background(PrimaryNavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "Sandboxed URL Detonation",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = if (detonation.isCached) "Cached result (1h TTL)" else "Live isolated sandbox session",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LightBackground,
                    border = BorderStroke(1.dp, BorderOutline)
                ) {
                    Text(
                        text = "Sandbox",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp
                        ),
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Screenshot / Landing Page Visualizer
            if (decodedBitmap != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, BorderOutline, RoundedCornerShape(8.dp))
                            .clickable { showFullScreenshotDialog = true }
                    ) {
                        Image(
                            bitmap = decodedBitmap.asImageBitmap(),
                            contentDescription = "Detonated Webpage Screenshot",
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.Crop
                        )

                        // Floating zoom indicator
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = Color(0xE616181D)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInFull,
                                    contentDescription = "Zoom",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Enlarge",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Text(
                        text = "Visual rendering from isolated sandbox environment",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal
                        ),
                        color = TextMuted
                    )
                }
            } else {
                // DOM Render Placeholder when running in network simulation mode
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                    color = LightBackground,
                    border = BorderStroke(1.dp, BorderOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = detonation.pageTitle.ifBlank { "Detonated Page" },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "Resolved URL: ${detonation.finalResolvedUrl}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "DOM & payload inspected in zero-execution sandbox",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = PrimaryNavy
                        )
                    }
                }
            }

            // Redirect Chain Visualizer (if more than 1 hop)
            if (detonation.redirectChain.size > 1) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(LightBackground)
                        .border(BorderStroke(1.dp, BorderOutline), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = PrimaryNavy,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Redirect Chain (${detonation.redirectChain.size} hops)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    detonation.redirectChain.forEachIndexed { index, hopUrl ->
                        val isFinal = index == detonation.redirectChain.lastIndex
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isFinal) ThreatHighRedContainer else BorderOutline,
                                modifier = Modifier.size(18.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = InterFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isFinal) ThreatHighRed else TextSecondary
                                    )
                                }
                            }

                            Text(
                                text = hopUrl,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = if (isFinal) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isFinal) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Detected Form Fields & Security Discoveries Badges
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (detonation.hasPasswordField) {
                    DetonationBadge(
                        icon = Icons.Default.Key,
                        text = "Password Form Detected",
                        containerColor = ThreatHighRedContainer,
                        contentColor = ThreatHighRed
                    )
                }

                if (detonation.hasOtpOrCardFields) {
                    DetonationBadge(
                        icon = Icons.Default.CreditCard,
                        text = "Payment / OTP Gate Detected",
                        containerColor = ThreatHighRedContainer,
                        contentColor = ThreatHighRed
                    )
                }

                if (detonation.autoDownloadTriggered) {
                    DetonationBadge(
                        icon = Icons.Default.Block,
                        text = "Auto-Download Blocked",
                        containerColor = ThreatHighRedContainer,
                        contentColor = ThreatHighRed
                    )
                }

                if (!detonation.hasPasswordField && !detonation.hasOtpOrCardFields && !detonation.autoDownloadTriggered) {
                    DetonationBadge(
                        icon = Icons.Default.Public,
                        text = "No Credential Harvest Forms",
                        containerColor = ThreatSafeGreenContainer,
                        contentColor = ThreatSafeGreen
                    )
                }
            }
        }
    }

    // Full screen screenshot modal dialog
    if (showFullScreenshotDialog && decodedBitmap != null) {
        Dialog(onDismissRequest = { showFullScreenshotDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp)),
                color = LightCardSurface,
                border = BorderStroke(1.dp, BorderOutline),
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sandboxed Visual Capture",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )

                    Image(
                        bitmap = decodedBitmap.asImageBitmap(),
                        contentDescription = "Full Page Screenshot",
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 450.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = "Captured in isolated sandbox environment.",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = InterFontFamily),
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DetonationBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = contentColor
            )
        }
    }
}
