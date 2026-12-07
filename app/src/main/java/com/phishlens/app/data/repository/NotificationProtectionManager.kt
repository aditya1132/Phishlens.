package com.phishlens.app.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.provider.Settings
import com.phishlens.app.service.PhishLensNotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MessageProtectionState(
    val isNotificationListenerEnabled: Boolean = false,
    val messagesScannedToday: Int = 0,
    val threatsDetectedToday: Int = 0,
    val lastScannedApp: String? = null,
    val lastDetectedThreatApp: String? = null,
    val lastDetectedThreatDomain: String? = null,
    val lastDetectedTimestamp: Long? = null,
    val supportedApps: List<String> = listOf("WhatsApp", "Telegram", "Instagram", "Snapchat", "SMS / Messages", "Messenger")
)

class NotificationProtectionManager(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "phishlens_notification_protection_prefs"
        private const val KEY_MESSAGES_SCANNED = "messages_scanned_today"
        private const val KEY_THREATS_DETECTED = "message_threats_today"
        private const val KEY_LAST_APP = "last_scanned_app"
        private const val KEY_LAST_THREAT_APP = "last_threat_app"
        private const val KEY_LAST_THREAT_DOMAIN = "last_threat_domain"
        private const val KEY_LAST_THREAT_TIME = "last_threat_time"

        @Volatile
        private var instance: NotificationProtectionManager? = null

        fun getInstance(context: Context): NotificationProtectionManager {
            return instance ?: synchronized(this) {
                instance ?: NotificationProtectionManager(context.applicationContext).also { instance = it }
            }
        }

        fun isNotificationListenerEnabled(context: Context): Boolean {
            val packageName = context.packageName
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            if (flat.isNullOrEmpty()) return false
            val names = flat.split(":")
            val componentName = ComponentName(context, PhishLensNotificationListenerService::class.java).flattenToString()
            return names.any { name ->
                name.equals(componentName, ignoreCase = true) || name.contains(packageName, ignoreCase = true)
            }
        }

        fun openNotificationListenerSettings(context: Context) {
            try {
                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            } catch (e: Exception) {
                val intent = Intent(Settings.ACTION_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _protectionState = MutableStateFlow(loadInitialState())
    val protectionState: StateFlow<MessageProtectionState> = _protectionState.asStateFlow()

    fun refreshPermissionState() {
        val enabled = isNotificationListenerEnabled(context)
        _protectionState.update { it.copy(isNotificationListenerEnabled = enabled) }
    }

    private fun loadInitialState(): MessageProtectionState {
        val enabled = isNotificationListenerEnabled(context)
        val scanned = prefs.getInt(KEY_MESSAGES_SCANNED, 0)
        val threats = prefs.getInt(KEY_THREATS_DETECTED, 0)
        val lastApp = prefs.getString(KEY_LAST_APP, null)
        val lastThreatApp = prefs.getString(KEY_LAST_THREAT_APP, null)
        val lastThreatDomain = prefs.getString(KEY_LAST_THREAT_DOMAIN, null)
        val lastTime = if (prefs.contains(KEY_LAST_THREAT_TIME)) prefs.getLong(KEY_LAST_THREAT_TIME, 0L) else null

        return MessageProtectionState(
            isNotificationListenerEnabled = enabled,
            messagesScannedToday = scanned,
            threatsDetectedToday = threats,
            lastScannedApp = lastApp,
            lastDetectedThreatApp = lastThreatApp,
            lastDetectedThreatDomain = lastThreatDomain,
            lastDetectedTimestamp = lastTime
        )
    }

    fun recordMessageScanned(appName: String) {
        val newScanned = _protectionState.value.messagesScannedToday + 1
        prefs.edit().putInt(KEY_MESSAGES_SCANNED, newScanned).putString(KEY_LAST_APP, appName).apply()
        _protectionState.update {
            it.copy(
                messagesScannedToday = newScanned,
                lastScannedApp = appName
            )
        }
    }

    fun recordMessageThreatDetected(appName: String, domainOrReason: String) {
        val now = System.currentTimeMillis()
        val newThreats = _protectionState.value.threatsDetectedToday + 1
        prefs.edit()
            .putInt(KEY_THREATS_DETECTED, newThreats)
            .putString(KEY_LAST_THREAT_APP, appName)
            .putString(KEY_LAST_THREAT_DOMAIN, domainOrReason)
            .putLong(KEY_LAST_THREAT_TIME, now)
            .apply()

        _protectionState.update {
            it.copy(
                threatsDetectedToday = newThreats,
                lastDetectedThreatApp = appName,
                lastDetectedThreatDomain = domainOrReason,
                lastDetectedTimestamp = now
            )
        }
    }
}
