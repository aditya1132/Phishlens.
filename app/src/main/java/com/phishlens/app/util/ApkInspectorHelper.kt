package com.phishlens.app.util

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.FileOutputStream

data class ApkAnalysisData(
    val fileName: String,
    val fileSizeFormatted: String,
    val declaredAppName: String,
    val packageName: String,
    val versionName: String,
    val requestedPermissions: List<String>,
    val highRiskPermissions: List<String>,
    val isImpersonatingKnownApp: Boolean,
    val impersonatedAppName: String?,
    val appIconBitmap: Bitmap? = null
)

object ApkInspectorHelper {
    private const val TAG = "ApkInspectorHelper"

    // High-risk permissions frequently abused by Android trojans, banking bots, and spyware
    val HIGH_RISK_PERMISSIONS = mapOf(
        "android.permission.BIND_ACCESSIBILITY_SERVICE" to "CRITICAL: Accessibility Service (Can record keystrokes, read screen content, and auto-click buttons)",
        "android.permission.RECEIVE_SMS" to "HIGH: Intercept SMS Messages (Used to steal 2FA OTP codes)",
        "android.permission.READ_SMS" to "HIGH: Read SMS Messages (Used to extract sensitive banking SMS)",
        "android.permission.SYSTEM_ALERT_WINDOW" to "HIGH: Display System Overlays (Used to paint fake login windows over banking apps)",
        "android.permission.RECORD_AUDIO" to "HIGH: Record Audio (Spyware capability)",
        "android.permission.READ_CONTACTS" to "HIGH: Read Contacts (Used to harvest contact lists for worm propagation)",
        "android.permission.QUERY_ALL_PACKAGES" to "MEDIUM: Query All Installed Apps (Scans for installed crypto wallets and banking apps)",
        "android.permission.REQUEST_INSTALL_PACKAGES" to "HIGH: Install Other Packages (Dropper capability to sideload secondary malware)"
    )

    // Well-known brands commonly impersonated by sideloaded APK trojans
    val POPULAR_BRAND_MAP = mapOf(
        "whatsapp" to "com.whatsapp",
        "whatsapp update" to "com.whatsapp",
        "sbi" to "com.sbi.lotusintouch",
        "yono" to "com.sbi.lotusintouch",
        "sbi yono" to "com.sbi.lotusintouch",
        "google pay" to "com.google.android.apps.nfc.payment",
        "gpay" to "com.google.android.apps.nfc.payment",
        "phonepe" to "com.phonepe.app",
        "paytm" to "net.one97.paytm",
        "netflix" to "com.netflix.mediaclient",
        "netflix premium" to "com.netflix.mediaclient",
        "instagram" to "com.instagram.android",
        "instagram pro" to "com.instagram.android",
        "facebook" to "com.facebook.katana",
        "telegram" to "org.telegram.messenger",
        "customs clearance" to "gov.customs.official",
        "hdfc" to "com.snapwork.hdfc",
        "icici" to "com.csam.icici.bank.imobile"
    )

    fun inspectApk(context: Context, apkUri: Uri): ApkAnalysisData? {
        var tempFile: File? = null
        try {
            // Step 1: Copy InputStream to temp file in cache directory
            val cacheDir = context.cacheDir
            tempFile = File(cacheDir, "temp_scan_${System.currentTimeMillis()}.apk")
            context.contentResolver.openInputStream(apkUri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            val fileSizeMb = tempFile.length() / (1024.0 * 1024.0)
            val fileSizeFormatted = String.format("%.2f MB", fileSizeMb)
            val fileName = getFileName(context, apkUri) ?: tempFile.name

            // Step 2: Use PackageManager to parse APK archive
            val pm = context.packageManager
            @Suppress("DEPRECATION")
            val packageInfo = pm.getPackageArchiveInfo(
                tempFile.absolutePath,
                PackageManager.GET_PERMISSIONS
            ) ?: return null

            val appInfo = packageInfo.applicationInfo ?: return null
            appInfo.sourceDir = tempFile.absolutePath
            appInfo.publicSourceDir = tempFile.absolutePath

            val declaredAppName = try {
                pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                appInfo.packageName
            }

            val packageName = packageInfo.packageName ?: "unknown.package"
            val versionName = packageInfo.versionName ?: "1.0"

            val iconDrawable = try {
                pm.getApplicationIcon(appInfo)
            } catch (e: Exception) {
                null
            }
            val iconBitmap = iconDrawable?.let { drawableToBitmap(it) }

            // Step 3: Extract requested permissions & identify high-risk permissions
            @Suppress("DEPRECATION")
            val requestedPermsList = packageInfo.requestedPermissions?.toList() ?: emptyList()

            val highRiskList = mutableListOf<String>()
            for (perm in requestedPermsList) {
                if (HIGH_RISK_PERMISSIONS.containsKey(perm)) {
                    HIGH_RISK_PERMISSIONS[perm]?.let { highRiskList.add(it) }
                }
            }

            // Step 4: Detect Brand Impersonation / Name Discrepancy
            val lowerDeclared = declaredAppName.lowercase().trim()
            var isImpersonating = false
            var impersonatedBrand: String? = null

            for ((brandKeyword, officialPkg) in POPULAR_BRAND_MAP) {
                if (lowerDeclared.contains(brandKeyword)) {
                    if (!packageName.equals(officialPkg, ignoreCase = true) && !packageName.startsWith(officialPkg)) {
                        isImpersonating = true
                        impersonatedBrand = brandKeyword.uppercase()
                        break
                    }
                }
            }

            return ApkAnalysisData(
                fileName = fileName,
                fileSizeFormatted = fileSizeFormatted,
                declaredAppName = declaredAppName,
                packageName = packageName,
                versionName = versionName,
                requestedPermissions = requestedPermsList,
                highRiskPermissions = highRiskList,
                isImpersonatingKnownApp = isImpersonating,
                impersonatedAppName = impersonatedBrand,
                appIconBitmap = iconBitmap
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error inspecting APK archive", e)
            return null
        } finally {
            tempFile?.delete()
        }
    }

    fun buildTelemetryString(data: ApkAnalysisData): String {
        return buildString {
            appendLine("APK ARCHIVE METADATA & PERMISSION ANALYSIS:")
            appendLine("- File Name: ${data.fileName} (${data.fileSizeFormatted})")
            appendLine("- Declared App Name: \"${data.declaredAppName}\"")
            appendLine("- Package Name: ${data.packageName}")
            appendLine("- Version: ${data.versionName}")
            appendLine("- App Impersonation Flag: ${if (data.isImpersonatingKnownApp) "CRITICAL WARNING: Claims to be ${data.impersonatedAppName} but package name does not match official developer" else "NO BRAND MISMATCH DETECTED"}")
            appendLine("- Total Permissions Requested: ${data.requestedPermissions.size}")
            appendLine("- High-Risk / Dangerous Permissions (${data.highRiskPermissions.size}):")
            if (data.highRiskPermissions.isNotEmpty()) {
                data.highRiskPermissions.forEach { perm ->
                    appendLine("  * $perm")
                }
            } else {
                appendLine("  * None detected")
            }
            appendLine("- All Requested Permissions: ${data.requestedPermissions.joinToString(", ")}")
        }
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1 && cursor.moveToFirst()) {
                    cursor.getString(nameIndex)
                } else null
            }
        } catch (e: Exception) {
            uri.lastPathSegment
        }
    }

    fun convertDrawableToBitmap(drawable: Drawable): Bitmap {
        return drawableToBitmap(drawable)
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap
        }
        val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
        val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
