package com.shahriyar.nirmol.core

import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Process
import android.os.storage.StorageManager
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

/**
 * Reads per-app cache sizes through StorageStatsManager.
 *
 * Read-only by design: since API 23 clearing another app's cache needs a
 * signature|privileged permission, so the UI pairs each row with a deep link
 * into that app's storage screen instead of pretending it can wipe it.
 */
class AppCacheScanner(private val context: Context) {

    companion object {
        private const val KEEP_TOP = 40
        private const val MIN_INTERESTING_BYTES = 64L * 1024L
    }

    suspend fun scan(onProgress: suspend (done: Int, total: Int) -> Unit): List<AppCacheEntry> =
        withContext(Dispatchers.IO) {
            if (!Permissions.hasUsageAccess(context)) return@withContext emptyList()

            val stats = context.getSystemService(Context.STORAGE_STATS_SERVICE) as? StorageStatsManager
                ?: return@withContext emptyList()
            val pm = context.packageManager
            val user = Process.myUserHandle()

            val apps = runCatching { pm.getInstalledApplications(0) }.getOrElse { emptyList() }
            val total = apps.size
            val raw = ArrayList<Triple<ApplicationInfo, String, Long>>(total)

            apps.forEachIndexed { index, app ->
                coroutineContext.ensureActive()
                if (index % 12 == 0) onProgress(index, total)
                if (app.packageName == context.packageName) return@forEachIndexed

                val bytes = runCatching {
                    stats.queryStatsForPackage(
                        StorageManager.UUID_DEFAULT,
                        app.packageName,
                        user
                    ).cacheBytes
                }.getOrDefault(0L)

                if (bytes >= MIN_INTERESTING_BYTES) {
                    val label = runCatching { pm.getApplicationLabel(app).toString() }
                        .getOrDefault(app.packageName)
                    raw.add(Triple(app, label, bytes))
                }
            }

            onProgress(total, total)

            // Icons are expensive, so only decode them for rows we will actually show.
            raw.sortedByDescending { it.third }
                .take(KEEP_TOP)
                .map { (app, label, bytes) ->
                    val icon = runCatching {
                        pm.getApplicationIcon(app).toBitmap(96, 96).asImageBitmap()
                    }.getOrNull()
                    AppCacheEntry(app.packageName, label, bytes, icon)
                }
        }
}
