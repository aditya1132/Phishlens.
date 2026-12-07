package com.phishlens.app.util

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.util.Log

enum class AppRiskLevel {
    HIGH_RISK,
    SUSPICIOUS,
    SAFE
}

data class InstalledAppScanResult(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val isSystemApp: Boolean,
    val riskLevel: AppRiskLevel,
    val isImpersonatingKnownApp: Boolean,
    val impersonatedBrand: String?,
    val highRiskPermissions: List<String>,
    val allRequestedPermissions: List<String>,
    val appIconBitmap: Bitmap? = null
)

data class DeviceScanSummary(
    val totalAppsScanned: Int,
    val highRiskCount: Int,
    val suspiciousCount: Int,
    val safeCount: Int,
    val scannedApps: List<InstalledAppScanResult>,
    val scanTimestamp: Long = System.currentTimeMillis()
)

object DeviceScanHelper {
    private const val TAG = "DeviceScanHelper"

    fun scanInstalledApps(
        context: Context,
        includeSystemApps: Boolean = true,
        loadIcons: Boolean = true
    ): DeviceScanSummary {
        val pm = context.packageManager
        val myPackageName = context.packageName

        val packages = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching installed packages", e)
            emptyList()
        }

        val appResults = mutableListOf<InstalledAppScanResult>()

        for (pkgInfo in packages) {
            val pkgName = pkgInfo.packageName ?: continue
            // Skip PhishLens itself
            if (pkgName == myPackageName) continue

            val appInfo = pkgInfo.applicationInfo ?: continue
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            // If includeSystemApps is false, skip pure OEM system components that haven't been user-updated
            if (!includeSystemApps && isSystem && !isUpdatedSystem) {
                continue
            }

            val appName = try {
                pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                pkgName
            }

            val versionName = pkgInfo.versionName ?: "1.0"

            val iconBitmap = if (loadIcons) {
                try {
                    val iconDrawable = pm.getApplicationIcon(appInfo)
                    ApkInspectorHelper.convertDrawableToBitmap(iconDrawable)
                } catch (e: Exception) {
                    null
                }
            } else null

            @Suppress("DEPRECATION")
            val requestedPermsList = pkgInfo.requestedPermissions?.toList() ?: emptyList()

            val highRiskList = mutableListOf<String>()
            for (perm in requestedPermsList) {
                ApkInspectorHelper.HIGH_RISK_PERMISSIONS[perm]?.let { highRiskList.add(it) }
            }

            // Impersonation detection using shared brand map
            val lowerDeclared = appName.lowercase().trim()
            var isImpersonating = false
            var impersonatedBrand: String? = null

            for ((brandKeyword, officialPkg) in ApkInspectorHelper.POPULAR_BRAND_MAP) {
                if (lowerDeclared.contains(brandKeyword)) {
                    if (!pkgName.equals(officialPkg, ignoreCase = true) && !pkgName.startsWith(officialPkg)) {
                        isImpersonating = true
                        impersonatedBrand = brandKeyword.uppercase()
                        break
                    }
                }
            }

            // Determine Risk Level:
            // HIGH_RISK: brand impersonation OR CRITICAL-tier permission (e.g. Accessibility Service)
            // SUSPICIOUS: any high-risk permission without critical/impersonation
            // SAFE: none
            val hasCriticalPermission = highRiskList.any { it.startsWith("CRITICAL") }
            val riskLevel = when {
                isImpersonating || hasCriticalPermission -> AppRiskLevel.HIGH_RISK
                highRiskList.isNotEmpty() -> AppRiskLevel.SUSPICIOUS
                else -> AppRiskLevel.SAFE
            }

            appResults.add(
                InstalledAppScanResult(
                    appName = appName,
                    packageName = pkgName,
                    versionName = versionName,
                    isSystemApp = isSystem,
                    riskLevel = riskLevel,
                    isImpersonatingKnownApp = isImpersonating,
                    impersonatedBrand = impersonatedBrand,
                    highRiskPermissions = highRiskList,
                    allRequestedPermissions = requestedPermsList,
                    appIconBitmap = iconBitmap
                )
            )
        }

        // Sort high-risk first (ordinal 0), then suspicious (ordinal 1), then safe (ordinal 2), then alphabetical by app name
        val sortedApps = appResults.sortedWith(
            compareBy<InstalledAppScanResult> { it.riskLevel.ordinal }
                .thenBy { it.appName.lowercase() }
        )

        val highRiskCount = sortedApps.count { it.riskLevel == AppRiskLevel.HIGH_RISK }
        val suspiciousCount = sortedApps.count { it.riskLevel == AppRiskLevel.SUSPICIOUS }
        val safeCount = sortedApps.count { it.riskLevel == AppRiskLevel.SAFE }

        return DeviceScanSummary(
            totalAppsScanned = sortedApps.size,
            highRiskCount = highRiskCount,
            suspiciousCount = suspiciousCount,
            safeCount = safeCount,
            scannedApps = sortedApps
        )
    }
}
