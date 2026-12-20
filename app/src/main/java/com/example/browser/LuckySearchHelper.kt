package com.example.browser

import android.net.Uri
import com.example.data.preferences.SearchEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Resolves the first organic search result URL directly on IO without loading
 * the full search results page in WebView (for the "Lucky" search shortcut).
 */
object LuckySearchHelper {
    private const val TIMEOUT_MS = 4500
    private const val MAX_HTML_CHARS = 220_000
    private const val DESKTOP_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val ddgResultRegex = Regex(
        """<a[^>]*class="[^"]*result__a[^"]*"[^>]*href="([^"]+)"""",
        RegexOption.IGNORE_CASE
    )
    private val bingResultRegex = Regex(
        """<li[^>]*class="[^"]*b_algo[^"]*"[^>]*>[\s\S]*?<h2[^>]*>[\s\S]*?<a[^>]*href="(https?://[^"]+)"""",
        RegexOption.IGNORE_CASE
    )
    private val genericHrefRegex = Regex(
        """href="(https?://[^"]+)"""",
        RegexOption.IGNORE_CASE
    )

    suspend fun resolveFirstResultUrl(
        rawQuery: String,
        searchEngine: SearchEngine,
        httpsFirst: Boolean
    ): String? = withContext(Dispatchers.IO) {
        val query = rawQuery.trim()
        if (query.isEmpty()) return@withContext null

        // If the user already typed a domain or full URL, open it directly
        val directUrl = UrlSafetyHelper.resolveInputToUrl(query, searchEngine, httpsFirst)
        val looksLikeDirectSite = query.startsWith("http://", true) ||
            query.startsWith("https://", true) ||
            (!query.contains(" ") && query.contains(".") && !query.startsWith(".") && !query.endsWith("."))
        if (looksLikeDirectSite) return@withContext directUrl

        val encoded = runCatching { URLEncoder.encode(query, "UTF-8") }.getOrDefault(query)

        // Try engine-specific fast path first, then reliable static HTML fallbacks
        val candidates: List<() -> String?> = when (searchEngine) {
            SearchEngine.GOOGLE -> listOf(
                { resolveGoogleBtnI(encoded) },
                { resolveDuckDuckGoHtml(encoded) },
                { resolveBingHtml(encoded) }
            )
            SearchEngine.BING -> listOf(
                { resolveBingHtml(encoded) },
                { resolveDuckDuckGoHtml(encoded) }
            )
            SearchEngine.BRAVE -> listOf(
                { resolveBraveHtml(encoded) },
                { resolveDuckDuckGoHtml(encoded) }
            )
            SearchEngine.DUCKDUCKGO -> listOf(
                { resolveDuckDuckGoHtml(encoded) },
                { resolveBingHtml(encoded) }
            )
            SearchEngine.ECOSIA -> listOf(
                { resolveDuckDuckGoHtml(encoded) },
                { resolveBingHtml(encoded) }
            )
        }

        for (resolver in candidates) {
            val found = runCatching { resolver() }.getOrNull()
            if (!found.isNullOrBlank() && isValidResultUrl(found)) {
                return@withContext if (httpsFirst && found.startsWith("http://", ignoreCase = true)) {
                    "https://" + found.removePrefix("http://").removePrefix("HTTP://")
                } else {
                    found
                }
            }
        }
        null
    }

    private fun resolveGoogleBtnI(encodedQuery: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://www.google.com/search?q=$encodedQuery&btnI=1")
            conn = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("User-Agent", DESKTOP_UA)
                setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            }
            val code = conn.responseCode
            val location = conn.getHeaderField("Location")?.trim().orEmpty()
            if (code in 300..399 && location.isNotBlank()) {
                // Google often redirects to /url?q=https://target.com...
                val unwrapped = unwrapRedirectParam(location)
                if (unwrapped != null && !isSearchEngineHost(unwrapped)) unwrapped else null
            } else null
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    private fun resolveDuckDuckGoHtml(encodedQuery: String): String? {
        val html = fetchHtml("https://html.duckduckgo.com/html/?q=$encodedQuery") ?: return null
        val match = ddgResultRegex.find(html) ?: return null
        val rawHref = htmlUnescape(match.groupValues[1])
        val normalized = when {
            rawHref.startsWith("//") -> "https:$rawHref"
            rawHref.startsWith("/") -> "https://duckduckgo.com$rawHref"
            else -> rawHref
        }
        val unwrapped = unwrapRedirectParam(normalized) ?: normalized
        return unwrapped.takeIf { !isSearchEngineHost(it) }
    }

    private fun resolveBingHtml(encodedQuery: String): String? {
        val html = fetchHtml("https://www.bing.com/search?q=$encodedQuery") ?: return null
        val match = bingResultRegex.find(html) ?: return null
        val rawHref = htmlUnescape(match.groupValues[1])
        return rawHref.takeIf { !isSearchEngineHost(it) }
    }

    private fun resolveBraveHtml(encodedQuery: String): String? {
        val html = fetchHtml("https://search.brave.com/search?q=$encodedQuery") ?: return null
        for (match in genericHrefRegex.findAll(html)) {
            val href = htmlUnescape(match.groupValues[1])
            if (isValidResultUrl(href) && !isSearchEngineHost(href) && !href.contains("brave.com", true)) {
                return href
            }
        }
        return null
    }

    private fun fetchHtml(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("User-Agent", DESKTOP_UA)
                setRequestProperty("Accept", "text/html,application/xhtml+xml")
                setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            }
            if (conn.responseCode !in 200..299) return null
            val sb = StringBuilder()
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                val buf = CharArray(4096)
                while (sb.length < MAX_HTML_CHARS) {
                    val read = reader.read(buf)
                    if (read <= 0) break
                    sb.append(buf, 0, read)
                }
            }
            sb.toString()
        } catch (_: Exception) {
            null
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    private fun unwrapRedirectParam(rawUrl: String): String? {
        return runCatching {
            val uri = Uri.parse(rawUrl)
            val candidate = uri.getQueryParameter("uddg")
                ?: uri.getQueryParameter("q")
                ?: uri.getQueryParameter("u")
                ?: return@runCatching null
            val decoded = if (candidate.startsWith("http://", true) || candidate.startsWith("https://", true)) {
                candidate
            } else {
                runCatching { URLDecoder.decode(candidate, "UTF-8") }.getOrDefault(candidate)
            }
            if (decoded.startsWith("http://", true) || decoded.startsWith("https://", true)) decoded else null
        }.getOrNull()
    }

    private fun htmlUnescape(s: String): String =
        s.replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")

    private fun isSearchEngineHost(url: String): Boolean {
        val host = runCatching { Uri.parse(url).host?.lowercase().orEmpty() }.getOrDefault("")
        return host.contains("duckduckgo.") ||
            host.contains("google.") ||
            host.contains("bing.") ||
            host.contains("brave.") ||
            host.contains("ecosia.") ||
            host.contains("gstatic.") ||
            host.contains("googleapis.") ||
            host.contains("schema.org") ||
            host.contains("w3.org") ||
            host.isBlank()
    }

    private fun isValidResultUrl(url: String): Boolean {
        return UrlSafetyHelper.isAllowedExternalScheme(url) && !isSearchEngineHost(url)
    }
}
