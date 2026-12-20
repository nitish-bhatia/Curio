package com.example.browser

import android.annotation.SuppressLint
import android.graphics.Color
import android.net.Uri
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.example.data.preferences.BrowserSettings
import com.example.data.preferences.SearchEngine
import java.net.URLEncoder

object UrlSafetyHelper {
    const val NEW_TAB_URL = "netwave://newtab"
    const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val dangerousSchemes = setOf("javascript", "file", "content", "vbscript", "data")

    private val suspiciousUrlTokens = listOf(
        "free-iphone",
        "claim-prize",
        "verify-bank-account",
        "urgent-account-suspend",
        "crypto-giveaway"
    )

    fun resolveInputToUrl(
        rawInput: String,
        searchEngine: SearchEngine,
        httpsFirst: Boolean
    ): String {
        val input = rawInput.trim()
        if (input.isEmpty() || input.equals(NEW_TAB_URL, ignoreCase = true)) {
            return NEW_TAB_URL
        }

        if (input.startsWith("http://", ignoreCase = true)) {
            return if (httpsFirst) {
                "https://" + input.removePrefix("http://").removePrefix("HTTP://")
            } else {
                input
            }
        }
        if (input.startsWith("https://", ignoreCase = true)) {
            return input
        }

        val looksLikeDomain = !input.contains(" ") &&
            (input.contains(".") || input.startsWith("localhost", ignoreCase = true)) &&
            !input.startsWith(".") &&
            !input.endsWith(".")

        return if (looksLikeDomain) {
            if (httpsFirst) "https://$input" else "http://$input"
        } else {
            val encoded = URLEncoder.encode(input, "UTF-8")
            searchEngine.queryTemplate.format(encoded)
        }
    }

    fun isAllowedExternalScheme(url: String): Boolean {
        val scheme = runCatching { Uri.parse(url).scheme?.lowercase() }.getOrNull() ?: return false
        if (scheme in dangerousSchemes) return false
        return scheme == "http" || scheme == "https"
    }

    fun isSecureUrl(url: String): Boolean =
        url.startsWith("https://", ignoreCase = true) || url == NEW_TAB_URL

    fun extractDisplayHost(url: String): String {
        if (url == NEW_TAB_URL || url.isBlank()) return ""
        return runCatching {
            Uri.parse(url).host?.removePrefix("www.").orEmpty().ifBlank { url }
        }.getOrDefault(url)
    }

    fun looksSuspicious(url: String): Boolean {
        val lower = url.lowercase()
        if (suspiciousUrlTokens.any { lower.contains(it) }) return true
        // Simple IP-address phishing heuristic for non-local IPs
        val host = runCatching { Uri.parse(url).host }.getOrNull() ?: return false
        val isIpv4 = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(host)
        if (isIpv4 && !host.startsWith("127.") && !host.startsWith("192.168.") && !host.startsWith("10.")) {
            return lower.contains("login") || lower.contains("signin") || lower.contains("password")
        }
        return false
    }

    fun getInitialLetter(title: String, url: String): String {
        val source = title.trim().ifBlank { extractDisplayHost(url) }
        return source.firstOrNull { it.isLetterOrDigit() }?.uppercase() ?: "W"
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configureChromeSafeWebView(
        webView: WebView,
        settings: BrowserSettings,
        isIncognito: Boolean,
        isDesktopMode: Boolean,
        defaultUserAgent: String
    ) {
        val ws = webView.settings
        ws.javaScriptEnabled = settings.javaScriptEnabled
        // Keep DOM storage enabled so modern sites & search engines function cleanly (wiping on Incognito exit)
        ws.domStorageEnabled = true
        ws.databaseEnabled = !isIncognito
        ws.javaScriptCanOpenWindowsAutomatically = !settings.blockPopups
        ws.setSupportMultipleWindows(false)

        // Chrome-standard security hardening
        ws.allowFileAccess = false
        ws.allowContentAccess = false
        @Suppress("DEPRECATION")
        ws.allowFileAccessFromFileURLs = false
        @Suppress("DEPRECATION")
        ws.allowUniversalAccessFromFileURLs = false
        ws.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        ws.mediaPlaybackRequiresUserGesture = true
        ws.setGeolocationEnabled(false)
        ws.builtInZoomControls = true
        ws.displayZoomControls = false
        ws.useWideViewPort = true
        ws.loadWithOverviewMode = true
        ws.layoutAlgorithm = WebSettings.LayoutAlgorithm.NORMAL
        ws.textZoom = settings.textZoomPercent
        if (isDesktopMode) {
            ws.userAgentString = DESKTOP_USER_AGENT
        } else if (defaultUserAgent.isNotBlank()) {
            ws.userAgentString = defaultUserAgent
        }

        // Always keep hardware acceleration enabled so HTML5/MSE videos render with true colors
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        webView.setBackgroundColor(if (settings.nightModeEnabled) Color.parseColor("#12161E") else Color.WHITE)

        if (isIncognito) {
            ws.cacheMode = WebSettings.LOAD_NO_CACHE
            @Suppress("DEPRECATION")
            ws.saveFormData = false
        } else {
            ws.cacheMode = WebSettings.LOAD_DEFAULT
        }

        // Chromium Safe Browsing
        if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) {
            WebSettingsCompat.setSafeBrowsingEnabled(ws, settings.safeBrowsingEnabled)
        }

        // Keep WebView algorithmic darkening off so it never washes out/inverts <video> colors
        // or fights our semantic CSS night mode injector.
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(ws, false)
        }

