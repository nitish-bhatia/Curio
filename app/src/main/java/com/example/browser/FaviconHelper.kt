package com.example.browser

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

/**
 * Fetches, caches, and formats website favicons for both the Android home screen
 * bookmark widget (RemoteViews) and in-app Compose bookmark surfaces.
 * Stored under filesDir/favicons so quick cache cleaning keeps pinned widget icons intact.
 */
object FaviconHelper {
    private const val ICON_SIZE_PX = 120 // 40dp @ 3x xxhdpi — crisp larger widget icons, safely under Binder limits
    private const val MAX_DOWNLOAD_BYTES = 512 * 1024
    private const val CONNECT_TIMEOUT_MS = 3500
    private const val READ_TIMEOUT_MS = 3500
    private const val CORNER_RADIUS_RATIO = 0.24f

    private val memoryCache = LruCache<String, Bitmap>(32)

    fun extractHost(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isBlank() || trimmed == UrlSafetyHelper.NEW_TAB_URL) return ""
        return runCatching {
            val withScheme = if (trimmed.contains("://")) trimmed else "https://$trimmed"
            Uri.parse(withScheme).host?.lowercase()?.trim().orEmpty()
        }.getOrDefault("")
    }

    private fun cacheFile(context: Context, host: String): File {
        val dir = File(context.filesDir, "favicons")
        if (!dir.exists()) dir.mkdirs()
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(host.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return File(dir, "$digest.png")
    }

    fun getCachedFavicon(context: Context, urlOrHost: String): Bitmap? {
        val host = extractHost(urlOrHost).ifBlank { urlOrHost.lowercase().trim() }
        if (host.isBlank()) return null

        memoryCache.get(host)?.takeIf { !it.isRecycled }?.let { return it }

        val file = cacheFile(context, host)
        if (!file.exists() || file.length() < 64L) return null
        val decoded = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() ?: return null
        memoryCache.put(host, decoded)
        return decoded
    }

    suspend fun loadOrFetchFavicon(context: Context, url: String): Bitmap? = withContext(Dispatchers.IO) {
        val host = extractHost(url)
        if (host.isBlank()) return@withContext null

        getCachedFavicon(context, host)?.let { return@withContext it }

        val encodedHost = runCatching { URLEncoder.encode(host, "UTF-8") }.getOrDefault(host)
        val candidates = listOf(
            "https://www.google.com/s2/favicons?domain=$encodedHost&sz=128",
            "https://$host/favicon.ico"
        )

        for (candidateUrl in candidates) {
            val downloaded = downloadBitmap(candidateUrl)
            if (downloaded != null && downloaded.width >= 16 && downloaded.height >= 16) {
                val formatted = toRoundedIcon(downloaded)
                saveToDiskAndMemory(context, host, formatted)
                return@withContext formatted
            }
        }
        null
    }

    suspend fun saveHostFavicon(context: Context, hostOrUrl: String, rawBitmap: Bitmap): Boolean =
        withContext(Dispatchers.IO) {
            val host = extractHost(hostOrUrl).ifBlank { hostOrUrl.lowercase().trim() }
            if (host.isBlank() || rawBitmap.isRecycled || rawBitmap.width < 16 || rawBitmap.height < 16) {
                return@withContext false
            }
            val formatted = toRoundedIcon(rawBitmap)
            saveToDiskAndMemory(context, host, formatted)
            true
        }

    fun buildMonogramFallback(title: String, url: String, accentHex: Long): Bitmap {
        val size = ICON_SIZE_PX
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val bgColor = accentHex.toInt() or 0xFF000000.toInt()
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        val radius = size * CORNER_RADIUS_RATIO
        canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), radius, radius, bgPaint)

        val letter = UrlSafetyHelper.getInitialLetter(title, url).take(1).uppercase()
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = size * 0.48f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val textY = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(letter, size / 2f, textY, textPaint)
        return output
    }

    private fun saveToDiskAndMemory(context: Context, host: String, bitmap: Bitmap) {
        memoryCache.put(host, bitmap)
        runCatching {
            val file = cacheFile(context, host)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
                out.flush()
            }
        }
    }

    private fun downloadBitmap(urlStr: String): Bitmap? {
        if (!urlStr.startsWith("https://", ignoreCase = true)) return null
        var connection: HttpURLConnection? = null
        return runCatching {
            connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) CurioBrowser")
                setRequestProperty("Accept", "image/png,image/webp,image/x-icon,image/*;q=0.8")
            }
            val code = connection!!.responseCode
            if (code !in 200..299) return@runCatching null

            val buffer = ByteArrayOutputStream()
            val chunk = ByteArray(4096)
            var total = 0
            connection!!.inputStream.use { input ->
                while (true) {
                    val read = input.read(chunk)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_DOWNLOAD_BYTES) return@runCatching null
                    buffer.write(chunk, 0, read)
                }
            }
            val bytes = buffer.toByteArray()
            if (bytes.size < 64) return@runCatching null
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull().also {
            runCatching { connection?.disconnect() }
        }
    }

    private fun toRoundedIcon(source: Bitmap): Bitmap {
        val size = ICON_SIZE_PX
        val scaled = if (source.width == size && source.height == size) {
            source
        } else {
            Bitmap.createScaledBitmap(source, size, size, true)
        }

        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, size, size)
        val rectF = RectF(rect)
        val radius = size * CORNER_RADIUS_RATIO

        // Draw subtle light translucent plate underneath transparent dark favicons for contrast on dark widget chips
        paint.color = Color.argb(235, 248, 250, 252)
        canvas.drawRoundRect(rectF, radius, radius, paint)

        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val iconLayer = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val layerCanvas = Canvas(iconLayer)
        layerCanvas.drawRoundRect(rectF, radius, radius, maskPaint)
        maskPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        val inset = 2
        val dst = Rect(inset, inset, size - inset, size - inset)
        layerCanvas.drawBitmap(scaled, rect, dst, maskPaint)

        canvas.drawBitmap(iconLayer, 0f, 0f, null)
        iconLayer.recycle()
        return output
    }
}
