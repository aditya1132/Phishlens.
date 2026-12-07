package com.phishlens.app.model

import java.util.UUID

/**
 * Domain entry in the shared community / Safe Browsing blocklist
 */
data class BlocklistDomainEntry(
    val domain: String,
    val category: String,
    val severity: String = "HIGH",
    val source: String = "Safe Browsing Threat Intel",
    val addedAt: Long = System.currentTimeMillis()
)

/**
 * Network connection inspection event (Allowed or Blocked)
 */
data class NetworkBlockEvent(
    val id: String = UUID.randomUUID().toString(),
    val domain: String,
    val category: String,
    val severity: String = "HIGH",
    val timestamp: Long = System.currentTimeMillis(),
    val isBlocked: Boolean = true,
    val sourceApp: String? = null
)

/**
 * Aggregate network stats (Connections checked, threats blocked)
 */
data class NetworkStats(
    val connectionsCheckedToday: Int = 0,
    val threatsBlockedToday: Int = 0,
    val threatsBlockedAllTime: Int = 0,
    val lastBlockedDomain: String? = null,
    val lastBlockedCategory: String? = null,
    val lastBlockedTimestamp: Long? = null
)

/**
 * Full state for Real-Time Network Protection
 */
data class NetworkProtectionState(
    val isEnabled: Boolean = true,
    val stats: NetworkStats = NetworkStats(),
    val recentEvents: List<NetworkBlockEvent> = emptyList(),
    val lastSyncTimestamp: Long = 0L,
    val blocklistCount: Int = 10,
    val isSyncing: Boolean = false
)

/**
 * Remote blocklist response from Cloud Run backend
 */
data class BlocklistSyncResponse(
    val version: Long,
    val totalDomains: Int,
    val isDelta: Boolean,
    val timestamp: Long,
    val blocklist: List<BlocklistDomainEntry>
)

/**
 * Single domain live check response
 */
data class DomainCheckResponse(
    val domain: String,
    val isBlocked: Boolean,
    val category: String,
    val severity: String,
    val source: String
)
