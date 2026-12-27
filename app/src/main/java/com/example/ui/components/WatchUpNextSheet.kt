package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.FeedPost
import com.example.data.model.PlaylistItemRecord
import com.example.data.model.PlaylistMediaKind
import com.example.data.model.StoryCircle
import com.example.data.model.buildMoreAndUpNextBundle
import com.example.data.model.toFeedPost
import com.example.ui.theme.PixgramTheme

@Composable
fun MediaWatchUpNextScreen(
    initialItem: PlaylistItemRecord,
    allPosts: List<FeedPost>,
    allStories: List<StoryCircle>,
    playlistQueue: List<PlaylistItemRecord> = emptyList(),
    autoplayEnabled: Boolean,
    onToggleAutoplay: (Boolean) -> Unit,
    onToggleLike: (FeedPost) -> Unit,
    onToggleSubscribe: (FeedPost) -> Unit,
    onOpenComments: (FeedPost) -> Unit,
    onSharePost: (FeedPost) -> Unit,
    onToggleWatchLater: (FeedPost) -> Unit,
    onAddToPlaylist: (PlaylistItemRecord) -> Unit,
    onRecordWatchHistory: (FeedPost) -> Unit,
    onBack: () -> Unit,
    startWithMoreExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val palette = PixgramTheme.palette
    var activeItem by remember(initialItem.compositeKey) { mutableStateOf(initialItem) }
    var isMoreExpanded by remember(initialItem.compositeKey) { mutableStateOf(startWithMoreExpanded) }
    var selectedMoreKind by remember { mutableStateOf(PlaylistMediaKind.VIDEO) }
    var customFrontQueue by remember(initialItem.compositeKey) { mutableStateOf<List<PlaylistItemRecord>>(emptyList()) }

    val livePost = remember(activeItem, allPosts) {
        allPosts.find { it.id == activeItem.id && activeItem.mediaKind != PlaylistMediaKind.STORY }
            ?: activeItem.toFeedPost()
    }

    val bundle = remember(activeItem, allPosts, allStories, playlistQueue) {
        buildMoreAndUpNextBundle(
            currentItem = activeItem,
            allPosts = allPosts,
            allStories = allStories,
            playlistQueue = playlistQueue
        )
    }

    val upNextItems = remember(bundle.upNextQueue, customFrontQueue, activeItem.compositeKey) {
        (customFrontQueue + bundle.upNextQueue)
            .filterNot { it.compositeKey == activeItem.compositeKey }
            .distinctBy { it.compositeKey }
    }

    val moreCategoryItems = when (selectedMoreKind) {
        PlaylistMediaKind.PHOTO -> bundle.morePhotos
        PlaylistMediaKind.STORY -> bundle.moreStories
        else -> bundle.moreVideos
    }

    Surface(modifier = modifier.fillMaxSize(), color = palette.canvas) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar with Back & Kind badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("watch_up_next_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.ink
                    )
                }
                PlaylistKindBadge(kind = activeItem.mediaKind)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = activeItem.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // Player Surface (matching top watch stage in reference screenshot)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(palette.ink)
            ) {
                if (activeItem.videoUrl.isNotBlank()) {
                    PixgramVideoPlayer(
                        videoUriString = activeItem.videoUrl,
                        posterImageKey = activeItem.imageKey.ifBlank { StarterShowcase.ASSET_NEON },
                        contentDescription = activeItem.title,
                        externalFallbackUrl = activeItem.externalUrl,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    PixgramMediaImage(
                        imageKey = activeItem.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                        contentDescription = activeItem.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (upNextItems.isNotEmpty() && autoplayEnabled) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.overlayScrim,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                val next = upNextItems.first()
                                activeItem = next
                                onRecordWatchHistory(next.toFeedPost())
                            }
                            .testTag("watch_skip_next_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Next",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.overlayText
                            )
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Next",
                                tint = palette.overlayText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Metadata row matching reference: "@handle  117K likes  1.2M views  date  more"
                item(key = "watch_meta_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = activeItem.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink,
                            maxLines = if (isMoreExpanded) 6 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isMoreExpanded = !isMoreExpanded }
                                .testTag("watch_more_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "@${activeItem.authorHandle}  ${formatCount(livePost.likesCount)} likes  ${formatCount(activeItem.viewsCount)} views  ${activeItem.dateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (isMoreExpanded) "less" else stringResource(R.string.more_label),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink
                            )
                        }

                        // Creator + Subscribe + Quick Actions Row (no ads / no AI Ask card)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PixgramMediaImage(
                                imageKey = activeItem.authorAvatarKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                                contentDescription = activeItem.authorHandle,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (livePost.isSubscribed) palette.surfaceElevated else palette.ink,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onToggleSubscribe(livePost) }
                                    .testTag("watch_subscribe_button")
                            ) {
                                Text(
                                    text = if (livePost.isSubscribed) {
                                        stringResource(R.string.following_action)
                                    } else {
                                        stringResource(R.string.follow_action)
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (livePost.isSubscribed) palette.ink else palette.canvas,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                            ActionPillChip(
                                icon = if (livePost.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                label = formatCount(livePost.likesCount),
                                tint = if (livePost.isLiked) palette.heartRed else palette.ink,
                                onClick = { onToggleLike(livePost) },
                                tag = "watch_like_button"
                            )
                            ActionPillChip(
                                icon = Icons.Outlined.ChatBubbleOutline,
                                label = stringResource(R.string.comments_title),
                                onClick = { onOpenComments(livePost) },
                                tag = "watch_comment_button"
                            )
                            ActionPillChip(
                                icon = Icons.AutoMirrored.Outlined.Send,
                                label = stringResource(R.string.share_action),
                                onClick = { onSharePost(livePost) },
                                tag = "watch_share_button"
                            )
                            ActionPillChip(
                                icon = Icons.AutoMirrored.Outlined.PlaylistAdd,
                                label = "Playlist",
                                onClick = { onAddToPlaylist(activeItem) },
                                tag = "watch_add_playlist_button"
                            )
                            ActionPillChip(
                                icon = if (livePost.isWatchLater) Icons.Filled.WatchLater else Icons.Outlined.Schedule,
                                label = "Later",
                                tint = if (livePost.isWatchLater) palette.actionBlue else palette.ink,
                                onClick = { onToggleWatchLater(livePost) },
                                tag = "watch_later_button"
                            )
                        }

                        AnimatedVisibility(visible = isMoreExpanded) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surfaceElevated,
                                border = BorderStroke(0.75.dp, palette.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("watch_expanded_details")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${activeItem.mediaKind.singularLabel} by @${activeItem.authorHandle}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.ink
                                    )
                                    if (activeItem.caption.isNotBlank()) {
                                        Text(
                                            text = activeItem.caption,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.ink
                                        )
                                    }
                                    Text(
                                        text = "Published: ${activeItem.dateLabel} • ${formatCount(activeItem.viewsCount)} views • ${formatCount(livePost.likesCount)} likes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.mutedInk
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                }

                // Section 1: More videos / photos / stories
                item(key = "more_media_section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.more_media_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                PlaylistMediaKind.VIDEO to "Videos (${bundle.moreVideos.size})",
                                PlaylistMediaKind.PHOTO to "Photos (${bundle.morePhotos.size})",
                                PlaylistMediaKind.STORY to "Stories (${bundle.moreStories.size})"
                            ).forEach { (kind, label) ->
                                FilterChip(
                                    selected = selectedMoreKind == kind,
                                    onClick = { selectedMoreKind = kind },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.ink,
                                        selectedLabelColor = palette.canvas
                                    ),
                                    modifier = Modifier.testTag("more_media_chip_${kind.name}")
                                )
                            }
                        }

                        if (moreCategoryItems.isEmpty()) {
                            Text(
                                text = "No more ${selectedMoreKind.pluralLabel.lowercase()} right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(moreCategoryItems, key = { "more_${it.compositeKey}" }) { item ->
                                    MoreMediaCard(
                                        item = item,
                                        onPlay = {
                                            activeItem = item
                                            onRecordWatchHistory(item.toFeedPost())
                                        },
                                        onAddToPlaylist = { onAddToPlaylist(item) }
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                }

                // Section 2: Up Next Queue Header + Autoplay toggle
                item(key = "up_next_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.up_next_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink,
                                modifier = Modifier.testTag("up_next_section_title")
                            )
                            Text(
                                text = if (playlistQueue.isNotEmpty()) {
                                    "From playlist • ${upNextItems.size} queued"
                                } else {
                                    "Recommended videos, stories & photos"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.autoplay_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.mutedInk
                            )
                            Switch(
                                checked = autoplayEnabled,
                                onCheckedChange = onToggleAutoplay,
                                modifier = Modifier.testTag("up_next_autoplay_switch")
                            )
                        }
                    }
                }

                items(upNextItems, key = { "upnext_${it.compositeKey}" }) { item ->
                    UpNextRowCard(
                        item = item,
                        onPlay = {
                            activeItem = item
                            onRecordWatchHistory(item.toFeedPost())
                        },
                        onPlayNext = {
                            customFrontQueue = listOf(item) + customFrontQueue.filterNot { it.compositeKey == item.compositeKey }
                        },
                        onAddToPlaylist = { onAddToPlaylist(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionPillChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color? = null,
    onClick: () -> Unit,
    tag: String
) {
    val palette = PixgramTheme.palette
    val iconColor = tint ?: palette.ink
    Surface(
        shape = RoundedCornerShape(50),
        color = palette.surfaceElevated,
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.ink
            )
        }
    }
}

@Composable
private fun MoreMediaCard(
    item: PlaylistItemRecord,
    onPlay: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPlay)
            .testTag("more_media_card_${item.compositeKey}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                PixgramMediaImage(
                    imageKey = item.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                PlaylistKindBadge(
                    kind = item.mediaKind,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                )
                if (item.isVideoLike) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = palette.overlayText,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(26.dp)
                            .background(palette.overlayScrim, CircleShape)
                            .padding(4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${item.authorHandle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedInk,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onAddToPlaylist) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.PlaylistAdd,
                        contentDescription = stringResource(R.string.add_to_playlist_action),
                        tint = palette.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpNextRowCard(
    item: PlaylistItemRecord,
    onPlay: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    val palette = PixgramTheme.palette
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("up_next_row_${item.compositeKey}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surfaceElevated)
        ) {
            PixgramMediaImage(
                imageKey = item.imageKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            PlaylistKindBadge(
                kind = item.mediaKind,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            )
            if (item.isVideoLike) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = palette.overlayText,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                        .background(palette.overlayScrim, CircleShape)
                        .padding(8.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PixgramMediaImage(
                imageKey = item.authorAvatarKey.ifBlank { StarterShowcase.ASSET_COFFEE },
                contentDescription = item.authorHandle,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "@${item.authorHandle} • ${formatCount(item.viewsCount)} views • ${item.dateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box {
                IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier.testTag("up_next_more_${item.compositeKey}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Options",
                        tint = palette.ink
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = palette.canvas
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.play_next_action), color = palette.ink) },
                        onClick = {
                            menuOpen = false
                            onPlayNext()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.add_to_playlist_action), color = palette.ink) },
                        onClick = {
                            menuOpen = false
                            onAddToPlaylist()
                        }
                    )
                }
            }
        }
    }
}
