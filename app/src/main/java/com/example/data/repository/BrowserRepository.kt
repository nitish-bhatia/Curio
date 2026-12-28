package com.example.data.repository

import android.content.Context
import com.example.data.local.AdBlockRuleEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.ChromeThemeEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.NetWaveDatabase
import com.example.data.local.TabEntity
import com.example.data.local.defaultQuickStartBookmarks
import com.example.data.local.seedInitialData
import com.example.data.preferences.SettingsRepository
import com.example.widget.NetWaveBookmarkWidgetProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BrowserRepository(
    private val context: Context,
    private val database: NetWaveDatabase
) {
    val bookmarks: Flow<List<BookmarkEntity>> = database.bookmarkDao().observeAll()
    val widgetBookmarks: Flow<List<BookmarkEntity>> = database.bookmarkDao().observeWidgetBookmarks()
    val history: Flow<List<HistoryEntity>> = database.historyDao().observeAll()
    val normalTabs: Flow<List<TabEntity>> = database.tabDao().observeNormalTabs()
    val downloads: Flow<List<DownloadEntity>> = database.downloadDao().observeAll()
    val chromeThemes: Flow<List<ChromeThemeEntity>> = database.chromeThemeDao().observeAll()
    val adBlockRules: Flow<List<AdBlockRuleEntity>> = database.adBlockRuleDao().observeAll()

    suspend fun ensureSeeded() {
        seedInitialData(database)
        val prefs = context.getSharedPreferences("curio_seed_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("quick_start_links_v1", false)) {
            val existingHosts = database.bookmarkDao().observeAll().first()
                .map { SettingsRepository.normalizeExceptionHost(it.url) }
                .toSet()
            var addedAny = false
            defaultQuickStartBookmarks.forEach { item ->
                val host = SettingsRepository.normalizeExceptionHost(item.url)
                if (host.isNotBlank() && host !in existingHosts) {
                    database.bookmarkDao().insert(item)
                    addedAny = true
                }
            }
            prefs.edit().putBoolean("quick_start_links_v1", true).apply()
            if (addedAny) {
                NetWaveBookmarkWidgetProvider.refreshAllWidgets(context)
            }
        }
    }

    suspend fun findBookmarkByUrl(url: String): BookmarkEntity? = database.bookmarkDao().findByUrl(url)

    suspend fun addOrUpdateBookmark(bookmark: BookmarkEntity) {
        database.bookmarkDao().insert(bookmark)
        NetWaveBookmarkWidgetProvider.refreshAllWidgets(context)
    }

    suspend fun updateBookmark(bookmark: BookmarkEntity) {
        database.bookmarkDao().update(bookmark)
        NetWaveBookmarkWidgetProvider.refreshAllWidgets(context)
    }

    suspend fun deleteBookmark(bookmark: BookmarkEntity) {
        database.bookmarkDao().delete(bookmark)
        NetWaveBookmarkWidgetProvider.refreshAllWidgets(context)
    }

    suspend fun deleteBookmarkByUrl(url: String) {
        database.bookmarkDao().deleteByUrl(url)
        NetWaveBookmarkWidgetProvider.refreshAllWidgets(context)
    }

    suspend fun setBookmarkInWidget(id: Long, showInWidget: Boolean) {
        database.bookmarkDao().setWidgetVisibility(id, showInWidget)
        NetWaveBookmarkWidgetProvider.refreshAllWidgets(context)
    }

    suspend fun recordHistory(title: String, url: String) {
        if (url.isBlank() || url.startsWith("netwave://")) return
        database.historyDao().insert(
            HistoryEntity(
                title = title.ifBlank { url },
                url = url,
                visitedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) = database.historyDao().deleteById(id)

    suspend fun clearHistory() = database.historyDao().clearAll()

    suspend fun loadSavedNormalTabs(): List<TabEntity> = database.tabDao().getNormalTabsOnce()

    suspend fun persistNormalTabs(tabs: List<TabEntity>) {
        database.tabDao().clearNormalTabs()
        if (tabs.isNotEmpty()) {
            database.tabDao().upsertAll(tabs)
        }
    }

    suspend fun addDownload(download: DownloadEntity): Long = database.downloadDao().insert(download)

    suspend fun updateDownloadStatus(id: Long, status: String, totalBytes: Long) =
        database.downloadDao().updateStatus(id, status, totalBytes)

    suspend fun deleteDownload(id: Long) = database.downloadDao().deleteById(id)

    suspend fun clearDownloads() = database.downloadDao().clearAll()

    suspend fun saveChromeTheme(theme: ChromeThemeEntity) = database.chromeThemeDao().upsert(theme)

    suspend fun deleteCustomChromeTheme(id: String) = database.chromeThemeDao().deleteCustom(id)

    suspend fun addAdBlockRule(pattern: String, isAllowList: Boolean) {
        val cleaned = pattern.trim().lowercase()
        if (cleaned.isNotEmpty()) {
            database.adBlockRuleDao().insert(
                AdBlockRuleEntity(pattern = cleaned, isAllowList = isAllowList, enabled = true)
            )
        }
    }

    suspend fun toggleAdBlockRule(id: Long, enabled: Boolean) =
        database.adBlockRuleDao().setEnabled(id, enabled)

    suspend fun deleteAdBlockRule(id: Long) = database.adBlockRuleDao().deleteById(id)
}
