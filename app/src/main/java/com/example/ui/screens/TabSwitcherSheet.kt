package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.UrlSafetyHelper
import com.example.ui.theme.IncognitoAccent
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen
import com.example.ui.viewmodel.BrowserTab

@Composable
fun TabSwitcherSheet(
    tabs: List<BrowserTab>,
    activeTabId: String,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onCloseAll: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val chrome = NetWaveThemeTokens.chrome
    val activeTab = tabs.firstOrNull { it.id == activeTabId }
    var showIncognito by remember { mutableStateOf(activeTab?.isIncognito ?: false) }

    val normalTabs = tabs.filterNot { it.isIncognito }
    val incognitoTabs = tabs.filter { it.isIncognito }
    val shownTabs = if (showIncognito) incognitoTabs else normalTabs

    Scaffold(
        containerColor = if (showIncognito) Color(0xFF101218) else chrome.frame,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .horizontalScroll(rememberScrollState())
                        .clip(RoundedCornerShape(22.dp))
                        .background(chrome.toolbar)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabGroupChip(
                        label = "${normalTabs.size} Tabs",
                        icon = Icons.Rounded.Public,
                        selected = !showIncognito,
                        accent = chrome.accent,
                        onClick = { showIncognito = false }
                    )
                    TabGroupChip(
                        label = "Incognito (${incognitoTabs.size})",
                        icon = Icons.Rounded.VisibilityOff,
                        selected = showIncognito,
                        accent = IncognitoAccent,
                        onClick = { showIncognito = true }
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onCloseAll(showIncognito) },
                        modifier = Modifier.testTag("close_all_tabs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Close all tabs",
                            tint = chrome.tabText.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_tab_switcher_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close tab switcher",
                            tint = chrome.tabText
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNewTab(showIncognito) },
                containerColor = if (showIncognito) IncognitoAccent else chrome.accent,
                contentColor = Color(0xFF090D16),
                icon = {
                    Icon(
                        imageVector = if (showIncognito) Icons.Rounded.VisibilityOff else Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = { Text(if (showIncognito) "New Incognito" else "New tab") },
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("new_tab_fab")
            )
        }
    ) { innerPadding ->
        if (shownTabs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (showIncognito) Icons.Rounded.VisibilityOff else Icons.Rounded.Public,
                        contentDescription = null,
                        tint = chrome.tabText.copy(alpha = 0.35f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (showIncognito) "No Incognito tabs open" else "No tabs open",
                        style = MaterialTheme.typography.titleMedium,
                        color = chrome.tabText.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap the button below to start browsing privately.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = chrome.tabText.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 92.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(shownTabs, key = { it.id }) { tab ->
                    TabPreviewCard(
                        tab = tab,
                        isActive = tab.id == activeTabId,
                        accent = if (tab.isIncognito) IncognitoAccent else chrome.accent,
                        surfaceColor = if (tab.isIncognito) Color(0xFF1D1F28) else chrome.toolbar,
                        textColor = if (tab.isIncognito) Color(0xFFE2E8F0) else chrome.tabText,
                        onSelect = { onSelectTab(tab.id) },
                        onClose = { onCloseTab(tab.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TabGroupChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TabPreviewCard(
    tab: BrowserTab,
    isActive: Boolean,
    accent: Color,
    surfaceColor: Color,
    textColor: Color,
    onSelect: () -> Unit,
    onClose: () -> Unit
) {
    val host = UrlSafetyHelper.extractDisplayHost(tab.url)
    val isNewTab = tab.url == UrlSafetyHelper.NEW_TAB_URL
    val blocked = tab.adsBlocked + tab.trackersBlocked

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) accent else textColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onSelect),
        color = surfaceColor,
        tonalElevation = if (isActive) 4.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Card top header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(textColor.copy(alpha = 0.05f))
                    .padding(start = 12.dp, end = 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when {
                        tab.isIncognito -> Icons.Rounded.VisibilityOff
                        isNewTab -> Icons.Rounded.Public
                        UrlSafetyHelper.isSecureUrl(tab.url) -> Icons.Rounded.Lock
                        else -> Icons.Rounded.Public
                    },
                    contentDescription = null,
                    tint = if (!isNewTab && UrlSafetyHelper.isSecureUrl(tab.url) && !tab.isIncognito) SafeGreen else accent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tab.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close ${tab.title}",
                        tint = textColor.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Styled visual tab snapshot preview
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accent.copy(alpha = if (isNewTab) 0.18f else 0.10f),
                                surfaceColor
                            )
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = if (isNewTab) 0.14f else 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isNewTab) {
                            Image(
                                painter = painterResource(id = R.drawable.curio_launcher_icon),
                                contentDescription = "Curio",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(32.dp)
                            )
                        } else {
                            Text(
                                text = UrlSafetyHelper.getInitialLetter(tab.title, tab.url),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isNewTab) "New tab" else host,
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (blocked > 0) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SafeGreen.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = SafeGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$blocked blocked",
                            style = MaterialTheme.typography.labelSmall,
                            color = SafeGreen
                        )
                    }
                }
            }
        }
    }
}
