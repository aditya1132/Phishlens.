package com.phishlens.app

import com.phishlens.app.data.remote.GeminiSecurityService
import com.phishlens.app.model.ScanSource
import com.phishlens.app.model.VerdictLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiSecurityServiceTest {

    @Test
    fun testGenerateFallbackAnalysis_ForUrgentBankSmishing() {
        val sampleText = "URGENT: Your HDFC bank account is suspended due to missing KYC. Update at http://usps-redelivery-notice.xyz immediately or your account will be blocked!"
        val result = GeminiSecurityService.buildFallbackScanResult(
            rawText = sampleText,
            scanSource = ScanSource.TEXT_INPUT,
            senderInfo = "HDFC-ALERT"
        )

        assertNotNull(result)
        assertEquals(VerdictLevel.HIGH_RISK, result.verdict)
        assertTrue(result.isOfflineFallback)
        assertTrue(result.briefExplanation.contains("Quick Check") || result.summaryTitle.contains("Quick Check"))
        assertTrue(result.redFlags.isNotEmpty())
    }

    @Test
    fun testGenerateFallbackAnalysis_For2FaOtpMessage() {
        val otpText = "Your Google verification code is 849201. Do not share this OTP with anyone."
        val result = GeminiSecurityService.buildFallbackScanResult(
            rawText = otpText,
            scanSource = ScanSource.TEXT_INPUT,
            senderInfo = "GOOGLE"
        )

        assertNotNull(result)
        assertEquals(VerdictLevel.SAFE, result.verdict)
        assertTrue(result.isOfflineFallback)
        assertEquals("Standard Security / OTP Message", result.threatCategory)
    }

    @Test
    fun testGenerateFallbackAnalysis_ForApkMetadata() {
        val apkText = "APK Archive Metadata: claims to be WhatsApp, package com.fake.whatsapp, requests ACCESSIBILITY and RECEIVE_SMS permissions"
        val result = GeminiSecurityService.buildFallbackScanResult(
            rawText = apkText,
            scanSource = ScanSource.APK_FILE,
            senderInfo = "fake_whatsapp.apk"
        )

        assertNotNull(result)
        assertEquals(VerdictLevel.HIGH_RISK, result.verdict)
        assertTrue(result.isOfflineFallback)
        assertTrue(result.redFlags.any { redFlag -> redFlag.title.contains("Accessibility") || redFlag.title.contains("Impersonation") })
    }
}
