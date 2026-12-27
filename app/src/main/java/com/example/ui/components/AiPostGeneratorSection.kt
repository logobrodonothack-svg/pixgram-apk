package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AiAspectRatio
import com.example.data.model.AiGenState
import com.example.data.model.AiGeneratedImage
import com.example.data.model.AiPostCard
import com.example.data.model.AiPostDateEntry
import com.example.data.model.AiPostMode
import com.example.data.model.AiPostSchedulePreset
import com.example.data.model.AiPostSeriesPlan
import com.example.data.model.AiStudioPresets
import com.example.data.model.CivilCalendarSystem
import com.example.ui.theme.PixgramTheme

@Composable
fun AiPostGeneratorControls(
    mode: AiPostMode,
    onSelectMode: (AiPostMode) -> Unit,
    aspectRatio: AiAspectRatio,
    onSelectRatio: (AiAspectRatio) -> Unit,
    prompt: String,
    onPromptChange: (String) -> Unit,
    tone: String,
    onSelectTone: (String) -> Unit,
    offsetEnabled: Boolean,
    onToggleOffset: (Boolean) -> Unit,
    calendarSystem: CivilCalendarSystem,
    onSelectCalendarSystem: (CivilCalendarSystem) -> Unit,
    schedule: List<AiPostDateEntry>,
    selectedDateIndex: Int,
    onSelectDateIndex: (Int) -> Unit,
    isBusy: Boolean,
    onGenerateSingle: () -> Unit,
    onGenerateSeries: () -> Unit,
    onCopySchedule: (String) -> Unit,
    onShareSchedule: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val offsetDays = if (offsetEnabled) AiPostSchedulePreset.DEFAULT_OFFSET_DAYS else 0
    val selectedDate = schedule.getOrNull(selectedDateIndex)
    val spanDays = AiPostSchedulePreset.totalSpanDays(calendarSystem)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.ai_post_generator_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.ink
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == AiPostMode.SINGLE,
                onClick = { onSelectMode(AiPostMode.SINGLE) },
                label = { Text(stringResource(R.string.ai_post_mode_single)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.actionBlue,
                    selectedLabelColor = palette.canvas
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("ai_post_mode_single_chip")
            )
            FilterChip(
                selected = mode == AiPostMode.HISTORICAL_SERIES,
                onClick = { onSelectMode(AiPostMode.HISTORICAL_SERIES) },
                label = { Text(stringResource(R.string.ai_post_mode_series)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.actionBlue,
                    selectedLabelColor = palette.canvas
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("ai_post_mode_series_chip")
            )
        }

        Text(
            text = stringResource(R.string.ai_aspect_ratio_label),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = palette.ink
        )
        AspectRatioSelectorRow(
            selectedRatio = aspectRatio,
            onSelectRatio = onSelectRatio,
            testTagPrefix = "ai_post"
        )

        OutlinedTextField(
            value = prompt,
            onValueChange = onPromptChange,
            label = { Text(stringResource(R.string.ai_post_prompt_label)) },
            placeholder = {
                Text(
                    stringResource(
                        if (mode == AiPostMode.SINGLE) {
                            R.string.ai_post_prompt_hint
                        } else {
                            R.string.ai_post_series_prompt_hint
                        }
                    )
                )
            },
            trailingIcon = if (prompt.isNotEmpty()) {
                {
                    IconButton(onClick = { onPromptChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.cd_clear_search)
                        )
                    }
                }
            } else null,
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_post_prompt_input")
        )

        Text(
            text = stringResource(R.string.ai_post_tone_label),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.mutedInk
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AiStudioPresets.postTones) { itemTone ->
                FilterChip(
                    selected = tone == itemTone,
                    onClick = { onSelectTone(itemTone) },
                    label = { Text(itemTone) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.ink,
                        selectedLabelColor = palette.canvas
                    ),
                    modifier = Modifier.testTag("ai_post_tone_$itemTone")
                )
            }
        }

        // Schedule card shown in both modes (required/expanded in Series mode, optional anchor date in Single mode)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceElevated,
            border = BorderStroke(0.8.dp, palette.hairline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_post_schedule_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = palette.actionBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ai_post_schedule_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                        Text(
                            text = "30 Jan 0921 → 30 May 0922 • $spanDays days span",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                    }
                    IconButton(
                        onClick = {
                            onCopySchedule(
                                AiPostSchedulePreset.formatScheduleSummary(offsetDays, calendarSystem)
                            )
                        },
                        modifier = Modifier.testTag("ai_post_copy_schedule_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.ai_copy_action),
                            tint = palette.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            onShareSchedule(
                                AiPostSchedulePreset.formatScheduleSummary(offsetDays, calendarSystem)
                            )
                        },
                        modifier = Modifier.testTag("ai_post_share_schedule_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.web_share_link_action),
                            tint = palette.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = offsetEnabled,
                        onClick = { onToggleOffset(!offsetEnabled) },
                        label = {
                            Text(
                                stringResource(
                                    if (offsetEnabled) R.string.ai_post_offset_active
                                    else R.string.ai_post_offset_off
                                )
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.actionBlue,
                            selectedLabelColor = palette.canvas
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ai_post_offset_68_chip")
                    )
                    CivilCalendarSystem.entries.forEach { system ->
                        FilterChip(
                            selected = calendarSystem == system,
                            onClick = { onSelectCalendarSystem(system) },
                            label = { Text(system.shortLabel) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ai_post_sys_${system.name.lowercase()}")
                        )
                    }
                }

                schedule.forEachIndexed { idx, entry ->
                    val isSelected = idx == selectedDateIndex && mode == AiPostMode.SINGLE
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) palette.actionBlue.copy(alpha = 0.12f)
                                else palette.canvas
                            )
                            .border(
                                width = if (isSelected) 1.dp else 0.5.dp,
                                color = if (isSelected) palette.actionBlue else palette.hairline,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectDateIndex(idx) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("ai_post_date_row_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) palette.actionBlue
                                    else palette.actionBlue.copy(alpha = 0.14f)
                                )
                        ) {
                            Text(
                                text = (idx + 1).toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) palette.canvas else palette.actionBlue
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (offsetEnabled) {
                                    "${entry.originalLabel}  →  ${entry.shiftedLabel}"
                                } else {
                                    entry.originalLabel
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = entry.activeHijriLabel +
                                    if (idx > 0) " • +${entry.daysSincePrevious}d from prev" else " • Start milestone",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (offsetEnabled) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.actionBlue.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "-68d",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.actionBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (mode == AiPostMode.SINGLE && selectedDate != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = palette.actionBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Anchor date: ${selectedDate.activeLabel} (${selectedDate.activeHijriLabel})",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedInk
                )
            }
        }

        Button(
            onClick = {
                if (mode == AiPostMode.SINGLE) onGenerateSingle() else onGenerateSeries()
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.actionBlue,
                contentColor = palette.canvas
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(
                    if (mode == AiPostMode.SINGLE) "ai_post_generate_single_button"
                    else "ai_post_generate_series_button"
                )
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    color = palette.canvas,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.ai_generating_action))
            } else {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (mode == AiPostMode.SINGLE) R.string.ai_post_generate_single_label
                        else R.string.ai_post_generate_series_label,
                        aspectRatio.label
                    )
                )
            }
        }
    }
}

