package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Https
import androidx.compose.material.icons.rounded.Javascript
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AdBlockRuleEntity
import com.example.data.preferences.BrowserSettings
import com.example.data.preferences.DarkModeOption
import com.example.data.preferences.SearchEngine
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen

@Composable
fun SettingsScreen(
    settings: BrowserSettings,
    activeThemeName: String,
    widgetBookmarkCount: Int,
    adBlockRules: List<AdBlockRuleEntity>,
    onSetDarkMode: (DarkModeOption) -> Unit,
    onSetNightMode: (Boolean) -> Unit,
    onSetNightDim: (Float) -> Unit,
    onSetAdBlock: (Boolean) -> Unit,
    onSetBlockTrackers: (Boolean) -> Unit,
    onSetBlockPopups: (Boolean) -> Unit,
    onSetSafeBrowsing: (Boolean) -> Unit,
    onSetHttpsFirst: (Boolean) -> Unit,
    onSetBlockThirdPartyCookies: (Boolean) -> Unit,
    onSetDoNotTrack: (Boolean) -> Unit,
    onSetJavaScript: (Boolean) -> Unit,
    onSetDesktopDefault: (Boolean) -> Unit,
    onSetSearchEngine: (SearchEngine) -> Unit,
    onSetTextZoom: (Int) -> Unit,
    onSetShowNtpStats: (Boolean) -> Unit,
    onAddRule: (String, Boolean) -> Unit,
    onToggleRule: (Long, Boolean) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onAddTimException: (String) -> Unit,
    onRemoveTimException: (String) -> Unit,
    onClearBrowsingData: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenWidgetManager: () -> Unit,
    onOpenLayoutCustomizer: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val chrome = NetWaveThemeTokens.chrome

    var showDarkDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showTimExceptionsDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = chrome.frame,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(chrome.toolbar)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = chrome.tabText)
                }
                Text("Settings", style = MaterialTheme.typography.titleLarge, color = chrome.tabText)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Appearance & Night Mode section
                item {
                    SettingsSectionCard(title = "Appearance & Night Mode") {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.DarkMode,
                            title = "Enable night mode",
                            subtitle = "Force dark web pages and reduce screen glare",
                            checked = settings.nightModeEnabled,
                            onCheckedChange = onSetNightMode,
                            testTag = "settings_night_mode_switch"
                        )
                        if (settings.nightModeEnabled) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "Warm dimming filter: ${(settings.nightDimLevel * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = chrome.tabText.copy(alpha = 0.72f)
                                )
                                Slider(
                                    value = settings.nightDimLevel,
                                    onValueChange = onSetNightDim,
                                    valueRange = 0f..0.42f
                                )
                            }
                        }
                        SettingsDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.BrightnessMedium,
                            title = "App theme mode",
                            subtitle = settings.darkModeOption.label,
                            onClick = { showDarkDialog = true }
                        )
                        SettingsDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.Palette,
                            title = "Chrome Themes",
                            subtitle = "Active: $activeThemeName · Import manifest.json",
                            onClick = onOpenThemes,
                            testTag = "settings_themes_row"
                        )
                        SettingsDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.Tune,
                            title = "Layout & Tabs",
                            subtitle = "${settings.addressBarPosition.label} address bar · ${settings.tabStyle.label}",
                            onClick = onOpenLayoutCustomizer,
                            testTag = "settings_layout_row"
                        )
                        SettingsDivider()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = chrome.accent, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "Web text zoom: ${settings.textZoomPercent}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = chrome.tabText
                                )
                            }
                            Slider(
                                value = settings.textZoomPercent.toFloat(),
                                onValueChange = { onSetTextZoom(it.toInt()) },
                                valueRange = 75f..160f,
                                steps = 16
                            )
                        }
                    }
                }

                // Wave Shield Ad-Blocking section
                item {
                    SettingsSectionCard(title = "Wave Shield (Ad Blocker)") {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Shield,
                            title = "Block ads",
                            subtitle = "${settings.totalAdsBlocked} ads blocked overall",
                            checked = settings.adBlockEnabled,
                            onCheckedChange = onSetAdBlock,
                            testTag = "settings_adblock_switch"
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Security,
                            title = "Block cross-site trackers",
                            subtitle = "${settings.totalTrackersBlocked} trackers stopped",
                            checked = settings.blockTrackers,
                            onCheckedChange = onSetBlockTrackers
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Shield,
                            title = "Block intrusive pop-ups",
                            subtitle = "Prevent scripts from opening unwanted windows",
                            checked = settings.blockPopups,
                            onCheckedChange = onSetBlockPopups
                        )
                        SettingsDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.Add,
                            title = "Custom filter rules",
                            subtitle = "${adBlockRules.size} user block/allow rules configured",
                            onClick = { showRulesDialog = true }
                        )
                    }
                }

                // Privacy & Security (Google Chrome Standards)
                item {
                    SettingsSectionCard(title = "Privacy & Security") {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Security,
                            title = "Safe Browsing protection",
                            subtitle = "Warns against phishing, malware, and deceptive sites",
                            checked = settings.safeBrowsingEnabled,
                            onCheckedChange = onSetSafeBrowsing,
                            accentOverride = if (settings.safeBrowsingEnabled) SafeGreen else null
                        )
                        SettingsDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.NotificationsOff,
                            title = "Tim alert exceptions",
                            subtitle = if (settings.timAlertExceptions.isEmpty()) {
                                "No websites muted"
                            } else {
                                "${settings.timAlertExceptions.size} website(s) excluded from Tim alerts"
                            },
                            onClick = { showTimExceptionsDialog = true },
                            testTag = "settings_tim_exceptions_row"
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Https,
                            title = "Always use secure connections",
                            subtitle = "Upgrade HTTP links to HTTPS automatically",
                            checked = settings.httpsFirst,
                            onCheckedChange = onSetHttpsFirst
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Shield,
                            title = "Block third-party cookies",
                            subtitle = "Stop advertisers from tracking across sites",
                            checked = settings.blockThirdPartyCookies,
                            onCheckedChange = onSetBlockThirdPartyCookies
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Security,
                            title = "Send Do Not Track",
                            subtitle = "Include DNT: 1 header with requests",
                            checked = settings.doNotTrack,
                            onCheckedChange = onSetDoNotTrack
                        )
                        SettingsDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = "Clear browsing data",
                            subtitle = "History, cookies, cache, and Shield stats",
                            onClick = { showClearDialog = true }
                        )
                    }
                }

                // General & Home Screen Widget
                item {
                    SettingsSectionCard(title = "Basics & Widgets") {
                        SettingsNavRow(
                            icon = Icons.Rounded.Search,
                            title = "Search engine",
                            subtitle = settings.searchEngine.displayName,
                            onClick = { showSearchDialog = true }
                        )
                        SettingsDivider()
                        SettingsNavRow(
                            icon = Icons.Rounded.Widgets,
                            title = "Widget bookmarks",
                            subtitle = "$widgetBookmarkCount of ${settings.widgetMaxSites} selected for home widget",
                            onClick = onOpenWidgetManager,
                            testTag = "settings_widget_row"
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Javascript,
                            title = "JavaScript",
                            subtitle = "Allow websites to run interactive scripts",
                            checked = settings.javaScriptEnabled,
                            onCheckedChange = onSetJavaScript
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.DesktopWindows,
                            title = "Desktop site by default",
                            subtitle = "Request desktop versions on new tabs",
                            checked = settings.desktopModeDefault,
                            onCheckedChange = onSetDesktopDefault
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Shield,
                            title = "Show privacy stats on New Tab",
                            subtitle = "Display live blocked ad & tracker counts",
                            checked = settings.showPrivacyStatsOnNtp,
                            onCheckedChange = onSetShowNtpStats
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Curio 1.0",
                            style = MaterialTheme.typography.titleSmall,
                            color = chrome.tabText.copy(alpha = 0.7f)
                        )
                        Text(
                            "Chromium-backed engine · Safe Browsing · Ad Shield",
                            style = MaterialTheme.typography.bodySmall,
                            color = chrome.tabText.copy(alpha = 0.48f)
                        )
                    }
                }
            }
        }
    }

    if (showDarkDialog) {
        AlertDialog(
            onDismissRequest = { showDarkDialog = false },
            title = { Text("App theme mode") },
            text = {
                Column {
                    DarkModeOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSetDarkMode(option)
                                    showDarkDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.darkModeOption == option,
                                onClick = {
                                    onSetDarkMode(option)
                                    showDarkDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(option.label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDarkDialog = false }) { Text("Close") }
            }
        )
    }

    if (showSearchDialog) {
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            title = { Text("Default search engine") },
            text = {
                Column {
                    SearchEngine.entries.forEach { engine ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSetSearchEngine(engine)
                                    showSearchDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.searchEngine == engine,
                                onClick = {
                                    onSetSearchEngine(engine)
                                    showSearchDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(engine.displayName)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSearchDialog = false }) { Text("Close") }
            }
        )
    }

    if (showClearDialog) {
        ClearBrowsingDataDialog(
            onDismiss = { showClearDialog = false },
            onConfirm = { h, c, ca, s ->
                onClearBrowsingData(h, c, ca, s)
                showClearDialog = false
            }
        )
    }

    if (showRulesDialog) {
        CustomAdBlockRulesDialog(
            rules = adBlockRules,
            onAddRule = onAddRule,
            onToggleRule = onToggleRule,
            onDeleteRule = onDeleteRule,
            onDismiss = { showRulesDialog = false }
        )
    }

    if (showTimExceptionsDialog) {
        TimAlertExceptionsDialog(
            exceptions = settings.timAlertExceptions.sorted(),
            onAddException = onAddTimException,
            onRemoveException = onRemoveTimException,
            onDismiss = { showTimExceptionsDialog = false }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = chrome.accent,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = chrome.toolbar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentOverride: Color? = null,
    testTag: String? = null
) {
    val chrome = NetWaveThemeTokens.chrome
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentOverride ?: chrome.accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = chrome.tabText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = chrome.tabText.copy(alpha = 0.65f))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val chrome = NetWaveThemeTokens.chrome
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = chrome.accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = chrome.tabText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = chrome.tabText.copy(alpha = 0.65f))
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = chrome.tabText.copy(alpha = 0.45f))
    }
}

