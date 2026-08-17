package com.dhidroid.dhidroidbrowser.browser.engine

import android.util.Patterns

object UrlUtils {
    fun normalizeInput(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""

        // Check if it's already a valid URL
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }

        // Check if it looks like a domain or IP (using Android Patterns)
        val isDomain = Patterns.DOMAIN_NAME.matcher(trimmed).matches()
        val isIp = Patterns.IP_ADDRESS.matcher(trimmed).matches()

        if (isDomain || isIp || trimmed.contains("localhost")) {
            return "https://$trimmed"
        }

        // Otherwise, treat it as a search query
        // We'll use DuckDuckGo as default for now
        return "https://duckduckgo.com/?q=${android.net.Uri.encode(trimmed)}"
    }
}
