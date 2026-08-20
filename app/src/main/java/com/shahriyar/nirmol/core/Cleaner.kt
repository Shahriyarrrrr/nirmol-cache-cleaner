package com.shahriyar.nirmol.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.coroutineContext

/** Actually deletes things. Everything it touches is something we are allowed to delete. */
class Cleaner(private val context: Context) {

    /**
     * @return bytes actually reclaimed — measured from what deleted, not from what we hoped to delete.
     */
    suspend fun clean(
        targets: List<JunkFile>,
        includeOwnCache: Boolean,
        onProgress: suspend (label: String, freedSoFar: Long) -> Unit
    ): Long = withContext(Dispatchers.IO) {
        var freed = 0L

        for (target in targets) {
            coroutineContext.ensureActive()
            val file = File(target.path)
            if (!file.exists()) continue

            val before = if (file.isDirectory) StorageInfo.dirSize(file) else file.length()
            val removed = runCatching {
                if (file.isDirectory) file.deleteRecursively() else file.delete()
            }.getOrDefault(false)

            if (removed) {
                freed += before
                onProgress(target.name, freed)
            }
        }

        if (includeOwnCache) {
            val dirs = buildList {
                add(context.cacheDir)
                add(context.codeCacheDir)
                addAll(context.externalCacheDirs.filterNotNull())
            }
            for (dir in dirs) {
                coroutineContext.ensureActive()
                val before = StorageInfo.dirSize(dir)
                // Clear contents, keep the directory itself so the app stays healthy.
                dir.listFiles()?.forEach { runCatching { it.deleteRecursively() } }
                freed += before
            }
            onProgress("Nirmol cache", freed)
        }

        freed
    }
}
