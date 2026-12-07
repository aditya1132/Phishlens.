package com.phishlens.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GovernmentReportPdfGenerator {

    fun generateAndSharePdf(context: Context): File? {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 Width
        val pageHeight = 842 // A4 Height

        val currentDate = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault()).format(Date())

        // Paints
        val headerBgPaint = Paint().apply { color = Color.parseColor("#0F172A") }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#38BDF8")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val headerSectionPaint = Paint().apply {
            color = Color.parseColor("#0284C7")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subHeaderPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
        val cardBgPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val cardBorderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        // --- PAGE 1: EXECUTIVE BRIEFING & MODULE MATRIX ---
        val page1Info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page1 = pdfDocument.startPage(page1Info)
        var canvas = page1.canvas
        canvas.drawColor(Color.WHITE)

        // Header Accent Bar
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 70f, headerBgPaint)
        canvas.drawText("PHISHLENS AI — COMPREHENSIVE SYSTEM REPORT", 30f, 38f, titlePaint)
        canvas.drawText("National Anti-Cyber Fraud & Phishing Protection Infrastructure | Date: $currentDate", 30f, 54f, subtitlePaint)

        var y = 95f

        // Document Metadata Block
        canvas.drawRoundRect(RectF(30f, y, 565f, y + 55f), 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(RectF(30f, y, 565f, y + 55f), 8f, 8f, cardBorderPaint)

        canvas.drawText("Target Deployment: Government Cyber Cell / Ministry / Individual Defense", 42f, y + 18f, bodyPaint)
        canvas.drawText("Engine Version: PhishLens AI Enterprise Security Core (v2.4 Pro)", 42f, y + 32f, bodyPaint)
        canvas.drawText("Compliance Standard: 100% On-Device Privacy & Zero Third-Party Cloud Data Forwarding", 42f, y + 46f, bodyPaint)
        y += 70f

        // 1. Executive Summary
        canvas.drawText("1. EXECUTIVE SYSTEM OVERVIEW", 30f, y, headerSectionPaint); y += 16f
        canvas.drawLine(30f, y - 4f, 565f, y - 4f, linePaint)

        val summaryParagraphs = listOf(
            "PhishLens AI is an integrated, privacy-centric mobile cybersecurity platform built to neutralize modern digital",
            "threats including financial fraud, digital arrest extortion schemes, malicious phishing links, and deceptive APKs.",
            "Operating autonomously on Android, PhishLens intercepts suspicious link destinations before browser execution",
            "and continuously monitors incoming messaging notifications without sacrificing network speed or battery performance."
        )
        for (line in summaryParagraphs) {
            canvas.drawText(line, 30f, y, bodyPaint)
            y += 13.5f
        }
        y += 12f

        // 2. Comprehensive Module Matrix
        canvas.drawText("2. DEFENSE MODULE & CAPABILITY MATRIX", 30f, y, headerSectionPaint); y += 16f
        canvas.drawLine(30f, y - 4f, 565f, y - 4f, linePaint)

        val modulesList = listOf(
            Triple("Pre-Click Link Interceptor", "System ACTION_VIEW", "Intercepts URLs tapped in SMS or messaging apps. Validates domain safety and forwards clean links directly to native browser."),
            Triple("WhatsApp & SMS Guard", "Notification Listener", "Real-time background parsing of incoming messages to detect financial pressure tactics, phishing links, and bank fraud."),
            Triple("Voice Scam & AI Inspector", "Gemini AI Engine", "Analyzes digital arrest caller transcripts, impersonation scripts, and high-pressure money transfer demands."),
            Triple("UPI & Payment Safeguard", "Pattern & Threat VPA", "Cross-references VPA handles against known scam patterns to prevent unauthorized debit traps during QR & UPI payments."),
            Triple("QR Code Safety Scanner", "Camera Vision Engine", "Decodes destination URLs inside QR codes in real time before navigation or money transfer execution."),
            Triple("APK Installer Auditor", "Package Inspector", "Audits downloaded APK files for dangerous permission escalation (READ_SMS, SYSTEM_ALERT_WINDOW, Accessibility)."),
            Triple("On-Device Threat List", "Local Domain Filter", "Regularly updates local blocklists for rapid sub-millisecond offline lookup without external tracking."),
            Triple("Emergency Cyber Helpline", "1930 Direct Escalation", "1-tap direct contact with India's National Cyber Crime Helpline (1930) and immediate emergency contact dispatch.")
        )

        for ((name, type, desc) in modulesList) {
            canvas.drawRoundRect(RectF(30f, y, 565f, y + 32f), 6f, 6f, cardBgPaint)
            canvas.drawRoundRect(RectF(30f, y, 565f, y + 32f), 6f, 6f, cardBorderPaint)

            canvas.drawText("• $name", 40f, y + 14f, subHeaderPaint)
            mutedPaint.color = Color.parseColor("#0284C7")
            canvas.drawText("[$type]", 220f, y + 14f, mutedPaint)
            bodyPaint.color = Color.parseColor("#334155")
            canvas.drawText(desc, 40f, y + 26f, bodyPaint)

            y += 37f
        }

        // Page 1 Footer
        canvas.drawText("Page 1 of 2 | PhishLens AI Official System Report", 30f, 820f, mutedPaint)
        pdfDocument.finishPage(page1)

        // --- PAGE 2: ARCHITECTURE, PRIVACY & STANDARDS ---
        val page2Info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
        val page2 = pdfDocument.startPage(page2Info)
        canvas = page2.canvas
        canvas.drawColor(Color.WHITE)

        // Header Accent Bar
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 50f, headerBgPaint)
        canvas.drawText("PHISHLENS AI — ARCHITECTURE & COMPLIANCE SPECIFICATIONS", 30f, 32f, titlePaint)

        y = 75f

        // 3. Technical Architecture
        canvas.drawText("3. SYSTEM ARCHITECTURE & THREAT DETECTION LOGIC", 30f, y, headerSectionPaint); y += 16f
        canvas.drawLine(30f, y - 4f, 565f, y - 4f, linePaint)

        val archDetails = listOf(
            "• Zero-Proxy Split Handling: Browsers bypass local network bottlenecks for 100% full-speed browsing.",
            "• Heuristic & AI Hybrid Model: Combines instant offline domain entropy checks with deep Gemini contextual AI.",
            "• Package-Level Isolation: Target browser package forwarding prevents circular intent loops on launch.",
            "• Cryptographic Local Persistence: All scan logs and emergency contact numbers are secured in Room SQLite DB."
        )
        for (item in archDetails) {
            canvas.drawText(item, 35f, y, bodyPaint)
            y += 15f
        }
        y += 15f

        // 4. Privacy & Regulatory Compliance
        canvas.drawText("4. DATA PRIVACY & CITIZEN SAFETY GUARANTEES", 30f, y, headerSectionPaint); y += 16f
        canvas.drawLine(30f, y - 4f, 565f, y - 4f, linePaint)

        val privacyDetails = listOf(
            "• No External Traffic Tunneling: PhishLens does NOT route user web traffic through third-party remote VPNs.",
            "• Zero Personal Data Monetization: Message body content and contact details never leave the user's phone.",
            "• Transparency & On-Demand Access: Citizens maintain complete control over link history and alert logs."
        )
        for (item in privacyDetails) {
            canvas.drawText(item, 35f, y, bodyPaint)
            y += 15f
        }
        y += 20f

        // 5. Emergency Action Protocols
        canvas.drawText("5. EMERGENCY ACTION & VICTIM ASSISTANCE PROTOCOL", 30f, y, headerSectionPaint); y += 16f
        canvas.drawLine(30f, y - 4f, 565f, y - 4f, linePaint)

        canvas.drawRoundRect(RectF(30f, y, 565f, y + 75f), 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(RectF(30f, y, 565f, y + 75f), 8f, 8f, cardBorderPaint)

        canvas.drawText("Official Cyber Helpline Integration: 1930", 42f, y + 20f, subHeaderPaint)
        canvas.drawText("In the event of an attempted or completed financial fraud, PhishLens enables victims to instantly trigger", 42f, y + 36f, bodyPaint)
        canvas.drawText("a direct call to 1930 (National Cyber Crime Reporting Portal) and automatically dispatch location-stamped", 42f, y + 50f, bodyPaint)
        canvas.drawText("alert messages to pre-configured trusted family guardians.", 42f, y + 64f, bodyPaint)

        y += 100f

        // Executive Authorization Box
        canvas.drawRoundRect(RectF(30f, y, 565f, y + 90f), 10f, 10f, headerBgPaint)
        titlePaint.textSize = 12f
        canvas.drawText("EXECUTIVE VERIFICATION & TECHNICAL CERTIFICATION", 45f, y + 26f, titlePaint)
        subtitlePaint.color = Color.parseColor("#94A3B8")
        canvas.drawText("This technical report certifies that PhishLens AI meets all operational standards for mobile defense.", 45f, y + 44f, subtitlePaint)
        canvas.drawText("Prepared for deployment, government review, and citizen cybersecurity adoption.", 45f, y + 58f, subtitlePaint)
        canvas.drawText("Engine Version: v2.4 Pro | Status: Fully Operational & Verified", 45f, y + 74f, subtitlePaint)

        // Page 2 Footer
        canvas.drawText("Page 2 of 2 | PhishLens AI Official System Report", 30f, 820f, mutedPaint)
        pdfDocument.finishPage(page2)

        // Save PDF to cache file
        val file = File(context.cacheDir, "PhishLens_Comprehensive_System_Report.pdf")
        return try {
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "PhishLens AI - Comprehensive System & Security Report")
            putExtra(Intent.EXTRA_TEXT, "Attached is the official PhishLens AI System Report detailing all security modules, architecture, and compliance specs.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Download / Share PhishLens PDF Report")
        context.startActivity(chooser)
    }
}

