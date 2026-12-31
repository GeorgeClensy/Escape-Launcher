package com.geecee.escapelauncher.core.common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val DAY_DATE_PATTERN = "yyyy-MM-dd"
private const val MAX_SINGLE_SESSION_MS = 24 * 60 * 60 * 1000L

/**
 * Returns the logical date ("yyyy-MM-dd") for [timestampMs], treating [dayStartHour]
 * (0..23) as the start of a new day. Example: with dayStartHour = 2, 01:45 belongs to yesterday.
 */
fun getLogicalDate(timestampMs: Long, dayStartHour: Int): String {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = timestampMs
        add(Calendar.HOUR_OF_DAY, -dayStartHour.coerceIn(0, 23))
    }
    return SimpleDateFormat(DAY_DATE_PATTERN, Locale.getDefault()).format(calendar.time)
}

/**
 * Returns (logicalToday, logicalYesterday) for the given [dayStartHour].
 */
fun getLogicalDatesPair(
    dayStartHour: Int,
    nowMs: Long = System.currentTimeMillis()
): Pair<String, String> {
    val clampedHour = dayStartHour.coerceIn(0, 23)
    val today = getLogicalDate(nowMs, clampedHour)
    val calendar = Calendar.getInstance().apply {
        timeInMillis = nowMs
        add(Calendar.HOUR_OF_DAY, -clampedHour)
        add(Calendar.DAY_OF_YEAR, -1)
    }
    val yesterday = SimpleDateFormat(DAY_DATE_PATTERN, Locale.getDefault()).format(calendar.time)
    return today to yesterday
}

/**
 * Splits a session [startMs, endMs] across logical day boundaries so usage spanning e.g.
 * 01:50 -> 02:15 with dayStartHour = 2 is split cleanly between both days.
 */
fun splitUsageByLogicalDay(
    startMs: Long,
    endMs: Long,
    dayStartHour: Int
): List<Pair<String, Long>> {
    if (endMs <= startMs || (endMs - startMs) > MAX_SINGLE_SESSION_MS) return emptyList()
    val clampedHour = dayStartHour.coerceIn(0, 23)
    val result = mutableListOf<Pair<String, Long>>()

    var cursor = startMs
    while (cursor < endMs) {
        val logicalDate = getLogicalDate(cursor, clampedHour)
        val nextBoundary = Calendar.getInstance().apply {
            timeInMillis = cursor
            set(Calendar.HOUR_OF_DAY, clampedHour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= cursor) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        val segmentEnd = minOf(endMs, nextBoundary)
        result.add(logicalDate to (segmentEnd - cursor))
        cursor = segmentEnd
    }
    return result
}