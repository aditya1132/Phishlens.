package com.phishlens.app.util

import java.net.URI
import java.util.regex.Pattern

object UrlDomainExtractor {
    private val URL_PATTERN = Pattern.compile(
        "\\b((?:https?|ftp)://|www\\.)[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]",
        Pattern.CASE_INSENSITIVE
    )

    private val SUSPICIOUS_TLDS = setOf(
        "xyz", "top", "work", "loan", "club", "vip", "click", "rest", "support",
        "cam", "link", "gq", "ml", "cf", "ga", "tk", "sbs", "icu", "site"
    )

    fun extractUrls(text: String): List<String> {
        val urls = mutableListOf<String>()
        val matcher = URL_PATTERN.matcher(text)
        while (matcher.find()) {
            var url = matcher.group()
            if (!url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("ftp://")) {
                url = "https://$url"
            }
            urls.add(url)
        }
        return urls.distinct()
    }

    fun extractDomain(urlStr: String): String {
        return try {
            val formatted = if (!urlStr.startsWith("http://") && !urlStr.startsWith("https://")) {
                "https://$urlStr"
            } else {
                urlStr
            }
            val uri = URI(formatted)
            uri.host ?: formatted
        } catch (e: Exception) {
            urlStr
        }
    }

    fun isSuspiciousTld(domain: String): Boolean {
        val parts = domain.split(".")
        if (parts.size >= 2) {
            val tld = parts.last().lowercase()
            return SUSPICIOUS_TLDS.contains(tld)
        }
        return false
    }

    fun hasIpAddressHost(url: String): Boolean {
        val ipRegex = Regex("^(?:http[s]?://)?\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}")
        return ipRegex.containsMatchIn(url)
    }
}
