package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BookmarkEntity::class,
        HistoryEntity::class,
        TabEntity::class,
        DownloadEntity::class,
        ChromeThemeEntity::class,
        AdBlockRuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NetWaveDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun historyDao(): HistoryDao
    abstract fun tabDao(): TabDao
    abstract fun downloadDao(): DownloadDao
    abstract fun chromeThemeDao(): ChromeThemeDao
    abstract fun adBlockRuleDao(): AdBlockRuleDao

    companion object {
        @Volatile
        private var INSTANCE: NetWaveDatabase? = null

        fun getInstance(context: Context): NetWaveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NetWaveDatabase::class.java,
                    "netwave_browser.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback(private val appContext: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(appContext)
                seedInitialData(database)
            }
        }
    }
}

suspend fun seedInitialData(database: NetWaveDatabase) {
    if (database.bookmarkDao().count() == 0) {
        val defaults = listOf(
            BookmarkEntity(
                title = "Wikipedia",
                url = "https://www.wikipedia.org",
                folder = "Knowledge",
                accentHex = 0xFF334155,
                showInWidget = true
            ),
            BookmarkEntity(
                title = "GitHub",
                url = "https://github.com",
                folder = "Developer",
                accentHex = 0xFF1E293B,
                showInWidget = true
            ),
            BookmarkEntity(
                title = "MDN Web Docs",
                url = "https://developer.mozilla.org",
                folder = "Developer",
                accentHex = 0xFF0284C7,
                showInWidget = true
            ),
            BookmarkEntity(
                title = "Chromium",
                url = "https://www.chromium.org",
                folder = "Developer",
                accentHex = 0xFF2563EB,
                showInWidget = true
            ),
            BookmarkEntity(
                title = "DuckDuckGo",
                url = "https://duckduckgo.com",
                folder = "Search",
                accentHex = 0xFFEA580C,
                showInWidget = false
            ),
            BookmarkEntity(
                title = "Archive.org",
                url = "https://archive.org",
                folder = "Knowledge",
                accentHex = 0xFF0F766E,
                showInWidget = false
            )
        )
        defaults.forEach { database.bookmarkDao().insert(it) }
    }

    database.chromeThemeDao().upsertAll(DefaultChromeThemes.all)
}

object DefaultChromeThemes {
    const val OCEAN_WAVE_ID = "builtin_ocean_wave"
    const val NIGHT_AURORA_ID = "builtin_night_aurora"
    const val WARM_DUNE_ID = "builtin_warm_dune"
    const val EMERALD_CANOPY_ID = "builtin_emerald_canopy"
    const val COBALT_CLASSIC_ID = "builtin_cobalt_classic"
    const val SERENITY_ID = "builtin_serenity"
    const val SLATE_ID = "builtin_slate"
    const val SUMMER_ID = "builtin_summer"
    const val FALL_ID = "builtin_fall"
    const val WINTER_ID = "builtin_winter"
    const val SPRING_ID = "builtin_spring"
    const val ROMANCE_ID = "builtin_romance"
    const val SKY_ID = "builtin_sky"

