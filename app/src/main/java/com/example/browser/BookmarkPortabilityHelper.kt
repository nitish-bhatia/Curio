package com.example.browser

import com.example.data.local.BookmarkEntity
import com.example.ui.theme.BookmarkSwatches
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/**
 * Exports and imports bookmarks using the standard Netscape Bookmark HTML format
 * (compatible with Chrome, Firefox, Edge, Safari) and also accepts JSON arrays.
 */
object BookmarkPortabilityHelper {

    fun exportToNetscapeHtml(bookmarks: List<BookmarkEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("<!DOCTYPE NETSCAPE-Bookmark-file-1>")
        sb.appendLine("<!-- This is an automatically generated file by Curio. -->")
        sb.appendLine("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">")
        sb.appendLine("<TITLE>Curio Bookmarks</TITLE>")
        sb.appendLine("<H1>Bookmarks</H1>")
        sb.appendLine("<DL><p>")

        val grouped = bookmarks.groupBy { it.folder.ifBlank { "General" } }.toSortedMap(String.CASE_INSENSITIVE_ORDER)
        for ((folder, items) in grouped) {
            val safeFolder = escapeHtml(folder)
            sb.appendLine("    <DT><H3>$safeFolder</H3>")
            sb.appendLine("    <DL><p>")
            for (bm in items) {
                val safeUrl = escapeHtml(bm.url.trim())
                val safeTitle = escapeHtml(bm.title.ifBlank { UrlSafetyHelper.extractDisplayHost(bm.url) })
                val addDate = (bm.createdAt / 1000L).coerceAtLeast(0L)
                sb.appendLine("        <DT><A HREF=\"$safeUrl\" ADD_DATE=\"$addDate\">$safeTitle</A>")
            }
            sb.appendLine("    </DL><p>")
        }
        sb.appendLine("</DL><p>")
        return sb.toString()
    }

    fun importFromText(rawContent: String): List<BookmarkEntity> {
        val trimmed = rawContent.trim()
        if (trimmed.isEmpty()) return emptyList()

        val jsonAttempt = if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
            parseJsonBookmarks(trimmed)
        } else {
            emptyList()
        }
        if (jsonAttempt.isNotEmpty()) return jsonAttempt

        return parseNetscapeHtmlBookmarks(trimmed)
    }

    fun normalizeUrlForDedup(url: String): String {
        val clean = url.trim().lowercase(Locale.US)
        return clean.removeSuffix("/")
    }

    private fun parseJsonBookmarks(rawJson: String): List<BookmarkEntity> {
        return runCatching {
            val array = if (rawJson.startsWith("[")) {
                JSONArray(rawJson)
            } else {
                val obj = JSONObject(rawJson)
                obj.optJSONArray("bookmarks") ?: JSONArray()
            }
            val results = mutableListOf<BookmarkEntity>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val url = sanitizeUrl(item.optString("url")) ?: continue
                val title = item.optString("title").trim().ifBlank { UrlSafetyHelper.extractDisplayHost(url) }
                val folder = item.optString("folder").trim().ifBlank { "Imported" }
                results.add(
                    BookmarkEntity(
                        title = title,
                        url = url,
                        folder = folder,
                        accentHex = BookmarkSwatches[i % BookmarkSwatches.size],
                        showInWidget = false
                    )
                )
            }
            results
        }.getOrDefault(emptyList())
    }

    private fun parseNetscapeHtmlBookmarks(html: String): List<BookmarkEntity> {
        val results = mutableListOf<BookmarkEntity>()
        val tokenRegex = Regex(
            pattern = "<H3[^>]*>(.*?)</H3>|<A\\s+[^>]*HREF\\s*=\\s*\"([^\"]+)\"[^>]*>(.*?)</A>|<A\\s+[^>]*HREF\\s*=\\s*'([^']+)'[^>]*>(.*?)</A>|</DL>",
            options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val folderStack = ArrayDeque<String>()
        var currentFolder = "Imported"
        var index = 0

        for (match in tokenRegex.findAll(html)) {
            val full = match.value
            when {
                full.startsWith("<H3", ignoreCase = true) || full.startsWith("<h3") -> {
                    val name = unescapeHtml(stripTags(match.groupValues[1])).trim()
                    if (name.isNotEmpty() && !name.equals("Bookmarks bar", ignoreCase = true)) {
                        folderStack.addLast(currentFolder)
                        currentFolder = name
                    }
                }
                full.startsWith("</DL", ignoreCase = true) -> {
                    if (folderStack.isNotEmpty()) {
                        currentFolder = folderStack.removeLast()
                    }
                }
                else -> {
                    val rawUrl = match.groupValues[2].ifBlank { match.groupValues[4] }
                    val rawTitle = match.groupValues[3].ifBlank { match.groupValues[5] }
                    val url = sanitizeUrl(unescapeHtml(rawUrl)) ?: continue
                    val title = unescapeHtml(stripTags(rawTitle)).trim()
                        .ifBlank { UrlSafetyHelper.extractDisplayHost(url) }
                    results.add(
                        BookmarkEntity(
                            title = title,
                            url = url,
                            folder = currentFolder,
                            accentHex = BookmarkSwatches[index % BookmarkSwatches.size],
                            showInWidget = false
                        )
                    )
                    index++
                }
            }
        }
        return results
    }

    private fun sanitizeUrl(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty()) return null
        val lower = clean.lowercase(Locale.US)
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null
        return clean
    }

    private fun stripTags(input: String): String =
        input.replace(Regex("<[^>]*>"), "")

    private fun escapeHtml(text: String): String = buildString(text.length) {
        for (ch in text) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(ch)
            }
        }
    }

    private fun unescapeHtml(text: String): String = text
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")
}
