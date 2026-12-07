package com.phishlens.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import com.phishlens.app.MainActivity
import com.phishlens.app.R
import com.phishlens.app.data.repository.NetworkProtectionManager
import com.phishlens.app.data.repository.NotificationProtectionManager
import com.phishlens.app.net.LocalDomainFilter
import java.util.Locale
import java.util.regex.Pattern

class PhishLensNotificationListenerService : NotificationListenerService() {

    companion object {
        private const val TAG = "PhishLensNotifService"
        private const val CHANNEL_MESSAGE_ALERT_ID = "phishlens_message_scam_alerts"
        private const val NOTIFICATION_ID_BASE = 8000

        // URL Regex pattern
        private val URL_PATTERN = Pattern.compile(
            "(https?://[\\w\\.-]+(?:\\:[0-9]+)?(?:/[^\\s]*)?)",
            Pattern.CASE_INSENSITIVE
        )

        // Common high-risk suspicious TLDs often used in disposable messaging scams
        private val SUSPICIOUS_TLDS = listOf(
            ".xyz", ".top", ".click", ".vip", ".cc", ".buzz", ".link",
            ".site", ".online", ".space", ".club", ".work", ".kim", ".icu"
        )

        // Phishing & Scam Intent Keywords
        private val SCAM_KEYWORDS = listOf(
            "account suspended", "account blocked", "click link to unblock",
            "bank account block", "kyc update", "urgent kyc", "claim reward",
            "lottery win", "part time job", "telegram task", "5000 per day",
            "electricity bill power cut", "digital arrest", "police verification",
            "pay via upi pin", "free recharge", "reverse debit", "apk download",
            "install app", "refund claim", "loan approved instantly", "work from home offer"
        )
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Log.d(TAG, "PhishLens Notification Listener Service Created")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val packageName = sbn.packageName ?: return

        // Skip PhishLens's own notifications to avoid recursion
        if (packageName == applicationContext.packageName) return

        val appName = getAppFriendlyName(packageName) ?: return

        try {
            val notification = sbn.notification ?: return
            val extras = notification.extras ?: return

            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
            val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString() ?: ""

            val fullText = "$text $bigText $subText".trim()
            if (fullText.isEmpty()) return

            // Record message scan activity
            val notifManager = NotificationProtectionManager.getInstance(applicationContext)
            notifManager.recordMessageScanned(appName)

            Log.d(TAG, "Inspecting message notification from [$appName] ($title): $fullText")

            // 1. Extract URLs from message
            val matcher = URL_PATTERN.matcher(fullText)
            var foundThreat = false
            var threatReason = ""
            var offendingDomain = ""

            while (matcher.find()) {
                val urlString = matcher.group(1) ?: continue
                val parsedUri = try { Uri.parse(urlString) } catch (e: Exception) { null }
                val host = parsedUri?.host?.lowercase(Locale.ROOT) ?: continue

                // Check against in-memory LocalDomainFilter
                val filterResult = LocalDomainFilter.checkDomain(host)
                if (filterResult.isBlocked) {
                    foundThreat = true
                    threatReason = "${filterResult.category} (${filterResult.severity})"
                    offendingDomain = host
                    break
                }

                // Check if host uses suspicious disposable TLDs
                if (SUSPICIOUS_TLDS.any { host.endsWith(it) }) {
                    foundThreat = true
                    threatReason = "High-Risk Untrusted Domain ($host)"
                    offendingDomain = host
                    break
                }

                // Check for ip address links or fake banking URLs
                if (host.matches(Regex("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$"))) {
                    foundThreat = true
                    threatReason = "Suspicious Raw IP Address Link ($host)"
                    offendingDomain = host
                    break
                }

                if ((host.contains("bank") || host.contains("kyc") || host.contains("upi") || host.contains("pay")) &&
                    !host.endsWith(".com") && !host.endsWith(".in") && !host.endsWith(".gov.in") && !host.endsWith(".org")
                ) {
                    foundThreat = true
                    threatReason = "Spoofed Banking / Financial Portal ($host)"
                    offendingDomain = host
                    break
                }
            }

            // 2. If no malicious URL found, check for scam keyword patterns
            if (!foundThreat) {
                val lowerText = fullText.lowercase(Locale.ROOT)
                val matchedKeyword = SCAM_KEYWORDS.firstOrNull { lowerText.contains(it) }
                if (matchedKeyword != null) {
                    foundThreat = true
                    threatReason = "Scam Phishing Keyword Pattern ('$matchedKeyword')"
                    offendingDomain = matchedKeyword
                }
            }

            // 3. Handle threat detection
            if (foundThreat) {
                Log.w(TAG, "🚨 PHISHING / SCAM THREAT DETECTED IN [$appName]! Reason: $threatReason")

                // Update Notification Protection Manager stats
                notifManager.recordMessageThreatDetected(appName, offendingDomain)

                // Record event in Network Protection Manager log
                NetworkProtectionManager.getInstance(applicationContext).recordConnectionEvent(
                    domain = offendingDomain.ifEmpty { appName },
                    isBlocked = true,
                    category = "Messaging Scam: $threatReason",
                    severity = "CRITICAL",
                    sourceApp = appName
                )

                // Show instant high-priority warning notification
                showScamWarningNotification(appName, title, offendingDomain, threatReason)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error inspecting notification from $packageName", e)
        }
    }

    private fun getAppFriendlyName(packageName: String): String? {
        val lower = packageName.lowercase(Locale.ROOT)
        return when {
            lower.contains("whatsapp") -> "WhatsApp"
            lower.contains("telegram") || lower.contains("challegram") -> "Telegram"
            lower.contains("instagram") -> "Instagram"
            lower.contains("snapchat") -> "Snapchat"
            lower.contains("orca") || lower.contains("messenger") -> "Messenger"
            lower.contains("messaging") || lower.contains("mms") || lower.contains("sms") || lower.contains("truecaller") -> "SMS / Messages"
            lower.contains("signal") -> "Signal"
            lower.contains("discord") -> "Discord"
            lower.contains("twitter") || lower.contains("x.android") -> "X (Twitter)"
            else -> {
                // If package belongs to standard user-installed chat app, resolve name
                try {
                    val pm = applicationContext.packageManager
                    val appInfo = pm.getApplicationInfo(packageName, 0)
                    pm.getApplicationLabel(appInfo).toString()
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    private fun showScamWarningNotification(
        appName: String,
        sender: String,
        domainOrReason: String,
        category: String
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_SCREEN", "network_protection")
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            (System.currentTimeMillis() % 10000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val senderDisplay = if (sender.isNotBlank()) " from '$sender'" else ""
        val notifTitle = "🚨 PhishLens Warning: Scam Link in $appName"
        val notifBody = "A suspicious message $senderDisplay contained a phishing link/scam alert ($domainOrReason). Do NOT tap or share personal details."

        val notification = NotificationCompat.Builder(this, CHANNEL_MESSAGE_ALERT_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(notifTitle)
            .setContentText(notifBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notifBody))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_BASE + (System.currentTimeMillis() % 1000).toInt(), notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val alertChannel = NotificationChannel(
                CHANNEL_MESSAGE_ALERT_ID,
                "Messaging Scam & Phishing Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time alerts when suspicious scam links arrive in WhatsApp, Telegram, Instagram, Snapchat, or SMS"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }
            notificationManager.createNotificationChannel(alertChannel)
        }
    }
}
