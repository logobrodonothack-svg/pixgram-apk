package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.automirrored.outlined.PlaylistPlay
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StarterShowcase
import com.example.data.model.PlaylistItemRecord
import com.example.data.model.PlaylistMediaKind
import com.example.data.model.UserPlaylistRecord
import com.example.ui.theme.PixgramTheme

@Composable
fun PlaylistKindBadge(
    kind: PlaylistMediaKind,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val label = when (kind) {
        PlaylistMediaKind.PHOTO -> "Photo"
        PlaylistMediaKind.VIDEO -> "Video"
        PlaylistMediaKind.SHORT -> "Short"
        PlaylistMediaKind.LIVE -> "Go Live"
        PlaylistMediaKind.STORY -> "Story"
    }
    val tint = when (kind) {
        PlaylistMediaKind.PHOTO -> palette.mutedInk
        PlaylistMediaKind.VIDEO -> palette.actionBlue
        PlaylistMediaKind.SHORT -> palette.badgeRed
        PlaylistMediaKind.LIVE -> palette.badgeRed
        PlaylistMediaKind.STORY -> palette.heartRed
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = tint.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tint,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun CreateOrEditPlaylistDialog(
    initialTitle: String = "",
    initialDescription: String = "",
    initialIsPublic: Boolean = true,
    initialIncludedKinds: List<PlaylistMediaKind> = PlaylistMediaKind.entries,
    isEditing: Boolean = false,
    onConfirm: (title: String, description: String, isPublic: Boolean) -> Unit,
    onConfirmWithKinds: ((title: String, description: String, isPublic: Boolean, kinds: List<PlaylistMediaKind>) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = PixgramTheme.palette
    var title by remember { mutableStateOf(initialTitle) }
    var description by remember { mutableStateOf(initialDescription) }
    var isPublic by remember { mutableStateOf(initialIsPublic) }
    var selectedKinds by remember(initialIncludedKinds) {
        mutableStateOf(
            initialIncludedKinds.distinct().ifEmpty { PlaylistMediaKind.entries }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.canvas,
        title = {
            Text(
                text = stringResource(
                    if (isEditing) R.string.edit_playlist_action else R.string.create_playlist_action
                ),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_description_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        modifier = Modifier.testTag("playlist_visibility_public")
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
                        modifier = Modifier.testTag("playlist_visibility_private")
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.playlist_media_types_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.mutedInk
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PlaylistMediaKind.entries, key = { it.name }) { kind ->
                            val isSelected = kind in selectedKinds
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedKinds = if (isSelected) {
                                        if (selectedKinds.size > 1) selectedKinds - kind else selectedKinds
                                    } else {
                                        selectedKinds + kind
                                    }
                                },
                                label = { Text(kind.pluralLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (kind == PlaylistMediaKind.LIVE) palette.badgeRed else palette.actionBlue,
                                    selectedLabelColor = palette.canvas
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("playlist_kind_chip_${kind.key}")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val orderedKinds = PlaylistMediaKind.entries.filter { it in selectedKinds }
                        .ifEmpty { PlaylistMediaKind.entries }
                    if (onConfirmWithKinds != null) {
                        onConfirmWithKinds(title.trim(), description.trim(), isPublic, orderedKinds)
                    } else {
                        onConfirm(title.trim(), description.trim(), isPublic)
                    }
                },
                enabled = title.trim().isNotEmpty(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.actionBlue,
                    contentColor = palette.canvas
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("playlist_dialog_confirm_button")
            ) {
                Text(
                    text = stringResource(if (isEditing) R.string.save_action else R.string.create_action),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.cancel_action), color = palette.mutedInk)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistBottomSheet(
    targetItem: PlaylistItemRecord,
    playlists: List<UserPlaylistRecord>,
    onTogglePlaylist: (UserPlaylistRecord, Boolean) -> Unit,
    onCreatePlaylistWithItem: (title: String, description: String, isPublic: Boolean) -> Unit,
    onCreatePlaylistWithItemAndKinds: ((title: String, description: String, isPublic: Boolean, kinds: List<PlaylistMediaKind>) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = PixgramTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCreateDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.canvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PixgramMediaImage(
                    imageKey = targetItem.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                    contentDescription = targetItem.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.add_to_playlist_action),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlaylistKindBadge(kind = targetItem.mediaKind)
                        Text(
                            text = targetItem.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Button(
                onClick = { showCreateDialog = true },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.actionBlue,
                    contentColor = palette.canvas
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sheet_create_playlist_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.create_playlist_action), fontWeight = FontWeight.Bold)
            }

            if (playlists.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_playlists_yet),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        val isIncluded = playlist.items.any { it.compositeKey == targetItem.compositeKey }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(
                                width = if (isIncluded) 1.25.dp else 0.75.dp,
                                color = if (isIncluded) palette.actionBlue else palette.hairline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onTogglePlaylist(playlist, !isIncluded) }
                                .testTag("add_to_playlist_row_${playlist.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isIncluded) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isIncluded) palette.actionBlue else palette.mutedInk,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = playlist.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${playlist.totalCount} items • ${if (playlist.isPublic) "Public" else "Private"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedInk
                                    )
                                }
                                Icon(
                                    imageVector = if (playlist.isPublic) Icons.Outlined.Public else Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = palette.mutedInk,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateOrEditPlaylistDialog(
            initialIncludedKinds = (listOf(targetItem.mediaKind) + PlaylistMediaKind.entries).distinct(),
            onConfirm = { title, desc, isPublic ->
                onCreatePlaylistWithItem(title, desc, isPublic)
                showCreateDialog = false
                onDismiss()
            },
            onConfirmWithKinds = onCreatePlaylistWithItemAndKinds?.let { callback ->
                { title, desc, isPublic, kinds ->
                    callback(title, desc, isPublic, kinds)
                    showCreateDialog = false
                    onDismiss()
                }
            },
            onDismiss = { showCreateDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMediaToPlaylistPickerSheet(
    playlistTitle: String,
    existingKeys: Set<String>,
    candidateItems: List<PlaylistItemRecord>,
    onConfirmAdd: (List<PlaylistItemRecord>) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = PixgramTheme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedFilter by remember { mutableStateOf<PlaylistMediaKind?>(null) }
    var selectedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

    val filteredItems = remember(candidateItems, selectedFilter) {
        if (selectedFilter == null) candidateItems
        else candidateItems.filter { it.mediaKind == selectedFilter }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.canvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Add to $playlistTitle",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "filter_all") {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text(stringResource(R.string.filter_all)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.ink,
                                selectedLabelColor = palette.canvas
                            ),
                            modifier = Modifier.testTag("picker_filter_ALL")
                        )
                    }
                    items(PlaylistMediaKind.entries, key = { it.name }) { kind ->
                        FilterChip(
                            selected = selectedFilter == kind,
                            onClick = { selectedFilter = kind },
                            label = { Text(kind.pluralLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.ink,
                                selectedLabelColor = palette.canvas
                            ),
                            modifier = Modifier.testTag("picker_filter_${kind.name}")
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredItems, key = { it.compositeKey }) { item ->
                    val alreadyInPlaylist = existingKeys.contains(item.compositeKey)
                    val isChecked = alreadyInPlaylist || selectedKeys.contains(item.compositeKey)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(
                            width = if (selectedKeys.contains(item.compositeKey)) 1.25.dp else 0.75.dp,
                            color = if (selectedKeys.contains(item.compositeKey)) palette.actionBlue else palette.hairline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !alreadyInPlaylist) {
                                selectedKeys = if (selectedKeys.contains(item.compositeKey)) {
                                    selectedKeys - item.compositeKey
                                } else {
                                    selectedKeys + item.compositeKey
                                }
                            }
                            .testTag("picker_media_${item.compositeKey}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixgramMediaImage(
                                imageKey = item.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PlaylistKindBadge(kind = item.mediaKind)
                                    if (alreadyInPlaylist) {
                                        Text(
                                            text = "Added",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.mutedInk
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${item.authorHandle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = if (isChecked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = when {
                                    alreadyInPlaylist -> palette.mutedInk
                                    isChecked -> palette.actionBlue
                                    else -> palette.mutedInk
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Button(
                    onClick = {
                        val chosen = candidateItems.filter { selectedKeys.contains(it.compositeKey) }
                        onConfirmAdd(chosen)
                        onDismiss()
                    },
                    enabled = selectedKeys.isNotEmpty(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.actionBlue,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("picker_confirm_add_button")
                ) {
                    Text(
                        text = stringResource(R.string.add_selected_count, selectedKeys.size),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistSummaryCard(
    playlist: UserPlaylistRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("playlist_card_${playlist.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.hairline)
            ) {
                if (playlist.resolvedCoverImageKey.isNotBlank()) {
                    PixgramMediaImage(
                        imageKey = playlist.resolvedCoverImageKey,
                        contentDescription = playlist.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.PlaylistPlay,
                            contentDescription = null,
                            tint = palette.mutedInk,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = palette.overlayScrim,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                ) {
                    Text(
                        text = "${playlist.totalCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.overlayText,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = playlist.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = playlist.breakdownLabel(),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (playlist.isPublic) Icons.Outlined.Public else Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = palette.mutedInk,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${if (playlist.isPublic) "Public" else "Private"} • @${playlist.ownerHandle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: UserPlaylistRecord,
    isOwner: Boolean,
    availableMediaToAdd: List<PlaylistItemRecord>,
    onPlayItem: (item: PlaylistItemRecord, queue: List<PlaylistItemRecord>) -> Unit,
    onAddItems: (List<PlaylistItemRecord>) -> Unit,
    onRemoveItem: (compositeKey: String) -> Unit,
    onMoveItem: (compositeKey: String, direction: Int) -> Unit,
    onEditPlaylist: (title: String, description: String, isPublic: Boolean) -> Unit,
    onEditPlaylistWithKinds: ((title: String, description: String, isPublic: Boolean, kinds: List<PlaylistMediaKind>) -> Unit)? = null,
    onDeletePlaylist: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = PixgramTheme.palette
    var kindFilter by remember { mutableStateOf<PlaylistMediaKind?>(null) }
    var showAddPicker by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    val displayedItems = remember(playlist.items, kindFilter) {
        if (kindFilter == null) playlist.items
        else playlist.items.filter { it.mediaKind == kindFilter }
    }

    Surface(modifier = modifier.fillMaxSize(), color = palette.canvas) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("playlist_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.ink
                    )
                }
                Text(
                    text = playlist.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isOwner) {
                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("playlist_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.edit_playlist_action),
                            tint = palette.ink
                        )
                    }
                    IconButton(
                        onClick = {
                            onDeletePlaylist()
                            onBack()
                        },
                        modifier = Modifier.testTag("playlist_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.delete_playlist_action),
                            tint = palette.badgeRed
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "playlist_header") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (playlist.resolvedCoverImageKey.isNotBlank()) {
                                    PixgramMediaImage(
                                        imageKey = playlist.resolvedCoverImageKey,
                                        contentDescription = playlist.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Text(
                                    text = playlist.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.ink
                                )
                                if (playlist.description.isNotBlank()) {
                                    Text(
                                        text = playlist.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedInk
                                    )
                                }
                                Text(
                                    text = "${if (playlist.isPublic) "Public" else "Private"} • @${playlist.ownerHandle} • ${playlist.breakdownLabel()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mutedInk
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            playlist.items.firstOrNull()?.let { first ->
                                                onPlayItem(first, playlist.items)
                                            }
                                        },
                                        enabled = playlist.items.isNotEmpty(),
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.ink,
                                            contentColor = palette.canvas
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("playlist_play_all_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.playlist_play_all_action), fontWeight = FontWeight.Bold)
                                    }
                                    if (isOwner) {
                                        OutlinedButton(
                                            onClick = { showAddPicker = true },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("playlist_add_media_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.PlaylistAdd,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.add_media_to_playlist_action))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "playlist_filter_chips") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item(key = "all") {
                                FilterChip(
                                    selected = kindFilter == null,
                                    onClick = { kindFilter = null },
                                    label = { Text("${stringResource(R.string.filter_all)} (${playlist.totalCount})") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.ink,
                                        selectedLabelColor = palette.canvas
                                    )
                                )
                            }
                            items(PlaylistMediaKind.entries, key = { it.name }) { kind ->
                                val count = playlist.countByKind(kind)
                                FilterChip(
                                    selected = kindFilter == kind,
                                    onClick = { kindFilter = kind },
                                    label = { Text("${kind.pluralLabel} ($count)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.ink,
                                        selectedLabelColor = palette.canvas
                                    )
                                )
                            }
                        }
                    }

                    if (displayedItems.isEmpty()) {
                        item(key = "playlist_empty") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surfaceElevated,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.VideoLibrary,
                                        contentDescription = null,
                                        tint = palette.mutedInk,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.playlist_empty_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedInk
                                    )
                                }
                            }
                        }
                    } else {
                        items(displayedItems, key = { it.compositeKey }) { item ->
                            val fullIndex = playlist.items.indexOfFirst { it.compositeKey == item.compositeKey }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.surfaceElevated,
                                border = BorderStroke(0.75.dp, palette.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onPlayItem(item, playlist.items) }
                                    .testTag("playlist_item_row_${item.compositeKey}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(84.dp)
                                            .aspectRatio(16f / 10f)
                                            .clip(RoundedCornerShape(8.dp))
                                    ) {
                                        PixgramMediaImage(
                                            imageKey = item.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                                            contentDescription = item.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (item.isVideoLike) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayArrow,
                                                contentDescription = null,
                                                tint = palette.overlayText,
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .size(22.dp)
                                                    .background(palette.overlayScrim, CircleShape)
                                                    .padding(3.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        PlaylistKindBadge(kind = item.mediaKind)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = palette.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "@${item.authorHandle} • ${item.dateLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.mutedInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isOwner) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            if (fullIndex > 0) {
                                                IconButton(onClick = { onMoveItem(item.compositeKey, -1) }) {
                                                    Icon(
                                                        imageVector = Icons.Filled.KeyboardArrowUp,
                                                        contentDescription = "Move up",
                                                        tint = palette.mutedInk,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            if (fullIndex in 0 until playlist.items.lastIndex) {
                                                IconButton(onClick = { onMoveItem(item.compositeKey, 1) }) {
                                                    Icon(
                                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                                        contentDescription = "Move down",
                                                        tint = palette.mutedInk,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        IconButton(onClick = { onRemoveItem(item.compositeKey) }) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Remove from playlist",
                                                tint = palette.mutedInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPicker) {
        AddMediaToPlaylistPickerSheet(
            playlistTitle = playlist.title,
            existingKeys = playlist.items.map { it.compositeKey }.toSet(),
            candidateItems = availableMediaToAdd,
            onConfirmAdd = onAddItems,
            onDismiss = { showAddPicker = false }
        )
    }

    if (showEditDialog) {
        CreateOrEditPlaylistDialog(
            initialTitle = playlist.title,
            initialDescription = playlist.description,
            initialIsPublic = playlist.isPublic,
            initialIncludedKinds = playlist.includedKinds,
            isEditing = true,
            onConfirm = { title, desc, isPublic ->
                onEditPlaylist(title, desc, isPublic)
                showEditDialog = false
            },
            onConfirmWithKinds = onEditPlaylistWithKinds?.let { callback ->
                { title, desc, isPublic, kinds ->
                    callback(title, desc, isPublic, kinds)
                    showEditDialog = false
                }
            },
            onDismiss = { showEditDialog = false }
        )
    }
}
