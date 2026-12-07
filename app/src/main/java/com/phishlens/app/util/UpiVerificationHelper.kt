package com.phishlens.app.util

import android.net.Uri
import com.phishlens.app.model.UpiCheckStatus
import com.phishlens.app.model.UpiPayload
import com.phishlens.app.model.UpiVerificationCheckItem
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale

object UpiVerificationHelper {

    // Legitimate known Bank PSP handle suffixes in India
    private val KNOWN_PSP_HANDLES = setOf(
        "okaxis", "okhdfcbank", "okicici", "oksbi",
        "ybl", "ibl", "axl", "paytm", "upi",
        "postbank", "kotak", "icici", "hdfcbank", "sbi",
        "barodampay", "fed", "aubank", "idfcbank", "indus",
        "fbl", "yesbank", "mahb", "pnb", "canara", "unionbank",
        "citi", "dbs", "hsbc", "sc", "airtel", "amazonpay",
        "jupiteraxis", "freecharge", "sliceaxis", "cred", "naviaxis"
    )

    // Suspicious typosquatting or fake authority handle suffixes
    private val SUSPICIOUS_HANDLE_PATTERNS = listOf(
        "okaxls", "paytmm", "ybl-bank", "sbi-kyc", "hdfc-support",
        "paytm-refund", "axis-help", "upi-care", "icici-verify",
        "sbi-help", "kyc-update", "refund-desk", "post-office", "toll-pay"
    )

    // High-risk prefix keywords frequently observed in smishing & UPI social engineering
    private val HIGH_RISK_PREFIX_KEYWORDS = listOf(
        "refund", "support", "helpline", "kyc", "lottery",
        "winner", "cashback", "customs", "mseb", "billdesk",
        "task", "parttime", "earning", "reward", "bonus",
        "claim", "overdue", "toll", "traffic.challan", "disconnection"
    )

    fun isUpiUri(text: String): Boolean {
        val trimmed = text.trim()
        return trimmed.startsWith("upi://pay", ignoreCase = true) ||
                trimmed.startsWith("upi://", ignoreCase = true)
    }

    fun parseUpiUri(uriString: String, surroundingContext: String? = null): UpiPayload? {
        val trimmed = uriString.trim()
        if (!isUpiUri(trimmed)) return null

        return try {
            val uri = Uri.parse(trimmed)
            val vpa = uri.getQueryParameter("pa") ?: ""
            if (vpa.isBlank()) return null

            val payeeName = uri.getQueryParameter("pn")?.let { decodeParam(it) }
            val amount = uri.getQueryParameter("am")
            val currency = uri.getQueryParameter("cu") ?: "INR"
            val transactionNote = uri.getQueryParameter("tn")?.let { decodeParam(it) }
            val merchantCode = uri.getQueryParameter("mc")
            val transactionRef = uri.getQueryParameter("tr")

            UpiPayload(
                vpa = vpa.trim(),
                payeeName = payeeName?.trim(),
                amount = amount?.trim(),
                currency = currency,
                transactionNote = transactionNote?.trim(),
                merchantCode = merchantCode?.trim(),
                transactionRef = transactionRef?.trim(),
                rawUri = trimmed,
                contextMessage = surroundingContext
            )
        } catch (e: Exception) {
            // Fallback manual query string parsing
            parseUpiUriFallback(trimmed, surroundingContext)
        }
    }

