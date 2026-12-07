package com.phishlens.app

import com.phishlens.app.model.UpiCheckStatus
import com.phishlens.app.util.UpiVerificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testUpiUriDetectionAndParsing() {
        val uri = "upi://pay?pa=merchant@okaxis&pn=Verified%20Store&am=499.00&cu=INR&tn=Invoice%208921"
        assertTrue(UpiVerificationHelper.isUpiUri(uri))

        val parsed = UpiVerificationHelper.parseUpiUri(uri)
        assertNotNull(parsed)
        assertEquals("merchant@okaxis", parsed?.vpa)
        assertEquals("Verified Store", parsed?.payeeName)
        assertEquals("499.00", parsed?.amount)
        assertEquals("Invoice 8921", parsed?.transactionNote)
    }

    @Test
    fun testUpiFormatValidation() {
        val validCheck = UpiVerificationHelper.validateVpaFormat("electricity.bill.desk@ybl")
        assertEquals(UpiCheckStatus.PASS, validCheck.status)

        val invalidFormatCheck = UpiVerificationHelper.validateVpaFormat("invalid_vpa_without_handle")
        assertEquals(UpiCheckStatus.FAIL, invalidFormatCheck.status)
    }

    @Test
    fun testUpiPspHandleSuffixCheck() {
        val recognizedCheck = UpiVerificationHelper.validateVpaFormat("user@okhdfcbank")
        assertEquals(UpiCheckStatus.PASS, recognizedCheck.status)

        val unknownCheck = UpiVerificationHelper.validateVpaFormat("scammer@fakebank")
        assertEquals(UpiCheckStatus.WARN, unknownCheck.status)
    }

    @Test
    fun testPayeeMismatchDetection() {
        val mismatch = UpiVerificationHelper.checkPayeeNameMatch(
            vpa = "electricity.desk@ybl",
            payeeName = "Ramesh Kumar",
            transactionNote = "Electricity Bill Payment",
            amount = "1250.00"
        )
        assertEquals(UpiCheckStatus.FAIL, mismatch.status)
    }
}
