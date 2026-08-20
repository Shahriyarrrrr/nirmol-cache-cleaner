package com.shahriyar.nirmol.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shahriyar.nirmol.core.AppCacheEntry
import com.shahriyar.nirmol.core.AppCacheScanner
import com.shahriyar.nirmol.core.CategoryResult
import com.shahriyar.nirmol.core.Cleaner
import com.shahriyar.nirmol.core.JunkCategory
import com.shahriyar.nirmol.core.JunkFile
import com.shahriyar.nirmol.core.JunkScanner
import com.shahriyar.nirmol.core.Permissions
import com.shahriyar.nirmol.core.StorageInfo
import com.shahriyar.nirmol.core.StorageSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Phase { IDLE, SCANNING, RESULTS, CLEANING, DONE }

data class UiState(
    val phase: Phase = Phase.IDLE,
    val storage: StorageSnapshot = StorageSnapshot.EMPTY,
    val hasUsageAccess: Boolean = false,
    val hasFileAccess: Boolean = false,

    val scanLabel: String = "",
    val scanAppsDone: Int = 0,
    val scanAppsTotal: Int = 0,
    val liveBytes: Long = 0L,

    val categories: List<CategoryResult> = emptyList(),
    val appCaches: List<AppCacheEntry> = emptyList(),
    val ownCacheBytes: Long = 0L,

    val selectedCategories: Set<JunkCategory> = emptySet(),
    val excludedPaths: Set<String> = emptySet(),
    val includeOwnCache: Boolean = true,
    val expanded: Set<JunkCategory> = emptySet(),

    val cleanLabel: String = "",
    val freedBytes: Long = 0L
) {
    val removableBytes: Long
        get() = categories.sumOf { it.totalSize } + ownCacheBytes

    val appCacheBytes: Long
        get() = appCaches.sumOf { it.cacheBytes }

    val selectedFiles: List<JunkFile>
        get() = categories
            .filter { it.category in selectedCategories }
            .flatMap { it.files }
            .filter { it.path !in excludedPaths }

    val selectedBytes: Long
        get() = selectedFiles.sumOf { it.size } + if (includeOwnCache) ownCacheBytes else 0L

    fun selectedBytesIn(category: JunkCategory): Long =
        categories.firstOrNull { it.category == category }
            ?.files.orEmpty()
            .filter { it.path !in excludedPaths }
            .sumOf { it.size }
}

class CleanerViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val junkScanner = JunkScanner(app)
    private val appCacheScanner = AppCacheScanner(app)
    private val cleaner = Cleaner(app)
    private var job: Job? = null

    init { refreshEnvironment() }

    /** Re-reads storage totals and permission state. Call on every resume. */
    fun refreshEnvironment() {
        val ctx = getApplication<Application>()
        _state.update {
            it.copy(
                storage = StorageInfo.read(ctx),
                hasUsageAccess = Permissions.hasUsageAccess(ctx),
                hasFileAccess = Permissions.hasFileAccess(ctx)
            )
        }
    }

    fun startScan() {
        job?.cancel()
        val ctx = getApplication<Application>()
        _state.update {
            it.copy(
                phase = Phase.SCANNING,
                scanLabel = "Reading storage",
                liveBytes = 0L,
                scanAppsDone = 0,
                scanAppsTotal = 0,
                categories = emptyList(),
                appCaches = emptyList(),
                freedBytes = 0L,
                excludedPaths = emptySet()
            )
        }

        job = viewModelScope.launch {
            val own = StorageInfo.ownCacheBytes(ctx)

            val caches = appCacheScanner.scan { done, total ->
                _state.update {
                    it.copy(
                        scanLabel = "Measuring installed apps",
                        scanAppsDone = done,
                        scanAppsTotal = total
                    )
                }
            }
            _state.update { it.copy(appCaches = caches) }

            val categories = if (Permissions.hasFileAccess(ctx)) {
                junkScanner.scan { path, bytes ->
                    _state.update { it.copy(scanLabel = path, liveBytes = bytes) }
                }
            } else emptyList()

            _state.update { current ->
                current.copy(
                    phase = Phase.RESULTS,
                    categories = categories,
                    ownCacheBytes = own,
                    scanLabel = "",
                    liveBytes = categories.sumOf { it.totalSize },
                    selectedCategories = categories
                        .map { it.category }
                        .filter { it.safeByDefault }
                        .toSet(),
                    storage = StorageInfo.read(ctx)
                )
            }
        }
    }

    fun toggleCategory(category: JunkCategory) = _state.update {
        val next = it.selectedCategories.toMutableSet()
        if (!next.add(category)) next.remove(category)
        it.copy(selectedCategories = next)
    }

    fun toggleExpanded(category: JunkCategory) = _state.update {
        val next = it.expanded.toMutableSet()
        if (!next.add(category)) next.remove(category)
        it.copy(expanded = next)
    }

    fun toggleFile(file: JunkFile) = _state.update {
        val next = it.excludedPaths.toMutableSet()
        if (!next.add(file.path)) next.remove(file.path)
        it.copy(excludedPaths = next)
    }

    fun setIncludeOwnCache(value: Boolean) = _state.update { it.copy(includeOwnCache = value) }

    fun clean() {
        job?.cancel()
        val snapshot = _state.value
        val targets = snapshot.selectedFiles
        val includeOwn = snapshot.includeOwnCache

        if (targets.isEmpty() && !includeOwn) return

        _state.update { it.copy(phase = Phase.CLEANING, cleanLabel = "Starting", freedBytes = 0L) }

        job = viewModelScope.launch {
            val freed = cleaner.clean(targets, includeOwn) { label, freedSoFar ->
                _state.update { it.copy(cleanLabel = label, freedBytes = freedSoFar) }
            }
            _state.update {
                it.copy(
                    phase = Phase.DONE,
                    freedBytes = freed,
                    cleanLabel = "",
                    storage = StorageInfo.read(getApplication())
                )
            }
        }
    }

    fun reset() {
        job?.cancel()
        _state.update {
            it.copy(
                phase = Phase.IDLE,
                categories = emptyList(),
                appCaches = emptyList(),
                excludedPaths = emptySet(),
                expanded = emptySet(),
                liveBytes = 0L,
                ownCacheBytes = 0L
            )
        }
        refreshEnvironment()
    }

    fun cancelScan() {
        job?.cancel()
        _state.update { it.copy(phase = Phase.IDLE, scanLabel = "", liveBytes = 0L) }
    }

    override fun onCleared() {
        job?.cancel()
        super.onCleared()
    }
}
