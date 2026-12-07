package com.phishlens.app.util

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log

object DefaultBrowserHelper {

    private const val TAG = "DefaultBrowserHelper"

    /**
     * Checks whether PhishLens is currently the default browser / link handler on the device.
     */
    fun isPhishLensDefaultBrowser(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
                    return roleManager.isRoleHeld(RoleManager.ROLE_BROWSER)
                }
            }

            // Fallback check via PackageManager default intent resolution
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(
                    browserIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(browserIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }

            resolveInfo?.activityInfo?.packageName == context.packageName
        } catch (e: Exception) {
            Log.e(TAG, "Error checking default browser status", e)
            false
        }
    }

    /**
     * Creates an Intent to prompt the user to set PhishLens as the default browser.
     * Uses RoleManager on Android Q+ or Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS on older / OEM devices.
     */
    fun createDefaultBrowserRequestIntent(context: Context): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_BROWSER)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_BROWSER)
            }
        }

        // Deep-link to Default Apps settings if available (Android 7.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                return Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } catch (e: Exception) {
                // Ignore and fall back to App Details
            }
        }

        // Ultimate fallback: App Info Settings screen
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /**
     * Extracts a valid target URL from intercepted state or scan results.
     */
    fun findTargetUrl(interceptedUrl: String?, result: com.phishlens.app.model.SecurityScanResult? = null): String? {
        if (!interceptedUrl.isNullOrBlank() && (interceptedUrl.startsWith("http://", ignoreCase = true) || interceptedUrl.startsWith("https://", ignoreCase = true) || interceptedUrl.contains("."))) {
            return interceptedUrl.trim()
        }

        val detonationUrl = result?.detonationResult?.originalUrl ?: result?.detonationResult?.finalResolvedUrl
        if (!detonationUrl.isNullOrBlank() && (detonationUrl.startsWith("http", ignoreCase = true) || detonationUrl.contains("."))) {
            return detonationUrl.trim()
        }

        val sbUrl = result?.safeBrowsingResults?.firstOrNull()?.url
        if (!sbUrl.isNullOrBlank() && (sbUrl.startsWith("http", ignoreCase = true) || sbUrl.contains("."))) {
            return sbUrl.trim()
        }

        val domain = result?.extractedDomains?.firstOrNull()
        if (!domain.isNullOrBlank() && domain.contains(".")) {
            val clean = domain.trim()
            return if (clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true)) clean else "https://$clean"
        }

        return null
    }

    /**
     * Identifies the real/underlying browser installed on the device (excluding PhishLens itself)
     * so that safe URLs can be forwarded directly to Chrome, Firefox, Samsung Internet, etc.
     */
    fun getActualBrowserActivity(context: Context): android.content.pm.ActivityInfo? {
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        val resolveList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.queryIntentActivities(
                browserIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.queryIntentActivities(browserIntent, PackageManager.MATCH_ALL)
        }

        val candidateActivities = resolveList
            .mapNotNull { it.activityInfo }
            .filter { it.packageName != context.packageName }

        val prioritizedBrowsers = listOf(
            "com.android.chrome",
            "org.mozilla.firefox",
            "com.sec.android.app.sbrowser",
            "com.microsoft.emmx",
            "com.opera.browser",
            "com.brave.browser",
            "com.duckduckgo.mobile.android",
            "com.google.android.apps.chrome"
        )

        for (pkg in prioritizedBrowsers) {
            val match = candidateActivities.firstOrNull { it.packageName == pkg }
            if (match != null) {
                return match
            }
        }

        return candidateActivities.firstOrNull()
    }

    fun getActualBrowserPackage(context: Context): String? {
        return getActualBrowserActivity(context)?.packageName
    }

    /**
     * Forwards the given URL directly to the user's actual browser, bypassing PhishLens
     * to avoid intent interception loops.
     */
    fun forwardUrlToBrowser(context: Context, url: String): Boolean {
        if (url.isBlank()) return false

        val validUrl = when {
            url.startsWith("http://", ignoreCase = true) -> url.trim()
            url.startsWith("https://", ignoreCase = true) -> url.trim()
            url.contains(".") -> "https://${url.trim()}"
            else -> "https://www.google.com/search?q=${Uri.encode(url.trim())}"
        }

        val targetPkg = getActualBrowserPackage(context)

        // 1. Try launching with target browser package
        if (!targetPkg.isNullOrBlank()) {
            try {
                val launchIntent = Intent(Intent.ACTION_VIEW, Uri.parse(validUrl)).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    setPackage(targetPkg)
                }
                context.startActivity(launchIntent)
                return true
            } catch (e: Exception) {
                Log.e(TAG, "Failed setPackage launch for $targetPkg", e)
            }
        }

        // 2. Fallback: Find any external browser package excluding PhishLens
        return try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
            }
            val resolveList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.queryIntentActivities(
                    browserIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.queryIntentActivities(browserIntent, PackageManager.MATCH_ALL)
            }

            val fallbackPkg = resolveList
                .mapNotNull { it.activityInfo?.packageName }
                .firstOrNull { it != context.packageName }

            val genericIntent = Intent(Intent.ACTION_VIEW, Uri.parse(validUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (!fallbackPkg.isNullOrBlank()) {
                    setPackage(fallbackPkg)
                }
            }
            context.startActivity(genericIntent)
            true
        } catch (ex: Exception) {
            Log.e(TAG, "Failed fallback browser launch", ex)
            false
        }
    }
}
