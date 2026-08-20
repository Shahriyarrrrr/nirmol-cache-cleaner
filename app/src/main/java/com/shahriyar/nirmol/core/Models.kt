package com.shahriyar.nirmol.core

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Junk buckets. [safeByDefault] controls whether the bucket starts checked —
 * anything a user might actually want to keep starts unchecked.
 */
enum class JunkCategory(
    val title: String,
    val blurb: String,
    val safeByDefault: Boolean
) {
    CACHED_FILES(
        title = "Cached media",
        blurb = "Thumbnail databases and cache folders sitting in shared storage",
        safeByDefault = true
    ),
    TEMP_FILES(
        title = "Temporary files",
        blurb = "Interrupted downloads and .tmp scraps no app is using",
        safeByDefault = true
    ),
    LOG_FILES(
        title = "Logs and crash dumps",
        blurb = "Debug logs, stack traces and ANR reports",
        safeByDefault = true
    ),
    EMPTY_FOLDERS(
        title = "Empty folders",
        blurb = "Directories with nothing left inside them",
        safeByDefault = true
    ),
    LEFTOVERS(
        title = "Uninstalled app leftovers",
        blurb = "Folders named after apps that are no longer on this phone",
        safeByDefault = false
    ),
    APK_FILES(
        title = "Installer packages",
        blurb = "Downloaded .apk files — check these before deleting",
        safeByDefault = false
    );
}

data class JunkFile(
    val path: String,
    val name: String,
    val size: Long,
    val category: JunkCategory,
    val isDirectory: Boolean
)

data class CategoryResult(
    val category: JunkCategory,
    val files: List<JunkFile>
) {
    val totalSize: Long = files.sumOf { it.size }
    val count: Int = files.size
}

/** One installed app's cache footprint. Read-only — we cannot delete this ourselves. */
data class AppCacheEntry(
    val packageName: String,
    val label: String,
    val cacheBytes: Long,
    val icon: ImageBitmap?
)

data class StorageSnapshot(
    val totalBytes: Long,
    val freeBytes: Long
) {
    val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0L)
    val usedFraction: Float
        get() = if (totalBytes <= 0L) 0f else (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)

    companion object {
        val EMPTY = StorageSnapshot(0L, 0L)
    }
}
