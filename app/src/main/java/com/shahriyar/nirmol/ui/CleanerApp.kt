package com.shahriyar.nirmol.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.shahriyar.nirmol.core.JunkCategory
import com.shahriyar.nirmol.core.JunkFile
import com.shahriyar.nirmol.ui.screens.CleaningScreen
import com.shahriyar.nirmol.ui.screens.DoneScreen
import com.shahriyar.nirmol.ui.screens.HomeScreen
import com.shahriyar.nirmol.ui.screens.ResultScreen
import com.shahriyar.nirmol.ui.screens.ScanScreen
import com.shahriyar.nirmol.ui.theme.Ink
import com.shahriyar.nirmol.vm.Phase
import com.shahriyar.nirmol.vm.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleanerApp(
    state: UiState,
    onScan: () -> Unit,
    onCancelScan: () -> Unit,
    onToggleCategory: (JunkCategory) -> Unit,
    onExpand: (JunkCategory) -> Unit,
    onToggleFile: (JunkFile) -> Unit,
    onToggleOwnCache: (Boolean) -> Unit,
    onClean: () -> Unit,
    onReset: () -> Unit,
    onGrantUsage: () -> Unit,
    onGrantFiles: () -> Unit,
    onOpenApp: (String) -> Unit
) {
    Scaffold(
        containerColor = Ink,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (state.phase) {
                            Phase.IDLE -> "Nirmol"
                            Phase.SCANNING -> "Scanning"
                            Phase.RESULTS -> "Review"
                            Phase.CLEANING -> "Cleaning"
                            Phase.DONE -> "Done"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    if (state.phase == Phase.RESULTS) {
                        IconButton(onClick = onReset) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = state.phase,
                transitionSpec = {
                    (fadeIn(tween(300)) + slideInVertically(tween(320)) { it / 12 })
                        .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(200)) { -it / 20 })
                },
                label = "phase"
            ) { phase ->
                when (phase) {
                    Phase.IDLE -> HomeScreen(
                        storage = state.storage,
                        hasUsageAccess = state.hasUsageAccess,
                        hasFileAccess = state.hasFileAccess,
                        onScan = onScan,
                        onGrantUsage = onGrantUsage,
                        onGrantFiles = onGrantFiles
                    )

                    Phase.SCANNING -> ScanScreen(
                        usedFraction = state.storage.usedFraction,
                        liveBytes = state.liveBytes,
                        label = state.scanLabel,
                        appsDone = state.scanAppsDone,
                        appsTotal = state.scanAppsTotal,
                        onCancel = onCancelScan
                    )

                    Phase.RESULTS -> ResultScreen(
                        categories = state.categories,
                        appCaches = state.appCaches,
                        ownCacheBytes = state.ownCacheBytes,
                        includeOwnCache = state.includeOwnCache,
                        selectedCategories = state.selectedCategories,
                        expanded = state.expanded,
                        excludedPaths = state.excludedPaths,
                        selectedBytes = state.selectedBytes,
                        hasFileAccess = state.hasFileAccess,
                        selectedBytesIn = state::selectedBytesIn,
                        onToggleCategory = onToggleCategory,
                        onExpand = onExpand,
                        onToggleFile = onToggleFile,
                        onToggleOwnCache = onToggleOwnCache,
                        onOpenApp = onOpenApp,
                        onClean = onClean
                    )

                    Phase.CLEANING -> CleaningScreen(
                        freedSoFar = state.freedBytes,
                        label = state.cleanLabel
                    )

                    Phase.DONE -> DoneScreen(
                        freedBytes = state.freedBytes,
                        storage = state.storage,
                        onDone = onReset
                    )
                }
            }
        }
    }
}
