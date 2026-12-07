package com.phishlens.app.data.repository

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.phishlens.app.MainActivity
import com.phishlens.app.data.remote.NetworkBlocklistService
import com.phishlens.app.model.BlocklistDomainEntry
import com.phishlens.app.model.NetworkBlockEvent
import com.phishlens.app.model.NetworkProtectionState
import com.phishlens.app.model.NetworkStats
import com.phishlens.app.net.LocalDomainFilter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NetworkProtectionManager(
    private val context: Context,
    private val blocklistService: NetworkBlocklistService = NetworkBlocklistService()
) {
    companion object {
        private const val TAG = "NetworkProtectionMgr"
        private const val PREFS_NAME = "phishlens_network_protection_prefs"
        private const val KEY_IS_ENABLED = "is_network_protection_enabled"
        private const val KEY_CONNECTIONS_TODAY = "connections_checked_today"
        private const val KEY_THREATS_TODAY = "threats_blocked_today"
        private const val KEY_THREATS_ALL_TIME = "threats_blocked_all_time"
        private const val KEY_LAST_DATE = "stats_last_date"
        private const val KEY_LAST_BLOCKED_DOMAIN = "last_blocked_domain"
        private const val KEY_LAST_BLOCKED_CATEGORY = "last_blocked_cat"
        private const val KEY_LAST_BLOCKED_TIME = "last_blocked_time"
        private const val KEY_BLOCKLIST_VERSION = "blocklist_version"

        const val CHANNEL_ALERT_ID = "phishlens_threat_alerts"

        @Volatile
        private var instance: NetworkProtectionManager? = null

        fun getInstance(context: Context): NetworkProtectionManager {
            return instance ?: synchronized(this) {
                instance ?: NetworkProtectionManager(context.applicationContext).also { instance = it }
            }
        }
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _protectionState = MutableStateFlow(loadInitialState())
    val protectionState: StateFlow<NetworkProtectionState> = _protectionState.asStateFlow()

    private val recentEventsList = mutableListOf<NetworkBlockEvent>()

    init {
        createNotificationChannels()
        resetDailyStatsIfNeeded()
        // Sync blocklist in background
        syncBlocklist()
    }

    private fun loadInitialState(): NetworkProtectionState {
        val isEnabled = prefs.getBoolean(KEY_IS_ENABLED, true)
        val connectionsToday = prefs.getInt(KEY_CONNECTIONS_TODAY, 0)
        val threatsToday = prefs.getInt(KEY_THREATS_TODAY, 0)
        val threatsAllTime = prefs.getInt(KEY_THREATS_ALL_TIME, 0)
        val lastDomain = prefs.getString(KEY_LAST_BLOCKED_DOMAIN, null)
        val lastCategory = prefs.getString(KEY_LAST_BLOCKED_CATEGORY, null)
        val lastTime = if (prefs.contains(KEY_LAST_BLOCKED_TIME)) prefs.getLong(KEY_LAST_BLOCKED_TIME, 0L) else null

        return NetworkProtectionState(
            isEnabled = isEnabled,
            stats = NetworkStats(
                connectionsCheckedToday = connectionsToday,
                threatsBlockedToday = threatsToday,
                threatsBlockedAllTime = threatsAllTime,
                lastBlockedDomain = lastDomain,
                lastBlockedCategory = lastCategory,
                lastBlockedTimestamp = lastTime
            ),
            recentEvents = emptyList(),
            lastSyncTimestamp = System.currentTimeMillis(),
            blocklistCount = LocalDomainFilter.getBlocklistCount()
        )
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val alertChannel = NotificationChannel(
                CHANNEL_ALERT_ID,
                "Threat Interception Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies when PhishLens blocks a malicious connection attempt"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(alertChannel)
        }
    }

    private fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private fun resetDailyStatsIfNeeded() {
        val today = getTodayDateString()
        val lastSavedDate = prefs.getString(KEY_LAST_DATE, "")
        if (lastSavedDate != today) {
            prefs.edit()
                .putString(KEY_LAST_DATE, today)
                .putInt(KEY_CONNECTIONS_TODAY, 0)
                .putInt(KEY_THREATS_TODAY, 0)
                .apply()

            _protectionState.update { current ->
                current.copy(
                    stats = current.stats.copy(
                        connectionsCheckedToday = 0,
                        threatsBlockedToday = 0
                    )
                )
            }
        }
    }

    /**
     * Toggles Real-Time Network Protection
     */
    fun setProtectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_ENABLED, enabled).apply()
        _protectionState.update { it.copy(isEnabled = enabled) }
    }

    /**
     * Record a connection check event and update live statistics
     */
    fun recordConnectionEvent(domain: String, isBlocked: Boolean, category: String, severity: String = "HIGH", sourceApp: String? = null) {
        resetDailyStatsIfNeeded()

        val event = NetworkBlockEvent(
            domain = domain,
            category = category,
            severity = severity,
            timestamp = System.currentTimeMillis(),
            isBlocked = isBlocked,
            sourceApp = sourceApp
        )

        synchronized(recentEventsList) {
            recentEventsList.add(0, event)
            if (recentEventsList.size > 60) {
                recentEventsList.removeAt(recentEventsList.size - 1)
            }
        }

        var newConns = prefs.getInt(KEY_CONNECTIONS_TODAY, 0) + 1
        var newThreatsToday = prefs.getInt(KEY_THREATS_TODAY, 0)
        var newThreatsAllTime = prefs.getInt(KEY_THREATS_ALL_TIME, 0)
        var lastDomain = prefs.getString(KEY_LAST_BLOCKED_DOMAIN, null)
        var lastCat = prefs.getString(KEY_LAST_BLOCKED_CATEGORY, null)
        var lastTime = if (prefs.contains(KEY_LAST_BLOCKED_TIME)) prefs.getLong(KEY_LAST_BLOCKED_TIME, 0L) else null

        val editor = prefs.edit()
        editor.putInt(KEY_CONNECTIONS_TODAY, newConns)

        if (isBlocked) {
            newThreatsToday += 1
            newThreatsAllTime += 1
            lastDomain = domain
            lastCat = category
            lastTime = System.currentTimeMillis()

            editor.putInt(KEY_THREATS_TODAY, newThreatsToday)
            editor.putInt(KEY_THREATS_ALL_TIME, newThreatsAllTime)
            editor.putString(KEY_LAST_BLOCKED_DOMAIN, lastDomain)
            editor.putString(KEY_LAST_BLOCKED_CATEGORY, lastCat)
            editor.putLong(KEY_LAST_BLOCKED_TIME, lastTime)

            // Post threat interception notification to system tray
            showThreatBlockedNotification(domain, category)
        }

        editor.apply()

        _protectionState.update { current ->
            current.copy(
                stats = NetworkStats(
                    connectionsCheckedToday = newConns,
                    threatsBlockedToday = newThreatsToday,
                    threatsBlockedAllTime = newThreatsAllTime,
                    lastBlockedDomain = lastDomain,
                    lastBlockedCategory = lastCat,
                    lastBlockedTimestamp = lastTime
                ),
                recentEvents = recentEventsList.toList()
            )
        }
    }

    private fun showThreatBlockedNotification(domain: String, category: String) {
        val notifyIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_SCREEN", "NETWORK_PROTECTION")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            domain.hashCode(),
            notifyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERT_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("PhishLens Blocked a Connection")
            .setContentText("Dropped connection to $domain — flagged as $category.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("PhishLens on-device firewall dropped an outbound connection to $domain before transmission. Threat type: $category.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }

    /**
     * Periodic synchronization of blocklist from Cloud Run backend
     */
    fun syncBlocklist() {
        scope.launch {
            _protectionState.update { it.copy(isSyncing = true) }
            val sinceVersion = prefs.getLong(KEY_BLOCKLIST_VERSION, 0L)
            val response = blocklistService.fetchBlocklist(sinceVersion)
            if (response != null && response.blocklist.isNotEmpty()) {
                LocalDomainFilter.updateBlocklist(response.blocklist)
                prefs.edit().putLong(KEY_BLOCKLIST_VERSION, response.version).apply()
                Log.d(TAG, "Blocklist synced: +${response.blocklist.size} entries (Total: ${LocalDomainFilter.getBlocklistCount()})")
            }
            _protectionState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncTimestamp = System.currentTimeMillis(),
                    blocklistCount = LocalDomainFilter.getBlocklistCount()
                )
            }
        }
    }

    /**
     * Simulates a live connection test to verify firewall blocking and instant notification
     */
    fun simulateThreatTest(testDomain: String = "usps-redelivery-notice.xyz") {
        scope.launch {
            val result = LocalDomainFilter.checkDomain(testDomain)
            recordConnectionEvent(
                domain = testDomain,
                isBlocked = result.isBlocked,
                category = result.category,
                severity = result.severity
            )
        }
    }
}
