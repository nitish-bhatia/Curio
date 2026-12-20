package com.example

import android.app.Application
import android.util.Log
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.browser.AdBlockerEngine
import com.example.data.local.NetWaveDatabase
import com.example.data.preferences.SettingsRepository
import com.example.data.repository.BrowserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NetWaveApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: NetWaveDatabase
        private set
    lateinit var browserRepository: BrowserRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var adBlockerEngine: AdBlockerEngine
        private set

    override fun onCreate() {
        super.onCreate()
        database = NetWaveDatabase.getInstance(this)
        browserRepository = BrowserRepository(this, database)
        settingsRepository = SettingsRepository(this)
        adBlockerEngine = AdBlockerEngine()

        // Ensure default bookmarks & Chrome themes exist immediately on first install
        applicationScope.launch {
            browserRepository.ensureSeeded()
        }

        // Keep ad-block custom rules synced with engine
        applicationScope.launch {
            browserRepository.adBlockRules.collect { rules ->
                adBlockerEngine.updateCustomRules(rules)
            }
        }
    }

    private val safeBrowsingInitialized = java.util.concurrent.atomic.AtomicBoolean(false)

    fun ensureSafeBrowsingInitialized() {
        if (!safeBrowsingInitialized.compareAndSet(false, true)) return
        if (WebViewFeature.isFeatureSupported(WebViewFeature.START_SAFE_BROWSING)) {
            runCatching {
                WebViewCompat.startSafeBrowsing(this) { success ->
                    Log.d("NetWave", "Chromium Safe Browsing ready: $success")
                }
            }
        }
    }
}
