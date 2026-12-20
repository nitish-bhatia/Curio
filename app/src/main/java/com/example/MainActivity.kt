package com.example

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.NetWaveBrowserRoot
import com.example.ui.theme.NetWaveTheme
import com.example.ui.viewmodel.BrowserViewModel
import com.example.widget.NetWaveBookmarkWidgetProvider

class MainActivity : ComponentActivity() {
    private val viewModel: BrowserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val themes by viewModel.chromeThemes.collectAsStateWithLifecycle()
            val tabs by viewModel.tabs.collectAsStateWithLifecycle()
            val activeTabId by viewModel.activeTabId.collectAsStateWithLifecycle()

            val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
            val activeChromeTheme = themes.firstOrNull { it.id == settings.activeThemeId } ?: themes.firstOrNull()

            // Protect Incognito screenshots/task switcher preview per Chrome standard
            LaunchedEffect(activeTab.isIncognito) {
                if (activeTab.isIncognito) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            NetWaveTheme(
                darkModeOption = settings.darkModeOption,
                nightModeEnabled = settings.nightModeEnabled,
                activeChromeTheme = activeChromeTheme,
                isIncognito = activeTab.isIncognito
            ) {
                NetWaveBrowserRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            NetWaveBookmarkWidgetProvider.ACTION_FOCUS_OMNIBOX -> {
                viewModel.setOmniboxFocused(true)
            }
            Intent.ACTION_VIEW -> {
                val widgetUrl = intent.getStringExtra(NetWaveBookmarkWidgetProvider.EXTRA_WIDGET_URL)
                val targetUrl = widgetUrl ?: intent.dataString
                if (!targetUrl.isNullOrBlank()) {
                    viewModel.openUrlFromWidget(targetUrl)
                }
            }
        }
    }
}