        // Cookies (block third-party cookies by default per Chrome privacy controls)
        runCatching {
            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(
                webView,
                !isIncognito && !settings.blockThirdPartyCookies
            )
        }
    }

    /**
     * Semantic CSS night-mode injector that darkens light pages comfortably
     * WITHOUT using root CSS invert filters so <video> and <img> keep true colors.
     */
    fun buildNightModeJs(enabled: Boolean): String {
        return if (enabled) {
            """
            (function() {
              try {
                var head = document.head || document.documentElement;
                if (!head) return;
                var meta = document.getElementById('netwave-night-meta');
                if (!meta) {
                  meta = document.createElement('meta');
                  meta.id = 'netwave-night-meta';
                  meta.name = 'color-scheme';
                  meta.content = 'dark';
                  head.appendChild(meta);
                }
                var style = document.getElementById('netwave-night-mode-style');
                if (!style) {
                  style = document.createElement('style');
                  style.id = 'netwave-night-mode-style';
                  style.textContent =
                    ':root { color-scheme: dark !important; }' +
                    'html, body { background-color: #12161E !important; color: #E2E8F0 !important; }' +
                    'body main, body article, body section, body header, body nav, body footer, body aside, ' +
                    'body table, body thead, body tbody, body tr, body td, body th, body form, body fieldset, ' +
                    'body dialog, [data-nw-night="1"] { background-color: #161C26 !important; color: #E2E8F0 !important; border-color: #2B3648 !important; }' +
                    '[data-nw-night="2"] { background-color: #1D2533 !important; color: #E2E8F0 !important; border-color: #334155 !important; }' +
                    'h1, h2, h3, h4, h5, h6, p, li, dt, dd, label, legend, strong, b, em, span, blockquote { color: #E2E8F0 !important; }' +
                    'a, a * { color: #7DD3FC !important; }' +
                    'input, textarea, select, button { background-color: #1E293B !important; color: #F1F5F9 !important; border-color: #3B4963 !important; }' +
                    'hr { border-color: #2B3648 !important; }' +
                    'video, img, picture, canvas, svg { filter: none !important; -webkit-filter: none !important; opacity: 1 !important; mix-blend-mode: normal !important; }';
                  head.appendChild(style);
                }
                // Tag bright opaque wrapper divs so cards & feeds turn dark without touching videos/images
                var nodes = document.querySelectorAll('div, span, ul, ol');
                var limit = Math.min(nodes.length, 400);
                for (var i = 0; i < limit; i++) {
                  var el = nodes[i];
                  if (el.getAttribute('data-nw-night')) continue;
                  if (el.querySelector && el.querySelector('video')) continue;
                  var cs = window.getComputedStyle(el);
                  var bg = cs && cs.backgroundColor;
                  if (!bg || bg === 'transparent' || bg === 'rgba(0, 0, 0, 0)') continue;
                  var m = bg.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)(?:,\s*([0-9.]+))?\)/);
                  if (!m) continue;
                  var a = m[4] === undefined ? 1 : parseFloat(m[4]);
                  if (a < 0.5) continue;
                  var lum = (0.299 * parseInt(m[1], 10) + 0.587 * parseInt(m[2], 10) + 0.114 * parseInt(m[3], 10)) / 255;
                  if (lum > 0.62) {
                    el.setAttribute('data-nw-night', lum > 0.85 ? '1' : '2');
                  }
                }
              } catch (e) {}
            })();
            """.trimIndent()
        } else {
            """
            (function() {
              try {
                var style = document.getElementById('netwave-night-mode-style');
                if (style) style.remove();
                var meta = document.getElementById('netwave-night-meta');
                if (meta) meta.remove();
                var tagged = document.querySelectorAll('[data-nw-night]');
                for (var i = 0; i < tagged.length; i++) {
                  tagged[i].removeAttribute('data-nw-night');
                }
              } catch (e) {}
            })();
            """.trimIndent()
        }
    }

    /**
     * Adjusts viewport meta tag so responsive sites render full desktop layout in Desktop Mode.
     */
    fun buildDesktopViewportJs(isDesktopMode: Boolean): String {
        return if (isDesktopMode) {
            """
            (function() {
              try {
                var vp = document.querySelector('meta[name="viewport"]');
                if (!vp) {
                  vp = document.createElement('meta');
                  vp.name = 'viewport';
                  (document.head || document.documentElement).appendChild(vp);
                }
                if (!vp.getAttribute('data-nw-orig-vp')) {
                  vp.setAttribute('data-nw-orig-vp', vp.getAttribute('content') || '');
                }
                vp.setAttribute('content', 'width=1280, initial-scale=0.35, maximum-scale=5.0, user-scalable=yes');
              } catch (e) {}
            })();
            """.trimIndent()
        } else {
            """
            (function() {
              try {
                var vp = document.querySelector('meta[name="viewport"]');
                if (vp && vp.hasAttribute('data-nw-orig-vp')) {
                  var orig = vp.getAttribute('data-nw-orig-vp');
                  if (orig) vp.setAttribute('content', orig);
                  else vp.removeAttribute('content');
                  vp.removeAttribute('data-nw-orig-vp');
                }
              } catch (e) {}
            })();
            """.trimIndent()
        }
    }
}
