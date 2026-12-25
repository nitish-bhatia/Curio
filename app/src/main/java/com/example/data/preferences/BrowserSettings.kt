package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.DefaultChromeThemes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.netWaveDataStore: DataStore<Preferences> by preferencesDataStore(name = "netwave_settings")

enum class DarkModeOption(val label: String) {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AddressBarPosition(val label: String) {
    TOP("Top"),
    BOTTOM("Bottom")
}

enum class TabStyle(val label: String) {
    TAB_BAR("Tab Bar"),
    TAB_SWITCHER("Tab Switcher")
}

enum class SearchEngine(val displayName: String, val queryTemplate: String, val homeUrl: String) {
    GOOGLE("Google", "https://www.google.com/search?q=%s", "https://www.google.com"),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s", "https://duckduckgo.com"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=%s", "https://search.brave.com"),
    BING("Bing", "https://www.bing.com/search?q=%s", "https://www.bing.com"),
    ECOSIA("Ecosia", "https://www.ecosia.org/search?q=%s", "https://www.ecosia.org")
}

data class BrowserSettings(
    val hasCompletedOnboarding: Boolean = false,
    val addressBarPosition: AddressBarPosition = AddressBarPosition.BOTTOM,
    val tabStyle: TabStyle = TabStyle.TAB_BAR,
    val darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
    val nightModeEnabled: Boolean = false,
    val nightDimLevel: Float = 0.14f,
    val adBlockEnabled: Boolean = true,
    val blockTrackers: Boolean = true,
    val blockPopups: Boolean = true,
    val safeBrowsingEnabled: Boolean = true,
    val httpsFirst: Boolean = true,
    val blockThirdPartyCookies: Boolean = true,
    val doNotTrack: Boolean = true,
    val javaScriptEnabled: Boolean = true,
    val desktopModeDefault: Boolean = false,
    val searchEngine: SearchEngine = SearchEngine.GOOGLE,
    val activeThemeId: String = DefaultChromeThemes.OCEAN_WAVE_ID,
    val textZoomPercent: Int = 100,
    val totalAdsBlocked: Long = 0L,
    val totalTrackersBlocked: Long = 0L,
    val showPrivacyStatsOnNtp: Boolean = true,
    val widgetMaxSites: Int = 6,
    val hasShownTimLaunchGreeting: Boolean = false,
    val timAlertExceptions: Set<String> = emptySet()
) {
    fun isTimAlertExempt(urlOrHost: String): Boolean {
        if (timAlertExceptions.isEmpty()) return false
        val host = SettingsRepository.normalizeExceptionHost(urlOrHost)
        if (host.isBlank()) return false
        return timAlertExceptions.any { ex -> host == ex || host.endsWith(".$ex") }
    }
}

class SettingsRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("has_completed_onboarding")
        val ADDRESS_BAR_POS = stringPreferencesKey("address_bar_position")
        val TAB_STYLE = stringPreferencesKey("tab_style")
        val DARK_MODE = stringPreferencesKey("dark_mode_option")
        val NIGHT_MODE = booleanPreferencesKey("night_mode_enabled")
        val NIGHT_DIM = floatPreferencesKey("night_dim_level")
        val AD_BLOCK = booleanPreferencesKey("ad_block_enabled")
        val BLOCK_TRACKERS = booleanPreferencesKey("block_trackers")
        val BLOCK_POPUPS = booleanPreferencesKey("block_popups")
        val SAFE_BROWSING = booleanPreferencesKey("safe_browsing_enabled")
        val HTTPS_FIRST = booleanPreferencesKey("https_first")
        val BLOCK_THIRD_PARTY_COOKIES = booleanPreferencesKey("block_third_party_cookies")
        val DO_NOT_TRACK = booleanPreferencesKey("do_not_track")
        val JAVASCRIPT = booleanPreferencesKey("javascript_enabled")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode_default")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val TEXT_ZOOM = intPreferencesKey("text_zoom_percent")
        val TOTAL_ADS_BLOCKED = longPreferencesKey("total_ads_blocked")
        val TOTAL_TRACKERS_BLOCKED = longPreferencesKey("total_trackers_blocked")
        val SHOW_NTP_STATS = booleanPreferencesKey("show_ntp_stats")
        val WIDGET_MAX_SITES = intPreferencesKey("widget_max_sites")
        val TIM_GREETING_SHOWN = booleanPreferencesKey("has_shown_tim_launch_greeting")
        val TIM_ALERT_EXCEPTIONS = stringSetPreferencesKey("tim_alert_exceptions")
    }

    val settingsFlow: Flow<BrowserSettings> = context.netWaveDataStore.data.map { prefs ->
        BrowserSettings(
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            addressBarPosition = prefs[Keys.ADDRESS_BAR_POS]?.let {
                runCatching { AddressBarPosition.valueOf(it) }.getOrNull()
            } ?: AddressBarPosition.BOTTOM,
            tabStyle = prefs[Keys.TAB_STYLE]?.let {
                runCatching { TabStyle.valueOf(it) }.getOrNull()
            } ?: TabStyle.TAB_BAR,
            darkModeOption = prefs[Keys.DARK_MODE]?.let {
                runCatching { DarkModeOption.valueOf(it) }.getOrNull()
            } ?: DarkModeOption.SYSTEM,
            nightModeEnabled = prefs[Keys.NIGHT_MODE] ?: false,
            nightDimLevel = (prefs[Keys.NIGHT_DIM] ?: 0.14f).coerceIn(0f, 0.45f),
            adBlockEnabled = prefs[Keys.AD_BLOCK] ?: true,
            blockTrackers = prefs[Keys.BLOCK_TRACKERS] ?: true,
            blockPopups = prefs[Keys.BLOCK_POPUPS] ?: true,
            safeBrowsingEnabled = prefs[Keys.SAFE_BROWSING] ?: true,
            httpsFirst = prefs[Keys.HTTPS_FIRST] ?: true,
            blockThirdPartyCookies = prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] ?: true,
            doNotTrack = prefs[Keys.DO_NOT_TRACK] ?: true,
            javaScriptEnabled = prefs[Keys.JAVASCRIPT] ?: true,
            desktopModeDefault = prefs[Keys.DESKTOP_MODE] ?: false,
            searchEngine = prefs[Keys.SEARCH_ENGINE]?.let {
                runCatching { SearchEngine.valueOf(it) }.getOrNull()
            } ?: SearchEngine.GOOGLE,
            activeThemeId = prefs[Keys.ACTIVE_THEME_ID] ?: DefaultChromeThemes.OCEAN_WAVE_ID,
            textZoomPercent = (prefs[Keys.TEXT_ZOOM] ?: 100).coerceIn(75, 160),
            totalAdsBlocked = prefs[Keys.TOTAL_ADS_BLOCKED] ?: 0L,
            totalTrackersBlocked = prefs[Keys.TOTAL_TRACKERS_BLOCKED] ?: 0L,
            showPrivacyStatsOnNtp = prefs[Keys.SHOW_NTP_STATS] ?: true,
            widgetMaxSites = normalizeWidgetMaxSites(prefs[Keys.WIDGET_MAX_SITES] ?: 6),
            hasShownTimLaunchGreeting = prefs[Keys.TIM_GREETING_SHOWN] ?: false,
            timAlertExceptions = (prefs[Keys.TIM_ALERT_EXCEPTIONS] ?: emptySet())
                .mapNotNull { normalizeExceptionHost(it).takeIf { h -> h.isNotBlank() } }
                .toSet()
        )
    }

    private fun normalizeWidgetMaxSites(raw: Int): Int = when {
        raw >= 18 -> 18
        raw >= 12 -> 12
        else -> 6
    }

    suspend fun saveLayoutAndCompleteOnboarding(
        addressBarPosition: AddressBarPosition,
        tabStyle: TabStyle
    ) {
        context.netWaveDataStore.edit { prefs ->
            prefs[Keys.ADDRESS_BAR_POS] = addressBarPosition.name
            prefs[Keys.TAB_STYLE] = tabStyle.name
            prefs[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setAddressBarPosition(position: AddressBarPosition) {
        context.netWaveDataStore.edit { it[Keys.ADDRESS_BAR_POS] = position.name }
    }

    suspend fun setTabStyle(style: TabStyle) {
        context.netWaveDataStore.edit { it[Keys.TAB_STYLE] = style.name }
    }

    suspend fun setDarkModeOption(option: DarkModeOption) {
        context.netWaveDataStore.edit { it[Keys.DARK_MODE] = option.name }
    }

    suspend fun setNightModeEnabled(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.NIGHT_MODE] = enabled }
    }

    suspend fun setNightDimLevel(level: Float) {
        context.netWaveDataStore.edit { it[Keys.NIGHT_DIM] = level.coerceIn(0f, 0.45f) }
    }

    suspend fun setAdBlockEnabled(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.AD_BLOCK] = enabled }
    }

    suspend fun setBlockTrackers(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.BLOCK_TRACKERS] = enabled }
    }

    suspend fun setBlockPopups(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.BLOCK_POPUPS] = enabled }
    }

    suspend fun setSafeBrowsingEnabled(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.SAFE_BROWSING] = enabled }
    }

    suspend fun setHttpsFirst(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.HTTPS_FIRST] = enabled }
    }

    suspend fun setBlockThirdPartyCookies(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.BLOCK_THIRD_PARTY_COOKIES] = enabled }
    }

    suspend fun setDoNotTrack(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.DO_NOT_TRACK] = enabled }
    }

    suspend fun setJavaScriptEnabled(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.JAVASCRIPT] = enabled }
    }

    suspend fun setDesktopModeDefault(enabled: Boolean) {
        context.netWaveDataStore.edit { it[Keys.DESKTOP_MODE] = enabled }
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.netWaveDataStore.edit { it[Keys.SEARCH_ENGINE] = engine.name }
    }

    suspend fun setActiveThemeId(id: String) {
        context.netWaveDataStore.edit { it[Keys.ACTIVE_THEME_ID] = id }
    }

    suspend fun setTextZoomPercent(zoom: Int) {
        context.netWaveDataStore.edit { it[Keys.TEXT_ZOOM] = zoom.coerceIn(75, 160) }
    }

    suspend fun setShowPrivacyStatsOnNtp(show: Boolean) {
        context.netWaveDataStore.edit { it[Keys.SHOW_NTP_STATS] = show }
    }

    suspend fun setWidgetMaxSites(count: Int) {
        context.netWaveDataStore.edit { it[Keys.WIDGET_MAX_SITES] = normalizeWidgetMaxSites(count) }
    }

    suspend fun markTimLaunchGreetingShown() {
        context.netWaveDataStore.edit { it[Keys.TIM_GREETING_SHOWN] = true }
    }

    suspend fun addTimAlertException(urlOrHost: String): String? {
        val normalized = normalizeExceptionHost(urlOrHost)
        if (normalized.isBlank()) return null
        context.netWaveDataStore.edit { prefs ->
            val updated = (prefs[Keys.TIM_ALERT_EXCEPTIONS] ?: emptySet()).toMutableSet()
            updated.add(normalized)
            prefs[Keys.TIM_ALERT_EXCEPTIONS] = updated
        }
        return normalized
    }

    suspend fun removeTimAlertException(host: String) {
        val normalized = normalizeExceptionHost(host)
        context.netWaveDataStore.edit { prefs ->
            val updated = (prefs[Keys.TIM_ALERT_EXCEPTIONS] ?: emptySet())
                .filterNot { normalizeExceptionHost(it) == normalized }
                .toSet()
            prefs[Keys.TIM_ALERT_EXCEPTIONS] = updated
        }
    }

    suspend fun incrementBlocked(adsDelta: Long, trackersDelta: Long) {
        if (adsDelta == 0L && trackersDelta == 0L) return
        context.netWaveDataStore.edit { prefs ->
            prefs[Keys.TOTAL_ADS_BLOCKED] = (prefs[Keys.TOTAL_ADS_BLOCKED] ?: 0L) + adsDelta
            prefs[Keys.TOTAL_TRACKERS_BLOCKED] = (prefs[Keys.TOTAL_TRACKERS_BLOCKED] ?: 0L) + trackersDelta
        }
    }

    suspend fun resetStats() {
        context.netWaveDataStore.edit { prefs ->
            prefs[Keys.TOTAL_ADS_BLOCKED] = 0L
            prefs[Keys.TOTAL_TRACKERS_BLOCKED] = 0L
        }
    }

    companion object {
        fun normalizeExceptionHost(raw: String): String {
            val trimmed = raw.trim().lowercase()
            if (trimmed.isBlank() || trimmed.startsWith("curio://") || trimmed.startsWith("netwave://")) return ""
            val withoutScheme = trimmed
                .removePrefix("https://")
                .removePrefix("http://")
            val hostOnly = withoutScheme
                .substringBefore('/')
                .substringBefore('?')
                .substringBefore('#')
                .substringBefore(':')
                .trim('.')
                .removePrefix("www.")
            return hostOnly.takeIf { it.contains('.') || it == "localhost" } ?: hostOnly
        }
    }
}
