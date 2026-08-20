package com.shahriyar.nirmol.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shahriyar.nirmol.core.asShortPath
import com.shahriyar.nirmol.core.asSize
import com.shahriyar.nirmol.core.asSizeParts
import com.shahriyar.nirmol.ui.components.StorageDial
import com.shahriyar.nirmol.ui.theme.Amber
import com.shahriyar.nirmol.ui.theme.Faint
import com.shahriyar.nirmol.ui.theme.Muted
import com.shahriyar.nirmol.ui.theme.SlateEdge

@Composable
fun ScanScreen(
    usedFraction: Float,
    liveBytes: Long,
    label: String,
    appsDone: Int,
    appsTotal: Int,
    onCancel: () -> Unit
) {
    val (value, unit) = liveBytes.asSizeParts()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        StorageDial(
            usedFraction = usedFraction,
            reclaimFraction = 0f,
            scanning = true,
            value = value,
            unit = unit,
            caption = "found so far",
            modifier = Modifier.fillMaxWidth(0.82f)
        )

        Spacer(Modifier.height(28.dp))

        if (appsTotal > 0 && appsDone < appsTotal) {
            LinearProgressIndicator(
                progress = { appsDone.toFloat() / appsTotal.toFloat() },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = Amber,
                trackColor = SlateEdge
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Measuring app caches  $appsDone / $appsTotal",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        } else {
            Text(
                text = "Sweeping storage",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = label.asShortPath(),
            style = MaterialTheme.typography.bodySmall,
            color = Faint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(30.dp))

        TextButton(onClick = onCancel) {
            Text("Stop scan", color = Muted, style = MaterialTheme.typography.labelLarge)
        }
    }
}
