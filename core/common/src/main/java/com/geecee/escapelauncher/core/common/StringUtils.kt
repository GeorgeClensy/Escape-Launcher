package com.geecee.escapelauncher.core.common

import java.util.concurrent.TimeUnit

/**
 * Formats screen time into string in the style of 5h 3m
 *
 * @param milliseconds The amount of time to return formatted
 *
 * @author George Clensy
 *
 * @return Returns a string that looks like this: 5h 3m
 */
fun formatScreenTime(milliseconds: Long): String {
    val hours = TimeUnit.MILLISECONDS.toHours(milliseconds)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) % 60

    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "${seconds}s"
    }
}

fun String.stripDanglingMarks(): String = buildString(length) {
    var prevWasLetter = false
    var i = 0
    while (i < this@stripDanglingMarks.length) {
        val cp = Character.codePointAt(this@stripDanglingMarks, i)
        val type = Character.getType(cp)
        val isMark = type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt()
        val isVariationSelector = cp in 0xFE00..0xFE0F || cp in 0xE0100..0xE01EF
        if (!isMark || prevWasLetter || isVariationSelector) {
            appendCodePoint(cp)
        }
        prevWasLetter = Character.isLetter(cp)
        i += Character.charCount(cp)
    }
}