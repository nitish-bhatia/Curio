package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.browser.BookmarkPortabilityHelper
import com.example.browser.UrlSafetyHelper
import com.example.data.local.BookmarkEntity
import com.example.ui.theme.BookmarkSwatches
import com.example.ui.theme.NetWaveThemeTokens
import com.example.ui.theme.SafeGreen

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkEntity>,
    widgetMaxSites: Int = 6,
    onOpenUrl: (String) -> Unit,
    onSaveBookmark: (BookmarkEntity) -> Unit,
    onDeleteBookmark: (BookmarkEntity) -> Unit,
    onToggleWidgetPin: (BookmarkEntity) -> Unit,
    onImportBookmarks: (List<BookmarkEntity>) -> Unit = {},
    onExportHtml: () -> String = { "" },
    onMessage: (String) -> Unit = {},
    onOpenWidgetManager: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val chrome = NetWaveThemeTokens.chrome
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("All") }
    var editingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val importBookmarksLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("Could not read file")
            }.onSuccess { raw ->
                val parsed = BookmarkPortabilityHelper.importFromText(raw)
                onImportBookmarks(parsed)
            }.onFailure {
                onMessage("Could not import bookmarks: ${it.message ?: "read error"}")
            }
        }
    }

    val exportBookmarksLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val html = onExportHtml()
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                    it.write(html)
                } ?: error("Could not write file")
            }.onSuccess {
                onMessage("Exported ${bookmarks.size} bookmarks")
            }.onFailure {
                onMessage("Could not export bookmarks: ${it.message ?: "write error"}")
            }
        }
    }

    val folders = remember(bookmarks) {
        listOf("All", "Widget") + bookmarks.map { it.folder }.distinct().sorted()
    }
    val pinnedCount = remember(bookmarks) { bookmarks.count { it.showInWidget } }

    val filtered = remember(bookmarks, query, selectedFolder) {
        bookmarks.filter { bm ->
            val matchFolder = when (selectedFolder) {
                "All" -> true
                "Widget" -> bm.showInWidget
                else -> bm.folder.equals(selectedFolder, ignoreCase = true)
            }
            val matchQuery = query.isBlank() ||
                bm.title.contains(query, ignoreCase = true) ||
                bm.url.contains(query, ignoreCase = true)
            matchFolder && matchQuery
        }
    }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("bookmarks_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = chrome.tabText)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Bookmarks", style = MaterialTheme.typography.titleLarge, color = chrome.tabText)
                    Text(
                        text = "$pinnedCount of $widgetMaxSites selected for home widget",
                        style = MaterialTheme.typography.bodySmall,
                        color = chrome.tabText.copy(alpha = 0.65f)
                    )
                }
                IconButton(
                    onClick = onOpenWidgetManager,
                    modifier = Modifier.testTag("bookmarks_widget_button")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = "Configure widget", tint = chrome.accent)
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingBookmark = null
                    showEditor = true
                },
                containerColor = chrome.accent,
                contentColor = Color(0xFF090D16),
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("add_bookmark_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add bookmark")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search bookmarks") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("bookmarks_search_input")
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(folders) { folder ->
                        FilterChip(
                            selected = selectedFolder == folder,
                            onClick = { selectedFolder = folder },
                            label = { Text(folder) }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            importBookmarksLauncher.launch(
                                arrayOf("text/html", "application/json", "text/plain", "*/*")
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("bookmarks_import_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = "Import bookmarks",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { exportBookmarksLauncher.launch("curio_bookmarks.html") },
                        enabled = bookmarks.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("bookmarks_export_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileUpload,
                            contentDescription = "Export bookmarks",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = chrome.tabText.copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No matching bookmarks",
                                style = MaterialTheme.typography.titleMedium,
                                color = chrome.tabText.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Tap + to save a site or pin favorites to your widget.",
                                style = MaterialTheme.typography.bodySmall,
                                color = chrome.tabText.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { bm ->
                            BookmarkRowCard(
                                bookmark = bm,
                                onOpen = { onOpenUrl(bm.url) },
                                onToggleWidget = { onToggleWidgetPin(bm) },
                                onEdit = {
                                    editingBookmark = bm
                                    showEditor = true
                                },
                                onDelete = { onDeleteBookmark(bm) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        BookmarkEditorDialog(
            initial = editingBookmark,
            onDismiss = { showEditor = false },
            onSave = { bm ->
                onSaveBookmark(bm)
                showEditor = false
            }
        )
    }
}

@Composable
private fun BookmarkRowCard(
    bookmark: BookmarkEntity,
    onOpen: () -> Unit,
    onToggleWidget: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val chrome = NetWaveThemeTokens.chrome
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen),
        color = chrome.toolbar
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(bookmark.accentHex)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = UrlSafetyHelper.getInitialLetter(bookmark.title, bookmark.url),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bookmark.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = chrome.tabText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${bookmark.folder} · ${UrlSafetyHelper.extractDisplayHost(bookmark.url)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = chrome.tabText.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleWidget) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = if (bookmark.showInWidget) "Remove from widget" else "Add to widget",
                    tint = if (bookmark.showInWidget) SafeGreen else chrome.tabText.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit bookmark",
                    tint = chrome.tabText.copy(alpha = 0.68f),
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete bookmark",
                    tint = chrome.tabText.copy(alpha = 0.6f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun BookmarkEditorDialog(
    initial: BookmarkEntity?,
    onDismiss: () -> Unit,
    onSave: (BookmarkEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var url by remember { mutableStateOf(initial?.url ?: "https://") }
    var folder by remember { mutableStateOf(initial?.folder ?: "General") }
    var accent by remember { mutableLongStateOf(initial?.accentHex ?: BookmarkSwatches.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add bookmark" else "Edit bookmark") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = folder,
                    onValueChange = { folder = it },
                    label = { Text("Folder") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookmarkSwatches.forEach { swatch ->
                        val selected = accent == swatch
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(swatch))
                                .border(
                                    width = if (selected) 2.5.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { accent = swatch }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanUrl = url.trim().let {
                        if (!it.startsWith("http://") && !it.startsWith("https://")) "https://$it" else it
                    }
                    onSave(
                        (initial ?: BookmarkEntity(title = "", url = "")).copy(
                            title = title.trim().ifBlank { UrlSafetyHelper.extractDisplayHost(cleanUrl) },
                            url = cleanUrl,
                            folder = folder.trim().ifBlank { "General" },
                            accentHex = accent
                        )
                    )
                },
                enabled = url.trim().length > 4
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
