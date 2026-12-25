package com.example.ui.viewmodel

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Debug
import android.os.Environment
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewDatabase
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NetWaveApplication
import com.example.browser.BookmarkPortabilityHelper
import com.example.browser.ChromeThemeParser
import com.example.browser.FaviconHelper
import com.example.browser.LuckySearchHelper
import com.example.browser.UrlSafetyHelper
import com.example.widget.NetWaveBookmarkWidgetProvider
import com.example.data.local.AdBlockRuleEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.ChromeThemeEntity
import com.example.data.local.DefaultChromeThemes
import com.example.data.local.DownloadEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.TabEntity
import com.example.data.preferences.AddressBarPosition
import com.example.data.preferences.BrowserSettings
import com.example.data.preferences.DarkModeOption
import com.example.data.preferences.SearchEngine
import com.example.data.preferences.TabStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface BrowserOverlay {
    data object None : BrowserOverlay
    data object Tabs : BrowserOverlay
    data object Bookmarks : BrowserOverlay
    data object History : BrowserOverlay
    data object Downloads : BrowserOverlay
    data object Settings : BrowserOverlay
    data object Themes : BrowserOverlay
    data object SiteInfo : BrowserOverlay
    data object WidgetManager : BrowserOverlay
    data object LayoutCustomizer : BrowserOverlay
}

data class SecurityWarning(
    val url: String,
    val title: String,
    val message: String,
    val isSafeBrowsingThreat: Boolean = false
)

enum class SirTimLeeAlertKind {
    HIGH_MEMORY,
    INTRUSION,
    VIDEO_BREAK
}

data class SirTimLeeAlert(
    val id: Long = System.currentTimeMillis(),
    val tabId: String,
    val kind: SirTimLeeAlertKind,
    val headline: String,
    val message: String,
    val memoryMb: Float? = null
)

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New tab",
    val url: String = UrlSafetyHelper.NEW_TAB_URL,
    val isIncognito: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isDesktopMode: Boolean = false,
    val adsBlocked: Int = 0,
    val trackersBlocked: Int = 0,
    val blockedHosts: List<String> = emptyList(),
    val intrusionsBlocked: Int = 0,
    val intrusionReasons: List<String> = emptyList(),
    val securityWarning: SecurityWarning? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

data class FindInPageState(
    val isOpen: Boolean = false,
    val query: String = "",
    val activeMatchIndex: Int = 0,
    val totalMatches: Int = 0
)

class BrowserViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NetWaveApplication
    val repository = app.browserRepository
    val settingsRepo = app.settingsRepository
    val adBlocker = app.adBlockerEngine

    val settings: StateFlow<BrowserSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BrowserSettings())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val widgetBookmarks: StateFlow<List<BookmarkEntity>> = repository.widgetBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadEntity>> = repository.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chromeThemes: StateFlow<List<ChromeThemeEntity>> = repository.chromeThemes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DefaultChromeThemes.all)

    val adBlockRules: StateFlow<List<AdBlockRuleEntity>> = repository.adBlockRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _tabs = MutableStateFlow(listOf(BrowserTab()))
    val tabs: StateFlow<List<BrowserTab>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow(_tabs.value.first().id)
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    private val _overlay = MutableStateFlow<BrowserOverlay>(BrowserOverlay.None)
    val overlay: StateFlow<BrowserOverlay> = _overlay.asStateFlow()

    private val _omniboxFocused = MutableStateFlow(false)
    val omniboxFocused: StateFlow<Boolean> = _omniboxFocused.asStateFlow()

    private val _barsHidden = MutableStateFlow(false)
    val barsHidden: StateFlow<Boolean> = _barsHidden.asStateFlow()

    private val _findState = MutableStateFlow(FindInPageState())
    val findState: StateFlow<FindInPageState> = _findState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private val _reloadNonce = MutableStateFlow(0)
    val reloadNonce: StateFlow<Int> = _reloadNonce.asStateFlow()

    private val _loadRequests = MutableStateFlow<Map<String, String>>(emptyMap())
    val loadRequests: StateFlow<Map<String, String>> = _loadRequests.asStateFlow()

    // Live browser active RAM usage in MB (ART heap + native alloc + Chromium anon mmap + GPU/video graphics)
    private val _memoryUsageMb = MutableStateFlow(0f)
    val memoryUsageMb: StateFlow<Float> = _memoryUsageMb.asStateFlow()

    private val _isCleaningMemory = MutableStateFlow(false)
    val isCleaningMemory: StateFlow<Boolean> = _isCleaningMemory.asStateFlow()

    private val _isResolvingLucky = MutableStateFlow(false)
    val isResolvingLucky: StateFlow<Boolean> = _isResolvingLucky.asStateFlow()

    private val _shortVideosWatched = MutableStateFlow(0)
    val shortVideosWatched: StateFlow<Int> = _shortVideosWatched.asStateFlow()

    private val _sirTimLeeAlert = MutableStateFlow<SirTimLeeAlert?>(null)
    val sirTimLeeAlert: StateFlow<SirTimLeeAlert?> = _sirTimLeeAlert.asStateFlow()

    private val _timGreetingVisibleThisSession = MutableStateFlow(false)
    val timGreetingVisibleThisSession: StateFlow<Boolean> = _timGreetingVisibleThisSession.asStateFlow()
    private var greetingTriggeredThisSession = false

    private var lastPageMemRefreshMs = 0L
    private var pageBaselineMemoryMb = 0f
    private var consecutiveHighMemSamples = 0
    private var highMemAlertShownForPageKey: String? = null
    private var lastIntrusionAlertKey: String? = null

    // Track whether DataStore has emitted its first real value so onboarding never flashes on returning launches
    private val _settingsLoaded = MutableStateFlow(false)
    val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

    // Keep last closed tab for Undo action
    private var lastClosedTab: BrowserTab? = null
    val webViews = mutableMapOf<String, WebView>()
    private val oneTimeAllowedUnsafeHosts = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            settingsRepo.settingsFlow.collect {
                _settingsLoaded.value = true
            }
        }
        viewModelScope.launch {
            repository.ensureSeeded()
            // Never restore the last open page; clear previously saved normal tabs on cold launch
            repository.persistNormalTabs(emptyList())
        }
        viewModelScope.launch {
            while (true) {
                if (!_isCleaningMemory.value) {
                    refreshMemoryUsage()
                }
                delay(1500L)
            }
        }
    }

    private data class MemorySnapshot(
        val activeMb: Float,
        val totalPssMb: Int,
        val cacheBytes: Long
    )

    private suspend fun measureMemorySnapshot(includeCacheSize: Boolean = false): MemorySnapshot =
        withContext(Dispatchers.IO) {
            val rt = Runtime.getRuntime()
            val managedKb = ((rt.totalMemory() - rt.freeMemory()).coerceAtLeast(0L)) / 1024L
            val nativeAllocKb = runCatching { Debug.getNativeHeapAllocatedSize() / 1024L }.getOrDefault(0L)

            val info = Debug.MemoryInfo()
            val gotInfo = runCatching {
                Debug.getMemoryInfo(info)
                true
            }.getOrDefault(false)

            val activeKb = if (gotInfo) {
                // Disjoint buckets: live ART heap + live native malloc + Chromium PartitionAlloc/V8/media + GPU/video surfaces
                val anonOtherKb = info.getMemoryStat("summary.private-other")?.toLongOrNull() ?: 0L
                val graphicsKb = info.getMemoryStat("summary.graphics")?.toLongOrNull() ?: 0L
                val total = managedKb + nativeAllocKb + anonOtherKb + graphicsKb
                when {
                    total > 0L -> total
                    info.totalPrivateDirty > 0 -> info.totalPrivateDirty.toLong()
                    else -> info.totalPss.toLong()
                }
            } else {
                managedKb + nativeAllocKb
            }

            val totalPssKb = if (gotInfo && info.totalPss > 0) info.totalPss.toLong() else activeKb
            val cacheBytes = if (includeCacheSize) computeBrowserCacheBytes() else 0L
            val activeMb = (activeKb / 1024f).coerceAtLeast(0.1f)
            val roundedMb = kotlin.math.round(activeMb * 10f) / 10f

            MemorySnapshot(
                activeMb = roundedMb,
                totalPssMb = (totalPssKb / 1024L).toInt().coerceAtLeast(1),
                cacheBytes = cacheBytes
            )
        }

    private suspend fun refreshMemoryUsage() {
        val snapshot = measureMemorySnapshot(includeCacheSize = false)
        _memoryUsageMb.value = snapshot.activeMb
        evaluateMemoryAlert(snapshot.activeMb)
    }

    private fun evaluateMemoryAlert(currentMb: Float) {
        val tab = activeTab()
        if (tab.url == UrlSafetyHelper.NEW_TAB_URL || _isCleaningMemory.value || settings.value.isTimAlertExempt(tab.url)) {
            consecutiveHighMemSamples = 0
            return
        }
        val pageKey = "${tab.id}|${tab.url}"
        if (currentMb >= HIGH_MEMORY_THRESHOLD_MB) {
            if (highMemAlertShownForPageKey != pageKey) {
                highMemAlertShownForPageKey = pageKey
                val host = UrlSafetyHelper.extractDisplayHost(tab.url).ifBlank { "This page" }
                val currentStr = String.format(Locale.US, "%.1f", currentMb)
                _sirTimLeeAlert.value = SirTimLeeAlert(
                    tabId = tab.id,
                    kind = SirTimLeeAlertKind.HIGH_MEMORY,
                    headline = "Tim: Over 500 MB RAM!",
                    message = "$host pushed active memory to $currentStr MB. Tap Clean memory to free RAM.",
                    memoryMb = currentMb
                )
            }
        } else {
            consecutiveHighMemSamples = 0
        }
    }

    fun tryShowTimLaunchGreetingOnce() {
        if (greetingTriggeredThisSession || settings.value.hasShownTimLaunchGreeting) return
        greetingTriggeredThisSession = true
        _timGreetingVisibleThisSession.value = true
        // Persist immediately so reopening the browser never shows the greeting again
        viewModelScope.launch {
            settingsRepo.markTimLaunchGreetingShown()
            delay(4500L)
            _timGreetingVisibleThisSession.value = false
        }
    }

    fun dismissTimLaunchGreeting() {
        greetingTriggeredThisSession = true
        _timGreetingVisibleThisSession.value = false
        viewModelScope.launch {
            settingsRepo.markTimLaunchGreetingShown()
        }
    }

    fun dismissSirTimLeeAlert() {
        _sirTimLeeAlert.value = null
    }

    fun addTimAlertException(urlOrHost: String) {
        viewModelScope.launch {
            val host = settingsRepo.addTimAlertException(urlOrHost)
            if (host != null) {
                val activeAlert = _sirTimLeeAlert.value
                if (activeAlert != null) {
                    val alertTabUrl = _tabs.value.firstOrNull { it.id == activeAlert.tabId }?.url.orEmpty()
                    val alertHost = com.example.data.preferences.SettingsRepository.normalizeExceptionHost(alertTabUrl)
                    if (alertHost == host || alertHost.endsWith(".$host") || alertTabUrl.isBlank()) {
                        _sirTimLeeAlert.value = null
                    }
                }
                emitMessage("Tim alerts muted for $host")
            }
        }
    }

    fun removeTimAlertException(host: String) {
        viewModelScope.launch {
            settingsRepo.removeTimAlertException(host)
            emitMessage("Tim alerts enabled for $host")
        }
    }

    fun onShortVideoWatched(tabId: String, videoUrl: String) {
        val nextCount = _shortVideosWatched.value + 1
        _shortVideosWatched.value = nextCount
        if (settings.value.isTimAlertExempt(videoUrl)) return
        if (nextCount > 0 && nextCount % SHORT_VIDEO_ALERT_INTERVAL == 0) {
            val host = UrlSafetyHelper.extractDisplayHost(videoUrl).ifBlank { "this site" }
            _sirTimLeeAlert.value = SirTimLeeAlert(
                tabId = tabId,
                kind = SirTimLeeAlertKind.VIDEO_BREAK,
                headline = "Tim: $nextCount short videos!",
                message = "You've watched $nextCount short videos on $host. Time for a quick eye break?"
            )
        }
    }

    fun resetShortVideoCount() {
        _shortVideosWatched.value = 0
        if (_sirTimLeeAlert.value?.kind == SirTimLeeAlertKind.VIDEO_BREAK) {
            _sirTimLeeAlert.value = null
        }
    }

    fun reportIntrusionAttempt(tabId: String, reason: String, forceAlert: Boolean = false) {
        val tab = _tabs.value.firstOrNull { it.id == tabId } ?: return
        val host = UrlSafetyHelper.extractDisplayHost(tab.url).ifBlank { "This site" }
        updateTab(tabId) { current ->
            val updatedReasons = if (reason !in current.intrusionReasons) {
                (current.intrusionReasons + reason).takeLast(10)
            } else {
                current.intrusionReasons
            }
            current.copy(
                intrusionsBlocked = current.intrusionsBlocked + 1,
                intrusionReasons = updatedReasons
            )
        }
        // Only pop up Tim alerts when explicitly requested (e.g., > 50 trackers/ads blocked) and host isn't excepted
        if (forceAlert && !settings.value.isTimAlertExempt(tab.url)) {
            val key = "$tabId|${tab.url}|$reason"
            if (lastIntrusionAlertKey != key) {
                lastIntrusionAlertKey = key
                _sirTimLeeAlert.value = SirTimLeeAlert(
                    tabId = tabId,
                    kind = SirTimLeeAlertKind.INTRUSION,
                    headline = "Tim: Over 50 trackers blocked!",
                    message = "$host: $reason"
                )
            }
        }
    }

    private fun requestMemoryRefresh(delayMs: Long = 150L, hintGc: Boolean = false) {
        if (_isCleaningMemory.value) return
        viewModelScope.launch {
            if (hintGc) {
                withContext(Dispatchers.Default) {
                    runCatching { System.gc() }
                }
            }
            if (delayMs > 0L) delay(delayMs)
            if (!_isCleaningMemory.value) {
                refreshMemoryUsage()
            }
        }
    }

    private fun webViewCacheDirs(): List<File> {
        val dataRoot = File(app.applicationInfo.dataDir)
        val appWebView = File(dataRoot, "app_webview")
        return listOf(
            File(appWebView, "Default/Cache"),
            File(appWebView, "Default/Code Cache"),
            File(appWebView, "Default/GPUCache"),
            File(appWebView, "Default/Service Worker/CacheStorage"),
            File(appWebView, "ShaderCache"),
            File(appWebView, "GrShaderCache")
        )
    }

    private fun computeDirectorySize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        var total = 0L
        val stack = ArrayDeque<File>()
        stack.add(dir)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            val children = runCatching { current.listFiles() }.getOrNull() ?: continue
            for (child in children) {
                if (child.isDirectory) stack.add(child)
                else total += runCatching { child.length() }.getOrDefault(0L)
            }
        }
        return total
    }

    private fun computeBrowserCacheBytes(): Long {
        var bytes = computeDirectorySize(app.cacheDir)
        bytes += computeDirectorySize(app.externalCacheDir)
        for (dir in webViewCacheDirs()) {
            bytes += computeDirectorySize(dir)
        }
        return bytes
    }

    private fun clearDirectoryContents(dir: File?) {
        if (dir == null || !dir.exists()) return
        val children = runCatching { dir.listFiles() }.getOrNull() ?: return
        for (child in children) {
            runCatching { child.deleteRecursively() }
        }
    }

    private fun formatBytes(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    fun activeTab(): BrowserTab =
        _tabs.value.firstOrNull { it.id == _activeTabId.value } ?: _tabs.value.first()

    fun setOverlay(overlay: BrowserOverlay) {
        _overlay.value = overlay
    }

    fun popOverlay(): Boolean {
        return when (_overlay.value) {
            BrowserOverlay.None -> false
            BrowserOverlay.WidgetManager -> {
                _overlay.value = BrowserOverlay.Settings
                true
            }
            BrowserOverlay.Themes -> {
                _overlay.value = BrowserOverlay.Settings
                true
            }
            BrowserOverlay.LayoutCustomizer -> {
                _overlay.value = BrowserOverlay.Settings
                true
            }
            else -> {
                _overlay.value = BrowserOverlay.None
                true
            }
        }
    }

    fun setOmniboxFocused(focused: Boolean) {
        _omniboxFocused.value = focused
        if (focused) _barsHidden.value = false
    }

    fun setBarsHidden(hidden: Boolean) {
        if (_barsHidden.value != hidden) {
            _barsHidden.value = hidden
        }
    }

    fun openUrlInActiveTab(rawInput: String) {
        val currentSettings = settings.value
        val resolved = UrlSafetyHelper.resolveInputToUrl(
            rawInput = rawInput,
            searchEngine = currentSettings.searchEngine,
            httpsFirst = currentSettings.httpsFirst
        )
        val tabId = _activeTabId.value
        _omniboxFocused.value = false
        _overlay.value = BrowserOverlay.None

        // Heuristic phishing safety warning check before loading (skip if user added host to Tim exceptions)
        if (currentSettings.safeBrowsingEnabled &&
            UrlSafetyHelper.looksSuspicious(resolved) &&
            !currentSettings.isTimAlertExempt(resolved)
        ) {
            val host = UrlSafetyHelper.extractDisplayHost(resolved)
            if (host !in oneTimeAllowedUnsafeHosts) {
                updateTab(tabId) {
                    it.copy(
                        url = resolved,
                        title = "Security Warning",
                        securityWarning = SecurityWarning(
                            url = resolved,
                            title = "Deceptive site warning",
                            message = "Curio Safe Browsing flagged this address as potentially unsafe or deceptive.",
                            isSafeBrowsingThreat = true
                        )
                    )
                }
                return
            }
        }

        updateTab(tabId) {
            it.copy(
                url = resolved,
                title = if (resolved == UrlSafetyHelper.NEW_TAB_URL) {
                    if (it.isIncognito) "Incognito tab" else "New tab"
                } else {
                    UrlSafetyHelper.extractDisplayHost(resolved)
                },
                securityWarning = null,
                adsBlocked = 0,
                trackersBlocked = 0,
                blockedHosts = emptyList(),
                updatedAt = System.currentTimeMillis()
            )
        }
        if (resolved != UrlSafetyHelper.NEW_TAB_URL) {
            _loadRequests.update { it + (tabId to resolved) }
        }
        persistNormalTabsAsync()
    }

    fun openLuckySearch(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || _isResolvingLucky.value) return
        val currentSettings = settings.value
        _isResolvingLucky.value = true
        viewModelScope.launch {
            try {
                val targetUrl = LuckySearchHelper.resolveFirstResultUrl(
                    rawQuery = trimmed,
                    searchEngine = currentSettings.searchEngine,
                    httpsFirst = currentSettings.httpsFirst
                )
                if (targetUrl != null) {
                    openUrlInActiveTab(targetUrl)
                } else {
                    emitMessage("Couldn't jump directly — opening search results")
                    openUrlInActiveTab(trimmed)
                }
            } finally {
                _isResolvingLucky.value = false
            }
        }
    }

    fun consumeLoadRequest(tabId: String) {
        _loadRequests.update { it - tabId }
    }

    /**
     * Opens a link launched from the home screen widget inside the first tab instead of
     * creating an extra second tab.
     */
    fun openUrlFromWidget(rawUrl: String) {
        val firstTab = _tabs.value.firstOrNull { !it.isIncognito } ?: _tabs.value.firstOrNull()
        if (firstTab == null) {
            createNewTab(url = rawUrl, isIncognito = false, switchToTab = true)
            return
        }
        _activeTabId.value = firstTab.id
        _overlay.value = BrowserOverlay.None
        _omniboxFocused.value = false
        _findState.value = FindInPageState()
        openUrlInActiveTab(rawUrl)
    }

    fun createNewTab(
        url: String = UrlSafetyHelper.NEW_TAB_URL,
        isIncognito: Boolean = false,
        switchToTab: Boolean = true
    ) {
        val resolved = if (url == UrlSafetyHelper.NEW_TAB_URL) {
            UrlSafetyHelper.NEW_TAB_URL
        } else {
            UrlSafetyHelper.resolveInputToUrl(url, settings.value.searchEngine, settings.value.httpsFirst)
        }
        val newTab = BrowserTab(
            title = if (resolved == UrlSafetyHelper.NEW_TAB_URL) {
                if (isIncognito) "Incognito tab" else "New tab"
            } else {
                UrlSafetyHelper.extractDisplayHost(resolved)
            },
            url = resolved,
            isIncognito = isIncognito,
            isDesktopMode = settings.value.desktopModeDefault
        )
        _tabs.update { it + newTab }
        if (switchToTab) {
            _activeTabId.value = newTab.id
            _overlay.value = BrowserOverlay.None
        }
        if (resolved != UrlSafetyHelper.NEW_TAB_URL) {
            _loadRequests.update { it + (newTab.id to resolved) }
        }
        persistNormalTabsAsync()
        requestMemoryRefresh(delayMs = 200L)
    }

    fun selectTab(tabId: String) {
        if (_tabs.value.any { it.id == tabId }) {
            _activeTabId.value = tabId
            _overlay.value = BrowserOverlay.None
            _findState.value = FindInPageState()
            _sirTimLeeAlert.value = null
            consecutiveHighMemSamples = 0
            pageBaselineMemoryMb = _memoryUsageMb.value
            persistNormalTabsAsync()
            requestMemoryRefresh(delayMs = 150L)
        }
    }

    fun duplicateTab(tabId: String) {
        val src = _tabs.value.firstOrNull { it.id == tabId } ?: return
        createNewTab(url = src.url, isIncognito = src.isIncognito, switchToTab = true)
    }

    fun closeTab(tabId: String) {
        val currentList = _tabs.value
        val target = currentList.firstOrNull { it.id == tabId } ?: return
        lastClosedTab = target
        val hadWebView = webViews.containsKey(tabId)
        disposeWebView(tabId)

        val remaining = currentList.filterNot { it.id == tabId }
        val wasIncognito = target.isIncognito
        val anyIncognitoLeft = remaining.any { it.isIncognito }
        if (wasIncognito && !anyIncognitoLeft) {
            wipeIncognitoTraces()
        }

        if (remaining.isEmpty()) {
            val fresh = BrowserTab(isIncognito = false)
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id
        } else {
            _tabs.value = remaining
            if (_activeTabId.value == tabId) {
                _activeTabId.value = remaining.last().id
            }
        }
        emitMessage("Tab closed")
        persistNormalTabsAsync()
        requestMemoryRefresh(delayMs = 250L, hintGc = hadWebView)
    }

    fun undoCloseTab() {
        val tab = lastClosedTab ?: return
        lastClosedTab = null
        _tabs.update { it + tab }
        _activeTabId.value = tab.id
        if (tab.url != UrlSafetyHelper.NEW_TAB_URL) {
            _loadRequests.update { it + (tab.id to tab.url) }
        }
        persistNormalTabsAsync()
    }

    fun closeAllTabs(incognitoOnly: Boolean) {
        val toClose = _tabs.value.filter { it.isIncognito == incognitoOnly }
        toClose.forEach { disposeWebView(it.id) }
        if (incognitoOnly) {
            wipeIncognitoTraces()
        }
        val kept = _tabs.value.filter { it.isIncognito != incognitoOnly }
        if (kept.isEmpty()) {
            val fresh = BrowserTab(isIncognito = false)
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id
        } else {
            _tabs.value = kept
            if (kept.none { it.id == _activeTabId.value }) {
                _activeTabId.value = kept.last().id
            }
        }
        persistNormalTabsAsync()
        emitMessage(if (incognitoOnly) "Closed all Incognito tabs" else "Closed all tabs")
        requestMemoryRefresh(delayMs = 300L, hintGc = toClose.isNotEmpty())
    }

    fun onPageStarted(tabId: String, url: String) {
        pageBaselineMemoryMb = _memoryUsageMb.value
        consecutiveHighMemSamples = 0
        highMemAlertShownForPageKey = null
        lastIntrusionAlertKey = null
        _sirTimLeeAlert.value = null
        updateTab(tabId) {
            it.copy(
                url = url,
                isLoading = true,
                progress = 10,
                securityWarning = null,
                intrusionsBlocked = 0,
                intrusionReasons = emptyList(),
                updatedAt = System.currentTimeMillis()
            )
        }
        val now = System.currentTimeMillis()
        if (now - lastPageMemRefreshMs > 500L) {
            lastPageMemRefreshMs = now
            requestMemoryRefresh(delayMs = 200L)
        }
    }

    fun onProgressChanged(tabId: String, progress: Int) {
        updateTab(tabId) {
            it.copy(progress = progress, isLoading = progress in 1..99)
        }
    }

    fun onPageFinished(tabId: String, url: String, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        val tab = _tabs.value.firstOrNull { it.id == tabId } ?: return
        val resolvedTitle = title?.takeIf { it.isNotBlank() } ?: UrlSafetyHelper.extractDisplayHost(url)
        updateTab(tabId) {
            it.copy(
                url = url,
                title = resolvedTitle,
                isLoading = false,
                progress = 100,
                canGoBack = canGoBack,
                canGoForward = canGoForward,
                updatedAt = System.currentTimeMillis()
            )
        }
        if (!tab.isIncognito && url.startsWith("http")) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.recordHistory(resolvedTitle, url)
            }
        }
        persistNormalTabsAsync()
        requestMemoryRefresh(delayMs = 300L)
    }

    fun onResourceBlocked(tabId: String, host: String, isAd: Boolean) {
        var newTotal = 0
        updateTab(tabId) { tab ->
            val updatedHosts = if (host.isNotBlank() && host !in tab.blockedHosts && tab.blockedHosts.size < 25) {
                tab.blockedHosts + host
            } else {
                tab.blockedHosts
            }
            val nextAds = tab.adsBlocked + if (isAd) 1 else 0
            val nextTrackers = tab.trackersBlocked + if (!isAd) 1 else 0
            newTotal = nextAds + nextTrackers
            tab.copy(
                adsBlocked = nextAds,
                trackersBlocked = nextTrackers,
                blockedHosts = updatedHosts
            )
        }
        // Alert via Sir Tim Lee ONLY when more than 50 trackers/ads are blocked on a page
        if (newTotal > TRACKER_ALERT_THRESHOLD && (newTotal - (TRACKER_ALERT_THRESHOLD + 1)) % 50 == 0) {
            reportIntrusionAttempt(tabId, "Blocked $newTotal trackers/ads on this page", forceAlert = true)
        }
        viewModelScope.launch(Dispatchers.IO) {
            settingsRepo.incrementBlocked(
                adsDelta = if (isAd) 1L else 0L,
                trackersDelta = if (!isAd) 1L else 0L
            )
        }
    }

    fun onPageLoadError(tabId: String, url: String, reason: String) {
        updateTab(tabId) {
            it.copy(
                isLoading = false,
                progress = 0,
                securityWarning = SecurityWarning(
                    url = url.ifBlank { it.url },
                    title = "Couldn't load this page",
                    message = "$reason. Check your internet connection or try reloading.",
                    isSafeBrowsingThreat = false
                )
            )
        }
    }

    fun showSecurityWarning(tabId: String, warning: SecurityWarning) {
        updateTab(tabId) { it.copy(securityWarning = warning, isLoading = false, progress = 0) }
    }

    fun dismissSecurityWarningAndProceed(tabId: String) {
        val warning = _tabs.value.firstOrNull { it.id == tabId }?.securityWarning ?: return
        val host = UrlSafetyHelper.extractDisplayHost(warning.url)
        if (host.isNotBlank()) oneTimeAllowedUnsafeHosts.add(host)
        updateTab(tabId) { it.copy(securityWarning = null) }
        _loadRequests.update { it + (tabId to warning.url) }
    }

    fun goBackToSafety(tabId: String) {
        val webView = webViews[tabId]
        updateTab(tabId) { it.copy(securityWarning = null) }
        if (webView?.canGoBack() == true) {
            webView.goBack()
        } else {
            openUrlInActiveTab(UrlSafetyHelper.NEW_TAB_URL)
        }
    }

    fun goBack(): Boolean {
        val tab = activeTab()
        val wv = webViews[tab.id]
        if (tab.url != UrlSafetyHelper.NEW_TAB_URL && wv?.canGoBack() == true) {
            wv.goBack()
            return true
        }
        if (tab.url != UrlSafetyHelper.NEW_TAB_URL) {
            openUrlInActiveTab(UrlSafetyHelper.NEW_TAB_URL)
            return true
        }
        return false
    }

    fun goForward() {
        webViews[activeTab().id]?.takeIf { it.canGoForward() }?.goForward()
    }

    fun reloadOrStop() {
        val tab = activeTab()
        val wv = webViews[tab.id] ?: return
        if (tab.isLoading) wv.stopLoading() else wv.reload()
    }

    fun toggleDesktopMode() {
        val tab = activeTab()
        val next = !tab.isDesktopMode
        updateTab(tab.id) { it.copy(isDesktopMode = next) }
        _reloadNonce.update { it + 1 }
        emitMessage(if (next) "Desktop site enabled" else "Mobile site restored")
    }

    fun toggleSiteShield(host: String) {
        val paused = adBlocker.isHostPaused(host)
        adBlocker.setHostPaused(host, !paused)
        emitMessage(if (paused) "Wave Shield enabled for $host" else "Wave Shield paused for $host")
        webViews[activeTab().id]?.reload()
    }

    // Bookmarks & Widget Management
    fun toggleBookmarkCurrentPage() {
        val tab = activeTab()
        if (tab.url == UrlSafetyHelper.NEW_TAB_URL) return
        viewModelScope.launch {
            val existing = repository.findBookmarkByUrl(tab.url)
            if (existing != null) {
                repository.deleteBookmark(existing)
                emitMessage("Bookmark removed")
            } else {
                repository.addOrUpdateBookmark(
                    BookmarkEntity(
                        title = tab.title.ifBlank { UrlSafetyHelper.extractDisplayHost(tab.url) },
                        url = tab.url,
                        folder = "General",
                        accentHex = 0xFF0284C7L,
                        showInWidget = false
                    )
                )
                emitMessage("Saved to Bookmarks")
            }
        }
    }

    fun saveBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            if (bookmark.id == 0L) repository.addOrUpdateBookmark(bookmark)
            else repository.updateBookmark(bookmark)
            emitMessage("Bookmark saved")
        }
    }

    fun deleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.deleteBookmark(bookmark)
            emitMessage("Deleted ${bookmark.title}")
        }
    }

    fun exportBookmarksHtml(): String =
        BookmarkPortabilityHelper.exportToNetscapeHtml(bookmarks.value)

    fun importBookmarks(items: List<BookmarkEntity>) {
        if (items.isEmpty()) {
            emitMessage("No valid bookmarks found in file")
            return
        }
        viewModelScope.launch {
            val existingUrls = bookmarks.value
                .map { BookmarkPortabilityHelper.normalizeUrlForDedup(it.url) }
                .toMutableSet()
            var importedCount = 0
            for (item in items) {
                val normalized = BookmarkPortabilityHelper.normalizeUrlForDedup(item.url)
                if (normalized.isNotEmpty() && existingUrls.add(normalized)) {
                    repository.addOrUpdateBookmark(item.copy(id = 0L))
                    importedCount++
                }
            }
            if (importedCount > 0) {
                NetWaveBookmarkWidgetProvider.refreshAllWidgets(app)
                val word = if (importedCount == 1) "bookmark" else "bookmarks"
                emitMessage("Imported $importedCount $word")
            } else {
                emitMessage("All bookmarks in file are already saved")
            }
        }
    }

    fun cacheFaviconFromWebView(host: String, bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            val saved = FaviconHelper.saveHostFavicon(app, host, bitmap)
            if (saved && widgetBookmarks.value.any { FaviconHelper.extractHost(it.url) == host.lowercase() }) {
                NetWaveBookmarkWidgetProvider.refreshAllWidgets(app)
            }
        }
    }

    fun toggleBookmarkInWidget(bookmark: BookmarkEntity) {
        val maxSites = settings.value.widgetMaxSites
        val currentlyPinnedCount = bookmarks.value.count { it.showInWidget }
        if (!bookmark.showInWidget && currentlyPinnedCount >= maxSites) {
            emitMessage("Widget holds up to $maxSites bookmarks. Unpin one or choose a larger widget size.")
            return
        }
        viewModelScope.launch {
            repository.setBookmarkInWidget(bookmark.id, !bookmark.showInWidget)
            emitMessage(
                if (!bookmark.showInWidget) "Pinned to home widget"
                else "Removed from home widget"
            )
        }
    }

    fun setWidgetMaxSites(count: Int) {
        viewModelScope.launch {
            settingsRepo.setWidgetMaxSites(count)
            NetWaveBookmarkWidgetProvider.refreshAllWidgets(app)
            emitMessage("Widget set to $count websites")
        }
    }

    // History & Browsing Data
    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearBrowsingData(clearHistory: Boolean, clearCookies: Boolean, clearCache: Boolean, clearStats: Boolean) {
        viewModelScope.launch {
            if (clearHistory) repository.clearHistory()
            if (clearCookies) {
                runCatching { CookieManager.getInstance().removeAllCookies(null) }
                runCatching { WebStorage.getInstance().deleteAllData() }
            }
            if (clearCache) {
                webViews.values.forEach { it.clearCache(true) }
            }
            if (clearStats) settingsRepo.resetStats()
            emitMessage("Selected browsing data cleared")
        }
    }

    // Real Downloads via Android DownloadManager
    fun enqueueDownload(url: String, userAgent: String?, contentDisposition: String?, mimeType: String?) {
        val context = getApplication<Application>()
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
            .ifBlank { "netwave_download_${System.currentTimeMillis()}" }
        viewModelScope.launch {
            var sysId = -1L
            var status = "Queued"
            runCatching {
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val request = DownloadManager.Request(Uri.parse(url))
                    .setTitle(fileName)
                    .setDescription("Downloading with NetWave")
                    .setMimeType(mimeType)
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                if (!userAgent.isNullOrBlank()) {
                    request.addRequestHeader("User-Agent", userAgent)
                }
                sysId = dm.enqueue(request)
                status = "Downloading"
            }.onFailure {
                status = "Failed"
            }
            repository.addDownload(
                DownloadEntity(
                    systemDownloadId = sysId,
                    fileName = fileName,
                    url = url,
                    mimeType = mimeType ?: "application/octet-stream",
                    status = status
                )
            )
            emitMessage(if (status == "Downloading") "Downloading $fileName" else "Could not start download")
        }
    }

    fun deleteDownload(id: Long) {
        viewModelScope.launch { repository.deleteDownload(id) }
    }

    fun clearDownloads() {
        viewModelScope.launch { repository.clearDownloads() }
    }

    // Find in Page
    fun openFindInPage() {
        _findState.value = FindInPageState(isOpen = true)
    }

    fun updateFindQuery(query: String) {
        _findState.update { it.copy(query = query) }
        val wv = webViews[activeTab().id] ?: return
        if (query.isBlank()) {
            wv.clearMatches()
            _findState.update { it.copy(activeMatchIndex = 0, totalMatches = 0) }
        } else {
            wv.findAllAsync(query)
        }
    }

    fun updateFindResult(activeIndex: Int, total: Int) {
        _findState.update { it.copy(activeMatchIndex = activeIndex, totalMatches = total) }
    }

    fun findNext(forward: Boolean) {
        webViews[activeTab().id]?.findNext(forward)
    }

    fun closeFindInPage() {
        webViews[activeTab().id]?.clearMatches()
        _findState.value = FindInPageState()
    }

    // Chrome Themes
    fun applyChromeTheme(theme: ChromeThemeEntity) {
        viewModelScope.launch {
            settingsRepo.setActiveThemeId(theme.id)
            emitMessage("Applied \"${theme.name}\"")
        }
    }

    fun importChromeThemeJson(rawJson: String, onResult: (Result<ChromeThemeEntity>) -> Unit) {
        val result = ChromeThemeParser.parseManifestJson(rawJson)
        result.onSuccess { theme ->
            viewModelScope.launch {
                repository.saveChromeTheme(theme)
                settingsRepo.setActiveThemeId(theme.id)
                emitMessage("Imported Chrome theme: ${theme.name}")
            }
        }
        onResult(result)
    }

    fun importChromeThemeUrl(url: String, onResult: (Result<ChromeThemeEntity>) -> Unit) {
        viewModelScope.launch {
            val result = ChromeThemeParser.fetchThemeFromHttpsUrl(url)
            result.onSuccess { theme ->
                repository.saveChromeTheme(theme)
                settingsRepo.setActiveThemeId(theme.id)
                emitMessage("Imported theme: ${theme.name}")
            }
            onResult(result)
        }
    }

    fun saveCustomTheme(theme: ChromeThemeEntity) {
        viewModelScope.launch {
            repository.saveChromeTheme(theme)
            settingsRepo.setActiveThemeId(theme.id)
            emitMessage("Saved theme \"${theme.name}\"")
        }
    }

    fun deleteCustomTheme(id: String) {
        viewModelScope.launch {
            repository.deleteCustomChromeTheme(id)
            if (settings.value.activeThemeId == id) {
                settingsRepo.setActiveThemeId(DefaultChromeThemes.OCEAN_WAVE_ID)
            }
            emitMessage("Theme removed")
        }
    }

    // AdBlock Custom Rules
    fun addAdBlockRule(pattern: String, isAllowList: Boolean) {
        viewModelScope.launch {
            repository.addAdBlockRule(pattern, isAllowList)
            emitMessage(if (isAllowList) "Allow rule added" else "Block rule added")
        }
    }

    fun toggleAdBlockRule(id: Long, enabled: Boolean) {
        viewModelScope.launch { repository.toggleAdBlockRule(id, enabled) }
    }

    fun deleteAdBlockRule(id: Long) {
        viewModelScope.launch { repository.deleteAdBlockRule(id) }
    }

    // Layout & Onboarding
    fun applyQuickStart() = viewModelScope.launch {
        settingsRepo.saveLayoutAndCompleteOnboarding(
            addressBarPosition = AddressBarPosition.BOTTOM,
            tabStyle = TabStyle.TAB_BAR
        )
        emitMessage("Quick Start ready · Bottom bar & Tab Bar")
    }

    fun applyCustomLayout(position: AddressBarPosition, tabStyle: TabStyle) = viewModelScope.launch {
        settingsRepo.saveLayoutAndCompleteOnboarding(
            addressBarPosition = position,
            tabStyle = tabStyle
        )
        _overlay.value = BrowserOverlay.None
        emitMessage("${position.label} bar · ${tabStyle.label}")
    }

    fun quickCleanCacheAndHistory() = viewModelScope.launch {
        if (_isCleaningMemory.value) return@launch
        _isCleaningMemory.value = true
        try {
            val closedTabCount = _tabs.value.size
            val before = measureMemorySnapshot(includeCacheSize = true)

            // Reset immediately to a single fresh clean tab so Compose detaches active WebViews
            lastClosedTab = null
            oneTimeAllowedUnsafeHosts.clear()
            _loadRequests.value = emptyMap()
            _omniboxFocused.value = false
            _barsHidden.value = false
            _findState.value = FindInPageState()
            _overlay.value = BrowserOverlay.None
            _sirTimLeeAlert.value = null
            _shortVideosWatched.value = 0
            highMemAlertShownForPageKey = null
            lastIntrusionAlertKey = null
            consecutiveHighMemSamples = 0
            pageBaselineMemoryMb = 0f

            val fresh = BrowserTab(url = UrlSafetyHelper.NEW_TAB_URL, title = "New tab")
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id

            // Allow Compose one frame to exit BrowserWebViewContainer cleanly
            delay(80L)

            // Thoroughly tear down all open WebViews and clear their internal memory/caches
            val viewsToDestroy = webViews.values.toList()
            webViews.clear()
            viewsToDestroy.forEach { wv ->
                runCatching {
                    wv.stopLoading()
                    wv.onPause()
                    wv.loadUrl("about:blank")
                    wv.clearHistory()
                    wv.clearFormData()
                    wv.clearSslPreferences()
                    wv.clearCache(true)
                    wv.removeAllViews()
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv.destroy()
                }
            }

            // Clear cookies (awaited), WebStorage, and WebView databases
            withTimeoutOrNull(1200L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        CookieManager.getInstance().removeAllCookies {
                            if (cont.isActive) cont.resume(Unit)
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(Unit)
                    }
                }
            }
            runCatching { CookieManager.getInstance().flush() }
            runCatching { WebStorage.getInstance().deleteAllData() }
            runCatching {
                @Suppress("DEPRECATION")
                WebViewDatabase.getInstance(app).apply {
                    clearFormData()
                    clearHttpAuthUsernamePassword()
                }
            }

            // Clear Room history + saved tabs and wipe on-disk HTTP/code/GPU caches
            withContext(Dispatchers.IO) {
                repository.clearHistory()
                repository.persistNormalTabs(emptyList())
                clearDirectoryContents(app.cacheDir)
                clearDirectoryContents(app.externalCacheDir)
                for (dir in webViewCacheDirs()) {
                    clearDirectoryContents(dir)
                }
            }

            // Two-pass finalization + GC so destroyed WebView wrappers & native cleaners reclaim RAM
            withContext(Dispatchers.Default) {
                runCatching { System.runFinalization() }
                Runtime.getRuntime().gc()
                delay(280L)
                runCatching { System.runFinalization() }
                System.gc()
                delay(280L)
            }

            val after = measureMemorySnapshot(includeCacheSize = true)
            _memoryUsageMb.value = after.activeMb

            val freedRamMb = (before.activeMb - after.activeMb).coerceAtLeast(0f)
            val freedCacheBytes = (before.cacheBytes - after.cacheBytes).coerceAtLeast(0L)
            val tabWord = if (closedTabCount == 1) "tab" else "tabs"
            val beforeStr = String.format(Locale.US, "%.1f", before.activeMb)
            val afterStr = String.format(Locale.US, "%.1f", after.activeMb)
            val freedStr = String.format(Locale.US, "%.1f", freedRamMb)

            val message = when {
                freedRamMb >= 0.2f && freedCacheBytes >= 1024L ->
                    "Closed $closedTabCount $tabWord · Freed $freedStr MB RAM & ${formatBytes(freedCacheBytes)} cache"
                freedRamMb >= 0.2f ->
                    "Closed $closedTabCount $tabWord · RAM $beforeStr→$afterStr MB · Cleaned history"
                freedCacheBytes >= 1024L ->
                    "Closed $closedTabCount $tabWord · Cleared ${formatBytes(freedCacheBytes)} cache & history"
                else ->
                    "All clean · Active $afterStr MB (${after.totalPssMb} MB total)"
            }
            emitMessage(message)
        } finally {
            _isCleaningMemory.value = false
        }
    }

    // Settings mutations
    fun setAddressBarPosition(position: AddressBarPosition) = viewModelScope.launch { settingsRepo.setAddressBarPosition(position) }
    fun setTabStyle(style: TabStyle) = viewModelScope.launch { settingsRepo.setTabStyle(style) }
    fun setDarkMode(option: DarkModeOption) = viewModelScope.launch { settingsRepo.setDarkModeOption(option) }
    fun setNightMode(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setNightModeEnabled(enabled)
        _reloadNonce.update { it + 1 }
    }
    fun setNightDimLevel(level: Float) = viewModelScope.launch { settingsRepo.setNightDimLevel(level) }
    fun setAdBlockEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setAdBlockEnabled(enabled) }
    fun setBlockTrackers(enabled: Boolean) = viewModelScope.launch { settingsRepo.setBlockTrackers(enabled) }
    fun setBlockPopups(enabled: Boolean) = viewModelScope.launch { settingsRepo.setBlockPopups(enabled) }
    fun setSafeBrowsingEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepo.setSafeBrowsingEnabled(enabled) }
    fun setHttpsFirst(enabled: Boolean) = viewModelScope.launch { settingsRepo.setHttpsFirst(enabled) }
    fun setBlockThirdPartyCookies(enabled: Boolean) = viewModelScope.launch { settingsRepo.setBlockThirdPartyCookies(enabled) }
    fun setDoNotTrack(enabled: Boolean) = viewModelScope.launch { settingsRepo.setDoNotTrack(enabled) }
    fun setJavaScriptEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setJavaScriptEnabled(enabled)
        _reloadNonce.update { it + 1 }
    }
    fun setDesktopModeDefault(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setDesktopModeDefault(enabled)
        _tabs.update { list -> list.map { it.copy(isDesktopMode = enabled) } }
        _reloadNonce.update { it + 1 }
    }
    fun setSearchEngine(engine: SearchEngine) = viewModelScope.launch { settingsRepo.setSearchEngine(engine) }
    fun setTextZoom(percent: Int) = viewModelScope.launch { settingsRepo.setTextZoomPercent(percent) }
    fun setShowPrivacyStatsOnNtp(show: Boolean) = viewModelScope.launch { settingsRepo.setShowPrivacyStatsOnNtp(show) }

    fun emitMessage(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    private fun updateTab(tabId: String, transform: (BrowserTab) -> BrowserTab) {
        _tabs.update { list -> list.map { if (it.id == tabId) transform(it) else it } }
    }

    private fun disposeWebView(tabId: String) {
        webViews.remove(tabId)?.apply {
            stopLoading()
            (parent as? ViewGroup)?.removeView(this)
            destroy()
        }
    }

    private fun wipeIncognitoTraces() {
        runCatching { CookieManager.getInstance().flush() }
    }

    private fun persistNormalTabsAsync() {
        val currentActive = _activeTabId.value
        val normalEntities = _tabs.value
            .filterNot { it.isIncognito }
            .mapIndexed { idx, tab ->
                TabEntity(
                    id = tab.id,
                    title = tab.title,
                    url = tab.url,
                    isIncognito = false,
                    isActive = tab.id == currentActive,
                    sortOrder = idx,
                    blockedCount = tab.adsBlocked + tab.trackersBlocked,
                    updatedAt = tab.updatedAt
                )
            }
        viewModelScope.launch(Dispatchers.IO) {
            repository.persistNormalTabs(normalEntities)
        }
    }

    override fun onCleared() {
        webViews.values.forEach { it.destroy() }
        webViews.clear()
        super.onCleared()
    }

    companion object {
        const val HIGH_MEMORY_THRESHOLD_MB = 500f
        const val TRACKER_ALERT_THRESHOLD = 50
        const val SHORT_VIDEO_ALERT_INTERVAL = 10
    }
}
