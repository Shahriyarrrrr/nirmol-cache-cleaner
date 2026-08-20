package com.shahriyar.nirmol.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.shahriyar.nirmol.core.AppCacheEntry
import com.shahriyar.nirmol.core.CategoryResult
import com.shahriyar.nirmol.core.JunkCategory
import com.shahriyar.nirmol.core.JunkFile
import com.shahriyar.nirmol.core.asSize
import com.shahriyar.nirmol.ui.components.AppCacheRow
import com.shahriyar.nirmol.ui.components.CategoryCard
import com.shahriyar.nirmol.ui.components.SectionLabel
import com.shahriyar.nirmol.ui.theme.Amber
import com.shahriyar.nirmol.ui.theme.Faint
import com.shahriyar.nirmol.ui.theme.Ink
import com.shahriyar.nirmol.ui.theme.Muted
import com.shahriyar.nirmol.ui.theme.Slate
import com.shahriyar.nirmol.ui.theme.SlateEdge

@Composable
fun ResultScreen(
    categories: List<CategoryResult>,
    appCaches: List<AppCacheEntry>,
    ownCacheBytes: Long,
    includeOwnCache: Boolean,
    selectedCategories: Set<JunkCategory>,
    expanded: Set<JunkCategory>,
    excludedPaths: Set<String>,
    selectedBytes: Long,
    hasFileAccess: Boolean,
    selectedBytesIn: (JunkCategory) -> Long,
    onToggleCategory: (JunkCategory) -> Unit,
    onExpand: (JunkCategory) -> Unit,
    onToggleFile: (JunkFile) -> Unit,
    onToggleOwnCache: (Boolean) -> Unit,
    onOpenApp: (String) -> Unit,
    onClean: () -> Unit
) {
    val nothingToDelete = categories.isEmpty() && ownCacheBytes == 0L

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Nirmol can delete",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (nothingToDelete)
                            "Nothing loose in shared storage. Your junk is inside app sandboxes."
                        else
                            "Pick what goes. Everything here is safe to remove.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                }
            }

            if (!hasFileAccess) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Slate),
                        border = BorderStroke(1.dp, SlateEdge)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Info, null, tint = Muted, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Storage was not swept because files access is off. Only Nirmol's own cache is listed below.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted
                            )
                        }
                    }
                }
            }

            items(categories, key = { it.category.name }) { result ->
                CategoryCard(
                    result = result,
                    selected = result.category in selectedCategories,
                    expanded = result.category in expanded,
                    excludedPaths = excludedPaths,
                    selectedBytes = selectedBytesIn(result.category),
                    onToggle = { onToggleCategory(result.category) },
                    onExpand = { onExpand(result.category) },
                    onToggleFile = onToggleFile
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate),
                    border = BorderStroke(1.dp, if (includeOwnCache) Amber.copy(alpha = 0.35f) else SlateEdge)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = includeOwnCache,
                            onCheckedChange = onToggleOwnCache,
                            colors = CheckboxDefaults.colors(
                                checkedColor = Amber,
                                checkmarkColor = Color.Black,
                                uncheckedColor = Faint
                            )
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Nirmol's own cache",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "The one app cache any app is free to wipe: its own",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted
                            )
                        }
                        Text(
                            ownCacheBytes.asSize(),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                            color = if (includeOwnCache) Amber else Muted
                        )
                    }
                }
            }

            if (appCaches.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(14.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, null, tint = Faint, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(8.dp))
                            SectionLabel("Only Android can clear these", Modifier.padding(bottom = 0.dp))
                        }
                        Text(
                            text = "${appCaches.sumOf { it.cacheBytes }.asSize()} sits in app caches Nirmol is not permitted to touch. Tap any app to open its storage page, where the Clear cache button lives.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                            modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
                        )
                    }
                }

                item {
                    val largest = appCaches.maxOfOrNull { it.cacheBytes } ?: 1L
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Slate),
                        border = BorderStroke(1.dp, SlateEdge)
                    ) {
                        Column(Modifier.padding(vertical = 6.dp)) {
                            appCaches.forEach { entry ->
                                AppCacheRow(
                                    entry = entry,
                                    largest = largest,
                                    onOpen = { onOpenApp(entry.packageName) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Action bar. Fades the list out behind it so the total is always readable.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Ink, Ink)))
                .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 20.dp)
        ) {
            Button(
                onClick = onClean,
                enabled = selectedBytes > 0L,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amber,
                    contentColor = Ink,
                    disabledContainerColor = SlateEdge,
                    disabledContentColor = Faint
                )
            ) {
                Icon(Icons.Filled.DeleteSweep, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (selectedBytes > 0L) "Clean ${selectedBytes.asSize()}" else "Nothing selected",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
