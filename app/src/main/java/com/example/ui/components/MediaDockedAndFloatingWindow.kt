package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.CloseFullscreen
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StarterShowcase
import com.example.data.model.FeedPost
import com.example.data.model.PlaylistMediaKind
import com.example.data.model.PostItem
import com.example.data.model.StoryCircle
import com.example.ui.theme.PixgramTheme
import kotlin.math.roundToInt

/**
 * Presentation mode for the 5-channel Pixgram media quick switcher
 * (Photos / Videos / Shorts / Stories / Live).
 */
enum class MediaDockMode(val key: String) {
    DOCKED_BAR("docked_bar"),
    FLOATING_WINDOW("floating_window");

    companion object {
        fun fromKey(raw: String?): MediaDockMode =
            entries.firstOrNull { it.key.equals(raw?.trim(), ignoreCase = true) } ?: DOCKED_BAR
    }
}

fun toggleDockMode(current: MediaDockMode): MediaDockMode =
    if (current == MediaDockMode.DOCKED_BAR) MediaDockMode.FLOATING_WINDOW else MediaDockMode.DOCKED_BAR

/**
 * The 5 supported media channels in both Docked bar and Floating window modes.
 */
enum class QuickMediaChannel(
    val key: String,
    val label: String,
    val playlistKind: PlaylistMediaKind
) {
    PHOTOS("photos", "Photos", PlaylistMediaKind.PHOTO),
    VIDEOS("videos", "Videos", PlaylistMediaKind.VIDEO),
    SHORTS("shorts", "Shorts", PlaylistMediaKind.SHORT),
    STORIES("stories", "Stories", PlaylistMediaKind.STORY),
    LIVE("live", "Live", PlaylistMediaKind.LIVE)
}

fun resolveNextChannel(current: QuickMediaChannel): QuickMediaChannel {
    val all = QuickMediaChannel.entries
    val idx = all.indexOf(current)
    return all[(idx + 1) % all.size]
}

fun resolveChannelAccentKind(channel: QuickMediaChannel): DuotoneAccentKind = when (channel) {
    QuickMediaChannel.PHOTOS -> DuotoneAccentKind.VIOLET
    QuickMediaChannel.VIDEOS -> DuotoneAccentKind.BLUE
    QuickMediaChannel.SHORTS -> DuotoneAccentKind.RED
    QuickMediaChannel.STORIES -> DuotoneAccentKind.MAGENTA
    QuickMediaChannel.LIVE -> DuotoneAccentKind.CORAL
}

fun resolveChannelAccentColor(channel: QuickMediaChannel, isDark: Boolean): Color =
    duotoneColorForKind(resolveChannelAccentKind(channel), isDark)

fun channelIconVector(channel: QuickMediaChannel): ImageVector = when (channel) {
    QuickMediaChannel.PHOTOS -> Icons.Outlined.PhotoLibrary
    QuickMediaChannel.VIDEOS -> Icons.Outlined.VideoLibrary
    QuickMediaChannel.SHORTS -> Icons.Outlined.SmartDisplay
    QuickMediaChannel.STORIES -> Icons.Outlined.AutoAwesomeMotion
    QuickMediaChannel.LIVE -> Icons.Outlined.Videocam
}

fun clampFloatingOffset(
    offsetX: Float,
    offsetY: Float,
    maxOffsetX: Float,
    maxOffsetY: Float
): Pair<Float, Float> {
    val safeMaxX = maxOffsetX.coerceAtLeast(0f)
    val safeMaxY = maxOffsetY.coerceAtLeast(0f)
    return offsetX.coerceIn(0f, safeMaxX) to offsetY.coerceIn(0f, safeMaxY)
}

data class MediaDockPreview(
    val channel: QuickMediaChannel,
    val title: String,
    val subtitle: String,
    val imageKey: String = "",
    val isLive: Boolean = false
)