@Composable
private fun SettingsDivider() {
    val chrome = NetWaveThemeTokens.chrome
    HorizontalDivider(
        modifier = Modifier.padding(start = 52.dp, end = 16.dp),
        color = chrome.tabText.copy(alpha = 0.08f)
    )
}

@Composable
private fun CustomAdBlockRulesDialog(
    rules: List<AdBlockRuleEntity>,
    onAddRule: (String, Boolean) -> Unit,
    onToggleRule: (Long, Boolean) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var domainInput by remember { mutableStateOf("") }
    var isAllow by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom filter rules") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = domainInput,
                    onValueChange = { domainInput = it },
                    label = { Text("Domain (e.g. ads.example.com)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(onClick = { isAllow = false }) {
                        Text(if (!isAllow) "● Block" else "Block", maxLines = 1, softWrap = false)
                    }
                    TextButton(onClick = { isAllow = true }) {
                        Text(if (isAllow) "● Allow" else "Allow", maxLines = 1, softWrap = false)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        enabled = domainInput.trim().length > 2,
                        onClick = {
                            onAddRule(domainInput, isAllow)
                            domainInput = ""
                        }
                    ) {
                        Text("Add", maxLines = 1, softWrap = false)
                    }
                }
                if (rules.isEmpty()) {
                    Text("No custom rules yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        rules.take(8).forEach { rule ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${if (rule.isAllowList) "ALLOW" else "BLOCK"} · ${rule.pattern}",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(checked = rule.enabled, onCheckedChange = { onToggleRule(rule.id, it) })
                                IconButton(onClick = { onDeleteRule(rule.id) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Delete rule", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
private fun TimAlertExceptionsDialog(
    exceptions: List<String>,
    onAddException: (String) -> Unit,
    onRemoveException: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var hostInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tim alert exceptions") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Tim won't show popup alerts for these websites.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = hostInput,
                        onValueChange = { hostInput = it },
                        label = { Text("Website (e.g. youtube.com)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        enabled = hostInput.trim().length > 2,
                        onClick = {
                            onAddException(hostInput)
                            hostInput = ""
                        }
                    ) {
                        Text("Add", maxLines = 1, softWrap = false)
                    }
                }
                if (exceptions.isEmpty()) {
                    Text("No excepted sites yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        exceptions.forEach { host ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = host,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onRemoveException(host) }) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Remove $host from exceptions",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}
