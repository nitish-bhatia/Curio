package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import java.util.Locale
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.browser.UrlSafetyHelper
import com.example.data.local.BookmarkEntity
import com.example.data.local.HistoryEntity
import com.example.data.preferences.AddressBarPosition
import com.example.data.preferences.BrowserSettings
import com.example.data.preferences.TabStyle
import com.example.ui.theme.DangerContainerDark
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.WarnAmber
import com.example.ui.viewmodel.BrowserOverlay
import com.example.ui.viewmodel.BrowserTab
import com.example.ui.viewmodel.BrowserViewModel
import com.example.ui.viewmodel.FindInPageState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.ui.components.SirTimLeeAlertBanner
import com.example.ui.components.SirTimLeeDialog
import com.example.ui.components.SirTimLeeGreetingBubble
import com.example.ui.components.SirTimLeeSecurityState
import com.example.ui.components.SirTimLeeToolbarButton
import com.example.ui.components.evaluateSirTimLeeState
import com.example.ui.viewmodel.SecurityWarning
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun NetWaveBrowserRoot(viewModel: BrowserViewModel) {
    val tabs by viewModel.tabs.collectAsStateWithLifecycle()
    val activeTabId by viewModel.activeTabId.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val settingsLoaded by viewModel.settingsLoaded.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val themes by viewModel.chromeThemes.collectAsStateWithLifecycle()
    val rules by viewModel.adBlockRules.collectAsStateWithLifecycle()
    val overlay by viewModel.overlay.collectAsStateWithLifecycle()
    val omniboxFocused by viewModel.omniboxFocused.collectAsStateWithLifecycle()
    val barsHidden by viewModel.barsHidden.collectAsStateWithLifecycle()
    val findState by viewModel.findState.collectAsStateWithLifecycle()
    val loadRequests by viewModel.loadRequests.collectAsStateWithLifecycle()
    val reloadNonce by viewModel.reloadNonce.collectAsStateWithLifecycle()
    val memoryUsageMb by viewModel.memoryUsageMb.collectAsStateWithLifecycle()
    val isCleaningMemory by viewModel.isCleaningMemory.collectAsStateWithLifecycle()
    val isResolvingLucky by viewModel.isResolvingLucky.collectAsStateWithLifecycle()
    val shortVideosWatched by viewModel.shortVideosWatched.collectAsStateWithLifecycle()
    val sirTimLeeAlert by viewModel.sirTimLeeAlert.collectAsStateWithLifecycle()

    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
    val activeThemeName = themes.firstOrNull { it.id == settings.activeThemeId }?.name ?: "Ocean Wave"
    val isCurrentBookmarked = bookmarks.any { it.url == activeTab.url }
    val widgetCount = bookmarks.count { it.showInWidget }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val activeTabAlert = sirTimLeeAlert?.takeIf { it.tabId == activeTab.id }
    val isCurrentSiteTimExcepted = settings.isTimAlertExempt(activeTab.url)
    val sirTimLeeState = remember(
        activeTab.url,
        activeTab.isLoading,
        activeTab.securityWarning,
        activeTab.intrusionsBlocked,
        activeTabAlert,
        isCurrentSiteTimExcepted
    ) {
        evaluateSirTimLeeState(activeTab, activeTabAlert, isCurrentSiteTimExcepted)
    }
    val timGreetingVisible by viewModel.timGreetingVisibleThisSession.collectAsStateWithLifecycle()
    var showSirTimLeeDialog by remember { mutableStateOf(false) }
    var dismissedAlertKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(settingsLoaded, settings.hasCompletedOnboarding, settings.hasShownTimLaunchGreeting, sirTimLeeState, omniboxFocused, overlay) {
        if (settingsLoaded &&
            settings.hasCompletedOnboarding &&
            !settings.hasShownTimLaunchGreeting &&
            sirTimLeeState == SirTimLeeSecurityState.READY &&
            !omniboxFocused &&
            overlay == BrowserOverlay.None
        ) {
            viewModel.tryShowTimLaunchGreetingOnce()
        }
    }

    val effectiveShowHi = timGreetingVisible &&
        sirTimLeeState == SirTimLeeSecurityState.READY &&
        !omniboxFocused &&
        overlay == BrowserOverlay.None &&
        settings.hasCompletedOnboarding
    val currentAlertKey = "${activeTab.id}|${activeTab.url}|${sirTimLeeState.name}|${activeTabAlert?.id ?: 0L}"
    val showSirTimLeeAlert = (
        activeTabAlert != null ||
            sirTimLeeState == SirTimLeeSecurityState.UNSAFE
        ) &&
        !isCurrentSiteTimExcepted &&
        activeTab.securityWarning == null &&
        !omniboxFocused &&
        overlay == BrowserOverlay.None &&
        dismissedAlertKey != currentAlertKey

    LaunchedEffect(showSirTimLeeAlert, currentAlertKey, sirTimLeeState) {
        if (showSirTimLeeAlert) {
            if (sirTimLeeState == SirTimLeeSecurityState.UNSAFE ||
                sirTimLeeState == SirTimLeeSecurityState.INTRUSION ||
                sirTimLeeState == SirTimLeeSecurityState.HIGH_MEMORY ||
                sirTimLeeState == SirTimLeeSecurityState.VIDEO_BREAK
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            if (sirTimLeeState == SirTimLeeSecurityState.VIDEO_BREAK) {
                delay(7000L)
                dismissedAlertKey = currentAlertKey
            }
        }
    }

    // Always restore bars on New Tab Page, overlays, Find in Page, or Omnibox focus
    val isBrowsingPage = activeTab.url != UrlSafetyHelper.NEW_TAB_URL &&
        activeTab.securityWarning == null &&
        overlay == BrowserOverlay.None &&
        !omniboxFocused &&
        !findState.isOpen &&
        settings.hasCompletedOnboarding

    val effectiveBarsHidden = barsHidden && isBrowsingPage

    LaunchedEffect(isBrowsingPage) {
        if (!isBrowsingPage) viewModel.setBarsHidden(false)
    }

    // Hide/show the Android system status bar smoothly along with the address bar while scrolling
    LaunchedEffect(effectiveBarsHidden, view) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (effectiveBarsHidden) {
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    DisposableEffect(view) {
        onDispose {
            val window = context.findActivity()?.window ?: return@onDispose
            WindowCompat.getInsetsController(window, view).show(WindowInsetsCompat.Type.statusBars())
        }
    }

    LaunchedEffect(Unit) {
        var autoDismissJob: Job? = null
        viewModel.snackbarMessage.collect { msg ->
            autoDismissJob?.cancel()
            snackbarHostState.currentSnackbarData?.dismiss()
            if (msg == "Tab closed") {
                autoDismissJob = launch {
                    delay(2000L)
                    snackbarHostState.currentSnackbarData?.dismiss()
                }
                val res = snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Indefinite
                )
                autoDismissJob?.cancel()
                if (res == SnackbarResult.ActionPerformed) viewModel.undoCloseTab()
            } else {
                autoDismissJob = launch {
                    delay(2500L)
                    snackbarHostState.currentSnackbarData?.dismiss()
                }
                snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                autoDismissJob?.cancel()
            }
        }
    }

    // Wait briefly until DataStore loads before showing either onboarding or main UI (prevents flicker)
    if (!settingsLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NetWaveThemeTokens.chrome.frame)
        )
        return
    }

    // First-launch Quick Start / Customize It onboarding flow
    if (!settings.hasCompletedOnboarding) {
        OnboardingFlow(
            initialPosition = settings.addressBarPosition,
            initialTabStyle = settings.tabStyle,
            onQuickStart = viewModel::applyQuickStart,
            onApplyCustom = viewModel::applyCustomLayout
        )
        return
    }

    // Back button closes overlays, reveals bars, or navigates WebView back cleanly
    BackHandler(
        enabled = overlay != BrowserOverlay.None ||
            omniboxFocused ||
            findState.isOpen ||
            effectiveBarsHidden ||
            activeTab.canGoBack ||
            activeTab.url != UrlSafetyHelper.NEW_TAB_URL
    ) {
        when {
            overlay != BrowserOverlay.None -> viewModel.popOverlay()
            omniboxFocused -> viewModel.setOmniboxFocused(false)
            findState.isOpen -> viewModel.closeFindInPage()
            effectiveBarsHidden -> viewModel.setBarsHidden(false)
            else -> viewModel.goBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BrowserMainScaffold(
            tabs = tabs,
            activeTab = activeTab,
            tabCount = tabs.size,
            settings = settings,
            barsHidden = effectiveBarsHidden,
            isBookmarked = isCurrentBookmarked,
            bookmarks = bookmarks,
            history = history,
            omniboxFocused = omniboxFocused,
            findState = findState,
            loadUrlRequest = loadRequests[activeTab.id],
            reloadNonce = reloadNonce,
            memoryUsageMb = memoryUsageMb,
            isCleaningMemory = isCleaningMemory,
            isResolvingLucky = isResolvingLucky,
            shortVideosWatched = shortVideosWatched,
            sirTimLeeState = sirTimLeeState,
            activeSirTimLeeAlert = activeTabAlert,
            showSirTimLeeAlert = showSirTimLeeAlert,
            showSirTimLeeHi = effectiveShowHi,
            onDismissSirTimLeeHi = { viewModel.dismissTimLaunchGreeting() },
            onTapSirTimLee = {
                viewModel.dismissTimLaunchGreeting()
                showSirTimLeeDialog = true
            },
            onDismissSirTimLeeAlert = {
                dismissedAlertKey = currentAlertKey
                viewModel.dismissSirTimLeeAlert()
            },
            snackbarHostState = snackbarHostState,
            viewModel = viewModel,
            onShareUrl = { url -> shareLink(context, url, activeTab.title) },
            onCopyUrl = { url -> copyLink(context, url); viewModel.emitMessage("Link copied") }
        )

        // Overlay Screens
        AnimatedVisibility(visible = overlay == BrowserOverlay.Tabs, enter = fadeIn(), exit = fadeOut()) {
            TabSwitcherSheet(
                tabs = tabs,
                activeTabId = activeTabId,
                onSelectTab = viewModel::selectTab,
                onCloseTab = viewModel::closeTab,
                onNewTab = { incognito -> viewModel.createNewTab(isIncognito = incognito) },
                onCloseAll = viewModel::closeAllTabs,
                onDismiss = { viewModel.setOverlay(BrowserOverlay.None) }
            )
        }

        AnimatedVisibility(visible = overlay == BrowserOverlay.Bookmarks, enter = fadeIn(), exit = fadeOut()) {
            BookmarksScreen(
                bookmarks = bookmarks,
                widgetMaxSites = settings.widgetMaxSites,
                onOpenUrl = { url -> viewModel.openUrlInActiveTab(url) },
                onSaveBookmark = viewModel::saveBookmark,
                onDeleteBookmark = viewModel::deleteBookmark,
                onToggleWidgetPin = viewModel::toggleBookmarkInWidget,
                onImportBookmarks = viewModel::importBookmarks,
                onExportHtml = viewModel::exportBookmarksHtml,
                onMessage = viewModel::emitMessage,
                onOpenWidgetManager = { viewModel.setOverlay(BrowserOverlay.WidgetManager) },
                onBack = { viewModel.setOverlay(BrowserOverlay.None) }
            )
        }

        AnimatedVisibility(visible = overlay == BrowserOverlay.History, enter = fadeIn(), exit = fadeOut()) {
            HistoryScreen(
                history = history,
                onOpenUrl = { url -> viewModel.openUrlInActiveTab(url) },
                onDeleteItem = viewModel::deleteHistoryItem,
                onClearData = viewModel::clearBrowsingData,
                onBack = { viewModel.setOverlay(BrowserOverlay.None) }
            )
        }

        AnimatedVisibility(visible = overlay == BrowserOverlay.Downloads, enter = fadeIn(), exit = fadeOut()) {
            DownloadsScreen(
                downloads = downloads,
                onOpenUrl = { url -> viewModel.openUrlInActiveTab(url) },
                onDeleteItem = viewModel::deleteDownload,
                onClearAll = viewModel::clearDownloads,
                onBack = { viewModel.setOverlay(BrowserOverlay.None) }
            )
        }

        AnimatedVisibility(visible = overlay == BrowserOverlay.Settings, enter = fadeIn(), exit = fadeOut()) {
            SettingsScreen(
                settings = settings,
                activeThemeName = activeThemeName,
                widgetBookmarkCount = widgetCount,
                adBlockRules = rules,
                onSetDarkMode = viewModel::setDarkMode,
                onSetNightMode = viewModel::setNightMode,
                onSetNightDim = viewModel::setNightDimLevel,
                onSetAdBlock = viewModel::setAdBlockEnabled,
                onSetBlockTrackers = viewModel::setBlockTrackers,
                onSetBlockPopups = viewModel::setBlockPopups,
                onSetSafeBrowsing = viewModel::setSafeBrowsingEnabled,
                onSetHttpsFirst = viewModel::setHttpsFirst,
                onSetBlockThirdPartyCookies = viewModel::setBlockThirdPartyCookies,
                onSetDoNotTrack = viewModel::setDoNotTrack,
                onSetJavaScript = viewModel::setJavaScriptEnabled,
                onSetDesktopDefault = viewModel::setDesktopModeDefault,
                onSetSearchEngine = viewModel::setSearchEngine,
                onSetTextZoom = viewModel::setTextZoom,
                onSetShowNtpStats = viewModel::setShowPrivacyStatsOnNtp,
                onAddRule = viewModel::addAdBlockRule,
                onToggleRule = viewModel::toggleAdBlockRule,
                onDeleteRule = viewModel::deleteAdBlockRule,
                onAddTimException = viewModel::addTimAlertException,
                onRemoveTimException = viewModel::removeTimAlertException,
                onClearBrowsingData = viewModel::clearBrowsingData,
                onOpenThemes = { viewModel.setOverlay(BrowserOverlay.Themes) },
                onOpenWidgetManager = { viewModel.setOverlay(BrowserOverlay.WidgetManager) },
                onOpenLayoutCustomizer = { viewModel.setOverlay(BrowserOverlay.LayoutCustomizer) },
                onBack = { viewModel.setOverlay(BrowserOverlay.None) }
            )
        }

        AnimatedVisibility(visible = overlay == BrowserOverlay.Themes, enter = fadeIn(), exit = fadeOut()) {
            ThemesScreen(
                themes = themes,
                activeThemeId = settings.activeThemeId,
                onApplyTheme = viewModel::applyChromeTheme,
                onImportJson = viewModel::importChromeThemeJson,
                onImportUrl = viewModel::importChromeThemeUrl,
                onDeleteCustomTheme = viewModel::deleteCustomTheme,
                onBack = { viewModel.popOverlay() }
            )
        }

        AnimatedVisibility(visible = overlay == BrowserOverlay.WidgetManager, enter = fadeIn(), exit = fadeOut()) {
            WidgetManagerScreen(
                bookmarks = bookmarks,
                maxSites = settings.widgetMaxSites,
                onSelectMaxSites = viewModel::setWidgetMaxSites,
                onTogglePin = viewModel::toggleBookmarkInWidget,
                onMessage = viewModel::emitMessage,
                onBack = { viewModel.popOverlay() }
            )
        }

        AnimatedVisibility(visible = overlay == BrowserOverlay.LayoutCustomizer, enter = fadeIn(), exit = fadeOut()) {
            LayoutCustomizerScreen(
                initialPosition = settings.addressBarPosition,
                initialTabStyle = settings.tabStyle,
                title = "Layout & Tabs",
                confirmLabel = "Apply layout",
                onApply = viewModel::applyCustomLayout,
                onBack = { viewModel.popOverlay() }
            )
        }

        if (overlay == BrowserOverlay.SiteInfo) {
            SiteInfoSheet(
                tab = activeTab,
                isShieldPausedForHost = viewModel.adBlocker.isHostPaused(UrlSafetyHelper.extractDisplayHost(activeTab.url)),
                safeBrowsingEnabled = settings.safeBrowsingEnabled,
                onToggleShieldForSite = viewModel::toggleSiteShield,
                onToggleDesktopMode = viewModel::toggleDesktopMode,
                onCopyUrl = { url -> copyLink(context, url); viewModel.emitMessage("Link copied") },
                onShareUrl = { url -> shareLink(context, url, activeTab.title) },
                onDismiss = { viewModel.setOverlay(BrowserOverlay.None) }
            )
        }

        if (showSirTimLeeDialog) {
            SirTimLeeDialog(
                tab = activeTab,
                settings = settings,
                state = sirTimLeeState,
                memoryUsageMb = memoryUsageMb,
                videoCount = shortVideosWatched,
                isSiteExcepted = isCurrentSiteTimExcepted,
                onToggleException = {
                    val host = com.example.data.preferences.SettingsRepository.normalizeExceptionHost(activeTab.url)
                    if (isCurrentSiteTimExcepted) {
                        viewModel.removeTimAlertException(host)
                    } else {
                        viewModel.addTimAlertException(activeTab.url)
                    }
                },
                onResetVideoCount = viewModel::resetShortVideoCount,
                onOpenSiteInfo = { viewModel.setOverlay(BrowserOverlay.SiteInfo) },
                onCleanMemory = viewModel::quickCleanCacheAndHistory,
                onBackToSafety = { viewModel.goBackToSafety(activeTab.id) },
                onDismiss = { showSirTimLeeDialog = false }
            )
        }

        // Warm low-glare amber overlay when Night Mode is enabled in Settings
        if (settings.nightModeEnabled && settings.nightDimLevel > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1F0E00).copy(alpha = settings.nightDimLevel))
            )
        }
    }
}

