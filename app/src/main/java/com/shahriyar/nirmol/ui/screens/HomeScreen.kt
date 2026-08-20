package com.shahriyar.nirmol.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.shahriyar.nirmol.core.StorageSnapshot
import com.shahriyar.nirmol.core.asSize
import com.shahriyar.nirmol.core.asSizeParts
import com.shahriyar.nirmol.ui.components.PermissionCard
import com.shahriyar.nirmol.ui.components.SectionLabel
import com.shahriyar.nirmol.ui.components.StorageDial
import com.shahriyar.nirmol.ui.theme.Muted
import com.shahriyar.nirmol.ui.theme.Teal

@Composable
fun HomeScreen(
    storage: StorageSnapshot,
    hasUsageAccess: Boolean,
    hasFileAccess: Boolean,
    onScan: () -> Unit,
    onGrantUsage: () -> Unit,
    onGrantFiles: () -> Unit
) {
    val (freeValue, freeUnit) = storage.freeBytes.asSizeParts()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        StorageDial(
            usedFraction = storage.usedFraction,
            reclaimFraction = 0f,
            scanning = false,
            value = freeValue,
            unit = freeUnit,
            caption = "free of ${storage.totalBytes.asSize()}",
            modifier = Modifier.fillMaxWidth(0.82f)
        )

        Spacer(Modifier.height(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            Legend(Teal, "In use", storage.usedBytes.asSize())
            Legend(MaterialTheme.colorScheme.outline, "Free", storage.freeBytes.asSize())
        }

        Spacer(Modifier.height(28.dp))

        Button(
            onClick = onScan,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Filled.Radar, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("Scan for junk", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(28.dp))

        if (!hasUsageAccess || !hasFileAccess) {
            SectionLabel("Turn these on first", Modifier.align(Alignment.Start))

            if (!hasFileAccess) {
                PermissionCard(
                    title = "Files access",
                    body = "Without it Nirmol can only clear its own cache. With it, Nirmol finds and deletes temp files, logs, thumbnails and empty folders across your storage.",
                    actionLabel = "Allow files access",
                    icon = Icons.Filled.FolderSpecial,
                    onAction = onGrantFiles
                )
                Spacer(Modifier.height(12.dp))
            }

            if (!hasUsageAccess) {
                PermissionCard(
                    title = "Usage access",
                    body = "Lets Nirmol read how much cache each installed app is holding, so you know which ones are worth clearing. Reading only — it grants no power to delete.",
                    actionLabel = "Allow usage access",
                    icon = Icons.Filled.QueryStats,
                    onAction = onGrantUsage
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Android reserves the right to clear another app's cache for the system itself. Nirmol deletes the junk it is allowed to delete, measures the rest, and takes you straight to the switch for anything it cannot touch.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted
        )

        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun Legend(color: androidx.compose.ui.graphics.Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Canvas(Modifier.size(8.dp)) { drawCircle(color) }
        Spacer(Modifier.width(7.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = Muted)
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
