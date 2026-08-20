package com.shahriyar.nirmol

import android.content.ActivityNotFoundException
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.shahriyar.nirmol.core.Permissions
import com.shahriyar.nirmol.ui.CleanerApp
import com.shahriyar.nirmol.ui.theme.NirmolTheme
import com.shahriyar.nirmol.vm.CleanerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: CleanerViewModel by viewModels()

    private val legacyStorageLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            viewModel.refreshEnvironment()
        }

    private val settingsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            viewModel.refreshEnvironment()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            NirmolTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()

                CleanerApp(
                    state = state,
                    onScan = viewModel::startScan,
                    onCancelScan = viewModel::cancelScan,
                    onToggleCategory = viewModel::toggleCategory,
                    onExpand = viewModel::toggleExpanded,
                    onToggleFile = viewModel::toggleFile,
                    onToggleOwnCache = viewModel::setIncludeOwnCache,
                    onClean = viewModel::clean,
                    onReset = viewModel::reset,
                    onGrantUsage = { launch(Permissions.usageAccessIntent()) },
                    onGrantFiles = ::requestFileAccess,
                    onOpenApp = { pkg -> launch(Permissions.appDetailsIntent(pkg)) }
                )
            }
        }

        // Permission state can change while we are backgrounded in Settings.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.refreshEnvironment()
            }
        }
    }

    private fun requestFileAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            launch(Permissions.fileAccessIntent(this))
        } else {
            legacyStorageLauncher.launch(Permissions.legacyStoragePermissions)
        }
    }

    private fun launch(intent: android.content.Intent) {
        try {
            settingsLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "That settings screen is not available on this device", Toast.LENGTH_SHORT).show()
        }
    }
}
