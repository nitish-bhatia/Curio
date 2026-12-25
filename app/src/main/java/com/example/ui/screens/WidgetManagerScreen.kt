package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.browser.FaviconHelper
import com.example.browser.UrlSafetyHelper
import com.example.data.local.BookmarkEntity
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen
import com.example.widget.NetWaveBookmarkWidgetProvider

@Composable
fun WidgetManagerScreen(
    bookmarks: List<BookmarkEntity>,
    maxSites: Int,
    onSelectMaxSites: (Int) -> Unit,
    onTogglePin: (BookmarkEntity) -> Unit,
    onMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val chrome = NetWaveThemeTokens.chrome
    val context = LocalContext.current
    val pinned = bookmarks.filter { it.showInWidget }.take(maxSites)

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = chrome.tabText)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bookmark Widget", style = MaterialTheme.typography.titleLarge, color = chrome.tabText)
                    Text(
                        "${pinned.size} of $maxSites bookmarks pinned",
                        style = MaterialTheme.typography.bodySmall,
                        color = chrome.tabText.copy(alpha = 0.65f)
                    )
                }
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Website capacity selector (6, 12, or 18)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Websites on widget",
                            style = MaterialTheme.typography.titleSmall,
                            color = chrome.tabText.copy(alpha = 0.85f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(6, 12, 18).forEach { count ->
                                FilterChip(
                                    selected = maxSites == count,
                                    onClick = { onSelectMaxSites(count) },
                                    label = {
                                        Text(
                                            "$count sites",
                                            fontWeight = if (maxSites == count) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("widget_size_$count")
                                )
                            }
                        }
                    }
                }

                // Live Home Screen Widget Preview
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0F172A),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF293A57), RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color(0xFF172235))
                                    .border(1.dp, Color(0xFF293A57), RoundedCornerShape(22.dp))
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.curio_launcher_icon),
                                    contentDescription = "Curio",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "Search or open Curio",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFCBD5E1),
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            if (pinned.isEmpty()) {
                                Text(
                                    "Toggle bookmarks below to show them on your home screen widget.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pinned.chunked(3).forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowItems.forEach { bm ->
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = Color(0xFF1E293B),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 74.dp)
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                                    ) {
                                                        BookmarkFaviconIcon(
                                                            bookmark = bm,
                                                            size = 38.dp
                                                        )
                                                        Spacer(modifier = Modifier.height(5.dp))
                                                        Text(
                                                            bm.title,
                                                            style = MaterialTheme.typography.labelSmall.copy(
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = Color(0xFFF1F5F9),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                            repeat(3 - rowItems.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Request pin widget to launcher home screen
                item {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                val manager = AppWidgetManager.getInstance(context)
                                val provider = ComponentName(context, NetWaveBookmarkWidgetProvider::class.java)
                                if (manager.isRequestPinAppWidgetSupported) {
                                    manager.requestPinAppWidget(provider, null, null)
                                    onMessage("Confirm on your home screen to place the widget")
                                } else {
                                    onMessage("Long-press your home screen → Widgets → Curio Bookmarks")
                                }
                            } else {
                                onMessage("Long-press your home screen → Widgets → Curio Bookmarks")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("pin_widget_home_button")
                    ) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add widget to home screen", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                item {
                    Text(
                        "Select bookmarks to display (up to $maxSites)",
                        style = MaterialTheme.typography.titleSmall,
                        color = chrome.tabText.copy(alpha = 0.72f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(bookmarks, key = { it.id }) { bm ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = chrome.toolbar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onTogglePin(bm) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BookmarkFaviconIcon(
                                bookmark = bm,
                                size = 36.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    bm.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = chrome.tabText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    UrlSafetyHelper.extractDisplayHost(bm.url),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (bm.showInWidget) SafeGreen else chrome.tabText.copy(alpha = 0.6f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = bm.showInWidget,
                                onCheckedChange = { onTogglePin(bm) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarkFaviconIcon(
    bookmark: BookmarkEntity,
    size: Dp
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(
        initialValue = FaviconHelper.getCachedFavicon(context, bookmark.url),
        key1 = bookmark.url
    ) {
        if (value == null) {
            value = FaviconHelper.loadOrFetchFavicon(context, bookmark.url)
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded.asImageBitmap(),
            contentDescription = "${bookmark.title} icon",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.24f))
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.24f))
                .background(Color(bookmark.accentHex)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                UrlSafetyHelper.getInitialLetter(bookmark.title, bookmark.url),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 32.dp) 16.sp else 11.sp
            )
        }
    }
}
