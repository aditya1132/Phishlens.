package com.phishlens.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GuardianAlertHelper {
    private const val TAG = "GuardianAlertHelper"

    /**
     * Generates a strictly privacy-safe alert string.
     * Contains only verdict level, threat category, and timestamp.
     * NEVER includes raw message content, photos, full URLs, or personal data.
     */
    fun formatPrivacySafeAlert(
        threatCategory: String,
        timestamp: Long = System.currentTimeMillis(),
        protectedName: String? = null
    ): String {
        val dateFormat = SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(timestamp))
        val senderPrefix = if (!protectedName.isNullOrBlank()) "$protectedName's phone" else "my device"

        return "🛡️ PhishLens Security Alert: A Dangerous scam ($threatCategory) was intercepted on $senderPrefix at $formattedDate. PhishLens blocked it safely.\n\n(Privacy-Safe Alert: Raw message content and links are never shared)."
    }

    /**
     * Creates an SMS Intent (ACTION_SENDTO) to open the user's messaging app with pre-filled payload.
     * Note: PhishLens does not require or use SEND_SMS permission; user explicitly confirms and taps send.
     */
    fun createSmsIntent(phoneNumber: String, messageText: String): Intent {
        val cleanNumber = phoneNumber.replace(Regex("[^0-9+]"), "")
        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$cleanNumber")
            putExtra("sms_body", messageText)
            putExtra(Intent.EXTRA_TEXT, messageText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /**
     * Creates a generic share Intent as a fallback or multi-channel option.
     */
    fun createShareAlertIntent(messageText: String): Intent {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, messageText)
            putExtra(Intent.EXTRA_SUBJECT, "PhishLens Security Alert")
        }
        return Intent.createChooser(shareIntent, "Send Alert to Guardian")
    }

    /**
     * Resolves Name and Phone Number from a selected Contact URI via the Android Contact Picker.
     * Safe & Play Store compliant: Does NOT require broad READ_CONTACTS permission.
     */
    fun resolveContactFromUri(context: Context, contactUri: Uri): Pair<String, String>? {
        return try {
            var name = "Trusted Contact"
            var phoneNumber = ""

            // 1. Try querying Phone data kind directly
            val cursor = context.contentResolver.query(
                contactUri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                null
            )

            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                    if (nameIndex != -1) {
                        name = it.getString(nameIndex) ?: name
                    }
                    if (numberIndex != -1) {
                        phoneNumber = it.getString(numberIndex) ?: ""
                    }
                }
            }

            if (phoneNumber.isNotBlank()) {
                Pair(name, phoneNumber)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resolve contact from URI: ${e.message}", e)
            null
        }
    }
}
