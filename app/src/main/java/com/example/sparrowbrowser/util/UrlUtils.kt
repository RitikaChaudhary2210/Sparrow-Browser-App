package com.example.sparrowbrowser.util

import android.net.Uri
import java.net.URLEncoder

object UrlUtils {

    private const val SEARCH_URL = "https://www.google.com/search?q="

    fun resolveInput(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""

        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return trimmed
        }

        if (trimmed.contains(".") && !trimmed.contains(" ")) {
            return "https://$trimmed"
        }

        return SEARCH_URL + URLEncoder.encode(trimmed, Charsets.UTF_8.name())
    }

    fun getDisplayUrl(url: String): String {
        return try {
            val uri = Uri.parse(url)
            val host = uri.host ?: return url
            val path = uri.encodedPath.orEmpty()
            val query = uri.encodedQuery?.let { "?$it" }.orEmpty()
            if (path.isEmpty() || path == "/") host else "$host$path$query"
        } catch (_: Exception) {
            url
        }
    }

    fun isSecure(url: String): Boolean = url.startsWith("https://", ignoreCase = true)

    fun getDomain(url: String): String? {
        return try {
            Uri.parse(url).host
        } catch (_: Exception) {
            null
        }
    }
}
