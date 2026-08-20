package com.shahriyar.nirmol.core

import android.content.Context
import android.os.Environment
import android.os.StatFs

object StorageInfo {

    /** Internal storage totals, the same numbers Settings > Storage reports. */
    fun read(context: Context): StorageSnapshot = try {
        val stat = StatFs(Environment.getDataDirectory().absolutePath)
        val total = stat.blockCountLong * stat.blockSizeLong
        val free = stat.availableBlocksLong * stat.blockSizeLong
        StorageSnapshot(total, free)
    } catch (t: Throwable) {
        StorageSnapshot.EMPTY
    }

    /** Size of this app's own cache — the one cache we are always allowed to wipe. */
    fun ownCacheBytes(context: Context): Long {
        val dirs = buildList {
            add(context.cacheDir)
            add(context.codeCacheDir)
            addAll(context.externalCacheDirs.filterNotNull())
        }
        return dirs.sumOf { dirSize(it) }
    }

    fun dirSize(file: java.io.File?, depth: Int = 0): Long {
        if (file == null || !file.exists() || depth > 24) return 0L
        if (file.isFile) return file.length()
        val children = file.listFiles() ?: return 0L
        var total = 0L
        for (child in children) total += dirSize(child, depth + 1)
        return total
    }
}
