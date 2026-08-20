package com.shahriyar.nirmol.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shahriyar.nirmol.core.AppCacheEntry
import com.shahriyar.nirmol.core.CategoryResult
import com.shahriyar.nirmol.core.JunkCategory
import com.shahriyar.nirmol.core.JunkFile
import com.shahriyar.nirmol.core.asShortPath
import com.shahriyar.nirmol.core.asSize
import com.shahriyar.nirmol.ui.theme.Amber
import com.shahriyar.nirmol.ui.theme.Faint
import com.shahriyar.nirmol.ui.theme.Muted
import com.shahriyar.nirmol.ui.theme.Slate
import com.shahriyar.nirmol.ui.theme.SlateEdge
import com.shahriyar.nirmol.ui.theme.SlateHigh

fun JunkCategory.icon(): ImageVector = when (this) {
    JunkCategory.CACHED_FILES -> Icons.Filled.PhotoLibrary
    JunkCategory.TEMP_FILES -> Icons.Filled.Timelapse
    JunkCategory.LOG_FILES -> Icons.Filled.Description
    JunkCategory.EMPTY_FOLDERS -> Icons.Filled.FolderOpen
    JunkCategory.LEFTOVERS -> Icons.Filled.Inventory2
    JunkCategory.APK_FILES -> Icons.Filled.Apps
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Faint,
        modifier = modifier.padding(start = 4.dp, bottom = 10.dp)
    )
}

/** A junk bucket: checkbox to include it, tap the chevron to inspect the files inside. */
@Composable
fun CategoryCard(
    result: CategoryResult,
    selected: Boolean,
    expanded: Boolean,
    excludedPaths: Set<String>,
    selectedBytes: Long,
    onToggle: () -> Unit,
    onExpand: () -> Unit,
    onToggleFile: (JunkFile) -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(250),
        label = "chevron"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Slate),
        border = BorderStroke(1.dp, if (selected) Amber.copy(alpha = 0.35f) else SlateEdge)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Amber,
                        checkmarkColor = Color.Black,
                        uncheckedColor = Faint
                    )
                )

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(SlateHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = result.category.icon(),
                        contentDescription = null,
                        tint = if (selected) Amber else Muted,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${result.count} ${if (result.count == 1) "item" else "items"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                }

                Text(
                    text = selectedBytes.asSize(),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                    color = if (selected) Amber else Muted
                )

                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Hide files" else "Show files",
                    tint = Faint,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(22.dp)
                        .rotate(chevronRotation)
                        .clickable { onExpand() }
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(240)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(120))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.45f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = result.category.blurb,
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    result.files.take(60).forEach { file ->
                        val keep = file.path !in excludedPaths
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleFile(file) }
                                .padding(vertical = 7.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (keep) Icons.Filled.CheckCircle
                                else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (keep) Amber.copy(alpha = 0.8f) else Faint,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = file.path.asShortPath(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (keep) MaterialTheme.colorScheme.onSurface else Faint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = file.size.asSize(),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = Muted
                            )
                        }
                    }

                    if (result.files.size > 60) {
                        Text(
                            text = "+ ${result.files.size - 60} more, all included",
                            style = MaterialTheme.typography.bodySmall,
                            color = Faint,
                            modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/** One installed app's cache. Read-only, so the action is a jump, not a delete. */
@Composable
fun AppCacheRow(entry: AppCacheEntry, largest: Long, onOpen: () -> Unit) {
    val fraction = if (largest <= 0L) 0f else (entry.cacheBytes.toFloat() / largest.toFloat())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onOpen() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SlateHigh),
            contentAlignment = Alignment.Center
        ) {
            if (entry.icon != null) {
                Image(
                    bitmap = entry.icon,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                Icon(Icons.Filled.Apps, null, tint = Muted, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            // Bar makes the ranking readable without reading every number.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SlateEdge)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Amber.copy(alpha = 0.75f))
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = entry.cacheBytes.asSize(),
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            color = Amber
        )
        Icon(
            imageVector = Icons.Filled.OpenInNew,
            contentDescription = "Open app storage settings",
            tint = Faint,
            modifier = Modifier.padding(start = 10.dp).size(16.dp)
        )
    }
}

/** Explains a missing permission in terms of what the user loses, then offers the fix. */
@Composable
fun PermissionCard(
    title: String,
    body: String,
    actionLabel: String,
    icon: ImageVector,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SlateHigh),
        border = BorderStroke(1.dp, Amber.copy(alpha = 0.28f))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = Amber, modifier = Modifier.size(20.dp).padding(top = 2.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(3.dp))
                Text(body, style = MaterialTheme.typography.bodySmall, color = Muted)
                TextButton(onClick = onAction, modifier = Modifier.padding(top = 2.dp)) {
                    Text(actionLabel, color = Amber, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
