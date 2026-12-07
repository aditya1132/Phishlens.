package com.phishlens.app.data.remote

import android.util.Log
import com.phishlens.app.BuildConfig
import com.phishlens.app.model.BlocklistDomainEntry
import com.phishlens.app.model.BlocklistSyncResponse
import com.phishlens.app.model.DomainCheckResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class NetworkBlocklistService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        private const val TAG = "NetworkBlocklistService"
        // Backend proxy URL injected from BuildConfig
        private val BACKEND_URL = BuildConfig.BACKEND_URL
    }

    private val jsonMediaType = "application/json".toMediaType()

    /**
     * Fetches updated blocklist from Cloud Run backend proxy
     */
    suspend fun fetchBlocklist(sinceVersion: Long = 0): BlocklistSyncResponse? = withContext(Dispatchers.IO) {
        try {
            val url = "$BACKEND_URL/api/v1/network/blocklist?sinceVersion=$sinceVersion"
            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Blocklist sync returned HTTP ${response.code}")
                    return@withContext null
                }
                val body = response.body?.string() ?: return@withContext null
                val json = JSONObject(body)
                val version = json.optLong("version", System.currentTimeMillis())
                val totalDomains = json.optInt("totalDomains", 0)
                val isDelta = json.optBoolean("isDelta", false)
                val timestamp = json.optLong("timestamp", System.currentTimeMillis())
                val array = json.optJSONArray("blocklist") ?: JSONArray()

                val list = mutableListOf<BlocklistDomainEntry>()
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    list.add(
                        BlocklistDomainEntry(
                            domain = item.optString("domain"),
                            category = item.optString("category", "Confirmed Phishing / Scam"),
                            severity = item.optString("severity", "CRITICAL"),
                            source = item.optString("source", "Safe Browsing Threat Intel"),
                            addedAt = item.optLong("addedAt", System.currentTimeMillis())
                        )
                    )
                }

                return@withContext BlocklistSyncResponse(
                    version = version,
                    totalDomains = totalDomains,
                    isDelta = isDelta,
                    timestamp = timestamp,
                    blocklist = list
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Blocklist sync failed (will rely on local in-memory intelligence): ${e.message}")
            null
        }
    }

    /**
     * Checks an unknown domain against backend Safe Browsing proxy
     */
    suspend fun checkDomainLive(domain: String): DomainCheckResponse? = withContext(Dispatchers.IO) {
        try {
            val jsonPayload = JSONObject().apply {
                put("domain", domain)
            }
            val request = Request.Builder()
                .url("$BACKEND_URL/api/v1/network/check-domain")
                .post(jsonPayload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string() ?: return@withContext null
                val json = JSONObject(body)
                DomainCheckResponse(
                    domain = json.optString("domain", domain),
                    isBlocked = json.optBoolean("isBlocked", false),
                    category = json.optString("category", "Unclassified"),
                    severity = json.optString("severity", "NONE"),
                    source = json.optString("source", "PhishLens Safe Browsing")
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Live domain check error for $domain: ${e.message}")
            null
        }
    }
}
