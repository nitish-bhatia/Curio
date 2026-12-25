package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.browser.UrlSafetyHelper
import com.example.data.local.BookmarkEntity
import com.example.data.preferences.BrowserSettings
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlin.math.ceil

@Composable
fun NewTabPage(
    isIncognito: Boolean,
    settings: BrowserSettings,
    bookmarks: List<BookmarkEntity>,
    onFocusSearch: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenWidgetManager: () -> Unit,
    onToggleNightMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chrome = NetWaveThemeTokens.chrome
    val wallpaperRes = chrome.wallpaperResId

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(chrome.ntpBackground)
    ) {
        if (!isIncognito && wallpaperRes != null) {
            Image(
                painter = painterResource(id = wallpaperRes),
                contentDescription = "New tab theme wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Atmospheric scrim ensuring sharp foreground readability on every theme wallpaper
            val scrimTop = chrome.ntpBackground.copy(alpha = if (chrome.isDark) 0.56f else 0.42f)
            val scrimBottom = chrome.ntpBackground.copy(alpha = if (chrome.isDark) 0.88f else 0.84f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(scrimTop, scrimBottom)))
            )
        } else if (isIncognito) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                chrome.ntpBackground,
                                chrome.toolbar.copy(alpha = 0.9f),
                                chrome.ntpBackground
                            )
                        )
                    )
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                if (isIncognito) {
                    IncognitoHeader()
                } else {
                    BrandWordmarkHeader(
                        searchEngineName = settings.searchEngine.displayName,
                        isDark = chrome.isDark,
                        textColor = chrome.ntpText,
                        accent = chrome.accent
                    )
                }
            }

            if (!isIncognito && settings.showPrivacyStatsOnNtp) {
                item {
                    WaveShieldStatsStrip(
                        adsBlocked = settings.totalAdsBlocked,
                        trackersBlocked = settings.totalTrackersBlocked,
                        safeBrowsingOn = settings.safeBrowsingEnabled,
                        httpsFirst = settings.httpsFirst,
                        surfaceColor = chrome.toolbar.copy(alpha = if (chrome.isDark) 0.76f else 0.86f),
                        textColor = chrome.ntpText,
                        accent = chrome.accent
                    )
                }
            }

            item {
                // Big tactile Chrome-style NTP search bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("ntp_search_bar")
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.dp,
                            color = chrome.ntpText.copy(alpha = if (chrome.isDark) 0.14f else 0.10f),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .clickable(onClick = onFocusSearch),
                    color = chrome.omniboxBg.copy(alpha = if (chrome.isDark) 0.90f else 0.94f),
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isIncognito) Icons.Rounded.VisibilityOff else Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = chrome.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isIncognito) "Search privately..." else "Search ${settings.searchEngine.displayName} or type URL",
                            style = MaterialTheme.typography.bodyLarge,
                            color = chrome.omniboxText.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (settings.httpsFirst) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "HTTPS-First active",
                                tint = SafeGreen.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (isIncognito) {
                item {
                    IncognitoNoticeCard(
                        surfaceColor = chrome.toolbar.copy(alpha = 0.88f),
                        textColor = chrome.ntpText
                    )
                }
            } else {
                // Quick-access bookmark shortcuts grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick access",
                            style = MaterialTheme.typography.titleMedium,
                            color = chrome.ntpText
                        )
                        Text(
                            text = "Manage",
                            style = MaterialTheme.typography.labelLarge,
                            color = chrome.accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenBookmarks)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val displayItems = bookmarks.take(7)
                    val totalCells = displayItems.size + 1
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columnCount = when {
                            maxWidth < 300.dp -> 3
                            else -> 4
                        }
                        val rows = ceil(totalCells / columnCount.toFloat()).toInt().coerceAtLeast(1)
                        val gridHeight = (rows * 98).dp

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columnCount),
                            userScrollEnabled = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(gridHeight),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(displayItems, key = { it.id }) { bookmark ->
                                ShortcutTile(
                                    title = bookmark.title,
                                    initial = UrlSafetyHelper.getInitialLetter(bookmark.title, bookmark.url),
                                    accentColor = Color(bookmark.accentHex),
                                    isPinnedToWidget = bookmark.showInWidget,
                                    textColor = chrome.ntpText,
                                    cardColor = chrome.toolbar.copy(alpha = if (chrome.isDark) 0.72f else 0.82f),
                                    onClick = { onOpenUrl(bookmark.url) }
                                )
                            }
                            item {
                                AddShortcutTile(
                                    textColor = chrome.ntpText,
                                    cardColor = chrome.toolbar.copy(alpha = if (chrome.isDark) 0.52f else 0.70f),
                                    onClick = onOpenBookmarks
                                )
                            }
                        }
                    }
                }

                // Quick customization chips row: Night Mode, Chrome Themes, Bookmark Widget
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickPillAction(
                            icon = Icons.Rounded.DarkMode,
                            label = if (settings.nightModeEnabled) "Night on" else "Night mode",
                            active = settings.nightModeEnabled,
                            accent = chrome.accent,
                            surface = chrome.toolbar.copy(alpha = if (chrome.isDark) 0.80f else 0.90f),
                            textColor = chrome.ntpText,
                            onClick = onToggleNightMode,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ntp_night_mode_chip")
                        )
                        QuickPillAction(
                            icon = Icons.Rounded.Palette,
                            label = "Themes",
                            active = false,
                            accent = chrome.accent,
                            surface = chrome.toolbar.copy(alpha = if (chrome.isDark) 0.80f else 0.90f),
                            textColor = chrome.ntpText,
                            onClick = onOpenThemes,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ntp_themes_chip")
                        )
                        QuickPillAction(
                            icon = Icons.Rounded.Widgets,
                            label = "Widget",
                            active = false,
                            accent = chrome.accent,
                            surface = chrome.toolbar.copy(alpha = if (chrome.isDark) 0.80f else 0.90f),
                            textColor = chrome.ntpText,
                            onClick = onOpenWidgetManager,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ntp_widget_chip")
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun BrandWordmarkHeader(
    searchEngineName: String,
    isDark: Boolean,
    textColor: Color,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = if (isDark) 0.16f else 0.12f),
                            accent.copy(alpha = if (isDark) 0.06f else 0.04f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.curio_launcher_icon),
                contentDescription = "Curio",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(46.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Curio",
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            letterSpacing = (-0.8).sp,
            color = textColor
        )
        Text(
            text = "Private Chromium Engine · $searchEngineName",
            style = MaterialTheme.typography.bodySmall,
            color = textColor.copy(alpha = if (isDark) 0.68f else 0.72f)
        )
    }
}

