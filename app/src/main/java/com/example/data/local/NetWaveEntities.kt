package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val folder: String = "General",
    val accentHex: Long = 0xFF0EA5E9,
    val showInWidget: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tabs")
data class TabEntity(
    @PrimaryKey val id: String,
    val title: String,
    val url: String,
    val isIncognito: Boolean = false,
    val isActive: Boolean = false,
    val sortOrder: Int = 0,
    val blockedCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systemDownloadId: Long = -1L,
    val fileName: String,
    val url: String,
    val mimeType: String = "application/octet-stream",
    val totalBytes: Long = 0L,
    val status: String = "Queued",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chrome_themes")
data class ChromeThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val author: String = "NetWave",
    val isBuiltIn: Boolean = false,
    val isDark: Boolean = false,
    val frameColor: Long,
    val toolbarColor: Long,
    val tabTextColor: Long,
    val ntpBackgroundColor: Long,
    val ntpTextColor: Long,
    val accentColor: Long,
    val omniboxBgColor: Long,
    val omniboxTextColor: Long,
    val wallpaperResName: String? = null,
    val rawManifestJson: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "adblock_rules")
data class AdBlockRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val isAllowList: Boolean = false,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
