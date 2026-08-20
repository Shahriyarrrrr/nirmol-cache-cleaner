package com.shahriyar.nirmol.core

import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

/** Human byte formatting. Uses 1024-based units, matching what Settings shows. */
fun Long.asSize(): String {
    if (this <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val exp = (log10(toDouble()) / log10(1024.0)).toInt().coerceIn(0, units.lastIndex)
    val value = this / 1024.0.pow(exp.toDouble())
    return when {
        exp == 0 -> "$this B"
        value >= 100 -> String.format(Locale.US, "%.0f %s", value, units[exp])
        value >= 10 -> String.format(Locale.US, "%.1f %s", value, units[exp])
        else -> String.format(Locale.US, "%.2f %s", value, units[exp])
    }
}

/** Splits a size into number and unit so the UI can style them differently. */
fun Long.asSizeParts(): Pair<String, String> {
    val whole = asSize()
    val idx = whole.lastIndexOf(' ')
    return if (idx == -1) whole to "" else whole.substring(0, idx) to whole.substring(idx + 1)
}

/** Shortens a long path for display: /storage/emulated/0/a/b/c.tmp -> a/b/c.tmp */
fun String.asShortPath(): String {
    val marker = "/emulated/0/"
    val i = indexOf(marker)
    return if (i >= 0) substring(i + marker.length) else substringAfterLast('/')
}
