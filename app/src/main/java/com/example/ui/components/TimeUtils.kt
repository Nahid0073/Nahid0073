package com.example.ui.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeUtils {
    private val clockFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val weekdayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    private val headerDateFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())

    fun formatConversationTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = (now - timestamp).coerceAtLeast(0)
        val min = 60_000L
        val hr = 60 * min
        val day = 24 * hr
        return when {
            diff < min -> "Now"
            diff < hr -> "${diff / min}m"
            diff < day -> clockFormat.format(Date(timestamp))
            diff < 2 * day -> "Yesterday"
            diff < 7 * day -> weekdayFormat.format(Date(timestamp))
            else -> shortDateFormat.format(Date(timestamp))
        }
    }

    fun formatBubbleTime(timestamp: Long): String = clockFormat.format(Date(timestamp))

    fun formatDayHeader(timestamp: Long): String {
        val target = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return when {
            isSameDay(target, today) -> "Today"
            isSameDay(target, yesterday) -> "Yesterday"
            else -> headerDateFormat.format(Date(timestamp))
        }
    }

    fun isSameDay(a: Long, b: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = a }
        val calB = Calendar.getInstance().apply { timeInMillis = b }
        return isSameDay(calA, calB)
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    fun formatLastSeen(isOnline: Boolean, minutesAgo: Int): String {
        if (isOnline) return "Active now"
        return when {
            minutesAgo < 1 -> "Active just now"
            minutesAgo < 60 -> "Active ${minutesAgo}m ago"
            minutesAgo < 24 * 60 -> "Active ${minutesAgo / 60}h ago"
            else -> "Offline • ${minutesAgo / (24 * 60)}d ago"
        }
    }

    fun initialsOf(name: String): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }

    fun formatCallDuration(seconds: Int): String {
        if (seconds <= 0) return ""
        val mins = seconds / 60
        val secs = seconds % 60
        return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
    }

    fun formatTimer(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return "%02d:%02d".format(mins, secs)
    }
}
