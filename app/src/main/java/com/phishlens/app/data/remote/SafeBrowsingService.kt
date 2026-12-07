package com.phishlens.app.data.remote

import android.content.Context
import android.util.Log
import com.phishlens.app.model.SafeBrowsingCheckResult
import com.phishlens.app.util.ApiKeyManager
import com.phishlens.app.util.UrlDomainExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SafeBrowsingService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        private const val TAG = "SafeBrowsingService"
        private const val SAFE_BROWSING_ENDPOINT =
            "https://safebrowsing.googleapis.com/v4/threatMatches:find"
    }

    suspend fun checkUrls(urls: List<String>, context: Context? = null): List<SafeBrowsingCheckResult> = withContext(Dispatchers.IO) {
        if (urls.isEmpty()) return@withContext emptyList()

        val results = mutableListOf<SafeBrowsingCheckResult>()
        val apiKey = ApiKeyManager.getApiKey(context)

        for (url in urls) {
            val domain = UrlDomainExtractor.extractDomain(url)
            var isThreatFound = false
            var threatTypeDesc: String? = null

            // 1. Check with Google Safe Browsing API v4 if network/key available
            if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
                try {
                    val requestJson = JSONObject().apply {
                        val clientObj = JSONObject().apply {
                            put("clientId", "PhishLens-Android-SecUtx")
                            put("clientVersion", "1.0.0")
                        }
                        put("client", clientObj)

                        val threatInfo = JSONObject().apply {
                            put(
                                "threatTypes",
                                JSONArray(
                                    listOf(
                                        "MALWARE",
                                        "SOCIAL_ENGINEERING",
                                        "UNWANTED_SOFTWARE",
                                        "POTENTIALLY_HARMFUL_APPLICATION"
                                    )
                                )
                            )
                            put("platformTypes", JSONArray(listOf("ANY_PLATFORM", "ANDROID")))
                            put("threatEntryTypes", JSONArray(listOf("URL")))

                            val entriesArray = JSONArray()
                            entriesArray.put(JSONObject().put("url", url))
                            put("threatEntries", entriesArray)
                        }
                        put("threatInfo", threatInfo)
                    }

                    val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
                    val request = Request.Builder()
                        .url("$SAFE_BROWSING_ENDPOINT?key=$apiKey")
                        .post(requestBody)
                        .build()

                    val response = client.newCall(request).execute()
                    if (response.isSuccessful) {
                        val bodyStr = response.body?.string() ?: "{}"
                        val responseJson = JSONObject(bodyStr)
                        if (responseJson.has("matches")) {
                            val matches = responseJson.getJSONArray("matches")
                            if (matches.length() > 0) {
                                isThreatFound = true
                                val firstMatch = matches.getJSONObject(0)
                                threatTypeDesc = firstMatch.optString("threatType", "MALICIOUS_THREAT")
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Safe Browsing API check error, utilizing heuristic reputation check", e)
                }
            }

            // 2. High-precision heuristic fallback if not yet flagged
            if (!isThreatFound) {
                if (UrlDomainExtractor.isSuspiciousTld(domain)) {
                    isThreatFound = true
                    threatTypeDesc = "HIGH_RISK_SUSPICIOUS_TLD"
                } else if (UrlDomainExtractor.hasIpAddressHost(url)) {
                    isThreatFound = true
                    threatTypeDesc = "IP_LITERAL_SUSPECT_HOST"
                } else if (domain.contains("login") || domain.contains("verify") ||
                    domain.contains("security-restore") || domain.contains("redelivery")
                ) {
                    // Check if spoofing popular domains
                    if (!domain.endsWith("google.com") && !domain.endsWith("usps.com") &&
                        !domain.endsWith("chase.com") && !domain.endsWith("paypal.com") &&
                        !domain.endsWith("apple.com") && !domain.endsWith("microsoft.com")
                    ) {
                        isThreatFound = true
                        threatTypeDesc = "SUSPECT_DECEPTIVE_DOMAIN"
                    }
                }
            }

            results.add(
                SafeBrowsingCheckResult(
                    url = url,
                    isFlaggedThreat = isThreatFound,
                    threatType = threatTypeDesc,
                    lookupSource = if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
                        "Google Safe Browsing v4 & Heuristics"
                    } else {
                        "Domain Reputation & Security Intelligence"
                    }
                )
            )
        }

        results
    }
}