    val all: List<ChromeThemeEntity> = listOf(
        ChromeThemeEntity(
            id = OCEAN_WAVE_ID,
            name = "Ocean Wave",
            author = "NetWave",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF0B1220,
            toolbarColor = 0xFF111C2F,
            tabTextColor = 0xFFE2E8F0,
            ntpBackgroundColor = 0xFF0B1220,
            ntpTextColor = 0xFFF1F5F9,
            accentColor = 0xFF22D3EE,
            omniboxBgColor = 0xFF1B2B44,
            omniboxTextColor = 0xFFF8FAFC,
            wallpaperResName = "img_ntp_ocean_wave_1797650985731"
        ),
        ChromeThemeEntity(
            id = NIGHT_AURORA_ID,
            name = "Night Aurora",
            author = "NetWave",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF090B12,
            toolbarColor = 0xFF121625,
            tabTextColor = 0xFFE2E8F0,
            ntpBackgroundColor = 0xFF090B12,
            ntpTextColor = 0xFFECFEFF,
            accentColor = 0xFF2DD4BF,
            omniboxBgColor = 0xFF1E243B,
            omniboxTextColor = 0xFFF8FAFC,
            wallpaperResName = "img_ntp_night_aurora_1797650987969"
        ),
        ChromeThemeEntity(
            id = WARM_DUNE_ID,
            name = "Warm Dune",
            author = "NetWave",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFFF5EFE6,
            toolbarColor = 0xFFFAF7F2,
            tabTextColor = 0xFF2D241E,
            ntpBackgroundColor = 0xFFFAF7F2,
            ntpTextColor = 0xFF2D241E,
            accentColor = 0xFFC86D44,
            omniboxBgColor = 0xFFEDE4D8,
            omniboxTextColor = 0xFF2D241E,
            wallpaperResName = "img_ntp_warm_dune_1797650987390"
        ),
        ChromeThemeEntity(
            id = EMERALD_CANOPY_ID,
            name = "Emerald Canopy",
            author = "NetWave",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF0B1F15,
            toolbarColor = 0xFF122C1F,
            tabTextColor = 0xFFE2F5EA,
            ntpBackgroundColor = 0xFF0B1F15,
            ntpTextColor = 0xFFECFDF5,
            accentColor = 0xFF34D399,
            omniboxBgColor = 0xFF1B3D2C,
            omniboxTextColor = 0xFFF0FDF4,
            wallpaperResName = "img_ntp_emerald_canopy_1797651000501"
        ),
        ChromeThemeEntity(
            id = COBALT_CLASSIC_ID,
            name = "Cobalt Light",
            author = "Chromium Style",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFFE2E8F0,
            toolbarColor = 0xFFF8FAFC,
            tabTextColor = 0xFF0F172A,
            ntpBackgroundColor = 0xFFFFFFFF,
            ntpTextColor = 0xFF0F172A,
            accentColor = 0xFF2563EB,
            omniboxBgColor = 0xFFEFF3F8,
            omniboxTextColor = 0xFF0F172A,
            wallpaperResName = null
        ),
        ChromeThemeEntity(
            id = SERENITY_ID,
            name = "Serenity",
            author = "Curio Style",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFFB8DBE9,
            toolbarColor = 0xFFE4F3F9,
            tabTextColor = 0xFF143142,
            ntpBackgroundColor = 0xFFF1F8FC,
            ntpTextColor = 0xFF143142,
            accentColor = 0xFF1A7398,
            omniboxBgColor = 0xFFCDE5F0,
            omniboxTextColor = 0xFF143142,
            wallpaperResName = null
        ),
        ChromeThemeEntity(
            id = SLATE_ID,
            name = "Slate",
            author = "Curio Style",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF232B36,
            toolbarColor = 0xFF313C4B,
            tabTextColor = 0xFFE6EDF5,
            ntpBackgroundColor = 0xFF222933,
            ntpTextColor = 0xFFE6EDF5,
            accentColor = 0xFF7AA2F7,
            omniboxBgColor = 0xFF1E252F,
            omniboxTextColor = 0xFFE6EDF5,
            wallpaperResName = null
        ),
        ChromeThemeEntity(
            id = SUMMER_ID,
            name = "Summer",
            author = "Curio Seasons",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFFD0ECF2,
            toolbarColor = 0xFFECF8FB,
            tabTextColor = 0xFF0E3440,
            ntpBackgroundColor = 0xFFF2FAFC,
            ntpTextColor = 0xFF0E3440,
            accentColor = 0xFF0284C7,
            omniboxBgColor = 0xFFD8F0F6,
            omniboxTextColor = 0xFF0E3440,
            wallpaperResName = "img_ntp_summer_1797785016957"
        ),
        ChromeThemeEntity(
            id = FALL_ID,
            name = "Fall",
            author = "Curio Seasons",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF21140E,
            toolbarColor = 0xFF2E1C13,
            tabTextColor = 0xFFFBE9D7,
            ntpBackgroundColor = 0xFF21140E,
            ntpTextColor = 0xFFFFF3E4,
            accentColor = 0xFFF59E0B,
            omniboxBgColor = 0xFF3E261B,
            omniboxTextColor = 0xFFFFF3E4,
            wallpaperResName = "img_ntp_fall_1797785016742"
        ),
        ChromeThemeEntity(
            id = WINTER_ID,
            name = "Winter",
            author = "Curio Seasons",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF141E2E,
            toolbarColor = 0xFF1E2C42,
            tabTextColor = 0xFFE6F1FC,
            ntpBackgroundColor = 0xFF141E2E,
            ntpTextColor = 0xFFF0F7FF,
            accentColor = 0xFF7DD3FC,
            omniboxBgColor = 0xFF283A56,
            omniboxTextColor = 0xFFF0F7FF,
            wallpaperResName = "img_ntp_winter_1797785017546"
        ),
        ChromeThemeEntity(
            id = SPRING_ID,
            name = "Spring",
            author = "Curio Seasons",
            isBuiltIn = true,
            isDark = false,
            frameColor = 0xFFEAF6EE,
            toolbarColor = 0xFFFFF6F8,
            tabTextColor = 0xFF233529,
            ntpBackgroundColor = 0xFFF8FCF9,
            ntpTextColor = 0xFF233529,
            accentColor = 0xFFDB2777,
            omniboxBgColor = 0xFFFCE7F0,
            omniboxTextColor = 0xFF3B1F2E,
            wallpaperResName = "img_ntp_spring_1797785017299"
        ),
        ChromeThemeEntity(
            id = ROMANCE_ID,
            name = "Romance",
            author = "Curio Moods",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF6B0F1A,
            toolbarColor = 0xFFB91C1C,
            tabTextColor = 0xFFFFF1F2,
            ntpBackgroundColor = 0xFF4C0A14,
            ntpTextColor = 0xFFFFF1F2,
            accentColor = 0xFFFDA4AF,
            omniboxBgColor = 0xFF881337,
            omniboxTextColor = 0xFFFFF1F2,
            wallpaperResName = "img_ntp_romance_1798205933768"
        ),
        ChromeThemeEntity(
            id = SKY_ID,
            name = "Sky",
            author = "Curio Moods",
            isBuiltIn = true,
            isDark = true,
            frameColor = 0xFF155E9E,
            toolbarColor = 0xFF1D74C8,
            tabTextColor = 0xFFFFFFFF,
            ntpBackgroundColor = 0xFF0E4F8F,
            ntpTextColor = 0xFFFFFFFF,
            accentColor = 0xFF7DD3FC,
            omniboxBgColor = 0xFF0F4C8A,
            omniboxTextColor = 0xFFFFFFFF,
            wallpaperResName = "img_ntp_sky_1798205948085"
        )
    )
}
