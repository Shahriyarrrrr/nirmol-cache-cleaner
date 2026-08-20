package com.shahriyar.nirmol.core

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.coroutineContext

/**
 * Walks shared storage and classifies what it finds into [JunkCategory] buckets.
 *
 * Deliberately does NOT descend into /Android/data or /Android/obb: on Android 11+
 * those are unreadable even with MANAGE_EXTERNAL_STORAGE, and on older releases
 * deleting from them breaks live apps.
 */
class JunkScanner(private val context: Context) {

    private val root: File = Environment.getExternalStorageDirectory()

    private val blockedDirNames = setOf("android", "lost+found", ".android_secure")

    private val protectedTopLevel = setOf(
        "dcim", "pictures", "movies", "music", "documents", "download", "downloads"
    )

    private val cacheDirNames = setOf(".thumbnails", "cache", ".cache", "caches", ".temp", "temp")

    private val packageNameRegex = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+){2,}$")

    private val installedPackages: Set<String> by lazy {
        runCatching {
            context.packageManager.getInstalledApplications(0).map { it.packageName }.toHashSet()
        }.getOrElse { hashSetOf() }
    }

    suspend fun scan(onProgress: suspend (path: String, foundBytes: Long) -> Unit): List<CategoryResult> =
        withContext(Dispatchers.IO) {
            val buckets = linkedMapOf<JunkCategory, MutableList<JunkFile>>()
            JunkCategory.entries.forEach { buckets[it] = mutableListOf() }

            if (!root.exists() || !root.canRead()) return@withContext buckets.toResults()

            var runningBytes = 0L
            var seen = 0
            val stack = ArrayDeque<Pair<File, Int>>()
            stack.addLast(root to 0)

            while (stack.isNotEmpty()) {
                coroutineContext.ensureActive()
                val (dir, depth) = stack.removeLast()
                if (depth > 14) continue

                val children = dir.listFiles() ?: continue

                // An empty directory is itself junk (never the storage root).
                if (children.isEmpty() && dir != root && depth > 0) {
                    buckets[JunkCategory.EMPTY_FOLDERS]!!.add(
                        JunkFile(dir.absolutePath, dir.name, 0L, JunkCategory.EMPTY_FOLDERS, true)
                    )
                    continue
                }

                for (child in children) {
                    coroutineContext.ensureActive()
                    seen++
                    if (seen % 220 == 0) onProgress(child.absolutePath, runningBytes)

                    if (child.isDirectory) {
                        val lower = child.name.lowercase()

                        if (depth == 0 && lower in blockedDirNames) continue
                        if (lower == ".trash" || lower == ".trashed") continue

                        // Whole cache folder: measure it, take it, don't descend.
                        if (lower in cacheDirNames && depth > 0) {
                            val size = StorageInfo.dirSize(child)
                            if (size > 0L) {
                                runningBytes += size
                                buckets[JunkCategory.CACHED_FILES]!!.add(
                                    JunkFile(child.absolutePath, child.name, size, JunkCategory.CACHED_FILES, true)
                                )
                            }
                            continue
                        }

                        // Top-level folder named like a package whose app is gone.
                        if (depth == 0 &&
                            packageNameRegex.matches(child.name) &&
                            child.name !in installedPackages &&
                            lower !in protectedTopLevel
                        ) {
                            val size = StorageInfo.dirSize(child)
                            runningBytes += size
                            buckets[JunkCategory.LEFTOVERS]!!.add(
                                JunkFile(child.absolutePath, child.name, size, JunkCategory.LEFTOVERS, true)
                            )
                            continue
                        }

                        stack.addLast(child to depth + 1)
                    } else {
                        val category = classify(child) ?: continue
                        val size = child.length()
                        runningBytes += size
                        buckets[category]!!.add(
                            JunkFile(child.absolutePath, child.name, size, category, false)
                        )
                    }
                }
            }

            onProgress("Finishing up", runningBytes)
            buckets.toResults()
        }

    private fun classify(file: File): JunkCategory? {
        val name = file.name.lowercase()
        return when {
            name.endsWith(".tmp") || name.endsWith(".temp") || name.endsWith(".part") ||
                name.endsWith(".crdownload") || name.endsWith(".download") ||
                name.endsWith("~") || name.startsWith(".pending-") -> JunkCategory.TEMP_FILES

            name.endsWith(".log") || name.endsWith(".log.1") || name.endsWith(".stacktrace") ||
                name.endsWith(".anr") || name.endsWith(".dmp") ||
                name == "logcat.txt" -> JunkCategory.LOG_FILES

            name.startsWith(".thumbdata") || name.endsWith(".thumb") -> JunkCategory.CACHED_FILES

            name.endsWith(".apk") || name.endsWith(".apk.1") -> JunkCategory.APK_FILES

            else -> null
        }
    }

    private fun Map<JunkCategory, MutableList<JunkFile>>.toResults(): List<CategoryResult> =
        JunkCategory.entries
            .map { CategoryResult(it, this[it]?.sortedByDescending { f -> f.size }.orEmpty()) }
            .filter { it.count > 0 }
}
