package com.example.browser

import android.graphics.Color
import com.example.data.local.ChromeThemeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * Parses official Google Chrome Theme manifest.json files (theme.colors arrays [r, g, b])
 * into NetWave's local ChromeThemeEntity format.
 */
object ChromeThemeParser {

    val SAMPLE_CHROME_MANIFEST: String = """
        {
          "manifest_version": 3,
          "name": "Nordic Slate Chrome",
          "version": "1.0",
          "author": "Community",
          "theme": {
            "colors": {
              "frame": [20, 28, 38],
              "toolbar": [30, 41, 59],
              "tab_background_text": [226, 232, 240],
              "ntp_background": [15, 23, 42],
              "ntp_text": [241, 245, 249],
              "omnibox_background": [51, 65, 85],
              "omnibox_text": [248, 250, 252],
              "toolbar_button_icon": [56, 189, 248]
            }
          }
        }
    """.trimIndent()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun parseManifestJson(rawJson: String, fallbackName: String = "Imported Chrome Theme"): Result<ChromeThemeEntity> {
        return runCatching {
            val trimmed = rawJson.trim()
            val root = JSONObject(trimmed)
            val themeObj = root.optJSONObject("theme")
                ?: throw IllegalArgumentException("Missing \"theme\" object in manifest.json")
            val colors = themeObj.optJSONObject("colors")
                ?: throw IllegalArgumentException("Missing \"theme.colors\" object in manifest.json")

            val name = root.optString("name").takeIf { it.isNotBlank() && !it.startsWith("__MSG_") }
                ?: fallbackName
            val author = root.optString("author").takeIf { it.isNotBlank() } ?: "Chrome Theme"

            val frame = parseChromeColor(colors, "frame")
                ?: parseChromeColor(colors, "frame_inactive")
                ?: 0xFF1E293BL
            val isDark = isColorDark(frame)

            val toolbar = parseChromeColor(colors, "toolbar")
                ?: if (isDark) shiftColor(frame, 1.18f) else 0xFFFFFFFFL
            val tabText = parseChromeColor(colors, "tab_text")
                ?: parseChromeColor(colors, "tab_background_text")
                ?: parseChromeColor(colors, "bookmark_text")
                ?: if (isDark) 0xFFF1F5F9L else 0xFF0F172AL
            val ntpBg = parseChromeColor(colors, "ntp_background") ?: frame
            val resolvedNtpText = parseChromeColor(colors, "ntp_text")
                ?: if (isColorDark(ntpBg)) 0xFFF8FAFCL else 0xFF0F172AL
            val accent = parseChromeColor(colors, "toolbar_button_icon")
                ?: parseChromeColor(colors, "tab_background_text_active")
                ?: parseChromeColor(colors, "ntp_link")
                ?: if (isDark) 0xFF38BDF8L else 0xFF2563EBL
            val omniboxBg = parseChromeColor(colors, "omnibox_background")
                ?: if (isColorDark(toolbar)) shiftColor(toolbar, 1.28f) else shiftColor(toolbar, 0.93f)
            val omniboxText = parseChromeColor(colors, "omnibox_text")
                ?: if (isColorDark(omniboxBg)) 0xFFF8FAFCL else 0xFF0F172AL

            ChromeThemeEntity(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                name = name.take(40),
                author = author.take(32),
                isBuiltIn = false,
                isDark = isColorDark(toolbar),
                frameColor = frame,
                toolbarColor = toolbar,
                tabTextColor = tabText,
                ntpBackgroundColor = ntpBg,
                ntpTextColor = resolvedNtpText,
                accentColor = accent,
                omniboxBgColor = omniboxBg,
                omniboxTextColor = omniboxText,
                wallpaperResName = null,
                rawManifestJson = trimmed
            )
        }
    }

    suspend fun fetchThemeFromHttpsUrl(url: String): Result<ChromeThemeEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = url.trim()
            if (!cleanUrl.startsWith("https://", ignoreCase = true)) {
                throw IllegalArgumentException("For your safety, Chrome themes must be loaded over HTTPS.")
            }
            val request = Request.Builder()
                .url(cleanUrl)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Could not load theme (HTTP ${response.code})")
                }
                val body = response.body?.string() ?: throw IllegalStateException("Empty theme response")
                if (body.length > 256_000) {
                    throw IllegalArgumentException("Theme manifest exceeds 256 KB safety limit")
                }
                parseManifestJson(body).getOrThrow()
            }
        }
    }

    private fun parseChromeColor(colors: JSONObject, key: String): Long? {
        if (!colors.has(key)) return null
        val value = colors.opt(key)
        return when (value) {
            is JSONArray -> {
                if (value.length() < 3) return null
                val r = value.optInt(0, 0).coerceIn(0, 255)
                val g = value.optInt(1, 0).coerceIn(0, 255)
                val b = value.optInt(2, 0).coerceIn(0, 255)
                val aRaw = if (value.length() >= 4) value.optDouble(3, 1.0) else 1.0
                val a = if (aRaw <= 1.0) (aRaw * 255.0).roundToInt().coerceIn(0, 255) else aRaw.roundToInt().coerceIn(0, 255)
                ((a.toLong() shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()) and 0xFFFFFFFFL
            }
            is String -> runCatching {
                Color.parseColor(value.trim()).toLong() and 0xFFFFFFFFL
            }.getOrNull()
            else -> null
        }
    }

    fun isColorDark(argb: Long): Boolean {
        val r = ((argb shr 16) and 0xFF) / 255.0
        val g = ((argb shr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0
        val luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b
        return luminance < 0.5
    }

    private fun shiftColor(argb: Long, factor: Float): Long {
        val a = (argb shr 24) and 0xFF
        val r = (((argb shr 16) and 0xFF) * factor).roundToInt().coerceIn(0, 255)
        val g = (((argb shr 8) and 0xFF) * factor).roundToInt().coerceIn(0, 255)
        val b = ((argb and 0xFF) * factor).roundToInt().coerceIn(0, 255)
        return ((a shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()) and 0xFFFFFFFFL
    }

    fun exportToChromeJson(theme: ChromeThemeEntity): String {
        fun arr(c: Long): String {
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            return "[$r, $g, $b]"
        }
        return """
            {
              "manifest_version": 3,
              "name": "${theme.name.replace("\"", "")}",
              "version": "1.0",
              "theme": {
                "colors": {
                  "frame": ${arr(theme.frameColor)},
                  "toolbar": ${arr(theme.toolbarColor)},
                  "tab_background_text": ${arr(theme.tabTextColor)},
                  "ntp_background": ${arr(theme.ntpBackgroundColor)},
                  "ntp_text": ${arr(theme.ntpTextColor)},
                  "omnibox_background": ${arr(theme.omniboxBgColor)},
                  "omnibox_text": ${arr(theme.omniboxTextColor)},
                  "toolbar_button_icon": ${arr(theme.accentColor)}
                }
              }
            }
        """.trimIndent()
    }
}
