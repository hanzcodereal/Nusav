package com.hanzdev.nusav

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class TabInfo(
    val id: String,
    var url: String,
    var title: String
)

data class BookmarkInfo(
    val url: String,
    val title: String
)

data class HistoryInfo(
    val url: String,
    val title: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class OAuthState {
    NONE,
    IN_PROGRESS,
    AUTHORIZED,
    ERROR
}

class TabManager {
    private val tabs = mutableListOf<TabInfo>()
    private var counter = 0

    init {
        tabs.add(TabInfo("tab_0", "https://google.com", "Google"))
    }

    fun addTab(url: String, title: String): TabInfo {
        counter++
        val tab = TabInfo("tab_$counter", url, title)
        tabs.add(tab)
        return tab
    }

    fun removeTab(id: String) {
        tabs.removeAll { it.id == id }
    }

    fun updateTab(id: String, url: String) {
        tabs.find { it.id == id }?.url = url
    }

    fun updateTabTitle(id: String, title: String) {
        tabs.find { it.id == id }?.title = title
    }

    fun getAllTabs(): List<TabInfo> = tabs.toList()
}

class BookmarkStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("devtools_bookmarks", Context.MODE_PRIVATE)
    private val bookmarks = mutableListOf<BookmarkInfo>()

    init {
        load()
    }

    private fun load() {
        bookmarks.clear()
        val raw = prefs.getString("items", "[]") ?: "[]"
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                bookmarks.add(BookmarkInfo(obj.getString("url"), obj.getString("title")))
            }
        } catch (_: Exception) {
        }
    }

    private fun save() {
        val arr = JSONArray()
        bookmarks.forEach {
            arr.put(JSONObject().apply {
                put("url", it.url)
                put("title", it.title)
            })
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }

    fun add(url: String, title: String) {
        if (!isBookmarked(url)) {
            bookmarks.add(0, BookmarkInfo(url, title))
            save()
        }
    }

    fun remove(url: String) {
        bookmarks.removeAll { it.url == url }
        save()
    }

    fun isBookmarked(url: String): Boolean = bookmarks.any { it.url == url }

    fun getAll(): List<BookmarkInfo> = bookmarks.toList()
}

class HistoryStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("devtools_history", Context.MODE_PRIVATE)
    private val history = mutableListOf<HistoryInfo>()
    private val maxEntries = 100

    init {
        load()
    }

    private fun load() {
        history.clear()
        val raw = prefs.getString("items", "[]") ?: "[]"
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                history.add(
                    HistoryInfo(
                        url = obj.getString("url"),
                        title = obj.optString("title", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun save() {
        val arr = JSONArray()
        history.forEach {
            arr.put(JSONObject().apply {
                put("url", it.url)
                put("title", it.title)
                put("timestamp", it.timestamp)
            })
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }

    fun addEntry(url: String, title: String) {
        if (history.firstOrNull()?.url == url) return
        history.add(0, HistoryInfo(url, title))
        if (history.size > maxEntries) {
            history.removeAt(history.size - 1)
        }
        save()
    }

    fun getAll(): List<HistoryInfo> = history.toList()

    fun clear() {
        history.clear()
        save()
    }
}
