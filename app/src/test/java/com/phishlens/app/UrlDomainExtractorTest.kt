package com.phishlens.app

import com.phishlens.app.util.UrlDomainExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlDomainExtractorTest {

    @Test
    fun testExtractUrlsFromText() {
        val sampleText = "Check this link http://phish-site.xyz/login and also www.google.com for info"
        val urls = UrlDomainExtractor.extractUrls(sampleText)

        assertEquals(2, urls.size)
        assertTrue(urls.contains("http://phish-site.xyz/login"))
        assertTrue(urls.contains("https://www.google.com"))
    }

    @Test
    fun testExtractDomain() {
        val domain1 = UrlDomainExtractor.extractDomain("https://bank-kyc-update.com/login?user=1")
        assertEquals("bank-kyc-update.com", domain1)

        val domain2 = UrlDomainExtractor.extractDomain("usps-redelivery.xyz/track")
        assertEquals("usps-redelivery.xyz", domain2)
    }

    @Test
    fun testIsSuspiciousTld() {
        assertTrue(UrlDomainExtractor.isSuspiciousTld("scam-site.xyz"))
        assertTrue(UrlDomainExtractor.isSuspiciousTld("cheap-bank.top"))
        assertFalse(UrlDomainExtractor.isSuspiciousTld("google.com"))
        assertFalse(UrlDomainExtractor.isSuspiciousTld("cybercrime.gov.in"))
    }

    @Test
    fun testHasIpAddressHost() {
        assertTrue(UrlDomainExtractor.hasIpAddressHost("http://192.168.1.1/admin"))
        assertTrue(UrlDomainExtractor.hasIpAddressHost("10.0.0.1"))
        assertFalse(UrlDomainExtractor.hasIpAddressHost("https://phishlens.app"))
    }
}