@Composable
private fun BrowserMainScaffold(
    tabs: List<BrowserTab>,
    activeTab: BrowserTab,
    tabCount: Int,
    settings: BrowserSettings,
    barsHidden: Boolean,
    isBookmarked: Boolean,
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    omniboxFocused: Boolean,
    findState: FindInPageState,
    loadUrlRequest: String?,
    reloadNonce: Int,
    memoryUsageMb: Float,
    isCleaningMemory: Boolean,
    isResolvingLucky: Boolean,
    shortVideosWatched: Int,
    sirTimLeeState: SirTimLeeSecurityState,
    activeSirTimLeeAlert: com.example.ui.viewmodel.SirTimLeeAlert?,
    showSirTimLeeAlert: Boolean,
    showSirTimLeeHi: Boolean,
    onDismissSirTimLeeHi: () -> Unit,
    onTapSirTimLee: () -> Unit,
    onDismissSirTimLeeAlert: () -> Unit,
    snackbarHostState: SnackbarHostState,
    viewModel: BrowserViewModel,
    onShareUrl: (String) -> Unit,
    onCopyUrl: (String) -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    var omniboxText by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    // Clear the address bar completely whenever the user selects it!
    LaunchedEffect(omniboxFocused) {
        if (omniboxFocused) {
            omniboxText = ""
            runCatching { focusRequester.requestFocus() }
        }
    }

    val isBottomAddressBar = settings.addressBarPosition == AddressBarPosition.BOTTOM
    val useTabBar = settings.tabStyle == TabStyle.TAB_BAR

    val chromeBarBlock: @Composable (isAtBottom: Boolean) -> Unit = { isAtBottom ->
        Surface(
            color = chrome.toolbar,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isAtBottom) Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        else Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    )
            ) {
                if (isBottomAddressBar && !omniboxFocused && useTabBar) {
                    CurioTabBarStrip(
                        tabs = tabs,
                        activeTabId = activeTab.id,
                        onSelectTab = viewModel::selectTab,
                        onCloseTab = viewModel::closeTab,
                        onNewTab = { viewModel.createNewTab(isIncognito = activeTab.isIncognito) },
                        onOpenGrid = { viewModel.setOverlay(BrowserOverlay.Tabs) }
                    )
                }

                if (!isAtBottom && activeTab.isLoading && activeTab.progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { activeTab.progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = chrome.accent,
                        trackColor = Color.Transparent
                    )
                }

                if (findState.isOpen) {
                    FindInPageBar(
                        query = findState.query,
                        activeIndex = findState.activeMatchIndex,
                        total = findState.totalMatches,
                        onQueryChange = viewModel::updateFindQuery,
                        onPrev = { viewModel.findNext(false) },
                        onNext = { viewModel.findNext(true) },
                        onClose = viewModel::closeFindInPage
                    )
                } else {
                    OmniboxToolbarRow(
                        activeTab = activeTab,
                        tabCount = tabCount,
                        useTabBar = useTabBar,
                        omniboxFocused = omniboxFocused,
                        omniboxText = omniboxText,
                        onOmniboxTextChange = { omniboxText = it },
                        onSubmit = { viewModel.openUrlInActiveTab(omniboxText) },
                        onLuckySearch = { viewModel.openLuckySearch(omniboxText) },
                        isResolvingLucky = isResolvingLucky,
                        onFocusOmnibox = { viewModel.setOmniboxFocused(true) },
                        onCancelOmnibox = { viewModel.setOmniboxFocused(false) },
                        onOpenSiteInfo = { viewModel.setOverlay(BrowserOverlay.SiteInfo) },
                        onOpenTabs = { viewModel.setOverlay(BrowserOverlay.Tabs) },
                        onQuickClean = viewModel::quickCleanCacheAndHistory,
                        memoryUsageMb = memoryUsageMb,
                        isCleaningMemory = isCleaningMemory,
                        shortVideosWatched = shortVideosWatched,
                        sirTimLeeState = sirTimLeeState,
                        onTapSirTimLee = onTapSirTimLee,
                        focusRequester = focusRequester,
                        menuExpanded = menuExpanded,
                        onSetMenuExpanded = { menuExpanded = it },
                        isBookmarked = isBookmarked,
                        nightModeEnabled = settings.nightModeEnabled,
                        viewModel = viewModel,
                        onShareUrl = onShareUrl
                    )
                }

                if (!isBottomAddressBar && !omniboxFocused && useTabBar) {
                    CurioTabBarStrip(
                        tabs = tabs,
                        activeTabId = activeTab.id,
                        onSelectTab = viewModel::selectTab,
                        onCloseTab = viewModel::closeTab,
                        onNewTab = { viewModel.createNewTab(isIncognito = activeTab.isIncognito) },
                        onOpenGrid = { viewModel.setOverlay(BrowserOverlay.Tabs) }
                    )
                }

                if (isAtBottom && !omniboxFocused) {
                    CompactNavActionRow(
                        activeTab = activeTab,
                        isBookmarked = isBookmarked,
                        onBack = { viewModel.goBack() },
                        onForward = { viewModel.goForward() },
                        onHome = { viewModel.openUrlInActiveTab(UrlSafetyHelper.NEW_TAB_URL) },
                        onBookmark = {
                            if (activeTab.url == UrlSafetyHelper.NEW_TAB_URL) {
                                viewModel.setOverlay(BrowserOverlay.Bookmarks)
                            } else {
                                viewModel.toggleBookmarkCurrentPage()
                            }
                        },
                        onReloadOrStop = { viewModel.reloadOrStop() }
                    )
                }

                if (isAtBottom && activeTab.isLoading && activeTab.progress in 1..99) {
                    LinearProgressIndicator(
                        progress = { activeTab.progress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = chrome.accent,
                        trackColor = Color.Transparent
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = chrome.frame,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!isBottomAddressBar) {
                AnimatedVisibility(
                    visible = !barsHidden,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut()
                ) {
                    chromeBarBlock(false)
                }
            } else if (!barsHidden && !omniboxFocused) {
                // Keep clean status bar inset spacer while status bar is visible in Bottom bar mode
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(chrome.frame)
                        .windowInsetsPadding(WindowInsets.statusBars)
                )
            }
        },
        bottomBar = {
            if (isBottomAddressBar) {
                AnimatedVisibility(
                    visible = !barsHidden,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut()
                ) {
                    chromeBarBlock(true)
                }
            } else if (!omniboxFocused) {
                AnimatedVisibility(
                    visible = !barsHidden,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut()
                ) {
                    Surface(
                        color = chrome.toolbar,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                            CompactNavActionRow(
                                activeTab = activeTab,
                                isBookmarked = isBookmarked,
                                onBack = { viewModel.goBack() },
                                onForward = { viewModel.goForward() },
                                onHome = { viewModel.openUrlInActiveTab(UrlSafetyHelper.NEW_TAB_URL) },
                                onBookmark = {
                                    if (activeTab.url == UrlSafetyHelper.NEW_TAB_URL) {
                                        viewModel.setOverlay(BrowserOverlay.Bookmarks)
                                    } else {
                                        viewModel.toggleBookmarkCurrentPage()
                                    }
                                },
                                onReloadOrStop = { viewModel.reloadOrStop() }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            when {
                omniboxFocused -> {
                    OmniboxSuggestionsPanel(
                        query = omniboxText,
                        currentTabUrl = activeTab.url,
                        bookmarks = bookmarks,
                        history = history,
                        searchEngineName = settings.searchEngine.displayName,
                        isResolvingLucky = isResolvingLucky,
                        onSelectSuggestion = { value -> viewModel.openUrlInActiveTab(value) },
                        onLuckySearch = { value -> viewModel.openLuckySearch(value) },
                        onCopyCurrent = { onCopyUrl(activeTab.url) }
                    )
                }

                activeTab.securityWarning != null -> {
                    SecurityWarningInterstitial(
                        warning = activeTab.securityWarning,
                        onBackToSafety = { viewModel.goBackToSafety(activeTab.id) },
                        onProceed = { viewModel.dismissSecurityWarningAndProceed(activeTab.id) }
                    )
                }

                activeTab.url == UrlSafetyHelper.NEW_TAB_URL -> {
                    NewTabPage(
                        isIncognito = activeTab.isIncognito,
                        settings = settings,
                        bookmarks = bookmarks,
                        onFocusSearch = { viewModel.setOmniboxFocused(true) },
                        onOpenUrl = { url -> viewModel.openUrlInActiveTab(url) },
                        onOpenBookmarks = { viewModel.setOverlay(BrowserOverlay.Bookmarks) },
                        onOpenThemes = { viewModel.setOverlay(BrowserOverlay.Themes) },
                        onOpenWidgetManager = { viewModel.setOverlay(BrowserOverlay.WidgetManager) },
                        onToggleNightMode = { viewModel.setNightMode(!settings.nightModeEnabled) }
                    )
                }

                else -> {
                    key(activeTab.id) {
                        BrowserWebViewContainer(
                            tab = activeTab,
                            settings = settings,
                            loadUrlRequest = loadUrlRequest,
                            reloadNonce = reloadNonce,
                            viewModel = viewModel,
                            onScrollHideBars = { hide -> viewModel.setBarsHidden(hide) }
                        )
                    }
                }
            }

            // Friendly startup "Hi!" greeting bubble from Sir Tim Lee
            SirTimLeeGreetingBubble(
                visible = showSirTimLeeHi,
                onDismiss = onDismissSirTimLeeHi,
                modifier = Modifier.align(
                    if (isBottomAddressBar) Alignment.BottomEnd else Alignment.TopEnd
                )
            )

            // Automatic Sir Tim Lee alert banner for HTTP, unsafe, heavy memory, or intrusion events
            SirTimLeeAlertBanner(
                visible = showSirTimLeeAlert,
                state = sirTimLeeState,
                host = UrlSafetyHelper.extractDisplayHost(activeTab.url),
                activeAlert = activeSirTimLeeAlert,
                onInspect = {
                    onDismissSirTimLeeAlert()
                    onTapSirTimLee()
                },
                onCleanMemory = {
                    onDismissSirTimLeeAlert()
                    viewModel.quickCleanCacheAndHistory()
                },
                onBackToSafety = {
                    onDismissSirTimLeeAlert()
                    viewModel.goBackToSafety(activeTab.id)
                },
                onAddException = {
                    onDismissSirTimLeeAlert()
                    viewModel.addTimAlertException(activeTab.url)
                },
                onDismiss = onDismissSirTimLeeAlert,
                modifier = Modifier.align(
                    if (isBottomAddressBar) Alignment.BottomCenter else Alignment.TopCenter
                )
            )

            // Bottom edge tap zone to reveal hidden address bar & status bar after scrolling
            AnimatedVisibility(
                visible = barsHidden,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .height(48.dp)
                        .clickable { viewModel.setBarsHidden(false) }
                        .testTag("reveal_bars_tap_zone"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = chrome.toolbar.copy(alpha = 0.88f),
                        tonalElevation = 6.dp,
                        modifier = Modifier.border(
                            1.dp,
                            chrome.accent.copy(alpha = 0.45f),
                            RoundedCornerShape(20.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Show address bar",
                                tint = chrome.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = UrlSafetyHelper.extractDisplayHost(activeTab.url).ifBlank { "Show bar" },
                                style = MaterialTheme.typography.labelMedium,
                                color = chrome.tabText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OmniboxToolbarRow(
    activeTab: BrowserTab,
    tabCount: Int,
    useTabBar: Boolean,
    omniboxFocused: Boolean,
    omniboxText: String,
    onOmniboxTextChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onLuckySearch: () -> Unit,
    isResolvingLucky: Boolean,
    onFocusOmnibox: () -> Unit,
    onCancelOmnibox: () -> Unit,
    onOpenSiteInfo: () -> Unit,
    onOpenTabs: () -> Unit,
    onQuickClean: () -> Unit,
    memoryUsageMb: Float,
    isCleaningMemory: Boolean,
    shortVideosWatched: Int,
    sirTimLeeState: SirTimLeeSecurityState,
    onTapSirTimLee: () -> Unit,
    focusRequester: FocusRequester,
    menuExpanded: Boolean,
    onSetMenuExpanded: (Boolean) -> Unit,
    isBookmarked: Boolean,
    nightModeEnabled: Boolean,
    viewModel: BrowserViewModel,
    onShareUrl: (String) -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isCompactWidth = maxWidth < 360.dp
        val isUltraCompact = maxWidth < 330.dp
        val barHorizontalPadding = if (isCompactWidth) 5.dp else 8.dp
        val omniboxInnerPadding = if (isCompactWidth) 6.dp else 10.dp

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(start = barHorizontalPadding, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Smart Chrome-style Omnibox
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = if (omniboxFocused) 1.5.dp else 1.dp,
                        color = if (omniboxFocused) chrome.accent else chrome.tabText.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable {
                        if (!omniboxFocused) onFocusOmnibox()
                    },
                color = chrome.omniboxBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = omniboxInnerPadding, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable { onOpenSiteInfo() }
                        .testTag("omnibox_security_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val isNewTab = activeTab.url == UrlSafetyHelper.NEW_TAB_URL
                    val isSecure = UrlSafetyHelper.isSecureUrl(activeTab.url)
                    Icon(
                        imageVector = when {
                            omniboxFocused -> Icons.Rounded.Search
                            activeTab.isIncognito -> Icons.Rounded.VisibilityOff
                            isNewTab -> Icons.Rounded.Shield
                            isSecure -> Icons.Rounded.Lock
                            else -> Icons.Rounded.GppBad
                        },
                        contentDescription = "Site security and Wave Shield",
                        tint = when {
                            omniboxFocused -> chrome.accent
                            activeTab.isIncognito -> chrome.accent
                            isNewTab -> chrome.accent
                            isSecure -> SafeGreen
                            else -> WarnAmber
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                if (omniboxFocused) {
                    BasicTextField(
                        value = omniboxText,
                        onValueChange = onOmniboxTextChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = chrome.omniboxText),
                        cursorBrush = SolidColor(chrome.accent),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Go
                        ),
                        keyboardActions = KeyboardActions(
                            onGo = { onSubmit() },
                            onSearch = { onSubmit() },
                            onDone = { onSubmit() }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown &&
                                    (event.key == Key.Enter || event.key == Key.NumPadEnter)
                                ) {
                                    onSubmit()
                                    true
                                } else {
                                    false
                                }
                            }
                            .testTag("omnibox_input"),
                        decorationBox = { inner ->
                            if (omniboxText.isEmpty()) {
                                Text(
                                    "Search or type URL",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = chrome.omniboxText.copy(alpha = 0.5f)
                                )
                            }
                            inner()
                        }
                    )
                    if (omniboxText.isNotEmpty()) {
                        IconButton(
                            onClick = onLuckySearch,
                            enabled = !isResolvingLucky,
                            modifier = Modifier.testTag("omnibox_lucky_button")
                        ) {
                            if (isResolvingLucky) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = WarnAmber
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = "Lucky: open first search result",
                                    tint = WarnAmber,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onSubmit,
                            modifier = Modifier.testTag("omnibox_go_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Go",
                                tint = chrome.accent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(onClick = { onOmniboxTextChange("") }) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Clear URL",
                                tint = chrome.omniboxText.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    val displayLabel = if (activeTab.url == UrlSafetyHelper.NEW_TAB_URL) {
                        if (activeTab.isIncognito) "Incognito · Search" else "Search or type URL"
                    } else {
                        UrlSafetyHelper.extractDisplayHost(activeTab.url)
                    }
                    Text(
                        text = displayLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (activeTab.url == UrlSafetyHelper.NEW_TAB_URL) {
                            chrome.omniboxText.copy(alpha = 0.62f)
                        } else {
                            chrome.omniboxText
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("omnibox_display")
                    )

                    val blockedTotal = activeTab.adsBlocked + activeTab.trackersBlocked
                    if (blockedTotal > 0 && activeTab.url != UrlSafetyHelper.NEW_TAB_URL && !isUltraCompact) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SafeGreen.copy(alpha = 0.16f))
                                .clickable { onOpenSiteInfo() }
                                .padding(horizontal = if (isCompactWidth) 4.dp else 6.dp, vertical = 3.dp)
                                .testTag("omnibox_shield_count")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "$blockedTotal ads and trackers blocked",
                                tint = SafeGreen,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "$blockedTotal",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                color = SafeGreen,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        if (omniboxFocused) {
            IconButton(onClick = onCancelOmnibox) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Cancel editing",
                    tint = chrome.tabText
                )
            }
        } else {
            Spacer(modifier = Modifier.width(if (isCompactWidth) 3.dp else 5.dp))
            // Broom icon + live memory readout pill right next to the address bar
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = chrome.omniboxBg.copy(alpha = 0.82f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 38.dp)
                    .border(1.dp, chrome.accent.copy(alpha = if (isCleaningMemory) 0.7f else 0.28f), RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !isCleaningMemory, onClick = onQuickClean)
                    .testTag("toolbar_broom_clean_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (isCompactWidth) 5.dp else 7.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (isCleaningMemory) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 2.dp,
                            color = chrome.accent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = "Close all tabs, clean cache, history and memory",
                            tint = chrome.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    val memInt = memoryUsageMb.toInt()
                    Text(
                        text = when {
                            isCleaningMemory -> "…"
                            isCompactWidth && memoryUsageMb > 0f -> "${memInt}M"
                            memoryUsageMb > 0f -> "$memInt MB"
                            else -> "Clean"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = chrome.omniboxText,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.testTag("toolbar_memory_badge")
                    )
                }
            }

            Spacer(modifier = Modifier.width(2.dp))
            // Animated Sir Tim Lee security companion right next to the broom
            SirTimLeeToolbarButton(
                state = sirTimLeeState,
                videoCount = shortVideosWatched,
                onClick = onTapSirTimLee
            )

            if (!useTabBar) {
                // Classic Tab Switcher square counter badge with exact center alignment
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onOpenTabs() }
                        .testTag("toolbar_tabs_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .border(
                                width = 2.dp,
                                color = chrome.tabText.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(7.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val badgeLabel = if (tabCount > 99) ":D" else "$tabCount"
                        val badgeFontSize = if (badgeLabel.length >= 2) 10.sp else 11.sp
                        Text(
                            text = badgeLabel,
                            style = TextStyle(
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = badgeFontSize,
                                lineHeight = badgeFontSize,
                                color = chrome.tabText,
                                textAlign = TextAlign.Center,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Overflow Chrome menu
            Box {
                IconButton(
                    onClick = { onSetMenuExpanded(true) },
                    modifier = Modifier.testTag("toolbar_menu_button")
                ) {
                    Icon(
                        Icons.Rounded.MoreVert,
                        contentDescription = "More options",
                        tint = chrome.tabText
                    )
                }
                ChromeOverflowMenu(
                    expanded = menuExpanded,
                    activeTab = activeTab,
                    isBookmarked = isBookmarked,
                    nightModeEnabled = nightModeEnabled,
                    onDismiss = { onSetMenuExpanded(false) },
                    onNewTab = { viewModel.createNewTab(isIncognito = false) },
                    onNewIncognito = { viewModel.createNewTab(isIncognito = true) },
                    onToggleBookmark = { viewModel.toggleBookmarkCurrentPage() },
                    onBookmarks = { viewModel.setOverlay(BrowserOverlay.Bookmarks) },
                    onHistory = { viewModel.setOverlay(BrowserOverlay.History) },
                    onDownloads = { viewModel.setOverlay(BrowserOverlay.Downloads) },
                    onFindInPage = { viewModel.openFindInPage() },
                    onShare = { onShareUrl(activeTab.url) },
                    onToggleDesktop = { viewModel.toggleDesktopMode() },
                    onToggleNightMode = { viewModel.setNightMode(!nightModeEnabled) },
                    onThemes = { viewModel.setOverlay(BrowserOverlay.Themes) },
                    onWidgetManager = { viewModel.setOverlay(BrowserOverlay.WidgetManager) },
                    onLayoutCustomizer = { viewModel.setOverlay(BrowserOverlay.LayoutCustomizer) },
                    onSettings = { viewModel.setOverlay(BrowserOverlay.Settings) }
                )
            }
        }
    }
    }
}

@Composable
private fun CurioTabBarStrip(
    tabs: List<BrowserTab>,
    activeTabId: String,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: () -> Unit,
    onOpenGrid: () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(chrome.frame.copy(alpha = 0.55f))
            .heightIn(min = 44.dp)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(tabs, key = { it.id }) { tab ->
                val selected = tab.id == activeTabId
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) chrome.toolbar else chrome.omniboxBg.copy(alpha = 0.55f),
                    modifier = Modifier
                        .height(34.dp)
                        .widthIn(min = 96.dp, max = 168.dp)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) chrome.accent.copy(alpha = 0.55f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectTab(tab.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!tab.isIncognito && tab.url == UrlSafetyHelper.NEW_TAB_URL) {
                            Image(
                                painter = painterResource(id = R.drawable.curio_launcher_icon),
                                contentDescription = "Curio",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (tab.isIncognito) Icons.Rounded.VisibilityOff else Icons.Rounded.Public,
                                contentDescription = null,
                                tint = if (selected) chrome.accent else chrome.tabText.copy(alpha = 0.55f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = tab.title.ifBlank { "New tab" },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) chrome.tabText else chrome.tabText.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onCloseTab(tab.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close tab",
                                tint = chrome.tabText.copy(alpha = 0.55f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick + New Tab button right on the Tab Bar
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(chrome.accent.copy(alpha = 0.16f))
                .clickable(onClick = onNewTab)
                .testTag("tab_bar_new_tab_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = "New tab",
                tint = chrome.accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        // Compact tab count pill to open full grid if desired
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenGrid)
                .testTag("tab_bar_grid_button"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .border(1.5.dp, chrome.tabText.copy(alpha = 0.72f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                val badgeLabel = if (tabs.size > 99) "99+" else "${tabs.size}"
                Text(
                    text = badgeLabel,
                    style = TextStyle(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (badgeLabel.length >= 2) 9.5.sp else 11.sp,
                        lineHeight = if (badgeLabel.length >= 2) 9.5.sp else 11.sp,
                        color = chrome.tabText,
                        textAlign = TextAlign.Center,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun CompactNavActionRow(
    activeTab: BrowserTab,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onBookmark: () -> Unit,
    onReloadOrStop: () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            enabled = activeTab.canGoBack || activeTab.url != UrlSafetyHelper.NEW_TAB_URL
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = if (activeTab.canGoBack || activeTab.url != UrlSafetyHelper.NEW_TAB_URL) chrome.tabText else chrome.tabText.copy(alpha = 0.3f)
            )
        }
        IconButton(onClick = onForward, enabled = activeTab.canGoForward) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Forward",
                tint = if (activeTab.canGoForward) chrome.tabText else chrome.tabText.copy(alpha = 0.3f)
            )
        }
        IconButton(onClick = onHome) {
            Icon(Icons.Rounded.Home, contentDescription = "Home", tint = chrome.tabText.copy(alpha = 0.85f))
        }
        IconButton(onClick = onBookmark) {
            Icon(
                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = "Bookmark",
                tint = if (isBookmarked) chrome.accent else chrome.tabText.copy(alpha = 0.85f)
            )
        }
        IconButton(onClick = onReloadOrStop) {
            Icon(
                imageVector = if (activeTab.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                contentDescription = if (activeTab.isLoading) "Stop" else "Reload",
                tint = chrome.tabText.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun OmniboxSuggestionsPanel(
    query: String,
    currentTabUrl: String,
    bookmarks: List<BookmarkEntity>,
    history: List<HistoryEntity>,
    searchEngineName: String,
    isResolvingLucky: Boolean,
    onSelectSuggestion: (String) -> Unit,
    onLuckySearch: (String) -> Unit,
    onCopyCurrent: () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    val matchingBookmarks = remember(query, bookmarks) {
        bookmarks.filter {
            query.isBlank() || it.title.contains(query, true) || it.url.contains(query, true)
        }.take(5)
    }
    val matchingHistory = remember(query, history) {
        history.filter {
            query.isNotBlank() && (it.title.contains(query, true) || it.url.contains(query, true))
        }.take(5)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(chrome.frame)
    ) {
        if (query.isBlank() && currentTabUrl != UrlSafetyHelper.NEW_TAB_URL) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCopyCurrent() }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Copy current page URL", style = MaterialTheme.typography.titleSmall, color = chrome.ntpText)
                        Text(
                            currentTabUrl,
                            style = MaterialTheme.typography.bodySmall,
                            color = chrome.ntpText.copy(alpha = 0.58f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                HorizontalDivider(color = chrome.ntpText.copy(alpha = 0.08f))
            }
        }

        if (query.isNotBlank()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSuggestion(query) }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = chrome.accent)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = "Search $searchEngineName for \"$query\"",
                        style = MaterialTheme.typography.titleSmall,
                        color = chrome.ntpText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HorizontalDivider(color = chrome.ntpText.copy(alpha = 0.08f))
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarnAmber.copy(alpha = 0.08f))
                        .clickable(enabled = !isResolvingLucky) { onLuckySearch(query) }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .testTag("omnibox_lucky_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(WarnAmber.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isResolvingLucky) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = WarnAmber
                            )
                        } else {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = "Lucky search",
                                tint = WarnAmber,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isResolvingLucky) {
                                "Finding top result…"
                            } else {
                                "Lucky · Open top result for \"$query\""
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = chrome.ntpText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Opens the #1 link directly without loading the search page",
                            style = MaterialTheme.typography.bodySmall,
                            color = chrome.ntpText.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarnAmber.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "#1",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarnAmber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                HorizontalDivider(color = chrome.ntpText.copy(alpha = 0.08f))
            }
        }

        items(matchingBookmarks, key = { "bm_${it.id}" }) { bm ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSuggestion(bm.url) }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = chrome.accent, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(bm.title, style = MaterialTheme.typography.titleSmall, color = chrome.ntpText, maxLines = 1)
                    Text(UrlSafetyHelper.extractDisplayHost(bm.url), style = MaterialTheme.typography.bodySmall, color = chrome.ntpText.copy(alpha = 0.6f))
                }
            }
        }

        items(matchingHistory, key = { "hist_${it.id}" }) { h ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSuggestion(h.url) }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = chrome.ntpText.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(h.title, style = MaterialTheme.typography.titleSmall, color = chrome.ntpText, maxLines = 1)
                    Text(UrlSafetyHelper.extractDisplayHost(h.url), style = MaterialTheme.typography.bodySmall, color = chrome.ntpText.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun FindInPageBar(
    query: String,
    activeIndex: Int,
    total: Int,
    onQueryChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = chrome.tabText),
            cursorBrush = SolidColor(chrome.accent),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(chrome.omniboxBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            decorationBox = { inner ->
                if (query.isEmpty()) Text("Find in page", color = chrome.tabText.copy(alpha = 0.5f))
                inner()
            }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("$activeIndex/$total", style = MaterialTheme.typography.labelMedium, color = chrome.tabText.copy(alpha = 0.7f))
        IconButton(onClick = onPrev) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Previous match", tint = chrome.tabText)
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Next match", tint = chrome.tabText)
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Rounded.Close, contentDescription = "Close find", tint = chrome.tabText)
        }
    }
}

@Composable
private fun SecurityWarningInterstitial(
    warning: SecurityWarning,
    onBackToSafety: () -> Unit,
    onProceed: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DangerContainerDark)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(DangerRed.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GppBad,
                    contentDescription = "Security warning",
                    tint = DangerRed,
                    modifier = Modifier.size(38.dp)
                )
            }
            Text(
                text = warning.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = warning.message,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFFCA5A5),
                textAlign = TextAlign.Center
            )
            Text(
                text = warning.url,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onBackToSafety,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DangerContainerDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to safety")
            }
            if (!warning.isSafeBrowsingThreat) {
                val isLoadError = warning.title == "Couldn't load this page"
                OutlinedButton(
                    onClick = onProceed,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isLoadError) "Try again" else "Continue anyway (unsafe)",
                        color = if (isLoadError) Color.White else Color(0xFFFCA5A5)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChromeOverflowMenu(
    expanded: Boolean,
    activeTab: BrowserTab,
    isBookmarked: Boolean,
    nightModeEnabled: Boolean,
    onDismiss: () -> Unit,
    onNewTab: () -> Unit,
    onNewIncognito: () -> Unit,
    onToggleBookmark: () -> Unit,
    onBookmarks: () -> Unit,
    onHistory: () -> Unit,
    onDownloads: () -> Unit,
    onFindInPage: () -> Unit,
    onShare: () -> Unit,
    onToggleDesktop: () -> Unit,
    onToggleNightMode: () -> Unit,
    onThemes: () -> Unit,
    onWidgetManager: () -> Unit,
    onLayoutCustomizer: () -> Unit,
    onSettings: () -> Unit
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(
            text = { Text("New tab") },
            leadingIcon = { Icon(Icons.Rounded.Add, null) },
            onClick = { onDismiss(); onNewTab() }
        )
        DropdownMenuItem(
            text = { Text("New Incognito tab") },
            leadingIcon = { Icon(Icons.Rounded.VisibilityOff, null) },
            onClick = { onDismiss(); onNewIncognito() }
        )
        HorizontalDivider()
        if (activeTab.url != UrlSafetyHelper.NEW_TAB_URL) {
            DropdownMenuItem(
                text = { Text(if (isBookmarked) "Remove bookmark" else "Add bookmark") },
                leadingIcon = { Icon(if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, null) },
                onClick = { onDismiss(); onToggleBookmark() }
            )
        }
        DropdownMenuItem(
            text = { Text("Bookmarks") },
            leadingIcon = { Icon(Icons.Rounded.Bookmark, null) },
            onClick = { onDismiss(); onBookmarks() }
        )
        DropdownMenuItem(
            text = { Text("History") },
            leadingIcon = { Icon(Icons.Rounded.History, null) },
            onClick = { onDismiss(); onHistory() }
        )
        DropdownMenuItem(
            text = { Text("Downloads") },
            leadingIcon = { Icon(Icons.Rounded.Download, null) },
            onClick = { onDismiss(); onDownloads() }
        )
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Layout & Tabs") },
            leadingIcon = { Icon(Icons.Rounded.Tune, null) },
            onClick = { onDismiss(); onLayoutCustomizer() }
        )
        DropdownMenuItem(
            text = { Text(if (nightModeEnabled) "Night mode: ON" else "Enable night mode") },
            leadingIcon = { Icon(Icons.Rounded.DarkMode, null) },
            onClick = { onDismiss(); onToggleNightMode() }
        )
        DropdownMenuItem(
            text = { Text("Chrome Themes") },
            leadingIcon = { Icon(Icons.Rounded.Palette, null) },
            onClick = { onDismiss(); onThemes() }
        )
        DropdownMenuItem(
            text = { Text("Bookmark Widget") },
            leadingIcon = { Icon(Icons.Rounded.Widgets, null) },
            onClick = { onDismiss(); onWidgetManager() }
        )
        if (activeTab.url != UrlSafetyHelper.NEW_TAB_URL) {
            DropdownMenuItem(
                text = { Text("Find in page") },
                leadingIcon = { Icon(Icons.Rounded.FindInPage, null) },
                onClick = { onDismiss(); onFindInPage() }
            )
            DropdownMenuItem(
                text = { Text(if (activeTab.isDesktopMode) "Mobile site" else "Desktop site") },
                leadingIcon = { Icon(Icons.Rounded.DesktopWindows, null) },
                onClick = { onDismiss(); onToggleDesktop() }
            )
            DropdownMenuItem(
                text = { Text("Share") },
                leadingIcon = { Icon(Icons.Rounded.Share, null) },
                onClick = { onDismiss(); onShare() }
            )
        }
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text("Settings") },
            leadingIcon = { Icon(Icons.Rounded.Settings, null) },
            onClick = { onDismiss(); onSettings() }
        )
    }
}

private fun shareLink(context: Context, url: String, title: String) {
    if (url == UrlSafetyHelper.NEW_TAB_URL) return
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, url)
    }
    context.startActivity(Intent.createChooser(intent, "Share link"))
}

private fun copyLink(context: Context, url: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Curio URL", url))
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
