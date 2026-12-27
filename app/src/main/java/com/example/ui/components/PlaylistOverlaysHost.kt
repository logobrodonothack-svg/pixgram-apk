package com.example.ui.components

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.R
import com.example.data.local.AccountPreferencesStore
import com.example.data.model.FeedPost
import com.example.data.model.PlaylistItemRecord
import com.example.data.model.StoryCircle
import com.example.data.model.UserPlaylistRecord
import com.example.data.model.buildStoryItemsPool
import com.example.data.model.toPlaylistItemRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun PlaylistAndWatchOverlaysHost(
    ownerId: String,
    ownerHandle: String,
    allPosts: List<FeedPost>,
    allStories: List<StoryCircle>,
    ownedPlaylists: List<UserPlaylistRecord>,
    prefsStore: AccountPreferencesStore,
    upNextAutoplayEnabled: Boolean,
    activePlaylistDetail: Pair<UserPlaylistRecord, Boolean>?,
    onChangeActivePlaylistDetail: (Pair<UserPlaylistRecord, Boolean>?) -> Unit,
    watchUpNextState: Triple<PlaylistItemRecord, List<PlaylistItemRecord>, Boolean>?,
    onChangeWatchUpNextState: (Triple<PlaylistItemRecord, List<PlaylistItemRecord>, Boolean>?) -> Unit,
    saveToPlaylistTarget: PlaylistItemRecord?,
    onChangeSaveToPlaylistTarget: (PlaylistItemRecord?) -> Unit,
    onToggleLike: (FeedPost) -> Unit,
    onToggleSubscribe: (FeedPost) -> Unit,
    onOpenComments: (FeedPost) -> Unit,
    onSharePost: (FeedPost) -> Unit,
    onToggleWatchLater: (FeedPost) -> Unit,
    onRecordWatchHistory: (FeedPost) -> Unit,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    context: Context
) {
    val activeBundle = activePlaylistDetail
    if (activeBundle != null) {
        val (snapshot, isOwner) = activeBundle
        val livePlaylist = if (isOwner) {
            ownedPlaylists.find { it.id == snapshot.id } ?: snapshot
        } else {
            snapshot
        }
        val availableMedia = remember(allPosts, allStories) {
            (allPosts.map { it.toPlaylistItemRecord() } +
                buildStoryItemsPool(allStories)).distinctBy { it.compositeKey }
        }
        PlaylistDetailScreen(
            playlist = livePlaylist,
            isOwner = isOwner,
            availableMediaToAdd = availableMedia,
            onPlayItem = { item, queue ->
                onChangeWatchUpNextState(Triple(item, queue, false))
            },
            onAddItems = { items ->
                val count = prefsStore.addItemsToPlaylist(ownerId, livePlaylist.id, items)
                if (count > 0) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.added_to_playlist_notice, livePlaylist.title)
                        )
                    }
                }
            },
            onRemoveItem = { compositeKey ->
                prefsStore.removeItemFromPlaylist(ownerId, livePlaylist.id, compositeKey)
            },
            onMoveItem = { compositeKey, direction ->
                prefsStore.movePlaylistItem(ownerId, livePlaylist.id, compositeKey, direction)
            },
            onEditPlaylist = { title, description, isPublic ->
                prefsStore.updatePlaylist(ownerId, livePlaylist.id, title, description, isPublic)
            },
            onEditPlaylistWithKinds = { title, description, isPublic, kinds ->
                prefsStore.updatePlaylist(ownerId, livePlaylist.id, title, description, isPublic, kinds)
            },
            onDeletePlaylist = {
                prefsStore.deletePlaylist(ownerId, livePlaylist.id)
                onChangeActivePlaylistDetail(null)
            },
            onBack = { onChangeActivePlaylistDetail(null) }
        )
    }

    val currentWatchState = watchUpNextState
    if (currentWatchState != null) {
        MediaWatchUpNextScreen(
            initialItem = currentWatchState.first,
            allPosts = allPosts,
            allStories = allStories,
            playlistQueue = currentWatchState.second,
            autoplayEnabled = upNextAutoplayEnabled,
            onToggleAutoplay = prefsStore::setUpNextAutoplayEnabled,
            onToggleLike = onToggleLike,
            onToggleSubscribe = onToggleSubscribe,
            onOpenComments = onOpenComments,
            onSharePost = onSharePost,
            onToggleWatchLater = onToggleWatchLater,
            onAddToPlaylist = { item -> onChangeSaveToPlaylistTarget(item) },
            onRecordWatchHistory = onRecordWatchHistory,
            onBack = { onChangeWatchUpNextState(null) },
            startWithMoreExpanded = currentWatchState.third
        )
    }

    val currentSaveTarget = saveToPlaylistTarget
    if (currentSaveTarget != null) {
        AddToPlaylistBottomSheet(
            targetItem = currentSaveTarget,
            playlists = ownedPlaylists,
            onTogglePlaylist = { playlist, shouldAdd ->
                if (shouldAdd) {
                    prefsStore.addItemsToPlaylist(ownerId, playlist.id, listOf(currentSaveTarget))
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.added_to_playlist_notice, playlist.title)
                        )
                    }
                } else {
                    prefsStore.removeItemFromPlaylist(ownerId, playlist.id, currentSaveTarget.compositeKey)
                }
            },
            onCreatePlaylistWithItem = { title, description, isPublic ->
                val created = prefsStore.createPlaylist(
                    ownerId = ownerId,
                    ownerHandle = ownerHandle.ifBlank { "creator" },
                    title = title,
                    description = description,
                    isPublic = isPublic,
                    initialItems = listOf(currentSaveTarget)
                )
                onChangeSaveToPlaylistTarget(null)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.playlist_created_notice, created.title)
                    )
                }
            },
            onCreatePlaylistWithItemAndKinds = { title, description, isPublic, kinds ->
                val created = prefsStore.createPlaylist(
                    ownerId = ownerId,
                    ownerHandle = ownerHandle.ifBlank { "creator" },
                    title = title,
                    description = description,
                    isPublic = isPublic,
                    initialItems = listOf(currentSaveTarget),
                    includedKinds = kinds
                )
                onChangeSaveToPlaylistTarget(null)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        context.getString(R.string.playlist_created_notice, created.title)
                    )
                }
            },
            onDismiss = { onChangeSaveToPlaylistTarget(null) }
        )
    }
}