@Composable
fun AiPostPreviewCard(
    postState: AiGenState<AiPostCard>,
    coverState: AiGenState<AiGeneratedImage>,
    selectedRatio: AiAspectRatio,
    onRetry: () -> Unit,
    onGenerateCover: (AiPostCard) -> Unit,
    onCopyPost: (String) -> Unit,
    onSharePost: (String, Bitmap?) -> Unit,
    onUseInComposer: (String, Bitmap?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val coverBitmap = (coverState as? AiGenState.Success)?.data?.bitmap

    when (postState) {
        AiGenState.Idle -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(0.75.dp, palette.hairline),
                modifier = modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Describe your topic or pick a milestone date above, then tap Generate to create a ready-to-publish AI post with hook, caption, hashtags, and visual prompt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        is AiGenState.Loading -> {
            AiPostStatusCard(status = postState.statusLabel, isError = false, onRetry = null)
        }
        is AiGenState.Streaming -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(0.75.dp, palette.actionBlue.copy(alpha = 0.5f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Writing ${selectedRatio.label} AI post…",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink
                        )
                    }
                    Text(
                        text = postState.partialText.take(260),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        is AiGenState.Error -> {
            AiPostStatusCard(status = postState.message, isError = true, onRetry = onRetry)
        }
        is AiGenState.Success -> {
            val post = postState.data
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(1.dp, palette.actionBlue.copy(alpha = 0.45f)),
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("ai_post_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (coverBitmap != null) {
                        Image(
                            bitmap = coverBitmap.asImageBitmap(),
                            contentDescription = post.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(post.aspectRatio.ratio.coerceIn(0.55f, 1.85f))
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = post.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink
                            )
                            val meta = listOfNotNull(
                                post.dateLabel.takeIf { it.isNotBlank() },
                                post.offsetLabel.takeIf { it.isNotBlank() && it != "No offset" },
                                post.hijriLabel.takeIf { it.isNotBlank() }
                            ).joinToString(" • ")
                            if (meta.isNotBlank()) {
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.actionBlue
                                )
                            }
                        }
                    }

                    if (post.hook.isNotBlank()) {
                        Text(
                            text = post.hook,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink
                        )
                    }
                    Text(
                        text = post.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink
                    )
                    if (post.callToAction.isNotBlank()) {
                        Text(
                            text = post.callToAction,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.actionBlue
                        )
                    }
                    if (post.hashtags.isNotEmpty()) {
                        Text(
                            text = post.formattedHashtags(),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.mutedInk
                        )
                    }
                    if (post.visualPrompt.isNotBlank()) {
                        HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                        Text(
                            text = "Visual prompt: ${post.visualPrompt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                    }

                    val coverBusy = coverState is AiGenState.Loading
                    OutlinedButton(
                        onClick = { onGenerateCover(post) },
                        enabled = !coverBusy,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ai_post_generate_cover_button")
                    ) {
                        if (coverBusy) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text((coverState as AiGenState.Loading).statusLabel)
                        } else {
                            Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.ai_post_generate_visual_label, post.aspectRatio.label))
                        }
                    }
                    if (coverState is AiGenState.Error) {
                        Text(
                            text = coverState.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TextButton(
                            onClick = { onCopyPost(post.toShareableText()) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.ai_copy_action))
                        }
                        TextButton(
                            onClick = { onSharePost(post.toShareableText(), coverBitmap) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.web_share_link_action))
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Button(
                            onClick = { onUseInComposer(post.toComposerCaption(), coverBitmap) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.actionBlue,
                                contentColor = palette.canvas
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ai_post_use_in_composer_button")
                        ) {
                            Icon(Icons.Outlined.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.ai_use_in_post))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiPostSeriesPreviewCard(
    seriesState: AiGenState<AiPostSeriesPlan>,
    onRetry: () -> Unit,
    onCopySeries: (String) -> Unit,
    onShareSeries: (String) -> Unit,
    onUsePostInComposer: (AiPostCard) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    when (seriesState) {
        AiGenState.Idle -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(0.75.dp, palette.hairline),
                modifier = modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Tap Generate 10-Post Series to write a cohesive AI post for each of the 10 dates from 30 Jan 0921 to 30 May 0922 with the -68 days offset applied.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        is AiGenState.Loading -> {
            AiPostStatusCard(status = seriesState.statusLabel, isError = false, onRetry = null)
        }
        is AiGenState.Streaming -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(0.75.dp, palette.actionBlue.copy(alpha = 0.5f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Generating 10-post series…",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink
                        )
                    }
                    Text(
                        text = seriesState.partialText.take(280),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        is AiGenState.Error -> {
            AiPostStatusCard(status = seriesState.message, isError = true, onRetry = onRetry)
        }
        is AiGenState.Success -> {
            val plan = seriesState.data
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("ai_post_series_result_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(1.dp, palette.actionBlue.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = plan.seriesTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                        if (plan.overview.isNotBlank()) {
                            Text(
                                text = plan.overview,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { onCopySeries(plan.toShareableText()) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.ai_copy_action))
                            }
                            TextButton(
                                onClick = { onShareSeries(plan.toShareableText()) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.web_share_link_action))
                            }
                        }
                    }
                }

                plan.posts.forEachIndexed { idx, post ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_post_series_item_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = palette.actionBlue.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "#${idx + 1} • ${post.dateLabel}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.actionBlue,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                if (post.hijriLabel.isNotBlank()) {
                                    Text(
                                        text = post.hijriLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.mutedInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = post.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink
                            )
                            if (post.hook.isNotBlank()) {
                                Text(
                                    text = post.hook,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink
                                )
                            }
                            Text(
                                text = post.caption,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.ink
                            )
                            if (post.hashtags.isNotEmpty()) {
                                Text(
                                    text = post.formattedHashtags(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedInk
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { onCopySeries(post.toShareableText()) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(stringResource(R.string.ai_copy_action))
                                }
                                TextButton(
                                    onClick = { onUsePostInComposer(post) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(stringResource(R.string.ai_use_in_post), color = palette.actionBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiPostStatusCard(
    status: String,
    isError: Boolean,
    onRetry: (() -> Unit)?
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
        else palette.surfaceElevated,
        border = BorderStroke(
            0.75.dp,
            if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.5f) else palette.hairline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isError) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else palette.ink,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Retry", color = palette.actionBlue)
                }
            }
        }
    }
}
