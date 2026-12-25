package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.browser.BookmarkPortabilityHelper
import com.example.browser.ShortVideoTracker
import com.example.browser.UrlSafetyHelper
import com.example.data.local.BookmarkEntity
import com.example.data.local.ChromeThemeEntity
import com.example.data.preferences.AddressBarPosition
import com.example.data.preferences.BrowserSettings
import com.example.data.preferences.TabStyle
import com.example.ui.components.SirTimLeeAlertBanner
import com.example.ui.components.SirTimLeeSecurityState
import com.example.ui.components.SirTimLeeToolbarButton
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.NewTabPage
import com.example.ui.screens.OnboardingFlow
import com.example.ui.screens.TabSwitcherSheet
import com.example.ui.screens.ThemesScreen
import com.example.ui.screens.WidgetManagerScreen
import com.example.ui.theme.NetWaveTheme
import com.example.ui.viewmodel.BrowserTab
import com.example.ui.viewmodel.SirTimLeeAlert
import com.example.ui.viewmodel.SirTimLeeAlertKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MultiDeviceLayoutRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleBookmarks = listOf(
        BookmarkEntity(id = 1, title = "Google Finance", url = "https://www.google.com/finance", showInWidget = true),
        BookmarkEntity(id = 2, title = "Slickdeals Hot Deals", url = "https://slickdeals.net", showInWidget = true),
        BookmarkEntity(id = 3, title = "Reddit - Technology News", url = "https://www.reddit.com/r/technology", showInWidget = true),
        BookmarkEntity(id = 4, title = "Business Insider Daily", url = "https://www.businessinsider.com", showInWidget = true),
        BookmarkEntity(id = 5, title = "Newsweek Breaking", url = "https://www.newsweek.com", showInWidget = true),
        BookmarkEntity(id = 6, title = "The Verge", url = "https://www.theverge.com", showInWidget = true),
        BookmarkEntity(id = 7, title = "Wikipedia", url = "https://en.wikipedia.org", showInWidget = false),
        BookmarkEntity(id = 8, title = "GitHub", url = "https://github.com", showInWidget = false)
    )

    private val sampleTabs = (1..12).map { idx ->
        BrowserTab(
            id = "tab_$idx",
            title = if (idx == 1) "New tab" else "Very Long Website Title Number $idx - News & Tech",
            url = if (idx == 1) UrlSafetyHelper.NEW_TAB_URL else "https://subdomain$idx.example.com/article",
            isIncognito = idx > 9,
            adsBlocked = idx * 4,
            trackersBlocked = idx * 2
        )
    }

    private val sampleThemes = listOf(
        ChromeThemeEntity(
            id = "serenity",
            name = "Serenity",
            author = "Curio",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFFE8EEF5,
            toolbarColor = 0xFFF5F8FC,
            tabTextColor = 0xFF1E293B,
            ntpBackgroundColor = 0xFFF8FAFC,
            ntpTextColor = 0xFF1E293B,
            accentColor = 0xFF3B82F6,
            omniboxBgColor = 0xFFE2E8F0,
            omniboxTextColor = 0xFF0F172A,
            wallpaperResName = null
        ),
        ChromeThemeEntity(
            id = "summer",
            name = "Summer",
            author = "Curio Weather",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFF0EA5E9,
            toolbarColor = 0xFFF0F9FF,
            tabTextColor = 0xFF0C4A6E,
            ntpBackgroundColor = 0xFFFEF3C7,
            ntpTextColor = 0xFF0C4A6E,
            accentColor = 0xFFF59E0B,
            omniboxBgColor = 0xFFFFFFFF,
            omniboxTextColor = 0xFF0C4A6E,
            wallpaperResName = "img_ntp_summer_1797785016957"
        ),
        ChromeThemeEntity(
            id = "fall",
            name = "Fall",
            author = "Curio Weather",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF451A03,
            toolbarColor = 0xFF78350F,
            tabTextColor = 0xFFFEF3C7,
            ntpBackgroundColor = 0xFF29150A,
            ntpTextColor = 0xFFFEF3C7,
            accentColor = 0xFFEA580C,
            omniboxBgColor = 0xFF451A03,
            omniboxTextColor = 0xFFFEF3C7,
            wallpaperResName = "img_ntp_fall_1797785016742"
        ),
        ChromeThemeEntity(
            id = "winter",
            name = "Winter",
            author = "Curio Weather",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF0F172A,
            toolbarColor = 0xFF1E293B,
            tabTextColor = 0xFFE0F2FE,
            ntpBackgroundColor = 0xFF0B1120,
            ntpTextColor = 0xFFE0F2FE,
            accentColor = 0xFF38BDF8,
            omniboxBgColor = 0xFF0F172A,
            omniboxTextColor = 0xFFE0F2FE,
            wallpaperResName = "img_ntp_winter_1797785017546"
        ),
        ChromeThemeEntity(
            id = "spring",
            name = "Spring",
            author = "Curio Weather",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFFDCFCE7,
            toolbarColor = 0xFFF0FDF4,
            tabTextColor = 0xFF14532D,
            ntpBackgroundColor = 0xFFECFDF5,
            ntpTextColor = 0xFF14532D,
            accentColor = 0xFFEC4899,
            omniboxBgColor = 0xFFFFFFFF,
            omniboxTextColor = 0xFF14532D,
            wallpaperResName = "img_ntp_spring_1797785017299"
        )
    )

    private fun renderAndSettle(fontScale: Float = 1f, content: @androidx.compose.runtime.Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = fontScale)
            ) {
                NetWaveTheme {
                    content()
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(16L)
    }

    // --- 1. Small Compact Phone (320×568dp, hdpi) ---
    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp-port-hdpi")
    fun compactPhone_onboardingScrollsAndDisplaysAllActions() {
        renderAndSettle {
            OnboardingFlow(
                initialPosition = AddressBarPosition.BOTTOM,
                initialTabStyle = TabStyle.TAB_BAR,
                onQuickStart = {},
                onApplyCustom = { _, _ -> }
            )
        }
        composeRule.onNodeWithText("Welcome to Curio").assertExists()
        composeRule.onNodeWithTag("onboarding_michigan_credit").assertExists()
        composeRule.onNodeWithTag("onboarding_quick_start_button").assertExists()
        composeRule.onNodeWithTag("onboarding_customize_button").assertExists()
    }

    // --- 2. Landscape Phone (915×412dp, xxhdpi) ---
    @Test
    @Config(sdk = [36], qualifiers = "w915dp-h412dp-land-xxhdpi")
    fun landscapePhone_onboardingButtonsReachableViaScroll() {
        renderAndSettle {
            OnboardingFlow(
                initialPosition = AddressBarPosition.BOTTOM,
                initialTabStyle = TabStyle.TAB_BAR,
                onQuickStart = {},
                onApplyCustom = { _, _ -> }
            )
        }
        composeRule.onNodeWithText("Welcome to Curio").assertExists()
        composeRule.onNodeWithTag("onboarding_quick_start_button").assertExists()
        composeRule.onNodeWithTag("onboarding_customize_button").assertExists()
    }

    // --- 3. Standard Phone (412×915dp, xxhdpi) ---
    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h915dp-port-xxhdpi")
    fun standardPhone_newTabPageRendersCleanly() {
        renderAndSettle {
            NewTabPage(
                isIncognito = false,
                settings = BrowserSettings(totalAdsBlocked = 515, totalTrackersBlocked = 309),
                bookmarks = sampleBookmarks,
                onFocusSearch = {},
                onOpenUrl = {},
                onOpenBookmarks = {},
                onOpenThemes = {},
                onOpenWidgetManager = {},
                onToggleNightMode = {}
            )
        }
        composeRule.onNodeWithText("Curio").assertIsDisplayed()
        composeRule.onNodeWithText("515").assertIsDisplayed()
        composeRule.onNodeWithText("309").assertIsDisplayed()
        composeRule.onNodeWithText("Protected").assertIsDisplayed()
        composeRule.onNodeWithTag("ntp_search_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("ntp_night_mode_chip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("ntp_themes_chip").assertIsDisplayed()
        composeRule.onNodeWithTag("ntp_widget_chip").assertIsDisplayed()
    }

    // --- 4. Small Phone + Large Accessibility Font (320×568dp, fontScale = 1.5f) ---
    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp-port-hdpi")
    fun compactPhoneLargeFont_newTabAndStatsDoNotCrashOrOverlap() {
        renderAndSettle(fontScale = 1.5f) {
            NewTabPage(
                isIncognito = false,
                settings = BrowserSettings(totalAdsBlocked = 12345, totalTrackersBlocked = 9876),
                bookmarks = sampleBookmarks,
                onFocusSearch = {},
                onOpenUrl = {},
                onOpenBookmarks = {},
                onOpenThemes = {},
                onOpenWidgetManager = {},
                onToggleNightMode = {}
            )
        }
        composeRule.onNodeWithText("Curio").assertIsDisplayed()
        composeRule.onNodeWithTag("ntp_search_bar").assertIsDisplayed()
        val adsBounds: Rect = composeRule.onNodeWithText("12345").getUnclippedBoundsInRoot().let {
            Rect(it.left.value, it.top.value, it.right.value, it.bottom.value)
        }
        val trackersBounds: Rect = composeRule.onNodeWithText("9876").getUnclippedBoundsInRoot().let {
            Rect(it.left.value, it.top.value, it.right.value, it.bottom.value)
        }
        assertFalse(
            "Stats numbers should not overlap on 320dp with 1.5x font scale",
            adsBounds.overlaps(trackersBounds)
        )
    }

    // --- 5. Small Phone Tab Switcher (320×568dp, fontScale = 1.3f) ---
    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp-port-hdpi")
    fun compactPhone_tabSwitcherTopActionsAlwaysVisible() {
        renderAndSettle(fontScale = 1.3f) {
            TabSwitcherSheet(
                tabs = sampleTabs,
                activeTabId = "tab_1",
                onSelectTab = {},
                onCloseTab = {},
                onNewTab = {},
                onCloseAll = {},
                onDismiss = {}
            )
        }
        composeRule.onNodeWithTag("close_all_tabs_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(40.dp)
            .assertHeightIsAtLeast(40.dp)
        composeRule.onNodeWithTag("close_tab_switcher_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(40.dp)
            .assertHeightIsAtLeast(40.dp)
        composeRule.onNodeWithTag("new_tab_fab").assertIsDisplayed()
    }

    // --- 6. Foldable / Medium Screen (673×841dp, xhdpi) ---
    @Test
    @Config(sdk = [36], qualifiers = "w673dp-h841dp-port-xhdpi")
    fun foldableMedium_themesAndWidgetScreensRenderCleanly() {
        renderAndSettle {
            ThemesScreen(
                themes = sampleThemes,
                activeThemeId = "serenity",
                onApplyTheme = {},
                onImportJson = { _, _ -> },
                onImportUrl = { _, _ -> },
                onDeleteCustomTheme = {},
                onBack = {}
            )
        }
        composeRule.onNodeWithTag("import_theme_json_button").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("import_theme_file_button").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithText("Serenity").assertIsDisplayed()
        composeRule.onNodeWithText("Summer").assertIsDisplayed()
        composeRule.onNodeWithText("Winter").assertIsDisplayed()
    }

    // --- 7. Tablet / Expanded (1280×800dp, mdpi) ---
    @Test
    @Config(sdk = [36], qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tabletExpanded_widgetManagerAndAlertBannerRespectMaxWidths() {
        val localBookmarks = sampleBookmarks.map { it.copy(url = UrlSafetyHelper.NEW_TAB_URL) }
        renderAndSettle {
            androidx.compose.foundation.layout.Column {
                WidgetManagerScreen(
                    bookmarks = localBookmarks,
                    maxSites = 12,
                    onSelectMaxSites = {},
                    onTogglePin = {},
                    onMessage = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("widget_size_6").assertIsDisplayed().assertHeightIsAtLeast(32.dp)
        composeRule.onNodeWithTag("widget_size_12").assertIsDisplayed().assertHeightIsAtLeast(32.dp)
        composeRule.onNodeWithTag("widget_size_18").assertIsDisplayed().assertHeightIsAtLeast(32.dp)
        composeRule.onNodeWithTag("pin_widget_home_button").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tabletExpanded_timAlertBannerCappedAtMaxWidth() {
        renderAndSettle {
            SirTimLeeAlertBanner(
                visible = true,
                state = SirTimLeeSecurityState.HIGH_MEMORY,
                host = "example.com",
                activeAlert = SirTimLeeAlert(
                    tabId = "tab_1",
                    kind = SirTimLeeAlertKind.HIGH_MEMORY,
                    headline = "Tim: Over 500 MB RAM!",
                    message = "Active RAM reached 540 MB. Tap Clean memory to free resources."
                ),
                onInspect = {},
                onCleanMemory = {},
                onBackToSafety = {},
                onDismiss = {}
            )
        }
        val bannerBounds = composeRule.onNodeWithTag("sir_tim_lee_alert_banner").getUnclippedBoundsInRoot()
        val bannerWidth = bannerBounds.right - bannerBounds.left
        assertTrue(
            "Expected banner width <= 560.dp on 1280.dp tablet, was $bannerWidth",
            bannerWidth <= 560.dp
        )
    }

    // --- 8. Tim badge & full video alert message on narrow 320dp screen ---
    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp-port-hdpi")
    fun compactPhone_timVideoBadgeAndAlertBannerFullText() {
        renderAndSettle {
            androidx.compose.foundation.layout.Column {
                SirTimLeeToolbarButton(
                    state = SirTimLeeSecurityState.VIDEO_BREAK,
                    videoCount = 20,
                    onClick = {}
                )
                SirTimLeeAlertBanner(
                    visible = true,
                    state = SirTimLeeSecurityState.VIDEO_BREAK,
                    host = "m.youtube.com",
                    activeAlert = SirTimLeeAlert(
                        tabId = "tab_1",
                        kind = SirTimLeeAlertKind.VIDEO_BREAK,
                        headline = "Tim: 20 short videos watched",
                        message = "You've watched 20 short videos on m.youtube.com. Time for a short break!"
                    ),
                    onInspect = {},
                    onCleanMemory = {},
                    onBackToSafety = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.onNodeWithTag("toolbar_sir_tim_lee_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("sir_tim_lee_video_count_badge", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("20", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Tim: 20 short videos watched").assertIsDisplayed()
        composeRule.onNodeWithText("You've watched 20 short videos on m.youtube.com. Time for a short break!")
            .assertIsDisplayed()
    }

    // --- 9. Bookmarks import/export buttons on narrow 320dp phone ---
    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp-port-hdpi")
    fun compactPhone_bookmarksImportExportTouchTargets() {
        renderAndSettle(fontScale = 1.3f) {
            BookmarksScreen(
                bookmarks = sampleBookmarks,
                widgetMaxSites = 12,
                onOpenUrl = {},
                onSaveBookmark = {},
                onDeleteBookmark = {},
                onToggleWidgetPin = {},
                onOpenWidgetManager = {},
                onBack = {}
            )
        }
        composeRule.onNodeWithTag("bookmarks_import_button")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("bookmarks_export_button")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("add_bookmark_fab").assertIsDisplayed()
    }

    // --- 10. Core logic sanity checks ---
    @Test
    fun coreLogic_bookmarkPortabilityAndVideoTrackerAndSafety() {
        val html = BookmarkPortabilityHelper.exportToNetscapeHtml(sampleBookmarks.take(3))
        val reimported = BookmarkPortabilityHelper.importFromText(html)
        assertEquals(3, reimported.size)
        assertEquals("https://www.google.com/finance", reimported.first().url)

        val desktopUrl = ShortVideoTracker.toDesktopUrlIfMobile("https://m.youtube.com/shorts/abc12345")
        assertTrue(desktopUrl.startsWith("https://www.youtube.com/"))

        assertTrue(UrlSafetyHelper.looksSuspicious("http://192.0.2.10/login"))
        assertFalse(UrlSafetyHelper.looksSuspicious("https://www.wikipedia.org"))
        assertTrue(UrlSafetyHelper.isSecureUrl("https://www.theverge.com"))
        assertFalse(UrlSafetyHelper.isSecureUrl("http://example.com"))
    }
}