    private fun parseUpiUriFallback(uriString: String, context: String?): UpiPayload? {
        return try {
            val queryStart = uriString.indexOf('?')
            if (queryStart == -1) return null
            val queryString = uriString.substring(queryStart + 1)
            val params = queryString.split("&").associate { param ->
                val parts = param.split("=")
                val key = parts.getOrNull(0) ?: ""
                val value = parts.getOrNull(1) ?: ""
                key to decodeParam(value)
            }

            val vpa = params["pa"] ?: return null
            if (vpa.isBlank()) return null

            UpiPayload(
                vpa = vpa.trim(),
                payeeName = params["pn"]?.trim(),
                amount = params["am"]?.trim(),
                currency = params["cu"] ?: "INR",
                transactionNote = params["tn"]?.trim(),
                merchantCode = params["mc"]?.trim(),
                transactionRef = params["tr"]?.trim(),
                rawUri = uriString,
                contextMessage = context
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun decodeParam(param: String): String {
        return try {
            URLDecoder.decode(param, StandardCharsets.UTF_8.name())
        } catch (e: Exception) {
            param
        }
    }

    fun validateVpaFormat(vpa: String): UpiVerificationCheckItem {
        val trimmed = vpa.trim().lowercase(Locale.getDefault())
        if (!trimmed.contains("@")) {
            return UpiVerificationCheckItem(
                id = "format_check",
                title = "VPA Format Check",
                description = "Invalid UPI ID structure (missing '@' separator)",
                status = UpiCheckStatus.FAIL,
                details = "A valid UPI ID must follow the standard handle@bank structure (e.g. name@okhdfcbank)."
            )
        }

        val parts = trimmed.split("@")
        if (parts.size != 2 || parts[0].isBlank() || parts[1].isBlank()) {
            return UpiVerificationCheckItem(
                id = "format_check",
                title = "VPA Format Check",
                description = "Malformed UPI ID structure",
                status = UpiCheckStatus.FAIL,
                details = "UPI ID contains empty handle or bank identifier."
            )
        }

        val (handle, bankSuffix) = parts

        // Check if bank suffix matches known typosquats or fake patterns
        if (SUSPICIOUS_HANDLE_PATTERNS.any { bankSuffix.contains(it) }) {
            return UpiVerificationCheckItem(
                id = "format_check",
                title = "Bank Handle Suffix",
                description = "Suspicious or spoofed bank suffix (@$bankSuffix)",
                status = UpiCheckStatus.FAIL,
                details = "The suffix '@$bankSuffix' mimics legitimate payment service providers but matches known fraud patterns."
            )
        }

        // Check if handle prefix contains deceptive authority keywords
        val flaggedPrefix = HIGH_RISK_PREFIX_KEYWORDS.firstOrNull { handle.contains(it) }
        if (flaggedPrefix != null) {
            val isKnownBank = KNOWN_PSP_HANDLES.contains(bankSuffix)
            return UpiVerificationCheckItem(
                id = "format_check",
                title = "VPA Prefix & Handle Analysis",
                description = "Deceptive keyword detected in ID prefix ('$flaggedPrefix')",
                status = if (isKnownBank) UpiCheckStatus.WARN else UpiCheckStatus.FAIL,
                details = "Scammers often create fake VPAs with prefixes like '$flaggedPrefix' to impersonate official refund desks, utility billers, or customer care."
            )
        }

        // Check against known PSP handle list
        val isRecognizedPsp = KNOWN_PSP_HANDLES.contains(bankSuffix)
        return if (isRecognizedPsp) {
            UpiVerificationCheckItem(
                id = "format_check",
                title = "VPA Format & PSP Suffix",
                description = "Valid VPA structure matching verified bank handle (@$bankSuffix)",
                status = UpiCheckStatus.PASS,
                details = "The UPI handle structure is syntactically sound and registered with a recognized bank PSP."
            )
        } else {
            UpiVerificationCheckItem(
                id = "format_check",
                title = "VPA Format Check",
                description = "Uncommon or custom bank handle (@$bankSuffix)",
                status = UpiCheckStatus.WARN,
                details = "The handle suffix '@$bankSuffix' is not in the list of top verified PSPs. Verify the payee before sending payment."
            )
        }
    }

    fun checkPayeeNameMatch(
        vpa: String,
        payeeName: String?,
        transactionNote: String?,
        amount: String?
    ): UpiVerificationCheckItem {
        val trimmedVpa = vpa.trim().lowercase(Locale.getDefault())
        val name = payeeName?.trim() ?: ""
        val note = transactionNote?.trim() ?: ""

        // Check for OLX / Marketplace "Scan to Receive Money" deception
        val isReceiveScamPattern = note.contains("receive", ignoreCase = true) ||
                note.contains("credit", ignoreCase = true) ||
                note.contains("accept payment", ignoreCase = true) ||
                note.contains("cashback", ignoreCase = true) ||
                name.contains("Scan to receive", ignoreCase = true)

        if (isReceiveScamPattern) {
            return UpiVerificationCheckItem(
                id = "name_match_check",
                title = "Payee Intent & Marketplace Trap Check",
                description = "CRITICAL: 'Scan QR to Receive Money' scam pattern detected",
                status = UpiCheckStatus.FAIL,
                details = "UPI QR codes and payment requests CANNOT credit your bank account. Entering your UPI PIN will DEBIT money from you immediately."
            )
        }

        // Check if name is missing or placeholder
        if (name.isBlank()) {
            return UpiVerificationCheckItem(
                id = "name_match_check",
                title = "Payee Name Authenticity",
                description = "No registered merchant name specified in payment request",
                status = UpiCheckStatus.WARN,
                details = "Unspecified merchant name. Your UPI app will show the actual bank-registered account name upon entry."
            )
        }

        // Check for impersonation of official bodies by personal names
        val claimsOfficial = note.contains("electricity", ignoreCase = true) ||
                note.contains("mseb", ignoreCase = true) ||
                note.contains("bses", ignoreCase = true) ||
                note.contains("refund", ignoreCase = true) ||
                note.contains("bank kyc", ignoreCase = true) ||
                note.contains("police", ignoreCase = true) ||
                note.contains("challan", ignoreCase = true)

        val isPersonalName = name.split(" ").size in 2..3 && !name.contains("Pvt", ignoreCase = true) &&
                !name.contains("Ltd", ignoreCase = true) && !name.contains("Enterprise", ignoreCase = true) &&
                !name.contains("Store", ignoreCase = true)

        if (claimsOfficial && isPersonalName) {
            return UpiVerificationCheckItem(
                id = "name_match_check",
                title = "Payee Identity & Note Match",
                description = "Discrepancy: Official utility claim directed to personal individual account ($name)",
                status = UpiCheckStatus.FAIL,
                details = "The transaction note references an official bill/refund, but the receiving account belongs to an individual ($name)."
            )
        }

        // Check if payee name contains deceptive keywords
        val hasSuspiciousNameKeyword = HIGH_RISK_PREFIX_KEYWORDS.any { name.contains(it, ignoreCase = true) }
        if (hasSuspiciousNameKeyword) {
            return UpiVerificationCheckItem(
                id = "name_match_check",
                title = "Payee Name Authenticity",
                description = "Generic or suspicious title ('$name')",
                status = UpiCheckStatus.WARN,
                details = "Payee name uses generic claim keywords rather than a verified business identity."
            )
        }

        return UpiVerificationCheckItem(
            id = "name_match_check",
            title = "Payee Name Authenticity",
            description = "Payee name matches typical merchant pattern ($name)",
            status = UpiCheckStatus.PASS,
            details = "Payee name is formatted consistently with registered payment accounts."
        )
    }
}
