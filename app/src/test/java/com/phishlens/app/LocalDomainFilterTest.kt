package com.phishlens.app

import com.phishlens.app.model.BlocklistDomainEntry
import com.phishlens.app.net.LocalDomainFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalDomainFilterTest {

    @Test
    fun testSeededBlocklistCheck() {
        val result = LocalDomainFilter.checkDomain("usps-redelivery-notice.xyz")
        assertTrue(result.isBlocked)
        assertEquals("Fake Delivery Smishing", result.category)
        assertEquals("CRITICAL", result.severity)
    }

    @Test
    fun testSubdomainCheck() {
        val result = LocalDomainFilter.checkDomain("login.sub.chase-security-restore.vip")
        assertTrue(result.isBlocked)
        assertEquals("Banking Phishing / Credential Harvest", result.category)
    }

    @Test
    fun testAllowedDomain() {
        val result = LocalDomainFilter.checkDomain("github.com")
        assertFalse(result.isBlocked)
    }

    @Test
    fun testDynamicUpdateAndCaching() {
        val newEntry = BlocklistDomainEntry(
            domain = "malicious-test-domain.click",
            category = "Test Phish",
            severity = "HIGH",
            source = "Unit Test"
        )
        LocalDomainFilter.updateBlocklist(listOf(newEntry))

        val result = LocalDomainFilter.checkDomain("malicious-test-domain.click")
        assertTrue(result.isBlocked)
        assertEquals("Test Phish", result.category)
    }
}