@Composable
private fun IncognitoHeader() {
    val chrome = NetWaveThemeTokens.chrome
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(chrome.omniboxBg)
                .border(1.dp, chrome.accent.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = "Incognito mode",
                tint = chrome.accent,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "You've gone Incognito",
            style = MaterialTheme.typography.headlineMedium,
            color = chrome.ntpText
        )
    }
}

@Composable
private fun IncognitoNoticeCard(surfaceColor: Color, textColor: Color) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = surfaceColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, textColor.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "NetWave won't save:",
                style = MaterialTheme.typography.titleSmall,
                color = textColor
            )
            Text(
                text = "• Your browsing history\n• Cookies and site data\n• Information entered in forms\n\nWave Shield ad & tracker blocking stays active.",
                style = MaterialTheme.typography.bodyMedium,
                color = textColor.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun WaveShieldStatsStrip(
    adsBlocked: Long,
    trackersBlocked: Long,
    safeBrowsingOn: Boolean,
    httpsFirst: Boolean,
    surfaceColor: Color,
    textColor: Color,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = surfaceColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, textColor.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Wave Shield",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$adsBlocked",
                        style = MaterialTheme.typography.titleMedium,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ads blocked",
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(textColor.copy(alpha = 0.14f))
            )
            Column(
                modifier = Modifier.weight(0.9f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$trackersBlocked",
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Trackers",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(26.dp)
                    .background(textColor.copy(alpha = 0.14f))
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (safeBrowsingOn && httpsFirst) "Protected" else "Standard",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (safeBrowsingOn) SafeGreen else textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Safe Browsing",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ShortcutTile(
    title: String,
    initial: String,
    accentColor: Color,
    isPinnedToWidget: Boolean,
    textColor: Color,
    cardColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = cardColor,
                tonalElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
            if (isPinnedToWidget) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(SafeGreen)
                        .border(1.5.dp, cardColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = "Shown in home widget",
                        tint = Color.White,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

@Composable
private fun AddShortcutTile(
    textColor: Color,
    cardColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(52.dp)
                .border(1.dp, textColor.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = cardColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add shortcut",
                    tint = textColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Add",
            style = MaterialTheme.typography.bodySmall,
            color = textColor.copy(alpha = 0.85f),
            maxLines = 1
        )
    }
}

@Composable
private fun QuickPillAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    surface: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (active) accent.copy(alpha = 0.7f) else textColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        color = if (active) accent.copy(alpha = 0.22f) else surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) accent else textColor.copy(alpha = 0.85f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