fun buildMediaDockPreview(
    channel: QuickMediaChannel,
    posts: List<FeedPost>,
    stories: List<StoryCircle>
): MediaDockPreview = when (channel) {
    QuickMediaChannel.PHOTOS -> {
        val item = posts.firstOrNull { !it.isVideoPost } ?: posts.firstOrNull()
        MediaDockPreview(
            channel = channel,
            title = item?.caption?.takeIf { it.isNotBlank() }?.take(48) ?: "Photos Feed",
            subtitle = item?.authorHandle?.let { "@$it • Photo" } ?: "Browse creator photos",
            imageKey = item?.imageKey?.ifBlank { item.authorAvatarKey }.orEmpty()
                .ifBlank { StarterShowcase.ASSET_COFFEE }
        )
    }

    QuickMediaChannel.VIDEOS -> {
        val item = posts.firstOrNull { it.isVideoPost && it.mediaType != PostItem.MEDIA_SHORT }
            ?: posts.firstOrNull { it.isVideoPost }
            ?: posts.firstOrNull()
        MediaDockPreview(
            channel = channel,
            title = item?.caption?.takeIf { it.isNotBlank() }?.take(48) ?: "Videos Feed",
            subtitle = item?.authorHandle?.let { "@$it • Video" } ?: "Watch latest videos",
            imageKey = item?.imageKey?.ifBlank { item.authorAvatarKey }.orEmpty()
                .ifBlank { StarterShowcase.ASSET_COFFEE }
        )
    }

    QuickMediaChannel.SHORTS -> {
        val item = posts.firstOrNull { it.mediaType == PostItem.MEDIA_SHORT }
            ?: posts.firstOrNull { it.isVideoPost }
            ?: posts.firstOrNull()
        MediaDockPreview(
            channel = channel,
            title = item?.caption?.takeIf { it.isNotBlank() }?.take(48) ?: "Shorts",
            subtitle = item?.authorHandle?.let { "@$it • Short" } ?: "Swipe vertical Shorts",
            imageKey = item?.imageKey?.ifBlank { item.authorAvatarKey }.orEmpty()
                .ifBlank { StarterShowcase.ASSET_COFFEE }
        )
    }

    QuickMediaChannel.STORIES -> {
        val circle = stories.firstOrNull()
        val firstSlide = circle?.slides?.firstOrNull()
        MediaDockPreview(
            channel = channel,
            title = circle?.authorHandle?.let { "$it's Story" } ?: "Stories",
            subtitle = if (circle != null) "${circle.slides.size} story slides" else "Open 24h Stories",
            imageKey = firstSlide?.imageKey?.ifBlank { circle.authorAvatarKey }.orEmpty()
                .ifBlank { StarterShowcase.ASSET_COFFEE }
        )
    }

    QuickMediaChannel.LIVE -> {
        MediaDockPreview(
            channel = channel,
            title = "Pixgram Go Live",
            subtitle = "Camera & Screen Broadcast",
            imageKey = posts.firstOrNull()?.imageKey.orEmpty()
                .ifBlank { StarterShowcase.ASSET_COFFEE },
            isLive = true
        )
    }
}

@Composable
fun PixgramMediaBarAndFloatingHost(
    enabled: Boolean,
    mode: MediaDockMode,
    activeChannel: QuickMediaChannel,
    posts: List<FeedPost>,
    stories: List<StoryCircle>,
    bottomClearance: Dp,
    onSelectChannel: (QuickMediaChannel) -> Unit,
    onOpenChannel: (QuickMediaChannel) -> Unit,
    onChangeMode: (MediaDockMode) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = mode == MediaDockMode.DOCKED_BAR,
            enter = fadeIn() + scaleIn(initialScale = 0.96f),
            exit = fadeOut() + scaleOut(targetScale = 0.96f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 12.dp, end = 12.dp, bottom = bottomClearance)
        ) {
            PixgramDockedMediaBar(
                activeChannel = activeChannel,
                onSelectChannel = { channel ->
                    onSelectChannel(channel)
                    onOpenChannel(channel)
                },
                onPopOutFloating = { onChangeMode(MediaDockMode.FLOATING_WINDOW) }
            )
        }

        AnimatedVisibility(
            visible = mode == MediaDockMode.FLOATING_WINDOW,
            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f),
            modifier = Modifier.fillMaxSize()
        ) {
            PixgramFloatingMediaWindow(
                activeChannel = activeChannel,
                preview = remember(activeChannel, posts, stories) {
                    buildMediaDockPreview(activeChannel, posts, stories)
                },
                onSelectChannel = onSelectChannel,
                onOpenChannel = onOpenChannel,
                onDockToBar = { onChangeMode(MediaDockMode.DOCKED_BAR) },
                onClose = onDismiss
            )
        }
    }
}

