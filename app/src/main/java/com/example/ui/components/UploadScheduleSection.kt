package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ScheduledUploadHelper
import com.example.data.local.ScheduledUploadItem
import com.example.data.local.ScheduledUploadStatus
import com.example.ui.theme.PixgramTheme
import kotlin.math.roundToInt

@Composable
fun UploadScheduleCard(
    kindLabel: String,
    enabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    daysAhead: Int,
    onDaysAheadChange: (Int) -> Unit,
    hourOfDay: Int,
    onHourOfDayChange: (Int) -> Unit,
    scheduledCount: Int = 0,
    onViewScheduled: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val clampedDays = ScheduledUploadHelper.clampDays(daysAhead)
    val previewTimestamp = remember(clampedDays, hourOfDay) {
        ScheduledUploadHelper.computeScheduledAtMillis(
            nowMillis = System.currentTimeMillis(),
            daysAhead = clampedDays,
            hourOfDay = hourOfDay,
            minute = 0
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(
            width = if (enabled) 1.dp else 0.75.dp,
            color = if (enabled) palette.actionBlue.copy(alpha = 0.6f) else palette.hairline
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("upload_schedule_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = if (enabled) palette.actionBlue else palette.mutedInk,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.schedule_upload_title, kindLabel),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    Text(
                        text = stringResource(R.string.schedule_upload_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedInk
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("upload_schedule_switch")
                )
            }

            if (enabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onDaysAheadChange(ScheduledUploadHelper.clampDays(clampedDays - 1)) },
                        enabled = clampedDays > ScheduledUploadHelper.MIN_DAYS,
                        modifier = Modifier.testTag("schedule_days_minus_button")
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Decrease days")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (clampedDays == 1) "1 day ahead" else "$clampedDays days ahead",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.actionBlue
                        )
                        Text(
                            text = "Min 1 day • Max 90 days",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                    }
                    IconButton(
                        onClick = { onDaysAheadChange(ScheduledUploadHelper.clampDays(clampedDays + 1)) },
                        enabled = clampedDays < ScheduledUploadHelper.MAX_DAYS,
                        modifier = Modifier.testTag("schedule_days_plus_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Increase days")
                    }
                }

                Slider(
                    value = clampedDays.toFloat(),
                    onValueChange = { raw ->
                        onDaysAheadChange(ScheduledUploadHelper.clampDays(raw.roundToInt()))
                    },
                    valueRange = ScheduledUploadHelper.MIN_DAYS.toFloat()..ScheduledUploadHelper.MAX_DAYS.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = palette.actionBlue,
                        activeTrackColor = palette.actionBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("schedule_days_slider")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ScheduledUploadHelper.QUICK_DAY_PRESETS) { preset ->
                        FilterChip(
                            selected = clampedDays == preset,
                            onClick = { onDaysAheadChange(preset) },
                            label = { Text("${preset}d") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.actionBlue,
                                selectedLabelColor = palette.canvas
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("schedule_preset_${preset}d")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScheduledUploadHelper.QUICK_HOUR_PRESETS.forEach { presetHour ->
                        FilterChip(
                            selected = hourOfDay == presetHour,
                            onClick = { onHourOfDayChange(presetHour) },
                            label = { Text(ScheduledUploadHelper.formatHourMinute(presetHour)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.ink,
                                selectedLabelColor = palette.canvas
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("schedule_hour_$presetHour")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.actionBlue.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${ScheduledUploadHelper.formatScheduledDateTime(previewTimestamp)} (${ScheduledUploadHelper.formatDaysSummary(clampedDays)})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.actionBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            if (scheduledCount > 0 && onViewScheduled != null) {
                TextButton(
                    onClick = onViewScheduled,
                    modifier = Modifier
                        .align(Alignment.End)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("view_scheduled_uploads_button")
                ) {
                    Text(
                        text = "View scheduled ($scheduledCount)",
                        color = palette.actionBlue
                    )
                }
            }
        }
    }
}

@Composable
fun ScheduledUploadsDialog(
    items: List<ScheduledUploadItem>,
    onPublishNow: (ScheduledUploadItem) -> Unit,
    onDelete: (ScheduledUploadItem) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = PixgramTheme.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = palette.actionBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.scheduled_uploads_title))
            }
        },
        text = {
            if (items.isEmpty()) {
                Text(
                    text = stringResource(R.string.scheduled_uploads_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.canvas,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.actionBlue.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "${item.kind.label} • ${item.daysAhead}d",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = palette.actionBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = item.status.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.mutedInk
                                    )
                                }
                                Text(
                                    text = item.caption.ifBlank { "${item.kind.label} upload" },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ScheduledUploadHelper.formatScheduledDateTime(item.scheduledAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedInk
                                )
                                if (item.status == ScheduledUploadStatus.SCHEDULED) {
                                    HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(onClick = { onDelete(item) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "Cancel scheduled upload",
                                                tint = palette.mutedInk
                                            )
                                        }
                                        Button(
                                            onClick = { onPublishNow(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.actionBlue,
                                                contentColor = palette.canvas
                                            ),
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text("Publish Now")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.ok_action))
            }
        }
    )
}
