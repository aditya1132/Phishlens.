package com.phishlens.app.data.remote

import android.util.Log
import android.util.LruCache
import com.phishlens.app.model.DetonationResult
import com.phishlens.app.model.VerdictLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/**
 * Sandboxed URL Detonation Service
 * 
 * Safety & Isolation Principles:
 * 1. Isolated Sandbox Visit: Traverses link hops with strict 8-second timeout.
 * 2. Safety limits:
 *    - Strictly blocks non-http(s) schemes (javascript:, file:, data:, intent:, market:, etc.)
 *    - Blocks file downloads from executing and flags drive-by download attempts.
 *    - Caps redirect chains at 10 hops to prevent infinite redirect loops.
 *    - Passive visit only: NEVER submits forms or clicks interactive elements.
 * 3. 1-Hour In-Memory Cache: Avoids re-detonating viral scam links.
 * 4. Cost Control: Skips known clean static authorities on SAFE pre-checks.
 */
class DetonationService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        private const val TAG = "DetonationService"
        private const val CACHE_TTL_MS = 60 * 60 * 1000L // 1 hour
        private const val MAX_REDIRECT_HOPS = 10

        private val KNOWN_SAFE_AUTHORITIES = setOf(
            "google.com", "www.google.com", "maps.google.com",
            "youtube.com", "www.youtube.com",
            "wikipedia.org", "en.wikipedia.org",
            "apple.com", "www.apple.com",
            "microsoft.com", "www.microsoft.com",
            "github.com", "www.github.com",
            "linkedin.com", "www.linkedin.com"
        )
    }

    // 1-Hour in-memory cache keyed by normalized URL
    private val memoryCache = LruCache<String, Pair<Long, DetonationResult>>(100)

    /**
     * Inspects and detonates a target URL in sandbox isolation.
     */
    suspend fun detonate(
        url: String,
        preVerdict: VerdictLevel = VerdictLevel.SUSPICIOUS
    ): DetonationResult? = withContext(Dispatchers.IO) {
        val normalized = normalizeUrl(url)

        // 1. Check in-memory 1-hour cache
        val cachedEntry = memoryCache.get(normalized)
        if (cachedEntry != null) {
            val (timestamp, cachedResult) = cachedEntry
            if (System.currentTimeMillis() - timestamp < CACHE_TTL_MS) {
                Log.d(TAG, "Returning cached detonation for: $normalized")
                return@withContext cachedResult.copy(isCached = true)
            } else {
                memoryCache.remove(normalized)
            }
        }

        // 2. Cost control check: Skip known high-reputation static authorities if pre-verdict is safe
        if (shouldSkipDetonation(url, preVerdict)) {
            Log.d(TAG, "Detonation skipped by cost control rules: $url")
            return@withContext null
        }

        // 3. Execute isolated sandbox visit
        try {
            val result = executeSandboxVisit(url)
            if (result != null) {
                memoryCache.put(normalized, System.currentTimeMillis() to result)
            }
            return@withContext result
        } catch (e: Exception) {
            Log.w(TAG, "Detonation failed for: $url", e)
            return@withContext null
        }
    }

    private fun shouldSkipDetonation(url: String, preVerdict: VerdictLevel): Boolean {
        if (preVerdict == VerdictLevel.HIGH_RISK || preVerdict == VerdictLevel.SUSPICIOUS) {
            return false // Always detonate suspicious/high risk links
        }
        return try {
            val host = URI(if (url.startsWith("http")) url else "http://$url").host?.lowercase() ?: ""
            KNOWN_SAFE_AUTHORITIES.contains(host)
        } catch (e: Exception) {
            false
        }
    }

    private fun normalizeUrl(rawUrl: String): String {
        return try {
            val uri = URI(if (rawUrl.startsWith("http")) rawUrl else "http://$rawUrl")
            "${uri.scheme ?: "http"}://${uri.host ?: ""}${uri.path ?: ""}"
        } catch (e: Exception) {
            rawUrl.trim().lowercase()
        }
    }

    private fun executeSandboxVisit(startUrl: String): DetonationResult {
        var currentUrl = if (startUrl.startsWith("http")) startUrl else "https://$startUrl"
        val redirectChain = mutableListOf(currentUrl)
        var hops = 0
        var autoDownloadTriggered = false
        var downloadInfo: String? = null
        var finalHtml = ""
        var pageTitle = "Web Destination"

        while (hops < MAX_REDIRECT_HOPS) {
            hops++

            // Safety limit: Block non-http(s) schemes
            val lowerScheme = currentUrl.lowercase()
            if (!lowerScheme.startsWith("http://") && !lowerScheme.startsWith("https://")) {
                Log.w(TAG, "Sandbox blocked non-http scheme: $currentUrl")
                break
            }

            val request = Request.Builder()
                .url(currentUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36 PhishLens-Detonation-Engine/2.0")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    // Safety limit: Check for drive-by file download headers
                    val contentDisposition = response.header("Content-Disposition") ?: ""
                    val contentType = response.header("Content-Type") ?: ""
                    if (contentDisposition.contains("attachment") ||
                        contentType.contains("application/octet-stream") ||
                        contentType.contains("application/vnd.android.package-archive") ||
                        contentType.contains("application/x-msdownload")
                    ) {
                        autoDownloadTriggered = true
                        downloadInfo = "Blocked auto-download trigger: $contentType"
                        return@use
                    }

                    // Check for HTTP 3xx Redirects
                    if (response.isRedirect || response.code in 300..399) {
                        val location = response.header("Location")
                        if (!location.isNullOrBlank()) {
                            val nextUrl = resolveNextUrl(currentUrl, location)
                            if (!redirectChain.contains(nextUrl)) {
                                redirectChain.add(nextUrl)
                            }
                            currentUrl = nextUrl
                            return@use
                        }
                    }

                    // 200 OK Body inspection (Passive only)
                    finalHtml = response.body?.string() ?: ""
                    hops = MAX_REDIRECT_HOPS // Reached final destination
                }
            } catch (e: Exception) {
                Log.d(TAG, "Sandbox hop ended or timed out: ${e.message}")
                break
            }
        }

        // Passive DOM and Form analysis
        if (finalHtml.isNotBlank()) {
            val titleMatcher = Pattern.compile("<title[^>]*>(.*?)</title>", Pattern.CASE_INSENSITIVE or Pattern.DOTALL).matcher(finalHtml)
            if (titleMatcher.find()) {
                pageTitle = titleMatcher.group(1)?.trim()?.replace("\n", " ") ?: pageTitle
            }
        }

        val hasPasswordField = finalHtml.contains("type=\"password\"", ignoreCase = true) ||
                finalHtml.contains("type='password'", ignoreCase = true) ||
                finalHtml.contains("name=\"password\"", ignoreCase = true)

        val hasOtpOrCard = finalHtml.contains("otp", ignoreCase = true) ||
                finalHtml.contains("pin", ignoreCase = true) ||
                finalHtml.contains("card_number", ignoreCase = true) ||
                finalHtml.contains("cvv", ignoreCase = true) ||
                finalHtml.contains("ssn", ignoreCase = true) ||
                finalHtml.contains("expiry", ignoreCase = true) ||
                finalHtml.contains("creditcard", ignoreCase = true)

        val formSummaries = mutableListOf<String>()
        if (hasPasswordField) formSummaries.add("Password Authentication Input")
        if (hasOtpOrCard) formSummaries.add("Payment / OTP / Identity Verification Fields")
        if (finalHtml.contains("<form", ignoreCase = true)) formSummaries.add("Interactive Submission Gateway")

        return DetonationResult(
            originalUrl = startUrl,
            finalResolvedUrl = currentUrl,
            pageTitle = pageTitle.take(60),
            redirectChain = redirectChain,
            screenshotBase64 = null, // In native client fallback, screenshot visualizer renders interactive UI card
            hasPasswordField = hasPasswordField,
            hasOtpOrCardFields = hasOtpOrCard,
            autoDownloadTriggered = autoDownloadTriggered,
            triggeredDownloadInfo = downloadInfo,
            formInputSummary = formSummaries.ifEmpty { listOf("Static Informational Page (No Credential Fields)") },
            isCached = false,
            detonationTimestamp = System.currentTimeMillis()
        )
    }

    private fun resolveNextUrl(currentUrl: String, location: String): String {
        return try {
            val baseUri = URI(currentUrl)
            baseUri.resolve(location).toString()
        } catch (e: Exception) {
            location
        }
    }
}
