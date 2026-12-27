package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.StarterShowcase
import com.example.data.model.PlaylistItemRecord
import com.example.data.model.PlaylistMediaKind
import com.example.ui.theme.PixgramTheme

enum class CreatePlaylistPickerFilter(val key: String, val label: String) {
    RECENTLY_WATCHED("recent", "Recently Watched"),
    ALL("all", "All"),
    PHOTO("photo", "Photos"),
    VIDEO("video", "Videos"),
    SHORT("short", "Shorts"),
    LIVE("live", "Go Live"),
    STORY("story", "Stories");

    fun toMediaKindOrNull(): PlaylistMediaKind? = when (this) {
        PHOTO -> PlaylistMediaKind.PHOTO
        VIDEO -> PlaylistMediaKind.VIDEO
        SHORT -> PlaylistMediaKind.SHORT
        LIVE -> PlaylistMediaKind.LIVE
        STORY -> PlaylistMediaKind.STORY
        RECENTLY_WATCHED, ALL -> null
    }
}

object CreatePlaylistFlowHelper {
    private val durationRegex = Regex("""\b(\d{1,2}:\d{2}(?::\d{2})?)\b""")

    fun formatSelectedCount(count: Int, filter: CreatePlaylistPickerFilter): String {
        val noun = when (filter) {
            CreatePlaylistPickerFilter.RECENTLY_WATCHED,
            CreatePlaylistPickerFilter.VIDEO -> if (count == 1) "video" else "videos"
            CreatePlaylistPickerFilter.PHOTO -> if (count == 1) "photo" else "photos"
            CreatePlaylistPickerFilter.SHORT -> if (count == 1) "Short" else "Shorts"
            CreatePlaylistPickerFilter.LIVE -> if (count == 1) "stream" else "streams"
            CreatePlaylistPickerFilter.STORY -> if (count == 1) "story" else "stories"
            CreatePlaylistPickerFilter.ALL -> if (count == 1) "item" else "items"
        }
        return "$count $noun selected"
    }

    fun badgeTextFor(item: PlaylistItemRecord): String {
        val match = durationRegex.find(item.dateLabel) ?: durationRegex.find(item.caption)
        if (match != null) return match.groupValues[1]
        return when (item.mediaKind) {
            PlaylistMediaKind.LIVE -> "LIVE"
            PlaylistMediaKind.SHORT -> "Short"
            PlaylistMediaKind.STORY -> "Story"
            PlaylistMediaKind.PHOTO -> "Photo"
            PlaylistMediaKind.VIDEO -> "Video"
        }
    }

    fun metaLineFor(item: PlaylistItemRecord): String {
        val viewsPart = if (item.viewsCount > 0L) "${formatCount(item.viewsCount)} views" else ""
        val datePart = item.dateLabel.trim()
        return listOf(viewsPart, datePart).filter { it.isNotBlank() }.joinToString(" • ")
    }

    fun resolveInitialKinds(selectedItems: List<PlaylistItemRecord>): List<PlaylistMediaKind> {
        if (selectedItems.isEmpty()) return PlaylistMediaKind.entries
        val distinct = selectedItems.map { it.mediaKind }.distinct()
        return PlaylistMediaKind.entries.filter { it in distinct }.ifEmpty { PlaylistMediaKind.entries }
    }
}

