package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StarterShowcase
import com.example.data.local.UploadedMusicHelper
import com.example.data.local.UploadedMusicTrack
import com.example.data.model.ImportedSoundItem
import com.example.ui.theme.PixgramTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun UploadMusicScreen(
    ownerId: String,
    defaultArtistName: String,
    editingTrack: ImportedSoundItem? = null,
    onSaveTrack: (UploadedMusicTrack) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val palette = PixgramTheme.palette
    val scope = rememberCoroutineScope()
    val soundPlayer = remember { SoundPreviewPlayer() }

    val isEditing = editingTrack != null
    var audioUri by rememberSaveable { mutableStateOf(editingTrack?.previewUrl.orEmpty()) }
    var audioFileName by rememberSaveable {
        mutableStateOf(
            if (editingTrack != null && editingTrack.previewUrl.isNotBlank()) editingTrack.title else ""
        )
    }
    var durationMs by rememberSaveable { mutableLongStateOf(editingTrack?.durationMs ?: 0L) }
    var coverImageKey by rememberSaveable { mutableStateOf(editingTrack?.artworkKey.orEmpty()) }
    var title by rememberSaveable { mutableStateOf(editingTrack?.title.orEmpty()) }
    var artist by rememberSaveable {
        mutableStateOf(editingTrack?.artistName?.ifBlank { defaultArtistName } ?: defaultArtistName)
    }
    var lyrics by rememberSaveable { mutableStateOf(editingTrack?.lyrics.orEmpty()) }

    var isEncodingCover by remember { mutableStateOf(false) }
    var isPreviewPlaying by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { soundPlayer.stop() }
    }

    val coverPresets = remember {
        listOf(
            StarterShowcase.ASSET_NEON,
            StarterShowcase.ASSET_COFFEE,
            StarterShowcase.ASSET_COAST,
            StarterShowcase.ASSET_ARCHITECTURE
        )
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val meta = readAudioMetadata(context, uri)
            audioUri = uri.toString()
            audioFileName = meta.fileName
            durationMs = meta.durationMs
            if (title.isBlank()) {
                title = UploadedMusicHelper.normalizeTitle(meta.title, meta.fileName)
            }
            if (artist.isBlank() && meta.artist.isNotBlank()) {
                artist = meta.artist
            }
            errorMessage = null
        }
    }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isEncodingCover = true
                val encoded = try {
                    withContext(Dispatchers.IO) {
                        encodePickedPhotoForFirestore(context, uri)
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Throwable) {
                    null
                } finally {
                    isEncodingCover = false
                }
                if (encoded != null) {
                    coverImageKey = encoded
                } else {
                    Toast.makeText(
                        context,
                        context.getString(R.string.photo_pick_error),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val togglePreview: () -> Unit = {
        if (isPreviewPlaying) {
            soundPlayer.stop()
            isPreviewPlaying = false
        } else {
            isPreviewPlaying = true
            soundPlayer.start(
                scope = scope,
                seedKey = title.ifBlank { "upload_preview" },
                audioUrl = audioUri,
                context = context,
                onFinished = { isPreviewPlaying = false }
            )
        }
    }

    val insertLyricTag: (String) -> Unit = { tag ->
        val prefix = if (lyrics.isBlank()) "" else "\n\n"
        lyrics = (lyrics + "$prefix$tag\n").take(UploadedMusicHelper.MAX_LYRICS_LENGTH)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("upload_music_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    soundPlayer.stop()
                    onBack()
                },
                modifier = Modifier.testTag("upload_music_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = palette.ink
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEditing) {
                        stringResource(R.string.edit_music_track_title)
                    } else {
                        stringResource(R.string.upload_music_title)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
                Text(
                    text = stringResource(R.string.upload_music_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedInk
                )
            }
            Button(
                onClick = {
                    val validationError = UploadedMusicHelper.validate(
                        title = title,
                        audioUri = audioUri,
                        isEditing = isEditing
                    )
                    if (validationError != null) {
                        errorMessage = validationError
                        return@Button
                    }
                    soundPlayer.stop()
                    val trackId = editingTrack?.soundId?.ifBlank { editingTrack.id }
                        ?: "aud_${System.currentTimeMillis()}"
                    val track = UploadedMusicTrack(
                        id = trackId,
                        ownerId = ownerId.ifBlank { "guest" },
                        title = UploadedMusicHelper.normalizeTitle(title, audioFileName),
                        artistName = artist.trim().ifBlank { defaultArtistName.ifBlank { "creator" } },
                        audioUri = audioUri,
                        fileName = audioFileName,
                        coverImageKey = coverImageKey,
                        lyrics = UploadedMusicHelper.sanitizeLyrics(lyrics),
                        durationMs = durationMs
                    )
                    onSaveTrack(track)
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.actionBlue,
                    contentColor = palette.canvas
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .padding(end = 6.dp)
                    .testTag("upload_music_save_top_button")
            ) {
                Text(
                    text = stringResource(R.string.save_action),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorMessage != null) {
                item(key = "upload_music_error") {
                    Surface(
                        color = palette.badgeRed.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, palette.badgeRed.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_music_error_banner")
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // 1. Cover Image Section (1:1 Album Art)
            item(key = "upload_cover_section") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.music_cover_image_label),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.surfaceElevated)
                            .border(1.dp, palette.hairline, RoundedCornerShape(18.dp))
                            .clickable {
                                runCatching {
                                    coverPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            }
                            .testTag("upload_music_cover_picker_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isEncodingCover) {
                            CircularProgressIndicator(color = palette.actionBlue)
                        } else if (coverImageKey.isNotBlank()) {
                            PixgramMediaImage(
                                imageKey = coverImageKey,
                                contentDescription = stringResource(R.string.music_cover_image_cd),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.58f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.change_cover_action),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoCamera,
                                    contentDescription = null,
                                    tint = palette.actionBlue,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = stringResource(R.string.add_cover_image_action),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "1:1 Cover Art",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedInk
                                )
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    coverPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("upload_music_add_cover_button")
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.add_cover_image_action))
                        }
                        if (coverImageKey.isNotBlank()) {
                            TextButton(
                                onClick = { coverImageKey = "" },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("upload_music_remove_cover_button")
                            ) {
                                Text(stringResource(R.string.remove_banner_image_action), color = palette.badgeRed)
                            }
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(coverPresets) { presetKey ->
                            val selected = coverImageKey == presetKey
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) palette.actionBlue else palette.hairline,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { coverImageKey = presetKey }
                                    .testTag("upload_music_cover_preset_$presetKey")
                            ) {
                                PixgramMediaImage(
                                    imageKey = presetKey,
                                    contentDescription = stringResource(R.string.music_cover_image_cd),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }

            // 2. Upload Audio File Section
            item(key = "upload_audio_section") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.8.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.upload_music_file_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(palette.actionBlue.copy(alpha = 0.14f))
                                    .clickable(enabled = audioUri.isNotBlank(), onClick = togglePreview)
                                    .testTag("upload_music_preview_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        audioUri.isBlank() -> Icons.Filled.AudioFile
                                        isPreviewPlaying -> Icons.Filled.Pause
                                        else -> Icons.Filled.PlayArrow
                                    },
                                    contentDescription = stringResource(R.string.preview_sound_action),
                                    tint = palette.actionBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (audioUri.isNotBlank()) {
                                        audioFileName.ifBlank { "Selected audio file" }
                                    } else {
                                        stringResource(R.string.upload_music_no_file_hint)
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val durText = UploadedMusicHelper.formatDuration(durationMs)
                                Text(
                                    text = when {
                                        audioUri.isBlank() -> "MP3, WAV, M4A, AAC, OGG"
                                        durText.isNotEmpty() -> "Duration $durText • Tap play to preview"
                                        else -> "Ready to upload • Tap play to preview"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedInk
                                )
                            }
                        }
                        Button(
                            onClick = { runCatching { audioPicker.launch(arrayOf("audio/*")) } },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.ink,
                                contentColor = palette.canvas
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("upload_music_pick_file_button")
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (audioUri.isBlank()) {
                                    stringResource(R.string.upload_music_choose_file_action)
                                } else {
                                    stringResource(R.string.upload_music_replace_file_action)
                                }
                            )
                        }
                    }
                }
            }

            // 3. Title & Artist Section
            item(key = "upload_title_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it.take(UploadedMusicHelper.MAX_TITLE_LENGTH)
                            errorMessage = null
                        },
                        label = { Text(stringResource(R.string.music_title_label)) },
                        placeholder = { Text(stringResource(R.string.music_title_hint)) },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.MusicNote, contentDescription = null)
                        },
                        trailingIcon = if (title.isNotEmpty()) {
                            {
                                IconButton(onClick = { title = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear_search))
                                }
                            }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_music_title_input")
                    )
                    OutlinedTextField(
                        value = artist,
                        onValueChange = { artist = it.take(UploadedMusicHelper.MAX_ARTIST_LENGTH) },
                        label = { Text(stringResource(R.string.music_artist_label)) },
                        placeholder = { Text(defaultArtistName.ifBlank { "Creator name" }) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_music_artist_input")
                    )
                }
            }

            // 4. Add Lyrics Section
            item(key = "upload_lyrics_section") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lyrics,
                            contentDescription = null,
                            tint = palette.actionBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.add_lyrics_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${lyrics.length} / ${UploadedMusicHelper.MAX_LYRICS_LENGTH}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val tags = listOf("[Verse 1]", "[Chorus]", "[Verse 2]", "[Bridge]", "[Outro]")
                        items(tags) { tag ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.surfaceElevated,
                                border = BorderStroke(0.8.dp, palette.hairline),
                                modifier = Modifier
                                    .clickable { insertLyricTag(tag) }
                                    .testTag("upload_music_tag_$tag")
                            ) {
                                Text(
                                    text = "+ $tag",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = palette.ink,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = lyrics,
                        onValueChange = { lyrics = it.take(UploadedMusicHelper.MAX_LYRICS_LENGTH) },
                        placeholder = { Text(stringResource(R.string.add_lyrics_hint)) },
                        minLines = 6,
                        maxLines = 14,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_music_lyrics_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val pasted = clipboard.getText()?.text.orEmpty()
                                if (pasted.isNotBlank()) {
                                    lyrics = pasted.take(UploadedMusicHelper.MAX_LYRICS_LENGTH)
                                } else {
                                    Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("upload_music_paste_lyrics_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.paste_lyrics_action))
                        }
                        if (lyrics.isNotBlank()) {
                            OutlinedButton(
                                onClick = { lyrics = "" },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("upload_music_clear_lyrics_button")
                            ) {
                                Icon(Icons.Filled.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.clear_selection_action))
                            }
                        }
                    }
                }
            }

            // 5. Primary Save & Upload Button
            item(key = "upload_submit_section") {
                Button(
                    onClick = {
                        val validationError = UploadedMusicHelper.validate(
                            title = title,
                            audioUri = audioUri,
                            isEditing = isEditing
                        )
                        if (validationError != null) {
                            errorMessage = validationError
                            return@Button
                        }
                        soundPlayer.stop()
                        val trackId = editingTrack?.soundId?.ifBlank { editingTrack.id }
                            ?: "aud_${System.currentTimeMillis()}"
                        val track = UploadedMusicTrack(
                            id = trackId,
                            ownerId = ownerId.ifBlank { "guest" },
                            title = UploadedMusicHelper.normalizeTitle(title, audioFileName),
                            artistName = artist.trim().ifBlank { defaultArtistName.ifBlank { "creator" } },
                            audioUri = audioUri,
                            fileName = audioFileName,
                            coverImageKey = coverImageKey,
                            lyrics = UploadedMusicHelper.sanitizeLyrics(lyrics),
                            durationMs = durationMs
                        )
                        onSaveTrack(track)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.actionBlue,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("upload_music_save_button")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEditing) {
                            stringResource(R.string.save_music_changes_action)
                        } else {
                            stringResource(R.string.upload_music_submit_action)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun UploadedTrackLyricsDialog(
    item: ImportedSoundItem,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onEdit: (() -> Unit)?,
    onUseTrack: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val palette = PixgramTheme.palette
    val durationText = UploadedMusicHelper.formatDuration(item.durationMs)
    val shareText = buildString {
        appendLine(item.title)
        if (item.artistName.isNotBlank()) appendLine("by ${item.artistName}")
        if (item.lyrics.isNotBlank()) {
            appendLine()
            appendLine(item.lyrics)
        }
    }.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    PixgramMediaImage(
                        imageKey = item.artworkKey.ifBlank { StarterShowcase.ASSET_NEON },
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = CircleShape,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = stringResource(R.string.preview_sound_action),
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(item.artistName.ifBlank { "Creator" })
                            if (durationText.isNotEmpty()) append(" • $durationText")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (item.lyrics.isNotBlank()) {
                    Text(
                        text = item.lyrics,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink
                    )
                } else {
                    Text(
                        text = stringResource(R.string.no_lyrics_added_yet),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.lyrics.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(shareText))
                                Toast.makeText(context, "Lyrics copied", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.ai_copy_action))
                        }
                    }
                    OutlinedButton(
                        onClick = { safeStartShareChooser(context, shareText, item.title) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.share_action))
                    }
                }
                if (onEdit != null) {
                    TextButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .align(Alignment.End)
                            .height(48.dp)
                            .testTag("track_lyrics_edit_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.edit_music_track_title))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUseTrack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.actionBlue,
                    contentColor = palette.canvas
                )
            ) {
                Text(stringResource(R.string.use_sound_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cd_close))
            }
        }
    )
}

private data class AudioFileMetadata(
    val fileName: String,
    val title: String,
    val artist: String,
    val durationMs: Long
)

private fun readAudioMetadata(context: Context, uri: Uri): AudioFileMetadata {
    val fileName = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
    }.getOrNull().orEmpty().ifBlank { "Uploaded Audio" }

    var metaTitle = ""
    var metaArtist = ""
    var durationMs = 0L
    runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE).orEmpty().trim()
            metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST).orEmpty().trim()
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } finally {
            retriever.release()
        }
    }

    return AudioFileMetadata(
        fileName = fileName,
        title = metaTitle.ifBlank { fileName.substringBeforeLast(".") },
        artist = metaArtist,
        durationMs = durationMs.coerceAtLeast(0L)
    )
}
