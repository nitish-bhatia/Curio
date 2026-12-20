package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.browser.FaviconHelper
import com.example.data.local.BookmarkEntity
import com.example.data.local.NetWaveDatabase
import com.example.data.preferences.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class NetWaveBookmarkWidgetProvider : AppWidgetProvider() {

    private data class WidgetSlotIds(
        val containerId: Int,
        val iconId: Int,
        val labelId: Int
    )

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val maxSites = runCatching {
                    SettingsRepository(context).settingsFlow.first().widgetMaxSites
                }.getOrDefault(6)
                val bookmarks = NetWaveDatabase.getInstance(context)
                    .bookmarkDao()
                    .getWidgetBookmarksSync()
                    .take(maxSites)

                // Push immediately using cached icons or monograms so the widget renders with zero lag
                val cachedIcons = bookmarks.map { bm ->
                    FaviconHelper.getCachedFavicon(context, bm.url)
                        ?: FaviconHelper.buildMonogramFallback(bm.title, bm.url, bm.accentHex)
                }
                appWidgetIds.forEach { appWidgetId ->
                    appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context, bookmarks, cachedIcons))
                }

                // Fetch any missing real website favicons in parallel, then re-render only if updated
                val results = coroutineScope {
                    bookmarks.mapIndexed { index, bm ->
                        async {
                            if (FaviconHelper.getCachedFavicon(context, bm.url) != null) {
                                cachedIcons[index] to false
                            } else {
                                val fetched = FaviconHelper.loadOrFetchFavicon(context, bm.url)
                                if (fetched != null) {
                                    fetched to true
                                } else {
                                    cachedIcons[index] to false
                                }
                            }
                        }
                    }.awaitAll()
                }
                if (results.any { it.second }) {
                    val refreshedIcons = results.map { it.first }
                    appWidgetIds.forEach { appWidgetId ->
                        appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context, bookmarks, refreshedIcons))
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun buildRemoteViews(
        context: Context,
        bookmarks: List<BookmarkEntity>,
        icons: List<Bitmap>
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_netwave_bookmarks)

        // Search bar opens Curio directly into the omnibox
        val searchIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_FOCUS_OMNIBOX
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val searchPending = PendingIntent.getActivity(
            context,
            100,
            searchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_search_bar, searchPending)

        val rowIds = listOf(
            R.id.widget_grid_row_1,
            R.id.widget_grid_row_2,
            R.id.widget_grid_row_3,
            R.id.widget_grid_row_4,
            R.id.widget_grid_row_5,
            R.id.widget_grid_row_6
        )
        val slotIds = listOf(
            WidgetSlotIds(R.id.widget_slot_0, R.id.widget_slot_0_icon, R.id.widget_slot_0_label),
            WidgetSlotIds(R.id.widget_slot_1, R.id.widget_slot_1_icon, R.id.widget_slot_1_label),
            WidgetSlotIds(R.id.widget_slot_2, R.id.widget_slot_2_icon, R.id.widget_slot_2_label),
            WidgetSlotIds(R.id.widget_slot_3, R.id.widget_slot_3_icon, R.id.widget_slot_3_label),
            WidgetSlotIds(R.id.widget_slot_4, R.id.widget_slot_4_icon, R.id.widget_slot_4_label),
            WidgetSlotIds(R.id.widget_slot_5, R.id.widget_slot_5_icon, R.id.widget_slot_5_label),
            WidgetSlotIds(R.id.widget_slot_6, R.id.widget_slot_6_icon, R.id.widget_slot_6_label),
            WidgetSlotIds(R.id.widget_slot_7, R.id.widget_slot_7_icon, R.id.widget_slot_7_label),
            WidgetSlotIds(R.id.widget_slot_8, R.id.widget_slot_8_icon, R.id.widget_slot_8_label),
            WidgetSlotIds(R.id.widget_slot_9, R.id.widget_slot_9_icon, R.id.widget_slot_9_label),
            WidgetSlotIds(R.id.widget_slot_10, R.id.widget_slot_10_icon, R.id.widget_slot_10_label),
            WidgetSlotIds(R.id.widget_slot_11, R.id.widget_slot_11_icon, R.id.widget_slot_11_label),
            WidgetSlotIds(R.id.widget_slot_12, R.id.widget_slot_12_icon, R.id.widget_slot_12_label),
            WidgetSlotIds(R.id.widget_slot_13, R.id.widget_slot_13_icon, R.id.widget_slot_13_label),
            WidgetSlotIds(R.id.widget_slot_14, R.id.widget_slot_14_icon, R.id.widget_slot_14_label),
            WidgetSlotIds(R.id.widget_slot_15, R.id.widget_slot_15_icon, R.id.widget_slot_15_label),
            WidgetSlotIds(R.id.widget_slot_16, R.id.widget_slot_16_icon, R.id.widget_slot_16_label),
            WidgetSlotIds(R.id.widget_slot_17, R.id.widget_slot_17_icon, R.id.widget_slot_17_label)
        )

        if (bookmarks.isEmpty()) {
            views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
            rowIds.forEach { views.setViewVisibility(it, View.GONE) }
        } else {
            views.setViewVisibility(R.id.widget_empty_text, View.GONE)
            rowIds.forEachIndexed { rowIndex, rowId ->
                views.setViewVisibility(
                    rowId,
                    if (bookmarks.size > rowIndex * 3) View.VISIBLE else View.GONE
                )
            }

            slotIds.forEachIndexed { index, slot ->
                val item = bookmarks.getOrNull(index)
                if (item != null) {
                    views.setViewVisibility(slot.containerId, View.VISIBLE)
                    views.setTextViewText(slot.labelId, item.title.take(12))
                    icons.getOrNull(index)?.let { bmp ->
                        views.setImageViewBitmap(slot.iconId, bmp)
                    }

                    val openIntent = Intent(context, MainActivity::class.java).apply {
                        action = Intent.ACTION_VIEW
                        data = Uri.parse(item.url)
                        putExtra(EXTRA_WIDGET_URL, item.url)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    val openPending = PendingIntent.getActivity(
                        context,
                        200 + index,
                        openIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(slot.containerId, openPending)
                } else {
                    views.setViewVisibility(slot.containerId, View.INVISIBLE)
                }
            }
        }

        return views
    }

    companion object {
        const val ACTION_FOCUS_OMNIBOX = "com.example.netwave.ACTION_FOCUS_OMNIBOX"
        const val EXTRA_WIDGET_URL = "extra_widget_url"

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, NetWaveBookmarkWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            val updateIntent = Intent(context, NetWaveBookmarkWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(updateIntent)
        }
    }
}