@Composable
fun CreatePlaylistFlowDialog(
    recentlyWatchedItems: List<PlaylistItemRecord>,
    allMediaItems: List<PlaylistItemRecord>,
    onCreatePlaylist: (
        title: String,
        description: String,
        isPublic: Boolean,
        selectedItems: List<PlaylistItemRecord>,
        includedKinds: List<PlaylistMediaKind>
    ) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        CreatePlaylistFlowScreen(
            recentlyWatchedItems = recentlyWatchedItems,
            allMediaItems = allMediaItems,
            onCreatePlaylist = onCreatePlaylist,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun CreatePlaylistFlowScreen(
    recentlyWatchedItems: List<PlaylistItemRecord>,
    allMediaItems: List<PlaylistItemRecord>,
    onCreatePlaylist: (
        title: String,
        description: String,
        isPublic: Boolean,
        selectedItems: List<PlaylistItemRecord>,
        includedKinds: List<PlaylistMediaKind>
    ) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    var step by remember { mutableIntStateOf(0) } // 0 = Add videos, 1 = New playlist details
    var activeFilter by remember(recentlyWatchedItems.size) {
        mutableStateOf(
            if (recentlyWatchedItems.isNotEmpty()) CreatePlaylistPickerFilter.RECENTLY_WATCHED
            else CreatePlaylistPickerFilter.ALL
        )
    }
    var selectedKeys by remember { mutableStateOf<List<String>>(emptyList()) }

    // Details state preserved across Back navigation between Step 1 and Step 2
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(true) }
    var selectedKinds by remember { mutableStateOf<List<PlaylistMediaKind>>(PlaylistMediaKind.entries) }
    var kindsEditedManually by remember { mutableStateOf(false) }

    val combinedPool = remember(recentlyWatchedItems, allMediaItems) {
        (recentlyWatchedItems + allMediaItems).distinctBy { it.compositeKey }
    }
    val itemByKey = remember(combinedPool) {
        combinedPool.associateBy { it.compositeKey }
    }
    val selectedItems = remember(selectedKeys, itemByKey) {
        selectedKeys.mapNotNull { itemByKey[it] }
    }

    val displayedItems = remember(activeFilter, recentlyWatchedItems, combinedPool) {
        when (activeFilter) {
            CreatePlaylistPickerFilter.RECENTLY_WATCHED -> recentlyWatchedItems.distinctBy { it.compositeKey }
            CreatePlaylistPickerFilter.ALL -> combinedPool
            else -> {
                val targetKind = activeFilter.toMediaKindOrNull()
                if (targetKind == null) combinedPool
                else combinedPool.filter { it.mediaKind == targetKind }
            }
        }
    }

    BackHandler {
        if (step == 1) step = 0 else onDismiss()
    }

    Surface(
        color = palette.canvas,
        modifier = modifier
            .fillMaxSize()
            .testTag("create_playlist_flow_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            if (step == 0) {
                AddVideosTopBar(
                    onClose = onDismiss,
                    onNext = {
                        if (!kindsEditedManually) {
                            selectedKinds = CreatePlaylistFlowHelper.resolveInitialKinds(selectedItems)
                        }
                        step = 1
                    }
                )
                HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

                // Sub-header row matching YouTube's "Recently Watched" | "0 videos selected"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (activeFilter == CreatePlaylistPickerFilter.RECENTLY_WATCHED) {
                            stringResource(R.string.create_playlist_recently_watched_label)
                        } else {
                            activeFilter.label
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = CreatePlaylistFlowHelper.formatSelectedCount(selectedKeys.size, activeFilter),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedInk,
                        modifier = Modifier.testTag("create_playlist_selected_count")
                    )
                }

                // Filter chips for Recently Watched, All, and all 5 Pixgram playlist types
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    items(CreatePlaylistPickerFilter.entries, key = { it.key }) { filter ->
                        val isSelected = activeFilter == filter
                        FilterChip(
                            selected = isSelected,
                            onClick = { activeFilter = filter },
                            label = { Text(filter.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (filter == CreatePlaylistPickerFilter.LIVE) {
                                    palette.badgeRed
                                } else {
                                    palette.ink
                                },
                                selectedLabelColor = palette.canvas
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("create_playlist_filter_${filter.key}")
                        )
                    }
                }

                if (displayedItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VideoLibrary,
                                contentDescription = null,
                                tint = palette.mutedInk,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (activeFilter == CreatePlaylistPickerFilter.RECENTLY_WATCHED) {
                                        R.string.create_playlist_empty_watched
                                    } else {
                                        R.string.create_playlist_empty_filtered
                                    }
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedInk,
                                textAlign = TextAlign.Center
                            )
                            if (activeFilter != CreatePlaylistPickerFilter.ALL && combinedPool.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { activeFilter = CreatePlaylistPickerFilter.ALL },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(stringResource(R.string.create_playlist_browse_all_action))
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(displayedItems, key = { it.compositeKey }) { item ->
                            val isChecked = selectedKeys.contains(item.compositeKey)
                            AddVideoPickerRow(
                                item = item,
                                isChecked = isChecked,
                                onToggle = {
                                    selectedKeys = if (isChecked) {
                                        selectedKeys - item.compositeKey
                                    } else {
                                        selectedKeys + item.compositeKey
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                // Step 2: New playlist details
                val canCreate = title.trim().isNotEmpty()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { step = 0 },
                        modifier = Modifier.testTag("create_playlist_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_action),
                            tint = palette.ink
                        )
                    }
                    Text(
                        text = stringResource(R.string.create_playlist_new_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    )
                    TextButton(
                        onClick = {
                            val orderedKinds = PlaylistMediaKind.entries.filter { it in selectedKinds }
                                .ifEmpty { PlaylistMediaKind.entries }
                            onCreatePlaylist(title.trim(), description.trim(), isPublic, selectedItems, orderedKinds)
                        },
                        enabled = canCreate,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(end = 4.dp)
                            .testTag("create_playlist_confirm_button")
                    ) {
                        Text(
                            text = stringResource(R.string.create_action),
                            color = if (canCreate) palette.actionBlue else palette.mutedInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Selected items preview strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(0.75.dp, palette.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlaylistAdd,
                                    contentDescription = null,
                                    tint = palette.actionBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.create_playlist_selected_preview_label, selectedItems.size),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink
                                )
                            }
                            if (selectedItems.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.create_playlist_none_selected_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(selectedItems, key = { it.compositeKey }) { picked ->
                                        Column(
                                            modifier = Modifier.width(120.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(16f / 9f)
                                                    .clip(RoundedCornerShape(8.dp))
                                            ) {
                                                PixgramMediaImage(
                                                    imageKey = picked.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                                                    contentDescription = picked.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(4.dp)
                                                        .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = CreatePlaylistFlowHelper.badgeTextFor(picked),
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                            Text(
                                                text = picked.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(80) },
                        label = { Text(stringResource(R.string.playlist_title_label)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playlist_title_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it.take(240) },
                        label = { Text(stringResource(R.string.playlist_description_label)) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playlist_description_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Privacy",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = isPublic,
                                onClick = { isPublic = true },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Public,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(stringResource(R.string.playlist_public_label)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.ink,
                                    selectedLabelColor = palette.canvas,
                                    selectedLeadingIconColor = palette.canvas
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("playlist_visibility_public")
                            )
                            FilterChip(
                                selected = !isPublic,
                                onClick = { isPublic = false },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(stringResource(R.string.playlist_private_label)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.ink,
                                    selectedLabelColor = palette.canvas,
                                    selectedLeadingIconColor = palette.canvas
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("playlist_visibility_private")
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.playlist_media_types_label),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(PlaylistMediaKind.entries, key = { it.name }) { kind ->
                                val isSelected = kind in selectedKinds
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        kindsEditedManually = true
                                        selectedKinds = if (isSelected) {
                                            if (selectedKinds.size > 1) selectedKinds - kind else selectedKinds
                                        } else {
                                            selectedKinds + kind
                                        }
                                    },
                                    label = { Text(kind.pluralLabel) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (kind == PlaylistMediaKind.LIVE) {
                                            palette.badgeRed
                                        } else {
                                            palette.actionBlue
                                        },
                                        selectedLabelColor = palette.canvas
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("playlist_kind_chip_${kind.key}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val orderedKinds = PlaylistMediaKind.entries.filter { it in selectedKinds }
                                .ifEmpty { PlaylistMediaKind.entries }
                            onCreatePlaylist(title.trim(), description.trim(), isPublic, selectedItems, orderedKinds)
                        },
                        enabled = canCreate,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.actionBlue,
                            contentColor = palette.canvas
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("create_playlist_create_pill_button")
                    ) {
                        Text(
                            text = stringResource(R.string.create_playlist_action),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddVideosTopBar(
    onClose: () -> Unit,
    onNext: () -> Unit
) {
    val palette = PixgramTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("create_playlist_close_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.close_action),
                tint = palette.ink
            )
        }
        Text(
            text = stringResource(R.string.create_playlist_add_videos_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.ink,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )
        TextButton(
            onClick = onNext,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .padding(end = 4.dp)
                .testTag("create_playlist_next_button")
        ) {
            Text(
                text = stringResource(R.string.create_playlist_next_action),
                color = palette.actionBlue,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun AddVideoPickerRow(
    item: PlaylistItemRecord,
    isChecked: Boolean,
    onToggle: () -> Unit
) {
    val palette = PixgramTheme.palette
    val badgeText = remember(item.mediaKind, item.dateLabel, item.caption) {
        CreatePlaylistFlowHelper.badgeTextFor(item)
    }
    val metaLine = remember(item.viewsCount, item.dateLabel) {
        CreatePlaylistFlowHelper.metaLineFor(item)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
            .testTag("create_playlist_row_${item.compositeKey}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 16:9 Thumbnail with duration / type badge in bottom-right corner
        Box(
            modifier = Modifier
                .width(136.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(palette.surfaceElevated)
        ) {
            PixgramMediaImage(
                imageKey = item.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            val badgeBg = if (item.mediaKind == PlaylistMediaKind.LIVE) {
                palette.badgeRed.copy(alpha = 0.92f)
            } else {
                Color.Black.copy(alpha = 0.82f)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .background(badgeBg, RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Title, author, views • date
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    lineHeight = 20.sp
                ),
                color = palette.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.authorName.ifBlank { item.authorHandle },
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (metaLine.isNotBlank()) {
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Square checkbox on the right (48.dp touch target)
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = palette.actionBlue,
                    uncheckedColor = palette.mutedInk,
                    checkmarkColor = palette.canvas
                ),
                modifier = Modifier.testTag("create_playlist_checkbox_${item.compositeKey}")
            )
        }
    }
}