@Composable
fun PixgramDockedMediaBar(
    activeChannel: QuickMediaChannel,
    onSelectChannel: (QuickMediaChannel) -> Unit,
    onPopOutFloating: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val isDark = palette.canvas.luminance() < 0.5f
    val barShape = RoundedCornerShape(20.dp)

    Surface(
        shape = barShape,
        color = palette.surfaceElevated.copy(alpha = if (isDark) 0.94f else 0.96f),
        border = BorderStroke(0.9.dp, palette.hairline),
        shadowElevation = 8.dp,
        modifier = modifier
            .widthIn(max = 580.dp)
            .fillMaxWidth()
            .testTag("pixgram_docked_media_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            QuickMediaChannel.entries.forEach { channel ->
                val isSelected = channel == activeChannel
                val accent = resolveChannelAccentColor(channel, isDark)
                val pillColor = if (isSelected) {
                    accent.copy(alpha = if (isDark) 0.24f else 0.14f)
                } else {
                    Color.Transparent
                }
                val contentTint = if (isSelected) accent else palette.mutedInk

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(pillColor)
                        .clickable { onSelectChannel(channel) }
                        .padding(horizontal = 2.dp, vertical = 5.dp)
                        .testTag("docked_media_channel_${channel.key}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(
                            imageVector = channelIconVector(channel),
                            contentDescription = channel.label,
                            tint = contentTint,
                            modifier = Modifier.size(19.dp)
                        )
                        if (channel == QuickMediaChannel.LIVE) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.badgeRed)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = channel.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Pop-out button into Floating window
            IconButton(
                onClick = onPopOutFloating,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("docked_bar_popout_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.PictureInPictureAlt,
                    contentDescription = stringResource(R.string.media_dock_open_floating_cd),
                    tint = palette.actionBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun PixgramFloatingMediaWindow(
    activeChannel: QuickMediaChannel,
    preview: MediaDockPreview,
    onSelectChannel: (QuickMediaChannel) -> Unit,
    onOpenChannel: (QuickMediaChannel) -> Unit,
    onDockToBar: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val isDark = palette.canvas.luminance() < 0.5f
    val density = LocalDensity.current

    var isMinimized by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var offsetX by remember { mutableFloatStateOf(-1f) }
    var offsetY by remember { mutableFloatStateOf(-1f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        val windowWidthDp = if (isMinimized) 216.dp else 296.dp.coerceAtMost(maxWidth)
        val windowHeightDp = if (isMinimized) 56.dp else 224.dp
        val maxOffsetX = with(density) { (maxWidth - windowWidthDp).coerceAtLeast(0.dp).toPx() }
        val maxOffsetY = with(density) { (maxHeight - windowHeightDp).coerceAtLeast(0.dp).toPx() }

        if (offsetX < 0f || offsetY < 0f) {
            offsetX = maxOffsetX
            offsetY = (maxOffsetY - with(density) { 88.dp.toPx() }).coerceAtLeast(0f)
        } else {
            val clamped = clampFloatingOffset(offsetX, offsetY, maxOffsetX, maxOffsetY)
            offsetX = clamped.first
            offsetY = clamped.second
        }

        val accent = resolveChannelAccentColor(activeChannel, isDark)
        val shape = RoundedCornerShape(if (isMinimized) 28.dp else 20.dp)

        Surface(
            shape = shape,
            color = palette.surfaceElevated.copy(alpha = if (isDark) 0.96f else 0.98f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .width(windowWidthDp)
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.30f),
                    spotColor = Color.Black.copy(alpha = 0.32f)
                )
                .pointerInput(maxOffsetX, maxOffsetY) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val clamped = clampFloatingOffset(
                            offsetX + dragAmount.x,
                            offsetY + dragAmount.y,
                            maxOffsetX,
                            maxOffsetY
                        )
                        offsetX = clamped.first
                        offsetY = clamped.second
                    }
                }
                .testTag("pixgram_floating_media_window")
        ) {
            if (isMinimized) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DuotoneIconBox(
                        icon = channelIconVector(activeChannel),
                        contentDescription = activeChannel.label,
                        accentColor = accent,
                        classicTint = accent,
                        containerSize = 36.dp,
                        iconSize = 18.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = activeChannel.label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { isMinimized = false },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("floating_window_expand_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = stringResource(R.string.media_dock_expand_cd),
                            tint = palette.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("floating_window_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close_action),
                            tint = palette.mutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header drag bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 2.dp, top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DragIndicator,
                            contentDescription = null,
                            tint = palette.mutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (preview.isLive) palette.badgeRed else accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (preview.isLive) "LIVE" else activeChannel.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (preview.isLive) Color.White else accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = onDockToBar,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("floating_window_dock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ViewAgenda,
                                contentDescription = stringResource(R.string.media_dock_switch_to_bar_cd),
                                tint = palette.actionBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { isMinimized = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("floating_window_minimize_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloseFullscreen,
                                contentDescription = stringResource(R.string.media_dock_minimize_cd),
                                tint = palette.ink,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("floating_window_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.close_action),
                                tint = palette.mutedInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Preview viewport
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .aspectRatio(16f / 7.2f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenChannel(activeChannel) }
                            .testTag("floating_window_open_surface")
                    ) {
                        PixgramMediaImage(
                            imageKey = preview.imageKey,
                            contentDescription = preview.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.12f),
                                            Color.Black.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preview.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = preview.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (activeChannel != QuickMediaChannel.PHOTOS) {
                                IconButton(
                                    onClick = { isPlaying = !isPlaying },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("floating_window_play_pause_button")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = stringResource(
                                            if (isPlaying) R.string.media_dock_pause_cd else R.string.media_dock_play_cd
                                        ),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom 5-channel switcher (Photos / Videos / Shorts / Stories / Live)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickMediaChannel.entries.forEach { channel ->
                            val isSelected = channel == activeChannel
                            val chipAccent = resolveChannelAccentColor(channel, isDark)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) chipAccent.copy(alpha = if (isDark) 0.24f else 0.14f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        onSelectChannel(channel)
                                        isPlaying = true
                                    }
                                    .padding(vertical = 4.dp)
                                    .testTag("floating_media_channel_${channel.key}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = channelIconVector(channel),
                                    contentDescription = channel.label,
                                    tint = if (isSelected) chipAccent else palette.mutedInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = channel.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) chipAccent else palette.mutedInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
