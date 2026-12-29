package com.example.online_examination_system.utils

import android.content.Context
import android.content.SharedPreferences

enum class HistoryTimeRange(val label: String, val durationMillis: Long) {
    LAST_HOUR("Last hour", 60L * 60L * 1000L),
    LAST_24_HOURS("Last 24 hours", 24L * 60L * 60L * 1000L),
    LAST_7_DAYS("Last 7 days", 7L * 24L * 60L * 60L * 1000L),
    LAST_4_WEEKS("Last 4 weeks", 28L * 24L * 60L * 60L * 1000L),
    ALL_TIME("All time", Long.MAX_VALUE)
}

data class HistoryEntry(
    val id: String,
    val title: String,
    val category: String,
    val timestamp: Long
)

class HistoryManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun recordEvent(title: String, category: String) {
        val list = getEntries().toMutableList()
        list.add(
            0,
            HistoryEntry(
                id = System.currentTimeMillis().toString(),
                title = title,
                category = category,
                timestamp = System.currentTimeMillis()
            )
        )
        saveEntries(list.take(50))
    }

    fun getEntries(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_ENTRIES, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size == 4) {
                HistoryEntry(
                    id = parts[0],
                    title = parts[1],
                    category = parts[2],
                    timestamp = parts[3].toLongOrNull() ?: 0L
                )
            } else {
                null
            }
        }
    }

    fun clearByTimeRange(
        range: HistoryTimeRange,
        clearSavedSession: Boolean = false,
        sessionManager: SessionManager? = null
    ): Int {
        val current = getEntries()
        val removedCount: Int
        if (range == HistoryTimeRange.ALL_TIME) {
            removedCount = current.size
            prefs.edit().remove(KEY_ENTRIES).apply()
        } else {
            val cutoff = System.currentTimeMillis() - range.durationMillis
            val kept = current.filter { it.timestamp < cutoff }
            removedCount = current.size - kept.size
            saveEntries(kept)
        }
        if (clearSavedSession) {
            sessionManager?.clearSession()
        }
        return removedCount
    }

    private fun saveEntries(entries: List<HistoryEntry>) {
        val encoded = entries.joinToString("\n") {
            "${it.id}|${it.title.replace("|", " ")}|${it.category}|${it.timestamp}"
        }
        prefs.edit().putString(KEY_ENTRIES, encoded).apply()
    }

    companion object {
        private const val PREF_NAME = "examsphere_history_prefs"
        private const val KEY_ENTRIES = "history_entries"
    }
}
