package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Message
import android.util.Log
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.SafeBrowsingResponseCompat
import androidx.webkit.WebResourceErrorCompat
import androidx.webkit.WebViewClientCompat
import androidx.webkit.WebViewFeature
import com.example.NetWaveApplication
import com.example.browser.AdBlockerEngine
import com.example.browser.BlockVerdict
import com.example.browser.ShortVideoTracker
import com.example.browser.UrlSafetyHelper
import com.example.data.preferences.BrowserSettings
import com.example.ui.viewmodel.BrowserTab
import com.example.ui.viewmodel.BrowserViewModel
import com.example.ui.viewmodel.SecurityWarning
import java.util.concurrent.atomic.AtomicReference

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWebViewContainer(
    tab: BrowserTab,
    settings: BrowserSettings,
    loadUrlRequest: String?,
    reloadNonce: Int,
    viewModel: BrowserViewModel,
    onScrollHideBars: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentSettings by rememberUpdatedState(settings)
    val currentTab by rememberUpdatedState(tab)
    val currentOnScrollHide by rememberUpdatedState(onScrollHideBars)

    // Thread-safe copy of the active main-frame host for shouldInterceptRequest (background IO thread)
    val safePageHost = remember(tab.id) {
        AtomicReference(UrlSafetyHelper.extractDisplayHost(tab.url))
    }

    val defaultUa = remember(context) {
        runCatching { WebSettings.getDefaultUserAgent(context) }.getOrDefault("")
    }

    LaunchedEffect(Unit) {
        (context.applicationContext as? NetWaveApplication)?.ensureSafeBrowsingInitialized()
    }

    // Single source of truth for triggering subsequent URL loads on an already-created WebView
    LaunchedEffect(tab.id, loadUrlRequest) {
        if (!loadUrlRequest.isNullOrBlank()) {
            val wv = viewModel.webViews[tab.id]
            if (wv != null) {
                safePageHost.set(UrlSafetyHelper.extractDisplayHost(loadUrlRequest))
                wv.loadUrl(loadUrlRequest)
                viewModel.consumeLoadRequest(tab.id)
            }
        }
    }

    var lastAppliedDesktopMode by remember(tab.id) { mutableStateOf(tab.isDesktopMode) }

    LaunchedEffect(tab.id, tab.isDesktopMode, settings.nightModeEnabled, settings.textZoomPercent, settings.javaScriptEnabled, reloadNonce) {
        val wv = viewModel.webViews[tab.id] ?: return@LaunchedEffect
        val desktopChanged = lastAppliedDesktopMode != tab.isDesktopMode
        lastAppliedDesktopMode = tab.isDesktopMode
        UrlSafetyHelper.configureChromeSafeWebView(
            webView = wv,
            settings = settings,
            isIncognito = tab.isIncognito,
            isDesktopMode = tab.isDesktopMode,
            defaultUserAgent = defaultUa
        )
        wv.evaluateJavascript(UrlSafetyHelper.buildNightModeJs(settings.nightModeEnabled), null)
        wv.evaluateJavascript(UrlSafetyHelper.buildDesktopViewportJs(tab.isDesktopMode), null)
        if (desktopChanged && tab.url != UrlSafetyHelper.NEW_TAB_URL) {
            val currentUrl = wv.url ?: tab.url
            if (tab.isDesktopMode) {
                val desktopUrl = ShortVideoTracker.toDesktopUrlIfMobile(currentUrl)
                if (desktopUrl != currentUrl) {
                    safePageHost.set(UrlSafetyHelper.extractDisplayHost(desktopUrl))
                    wv.loadUrl(desktopUrl)
                } else {
                    wv.reload()
                }
            } else {
                wv.reload()
            }
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            val existing = viewModel.webViews[tab.id]
            if (existing != null) {
                (existing.parent as? ViewGroup)?.removeView(existing)
                return@AndroidView existing
            }
            WebView(ctx).apply {
                viewModel.webViews[tab.id] = this
                UrlSafetyHelper.configureChromeSafeWebView(
                    webView = this,
                    settings = settings,
                    isIncognito = tab.isIncognito,
                    isDesktopMode = tab.isDesktopMode,
                    defaultUserAgent = defaultUa
                )
                runCatching { CookieManager.getInstance().setAcceptCookie(true) }

                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onShortVideoWatched(videoUrl: String?) {
                            post {
                                viewModel.onShortVideoWatched(currentTab.id, videoUrl ?: currentTab.url)
                            }
                        }
                    },
                    ShortVideoTracker.JS_BRIDGE_NAME
                )

                webViewClient = object : WebViewClientCompat() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest
                    ): WebResourceResponse? {
                        // Never access view.url on this background IO thread!
                        val reqUrl = request.url?.toString() ?: return null
                        if (request.isForMainFrame) return null

                        val pageHost = safePageHost.get()
                        val verdict = runCatching {
                            viewModel.adBlocker.evaluate(
                                requestUrl = reqUrl,
                                pageHost = pageHost,
                                adBlockEnabled = currentSettings.adBlockEnabled,
                                trackerBlockEnabled = currentSettings.blockTrackers
                            )
                        }.getOrDefault(BlockVerdict.ALLOW)

                        return when (verdict) {
                            BlockVerdict.AD -> {
                                val host = request.url?.host.orEmpty()
                                viewModel.onResourceBlocked(currentTab.id, host, isAd = true)
                                viewModel.adBlocker.emptyBlockedResponse()
                            }
                            BlockVerdict.TRACKER -> {
                                val host = request.url?.host.orEmpty()
                                viewModel.onResourceBlocked(currentTab.id, host, isAd = false)
                                viewModel.adBlocker.emptyBlockedResponse()
                            }
                            BlockVerdict.ALLOW -> super.shouldInterceptRequest(view, request)
                        }
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val rawUrl = request.url?.toString() ?: return true
                        if (!UrlSafetyHelper.isAllowedExternalScheme(rawUrl)) {
                            val scheme = rawUrl.substringBefore(":", "unknown").lowercase()
                            viewModel.reportIntrusionAttempt(
                                tabId = currentTab.id,
                                reason = "Blocked unsafe redirect ($scheme://)"
                            )
                            return true
                        }
                        if (currentSettings.httpsFirst && rawUrl.startsWith("http://", ignoreCase = true)) {
                            val upgraded = "https://" + rawUrl.removePrefix("http://")
                            safePageHost.set(UrlSafetyHelper.extractDisplayHost(upgraded))
                            view.loadUrl(upgraded)
                            return true
                        }
                        return false
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        if (!url.isNullOrBlank()) {
                            safePageHost.set(UrlSafetyHelper.extractDisplayHost(url))
                            viewModel.onPageStarted(currentTab.id, url)
                        }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        if (view == null || url.isNullOrBlank()) return
                        val host = UrlSafetyHelper.extractDisplayHost(url)
                        safePageHost.set(host)
                        viewModel.onPageFinished(
                            tabId = currentTab.id,
                            url = url,
                            title = view.title,
                            canGoBack = view.canGoBack(),
                            canGoForward = view.canGoForward()
                        )
                        // Apply Wave Shield cosmetic CSS ad hiding
                        if (currentSettings.adBlockEnabled && !viewModel.adBlocker.isHostPaused(host)) {
                            view.evaluateJavascript(AdBlockerEngine.COSMETIC_BLOCK_JS, null)
                        }
                        // Apply Desktop Mode viewport override so responsive sites render full desktop layout
                        if (currentTab.isDesktopMode) {
                            view.evaluateJavascript(UrlSafetyHelper.buildDesktopViewportJs(true), null)
                        }
                        // Apply safe semantic Night Mode CSS (never inverts <video> colors)
                        if (currentSettings.nightModeEnabled) {
                            view.evaluateJavascript(UrlSafetyHelper.buildNightModeJs(true), null)
                        }
                        // Attach lightweight short-video counter (TikTok, Reels, Shorts, Facebook Watch, etc.)
                        if (currentSettings.javaScriptEnabled) {
                            view.evaluateJavascript(ShortVideoTracker.TRACKER_JS, null)
                        }
                    }

                    override fun onReceivedError(
                        view: WebView,
                        request: WebResourceRequest,
                        error: WebResourceErrorCompat
                    ) {
                        if (!request.isForMainFrame) return
                        val errCode = if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_RESOURCE_ERROR_GET_CODE)) {
                            error.errorCode
                        } else -1
                        val errDesc = if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_RESOURCE_ERROR_GET_DESCRIPTION)) {
                            error.description?.toString().orEmpty()
                        } else ""
                        Log.w("Curio", "Main frame load error ($errCode): $errDesc for ${request.url}")
                        val failingUrl = request.url?.toString().orEmpty()
                        viewModel.onPageLoadError(
                            tabId = currentTab.id,
                            url = failingUrl,
                            reason = errDesc.ifBlank { "Unable to reach site" }
                        )
                    }

                    override fun onReceivedSslError(
                        view: WebView?,
                        handler: SslErrorHandler?,
                        error: SslError?
                    ) {
                        // Never blindly proceed on invalid certificates (Google Chrome standard)
                        handler?.cancel()
                        val failingUrl = error?.url ?: currentTab.url
                        viewModel.showSecurityWarning(
                            tabId = currentTab.id,
                            warning = SecurityWarning(
                                url = failingUrl,
                                title = "Your connection is not private",
                                message = "Attackers might be trying to steal your information from ${UrlSafetyHelper.extractDisplayHost(failingUrl)}. The security certificate is not trusted.",
                                isSafeBrowsingThreat = false
                            )
                        )
                    }

                    override fun onSafeBrowsingHit(
                        view: WebView,
                        request: WebResourceRequest,
                        threatType: Int,
                        callback: SafeBrowsingResponseCompat
                    ) {
                        if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_RESPONSE_BACK_TO_SAFETY)) {
                            callback.backToSafety(true)
                        }
                        val threatUrl = request.url?.toString() ?: currentTab.url
                        viewModel.showSecurityWarning(
                            tabId = currentTab.id,
                            warning = SecurityWarning(
                                url = threatUrl,
                                title = "Dangerous site blocked",
                                message = "Chromium Safe Browsing detected a security threat on ${UrlSafetyHelper.extractDisplayHost(threatUrl)}.",
                                isSafeBrowsingThreat = true
                            )
                        )
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        viewModel.onProgressChanged(currentTab.id, newProgress)
                    }

                    override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
                        if (icon != null && !icon.isRecycled) {
                            val host = safePageHost.get()
                            if (host.isNotBlank()) {
                                val copy = runCatching { icon.copy(Bitmap.Config.ARGB_8888, false) }.getOrNull() ?: return
                                viewModel.cacheFaviconFromWebView(host, copy)
                            }
                        }
                    }

                    override fun onCreateWindow(
                        view: WebView?,
                        isDialog: Boolean,
                        isUserGesture: Boolean,
                        resultMsg: Message?
                    ): Boolean {
                        if (currentSettings.blockPopups) {
                            viewModel.reportIntrusionAttempt(
                                tabId = currentTab.id,
                                reason = "Blocked unwanted popup window"
                            )
                            return false
                        }
                        return super.onCreateWindow(view, isDialog, isUserGesture, resultMsg)
                    }

                    override fun onPermissionRequest(request: PermissionRequest?) {
                        val req = request ?: return
                        val sensitive = req.resources.filter {
                            it == PermissionRequest.RESOURCE_VIDEO_CAPTURE ||
                                it == PermissionRequest.RESOURCE_AUDIO_CAPTURE ||
                                it == PermissionRequest.RESOURCE_MIDI_SYSEX
                        }
                        if (sensitive.isNotEmpty()) {
                            req.deny()
                            val label = when {
                                PermissionRequest.RESOURCE_VIDEO_CAPTURE in sensitive &&
                                    PermissionRequest.RESOURCE_AUDIO_CAPTURE in sensitive -> "camera & microphone"
                                PermissionRequest.RESOURCE_VIDEO_CAPTURE in sensitive -> "camera"
                                PermissionRequest.RESOURCE_AUDIO_CAPTURE in sensitive -> "microphone"
                                else -> "MIDI device"
                            }
                            viewModel.reportIntrusionAttempt(
                                tabId = currentTab.id,
                                reason = "Blocked $label access attempt"
                            )
                        } else {
                            req.grant(req.resources)
                        }
                    }

                    override fun onGeolocationPermissionsShowPrompt(
                        origin: String?,
                        callback: GeolocationPermissions.Callback?
                    ) {
                        callback?.invoke(origin, false, false)
                        viewModel.reportIntrusionAttempt(
                            tabId = currentTab.id,
                            reason = "Blocked location tracking probe"
                        )
                    }
                }

                setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
                    val displayIndex = if (numberOfMatches > 0) activeMatchOrdinal + 1 else 0
                    viewModel.updateFindResult(displayIndex, numberOfMatches)
                }

                setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                    viewModel.enqueueDownload(url, userAgent, contentDisposition, mimeType)
                }

                setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                    val dy = scrollY - oldScrollY
                    when {
                        scrollY <= 16 -> currentOnScrollHide(false)
                        dy > 18 && scrollY > 64 -> currentOnScrollHide(true)
                    }
                }

                val initialUrl = loadUrlRequest?.takeIf { it.isNotBlank() } ?: tab.url
                if (initialUrl != UrlSafetyHelper.NEW_TAB_URL) {
                    safePageHost.set(UrlSafetyHelper.extractDisplayHost(initialUrl))
                    loadUrl(initialUrl)
                    if (loadUrlRequest != null) {
                        viewModel.consumeLoadRequest(tab.id)
                    }
                }
            }
        }
    )
}
