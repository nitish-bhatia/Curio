package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.browser.UrlSafetyHelper
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen
import com.example.ui.viewmodel.BrowserTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteInfoSheet(
    tab: BrowserTab,
    isShieldPausedForHost: Boolean,
    safeBrowsingEnabled: Boolean,
    onToggleShieldForSite: (String) -> Unit,
    onToggleDesktopMode: () -> Unit,
    onCopyUrl: (String) -> Unit,
    onShareUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    val host = UrlSafetyHelper.extractDisplayHost(tab.url).ifBlank { "netwave://newtab" }
    val isSecure = UrlSafetyHelper.isSecureUrl(tab.url)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = chrome.toolbar,
        contentColor = chrome.tabText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSecure) SafeGreen.copy(alpha = 0.16f) else DangerRed.copy(alpha = 0.16f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (isSecure) Icons.Rounded.Lock else Icons.Rounded.GppBad,
                        contentDescription = null,
                        tint = if (isSecure) SafeGreen else DangerRed,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = host,
                        style = MaterialTheme.typography.titleLarge,
                        color = chrome.tabText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isSecure) "Connection is secure (HTTPS / TLS)" else "Connection is not secure (HTTP)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSecure) SafeGreen else DangerRed
                    )
                }
            }

            // Wave Shield card for current site
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = chrome.omniboxBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (!isShieldPausedForHost) chrome.accent else chrome.tabText.copy(alpha = 0.45f),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Wave Shield",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = chrome.omniboxText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (!isShieldPausedForHost) "Ad & tracker blocking active" else "Paused for $host",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = chrome.omniboxText.copy(alpha = 0.68f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (tab.url != UrlSafetyHelper.NEW_TAB_URL) {
                            Switch(
                                checked = !isShieldPausedForHost,
                                onCheckedChange = { onToggleShieldForSite(host) }
                            )
                        }
                    }

                    HorizontalDivider(color = chrome.omniboxText.copy(alpha = 0.1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${tab.adsBlocked} ads",
                            style = MaterialTheme.typography.labelMedium,
                            color = SafeGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${tab.trackersBlocked} trackers",
                            style = MaterialTheme.typography.labelMedium,
                            color = chrome.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (safeBrowsingEnabled) "Safe ON" else "Safe OFF",
                            style = MaterialTheme.typography.labelMedium,
                            color = chrome.omniboxText.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (tab.blockedHosts.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(chrome.frame.copy(alpha = 0.55f))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Blocked domains on this page",
                                style = MaterialTheme.typography.labelMedium,
                                color = chrome.omniboxText.copy(alpha = 0.65f)
                            )
                            tab.blockedHosts.take(5).forEach { blocked ->
                                Text(
                                    text = "• $blocked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = chrome.omniboxText.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SiteActionButton(
                    icon = Icons.Rounded.ContentCopy,
                    label = "Copy link",
                    bg = chrome.omniboxBg,
                    tint = chrome.omniboxText,
                    onClick = {
                        onCopyUrl(tab.url)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                SiteActionButton(
                    icon = Icons.Rounded.Share,
                    label = "Share",
                    bg = chrome.omniboxBg,
                    tint = chrome.omniboxText,
                    onClick = {
                        onShareUrl(tab.url)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                SiteActionButton(
                    icon = Icons.Rounded.DesktopWindows,
                    label = if (tab.isDesktopMode) "Mobile" else "Desktop",
                    bg = if (tab.isDesktopMode) chrome.accent.copy(alpha = 0.25f) else chrome.omniboxBg,
                    tint = if (tab.isDesktopMode) chrome.accent else chrome.omniboxText,
                    onClick = {
                        onToggleDesktopMode()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SiteActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    bg: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
