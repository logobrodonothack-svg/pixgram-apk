package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import com.example.data.StarterShowcase
import com.example.data.model.BookmarkItem
import com.example.data.model.RememberedAccount
import com.example.data.model.SearchHistoryItem
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Date
import java.util.UUID

class AccountPreferencesStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _incognitoEnabled = MutableStateFlow(prefs.getBoolean(KEY_INCOGNITO, false))
    val incognitoEnabled: StateFlow<Boolean> = _incognitoEnabled.asStateFlow()

    private val _privateAccountEnabled = MutableStateFlow(prefs.getBoolean(KEY_PRIVATE_ACCOUNT, false))
    val privateAccountEnabled: StateFlow<Boolean> = _privateAccountEnabled.asStateFlow()

    private val _pushNotificationsEnabled = MutableStateFlow(prefs.getBoolean(KEY_PUSH_NOTIFICATIONS, false))
    val pushNotificationsEnabled: StateFlow<Boolean> = _pushNotificationsEnabled.asStateFlow()

    private val _pushNotificationSound = MutableStateFlow(
        PushNotificationSoundPreset.fromKey(
            prefs.getString(KEY_PUSH_NOTIFICATION_SOUND, DEFAULT_PUSH_NOTIFICATION_SOUND)
        ).key
    )
    val pushNotificationSound: StateFlow<String> = _pushNotificationSound.asStateFlow()

    private val _notifyCreatorsEnabled = MutableStateFlow(prefs.getBoolean(KEY_NOTIFY_CREATORS, true))
    val notifyCreatorsEnabled: StateFlow<Boolean> = _notifyCreatorsEnabled.asStateFlow()

    private val _notifyInteractionsEnabled = MutableStateFlow(prefs.getBoolean(KEY_NOTIFY_INTERACTIONS, true))
    val notifyInteractionsEnabled: StateFlow<Boolean> = _notifyInteractionsEnabled.asStateFlow()

    private val _notifyShortsEnabled = MutableStateFlow(prefs.getBoolean(KEY_NOTIFY_SHORTS, true))
    val notifyShortsEnabled: StateFlow<Boolean> = _notifyShortsEnabled.asStateFlow()

    private val _notificationPromptDismissed = MutableStateFlow(prefs.getBoolean(KEY_NOTIFICATION_PROMPT_DISMISSED, false))
    val notificationPromptDismissed: StateFlow<Boolean> = _notificationPromptDismissed.asStateFlow()

    private val _rememberedAccounts = MutableStateFlow(loadAccounts())
    val rememberedAccounts: StateFlow<List<RememberedAccount>> = _rememberedAccounts.asStateFlow()

    private val _guestSearchHistory = MutableStateFlow(loadGuestSearchHistory())
    val guestSearchHistory: StateFlow<List<SearchHistoryItem>> = _guestSearchHistory.asStateFlow()

    private val _accountAppeals = MutableStateFlow(loadAccountAppeals())
    val accountAppeals: StateFlow<List<AccountAppealRecord>> = _accountAppeals.asStateFlow()

    private val _suspensionRecord = MutableStateFlow(loadSuspensionRecord())
    val suspensionRecord: StateFlow<SuspensionStatusRecord?> = _suspensionRecord.asStateFlow()

    private val _liquidGlassNavEnabled = MutableStateFlow(prefs.getBoolean(KEY_LIQUID_GLASS_NAV, true))
    val liquidGlassNavEnabled: StateFlow<Boolean> = _liquidGlassNavEnabled.asStateFlow()

    private val _duotoneIconsEnabled = MutableStateFlow(prefs.getBoolean(KEY_DUOTONE_ICONS, true))
    val duotoneIconsEnabled: StateFlow<Boolean> = _duotoneIconsEnabled.asStateFlow()

    private val _mediaDockEnabled = MutableStateFlow(prefs.getBoolean(KEY_MEDIA_DOCK_ENABLED, true))
    val mediaDockEnabled: StateFlow<Boolean> = _mediaDockEnabled.asStateFlow()

    private val _mediaDockMode = MutableStateFlow(
        prefs.getString(KEY_MEDIA_DOCK_MODE, "docked_bar") ?: "docked_bar"
    )
    val mediaDockMode: StateFlow<String> = _mediaDockMode.asStateFlow()

    private val _hideHomeTab = MutableStateFlow(prefs.getBoolean(KEY_HIDE_HOME_TAB, false))
    val hideHomeTab: StateFlow<Boolean> = _hideHomeTab.asStateFlow()

    private val _hideShortsTab = MutableStateFlow(prefs.getBoolean(KEY_HIDE_SHORTS_TAB, false))
    val hideShortsTab: StateFlow<Boolean> = _hideShortsTab.asStateFlow()

    private val _hideSubscriptionsTab = MutableStateFlow(prefs.getBoolean(KEY_HIDE_SUBSCRIPTIONS_TAB, false))
    val hideSubscriptionsTab: StateFlow<Boolean> = _hideSubscriptionsTab.asStateFlow()

    private val _hideNotificationsTab = MutableStateFlow(prefs.getBoolean(KEY_HIDE_NOTIFICATIONS_TAB, false))
    val hideNotificationsTab: StateFlow<Boolean> = _hideNotificationsTab.asStateFlow()

    private val _hideLibraryTab = MutableStateFlow(prefs.getBoolean(KEY_HIDE_LIBRARY_TAB, false))
    val hideLibraryTab: StateFlow<Boolean> = _hideLibraryTab.asStateFlow()

    private val _snoozedUpdateVersion = MutableStateFlow(
        prefs.getString(KEY_SNOOZED_UPDATE_VERSION, "") ?: ""
    )
    val snoozedUpdateVersion: StateFlow<String> = _snoozedUpdateVersion.asStateFlow()

    private val currentDeviceId: String by lazy {
        val saved = prefs.getString(KEY_CURRENT_DEVICE_ID, null)
        if (!saved.isNullOrBlank()) saved
        else {
            val generated = "dev_${UUID.randomUUID().toString().take(12)}"
            prefs.edit().putString(KEY_CURRENT_DEVICE_ID, generated).apply()
            generated
        }
    }

    private val _loginDeviceSessions = MutableStateFlow(loadLoginDeviceSessions())
    val loginDeviceSessions: StateFlow<List<LoginDeviceSession>> = _loginDeviceSessions.asStateFlow()

    private val _shortViewCounts = MutableStateFlow(loadShortViewCounts())
    val shortViewCounts: StateFlow<Map<String, Long>> = _shortViewCounts.asStateFlow()

    private val _signInDraft = MutableStateFlow(loadSignInDraft())
    val signInDraft: StateFlow<SignInDraft?> = _signInDraft.asStateFlow()

    private val _messagesBackgroundMap = MutableStateFlow(loadMessagesBackgroundMap())
    val messagesBackgroundMap: StateFlow<Map<String, String>> = _messagesBackgroundMap.asStateFlow()

    private val _messagesBackgroundDimMap = MutableStateFlow(loadMessagesBackgroundDimMap())
    val messagesBackgroundDimMap: StateFlow<Map<String, Float>> = _messagesBackgroundDimMap.asStateFlow()

    private val _mar10CoinCount = MutableStateFlow(prefs.getInt(KEY_MAR10_COINS, 0).coerceAtLeast(0))
    val mar10CoinCount: StateFlow<Int> = _mar10CoinCount.asStateFlow()

    private val _webDesktopLayoutEnabled = MutableStateFlow(prefs.getBoolean(KEY_WEB_DESKTOP_LAYOUT, true))
    val webDesktopLayoutEnabled: StateFlow<Boolean> = _webDesktopLayoutEnabled.asStateFlow()

    private val _iosHandoffSyncEnabled = MutableStateFlow(prefs.getBoolean(KEY_IOS_HANDOFF_SYNC, true))
    val iosHandoffSyncEnabled: StateFlow<Boolean> = _iosHandoffSyncEnabled.asStateFlow()

    private val _tvAutoplayEnabled = MutableStateFlow(prefs.getBoolean(KEY_TV_AUTOPLAY_ENABLED, true))
    val tvAutoplayEnabled: StateFlow<Boolean> = _tvAutoplayEnabled.asStateFlow()

    private val _dailyUploadedStoryIds = MutableStateFlow(loadDailyUploadedStoryIds())
    val dailyUploadedStoryIds: StateFlow<Map<String, Set<String>>> = _dailyUploadedStoryIds.asStateFlow()

    private val _storyUploadVerifications = MutableStateFlow(loadStoryUploadVerifications())
    val storyUploadVerifications: StateFlow<Map<String, StoryVerificationRecord>> =
        _storyUploadVerifications.asStateFlow()

    private val _communityActionTimestamps = MutableStateFlow(loadCommunityActionTimestamps())

    private val _copyrightStrikesMap = MutableStateFlow(loadCopyrightStrikesMap())
    val copyrightStrikesMap: StateFlow<Map<String, List<com.example.data.model.CopyrightStrikeRecord>>> =
        _copyrightStrikesMap.asStateFlow()

    private val _copyrightSchoolOwners = MutableStateFlow(loadCopyrightSchoolOwners())
    val copyrightSchoolOwners: StateFlow<Set<String>> = _copyrightSchoolOwners.asStateFlow()

    private val _upNextAutoplayEnabled = MutableStateFlow(prefs.getBoolean(KEY_UP_NEXT_AUTOPLAY, true))
    val upNextAutoplayEnabled: StateFlow<Boolean> = _upNextAutoplayEnabled.asStateFlow()

    private val _userPlaylistsMap = MutableStateFlow(loadUserPlaylistsMap())
    val userPlaylistsMap: StateFlow<Map<String, List<com.example.data.model.UserPlaylistRecord>>> =
        _userPlaylistsMap.asStateFlow()

    fun setUpNextAutoplayEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_UP_NEXT_AUTOPLAY, enabled).apply()
        _upNextAutoplayEnabled.value = enabled
    }

    fun playlistsForOwner(ownerId: String): List<com.example.data.model.UserPlaylistRecord> {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        return _userPlaylistsMap.value[ownerKey].orEmpty()
    }

    fun createPlaylist(
        ownerId: String,
        ownerHandle: String,
        title: String,
        description: String = "",
        isPublic: Boolean = true,
        initialItems: List<com.example.data.model.PlaylistItemRecord> = emptyList(),
        includedKinds: List<com.example.data.model.PlaylistMediaKind> = com.example.data.model.PlaylistMediaKind.entries,
        nowMillis: Long = System.currentTimeMillis()
    ): com.example.data.model.UserPlaylistRecord {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val cleanTitle = title.trim().take(80).ifEmpty { "Untitled Playlist" }
        val cleanDesc = description.trim().take(240)
        val cleanHandle = ownerHandle.removePrefix("@").trim().ifEmpty { "creator" }
        val dedupItems = initialItems.distinctBy { it.compositeKey }
        val resolvedKinds = includedKinds.distinct().ifEmpty { com.example.data.model.PlaylistMediaKind.entries }
        val record = com.example.data.model.UserPlaylistRecord(
            id = "pl_${UUID.randomUUID().toString().take(12)}",
            ownerId = ownerKey,
            ownerHandle = cleanHandle,
            title = cleanTitle,
            description = cleanDesc,
            isPublic = isPublic,
            coverImageKey = dedupItems.firstOrNull { it.imageKey.isNotBlank() }?.imageKey.orEmpty(),
            includedKinds = resolvedKinds,
            items = dedupItems,
            createdAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )
        val updatedMap = _userPlaylistsMap.value.toMutableMap()
        updatedMap[ownerKey] = listOf(record) + updatedMap[ownerKey].orEmpty()
        saveUserPlaylistsMap(updatedMap)
        _userPlaylistsMap.value = updatedMap
        return record
    }

    fun updatePlaylist(
        ownerId: String,
        playlistId: String,
        title: String,
        description: String,
        isPublic: Boolean,
        includedKinds: List<com.example.data.model.PlaylistMediaKind>? = null,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val currentList = _userPlaylistsMap.value[ownerKey].orEmpty()
        val updatedList = currentList.map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(
                    title = title.trim().take(80).ifEmpty { playlist.title },
                    description = description.trim().take(240),
                    isPublic = isPublic,
                    includedKinds = includedKinds?.distinct()?.ifEmpty { playlist.includedKinds }
                        ?: playlist.includedKinds,
                    updatedAtMillis = nowMillis
                )
            } else {
                playlist
            }
        }
        val updatedMap = _userPlaylistsMap.value.toMutableMap()
        updatedMap[ownerKey] = updatedList
        saveUserPlaylistsMap(updatedMap)
        _userPlaylistsMap.value = updatedMap
    }

    fun deletePlaylist(ownerId: String, playlistId: String) {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val updatedList = _userPlaylistsMap.value[ownerKey].orEmpty().filterNot { it.id == playlistId }
        val updatedMap = _userPlaylistsMap.value.toMutableMap()
        if (updatedList.isEmpty()) updatedMap.remove(ownerKey) else updatedMap[ownerKey] = updatedList
        saveUserPlaylistsMap(updatedMap)
        _userPlaylistsMap.value = updatedMap
    }

    fun addItemsToPlaylist(
        ownerId: String,
        playlistId: String,
        newItems: List<com.example.data.model.PlaylistItemRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        if (newItems.isEmpty()) return 0
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        var addedCount = 0
        val updatedList = _userPlaylistsMap.value[ownerKey].orEmpty().map { playlist ->
            if (playlist.id == playlistId) {
                val existingKeys = playlist.items.map { it.compositeKey }.toMutableSet()
                val toAppend = newItems.filter { existingKeys.add(it.compositeKey) }
                    .map { it.copy(addedAtMillis = nowMillis) }
                addedCount = toAppend.size
                val merged = playlist.items + toAppend
                playlist.copy(
                    items = merged,
                    coverImageKey = playlist.coverImageKey.ifBlank {
                        merged.firstOrNull { it.imageKey.isNotBlank() }?.imageKey.orEmpty()
                    },
                    updatedAtMillis = nowMillis
                )
            } else {
                playlist
            }
        }
        if (addedCount > 0) {
            val updatedMap = _userPlaylistsMap.value.toMutableMap()
            updatedMap[ownerKey] = updatedList
            saveUserPlaylistsMap(updatedMap)
            _userPlaylistsMap.value = updatedMap
        }
        return addedCount
    }

    fun removeItemFromPlaylist(
        ownerId: String,
        playlistId: String,
        compositeKey: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val updatedList = _userPlaylistsMap.value[ownerKey].orEmpty().map { playlist ->
            if (playlist.id == playlistId) {
                val remaining = playlist.items.filterNot { it.compositeKey == compositeKey }
                playlist.copy(
                    items = remaining,
                    coverImageKey = remaining.firstOrNull { it.imageKey.isNotBlank() }?.imageKey.orEmpty(),
                    updatedAtMillis = nowMillis
                )
            } else {
                playlist
            }
        }
        val updatedMap = _userPlaylistsMap.value.toMutableMap()
        updatedMap[ownerKey] = updatedList
        saveUserPlaylistsMap(updatedMap)
        _userPlaylistsMap.value = updatedMap
    }

    fun movePlaylistItem(
        ownerId: String,
        playlistId: String,
        compositeKey: String,
        direction: Int,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        if (direction == 0) return
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val updatedList = _userPlaylistsMap.value[ownerKey].orEmpty().map { playlist ->
            if (playlist.id == playlistId) {
                val mutable = playlist.items.toMutableList()
                val idx = mutable.indexOfFirst { it.compositeKey == compositeKey }
                val targetIdx = idx + if (direction > 0) 1 else -1
                if (idx >= 0 && targetIdx in mutable.indices) {
                    val moved = mutable.removeAt(idx)
                    mutable.add(targetIdx, moved)
                    playlist.copy(items = mutable, updatedAtMillis = nowMillis)
                } else {
                    playlist
                }
            } else {
                playlist
            }
        }
        val updatedMap = _userPlaylistsMap.value.toMutableMap()
        updatedMap[ownerKey] = updatedList
        saveUserPlaylistsMap(updatedMap)
        _userPlaylistsMap.value = updatedMap
    }

    private fun loadUserPlaylistsMap(): Map<String, List<com.example.data.model.UserPlaylistRecord>> {
        val raw = prefs.getString(KEY_USER_PLAYLISTS_MAP, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                val ownerKeys = root.keys()
                while (ownerKeys.hasNext()) {
                    val ownerKey = ownerKeys.next()
                    val arr = root.optJSONArray(ownerKey) ?: continue
                    val playlists = buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val id = obj.optString("id", "").trim()
                            val title = obj.optString("title", "").trim()
                            if (id.isEmpty() || title.isEmpty()) continue
                            val itemsArr = obj.optJSONArray("items")
                            val parsedItems = buildList {
                                if (itemsArr != null) {
                                    for (j in 0 until itemsArr.length()) {
                                        val itemObj = itemsArr.optJSONObject(j) ?: continue
                                        val itemId = itemObj.optString("id", "").trim()
                                        if (itemId.isEmpty()) continue
                                        add(
                                            com.example.data.model.PlaylistItemRecord(
                                                id = itemId,
                                                mediaKind = com.example.data.model.PlaylistMediaKind.fromKey(
                                                    itemObj.optString("mediaKind", "")
                                                ),
                                                title = itemObj.optString("title", ""),
                                                authorHandle = itemObj.optString("authorHandle", ""),
                                                authorName = itemObj.optString("authorName", ""),
                                                authorAvatarKey = itemObj.optString("authorAvatarKey", ""),
                                                imageKey = itemObj.optString("imageKey", ""),
                                                videoUrl = itemObj.optString("videoUrl", ""),
                                                externalSource = itemObj.optString("externalSource", ""),
                                                externalUrl = itemObj.optString("externalUrl", ""),
                                                caption = itemObj.optString("caption", ""),
                                                likesCount = itemObj.optLong("likesCount", 0L),
                                                viewsCount = itemObj.optLong("viewsCount", 0L),
                                                dateLabel = itemObj.optString("dateLabel", ""),
                                                addedAtMillis = itemObj.optLong("addedAtMillis", 0L)
                                            )
                                        )
                                    }
                                }
                            }
                            val kindsArr = obj.optJSONArray("includedKinds")
                            val parsedKinds = buildList {
                                if (kindsArr != null) {
                                    for (k in 0 until kindsArr.length()) {
                                        add(
                                            com.example.data.model.PlaylistMediaKind.fromKey(
                                                kindsArr.optString(k, "")
                                            )
                                        )
                                    }
                                }
                            }.distinct().ifEmpty { com.example.data.model.PlaylistMediaKind.entries }
                            add(
                                com.example.data.model.UserPlaylistRecord(
                                    id = id,
                                    ownerId = ownerKey,
                                    ownerHandle = obj.optString("ownerHandle", "creator"),
                                    title = title,
                                    description = obj.optString("description", ""),
                                    isPublic = obj.optBoolean("isPublic", true),
                                    coverImageKey = obj.optString("coverImageKey", ""),
                                    includedKinds = parsedKinds,
                                    items = parsedItems,
                                    createdAtMillis = obj.optLong("createdAtMillis", 0L),
                                    updatedAtMillis = obj.optLong("updatedAtMillis", 0L)
                                )
                            )
                        }
                    }
                    if (playlists.isNotEmpty()) {
                        put(ownerKey, playlists)
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveUserPlaylistsMap(
        map: Map<String, List<com.example.data.model.UserPlaylistRecord>>
    ) {
        val root = JSONObject()
        map.forEach { (ownerKey, playlists) ->
            val arr = JSONArray()
            playlists.forEach { playlist ->
                val itemsArr = JSONArray()
                playlist.items.forEach { item ->
                    itemsArr.put(
                        JSONObject().apply {
                            put("id", item.id)
                            put("mediaKind", item.mediaKind.key)
                            put("title", item.title)
                            put("authorHandle", item.authorHandle)
                            put("authorName", item.authorName)
                            put("authorAvatarKey", item.authorAvatarKey)
                            put("imageKey", item.imageKey)
                            put("videoUrl", item.videoUrl)
                            put("externalSource", item.externalSource)
                            put("externalUrl", item.externalUrl)
                            put("caption", item.caption)
                            put("likesCount", item.likesCount)
                            put("viewsCount", item.viewsCount)
                            put("dateLabel", item.dateLabel)
                            put("addedAtMillis", item.addedAtMillis)
                        }
                    )
                }
                arr.put(
                    JSONObject().apply {
                        put("id", playlist.id)
                        put("ownerHandle", playlist.ownerHandle)
                        put("title", playlist.title)
                        put("description", playlist.description)
                        put("isPublic", playlist.isPublic)
                        put("coverImageKey", playlist.coverImageKey)
                        put(
                            "includedKinds",
                            JSONArray().apply {
                                playlist.includedKinds.distinct().forEach { put(it.key) }
                            }
                        )
                        put("createdAtMillis", playlist.createdAtMillis)
                        put("updatedAtMillis", playlist.updatedAtMillis)
                        put("items", itemsArr)
                    }
                )
            }
            root.put(ownerKey, arr)
        }
        prefs.edit().putString(KEY_USER_PLAYLISTS_MAP, root.toString()).apply()
    }

    fun accountStandingFor(
        ownerId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): com.example.data.model.AccountStandingSummary {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val strikes = _copyrightStrikesMap.value[ownerKey].orEmpty()
        val schoolDone = _copyrightSchoolOwners.value.contains(ownerKey)
        return com.example.data.model.computeAccountStandingSummary(
            strikes = strikes,
            copyrightSchoolCompleted = schoolDone,
            nowMillis = nowMillis
        )
    }

    fun setCopyrightStrikeCount(
        ownerId: String,
        strikeCount: Int,
        accountIdentifier: String = "",
        nowMillis: Long = System.currentTimeMillis()
    ): com.example.data.model.AccountStandingSummary {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val clamped = strikeCount.coerceIn(0, com.example.data.model.MAX_COPYRIGHT_STRIKES)
        val nextStrikes = com.example.data.model.buildDefaultCopyrightStrikesForCount(
            count = clamped,
            nowMillis = nowMillis
        )
        val updatedMap = _copyrightStrikesMap.value.toMutableMap()
        if (nextStrikes.isEmpty()) {
            updatedMap.remove(ownerKey)
        } else {
            updatedMap[ownerKey] = nextStrikes
        }
        saveCopyrightStrikesMap(updatedMap)
        _copyrightStrikesMap.value = updatedMap

        if (clamped >= com.example.data.model.MAX_COPYRIGHT_STRIKES) {
            ensureSuspensionRecorded(accountIdentifier.ifBlank { ownerKey })
        } else {
            clearSuspensionRecord()
        }
        return accountStandingFor(ownerId, nowMillis)
    }

    fun submitCopyrightCounterNotification(
        ownerId: String,
        strikeId: String,
        explanation: String
    ): com.example.data.model.AccountStandingSummary {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val cleanNote = explanation.trim().take(400)
        val current = _copyrightStrikesMap.value[ownerKey].orEmpty()
        val updatedList = current.map { strike ->
            if (strike.id == strikeId) {
                strike.copy(
                    status = com.example.data.model.CopyrightStrikeResolutionState.COUNTER_NOTIFICATION_PENDING,
                    counterNotificationNote = cleanNote
                )
            } else {
                strike
            }
        }
        val updatedMap = _copyrightStrikesMap.value.toMutableMap()
        updatedMap[ownerKey] = updatedList
        saveCopyrightStrikesMap(updatedMap)
        _copyrightStrikesMap.value = updatedMap
        return accountStandingFor(ownerId)
    }

    fun resolveCopyrightStrike(
        ownerId: String,
        strikeId: String
    ): com.example.data.model.AccountStandingSummary {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val current = _copyrightStrikesMap.value[ownerKey].orEmpty()
        val updatedList = current
            .filterNot { it.id == strikeId }
            .mapIndexed { idx, item -> item.copy(strikeNumber = idx + 1) }
        val updatedMap = _copyrightStrikesMap.value.toMutableMap()
        if (updatedList.isEmpty()) {
            updatedMap.remove(ownerKey)
        } else {
            updatedMap[ownerKey] = updatedList
        }
        saveCopyrightStrikesMap(updatedMap)
        _copyrightStrikesMap.value = updatedMap

        val summary = accountStandingFor(ownerId)
        if (!summary.isSuspended) {
            clearSuspensionRecord()
        }
        return summary
    }

    fun markCopyrightSchoolCompleted(ownerId: String, completed: Boolean = true) {
        val ownerKey = normalizeBackgroundOwnerKey(ownerId)
        val updated = _copyrightSchoolOwners.value.toMutableSet()
        if (completed) {
            updated.add(ownerKey)
        } else {
            updated.remove(ownerKey)
        }
        saveCopyrightSchoolOwners(updated)
        _copyrightSchoolOwners.value = updated
    }

    private fun loadCopyrightStrikesMap(): Map<String, List<com.example.data.model.CopyrightStrikeRecord>> {
        val raw = prefs.getString(KEY_COPYRIGHT_STRIKES_MAP, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val ownerKey = keys.next()
                    val arr = obj.optJSONArray(ownerKey) ?: continue
                    val list = buildList {
                        for (i in 0 until arr.length()) {
                            val item = arr.optJSONObject(i) ?: continue
                            val id = item.optString("id", "").trim()
                            if (id.isNotEmpty()) {
                                add(
                                    com.example.data.model.CopyrightStrikeRecord(
                                        id = id,
                                        strikeNumber = item.optInt("strikeNumber", i + 1),
                                        claimantName = item.optString("claimantName", ""),
                                        contentTitle = item.optString("contentTitle", ""),
                                        mediaKind = item.optString("mediaKind", "Video"),
                                        policyDetail = item.optString("policyDetail", ""),
                                        issuedAtMillis = item.optLong("issuedAtMillis", 0L),
                                        expiresAtMillis = item.optLong("expiresAtMillis", 0L),
                                        status = com.example.data.model.CopyrightStrikeResolutionState.fromKey(
                                            item.optString("status", "")
                                        ),
                                        counterNotificationNote = item.optString("counterNotificationNote", "")
                                    )
                                )
                            }
                        }
                    }
                    if (list.isNotEmpty()) {
                        put(ownerKey, list)
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveCopyrightStrikesMap(
        map: Map<String, List<com.example.data.model.CopyrightStrikeRecord>>
    ) {
        val obj = JSONObject()
        map.forEach { (ownerKey, list) ->
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("strikeNumber", item.strikeNumber)
                        put("claimantName", item.claimantName)
                        put("contentTitle", item.contentTitle)
                        put("mediaKind", item.mediaKind)
                        put("policyDetail", item.policyDetail)
                        put("issuedAtMillis", item.issuedAtMillis)
                        put("expiresAtMillis", item.expiresAtMillis)
                        put("status", item.status.name)
                        put("counterNotificationNote", item.counterNotificationNote)
                    }
                )
            }
            obj.put(ownerKey, arr)
        }
        prefs.edit().putString(KEY_COPYRIGHT_STRIKES_MAP, obj.toString()).apply()
    }

    private fun loadCopyrightSchoolOwners(): Set<String> {
        val raw = prefs.getString(KEY_COPYRIGHT_SCHOOL_OWNERS, null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i, "").trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        }.getOrDefault(emptySet())
    }

    private fun saveCopyrightSchoolOwners(owners: Set<String>) {
        val arr = JSONArray()
        owners.forEach { arr.put(it) }
        prefs.edit().putString(KEY_COPYRIGHT_SCHOOL_OWNERS, arr.toString()).apply()
    }

    fun getRecentCommunityActionTimestamps(
        userId: String,
        kind: com.example.data.model.CommunityActionKind,
        nowMillis: Long = System.currentTimeMillis()
    ): List<Long> {
        val bucketKey = communityActionBucketKey(userId, kind)
        return com.example.data.model.pruneCommunityActionTimestamps(
            timestampsMillis = _communityActionTimestamps.value[bucketKey].orEmpty(),
            nowMillis = nowMillis
        )
    }

    fun recordCommunityAction(
        userId: String,
        kind: com.example.data.model.CommunityActionKind,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val bucketKey = communityActionBucketKey(userId, kind)
        val updated = _communityActionTimestamps.value.mapValues { (_, list) ->
            com.example.data.model.pruneCommunityActionTimestamps(list, nowMillis)
        }.filterValues { it.isNotEmpty() }.toMutableMap()
        val nextList = (updated[bucketKey].orEmpty() + nowMillis)
            .takeLast(com.example.data.model.VERIFIED_COMMUNITY_ACTION_LIMIT + 5)
        updated[bucketKey] = nextList
        saveCommunityActionTimestamps(updated)
        _communityActionTimestamps.value = updated
    }

    private fun communityActionBucketKey(
        userId: String,
        kind: com.example.data.model.CommunityActionKind
    ): String = "${normalizeBackgroundOwnerKey(userId)}|${kind.name}"

    fun getLocalStoryUploadedIdsToday(
        userId: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Set<String> {
        val bucketKey = storyDailyBucketKey(userId, nowMillis)
        return _dailyUploadedStoryIds.value[bucketKey].orEmpty()
    }

    fun recordStoryUploadedToday(
        userId: String,
        storyIds: List<String>,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val cleanIds = storyIds.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanIds.isEmpty()) return
        val bucketKey = storyDailyBucketKey(userId, nowMillis)
        val todaySuffix = "|${com.example.data.model.formatLocalDateKey(nowMillis)}"
        val ownerPrefix = "${normalizeBackgroundOwnerKey(userId)}|"
        // Prune stale previous-day buckets for this user while retaining today's bucket
        val updated = _dailyUploadedStoryIds.value
            .filterKeys { key -> !key.startsWith(ownerPrefix) || key.endsWith(todaySuffix) }
            .toMutableMap()
        val currentIds = updated[bucketKey].orEmpty()
        updated[bucketKey] = currentIds + cleanIds
        saveDailyUploadedStoryIds(updated)
        _dailyUploadedStoryIds.value = updated
    }

    fun isStoryUploadVerified(userId: String): Boolean {
        val key = normalizeBackgroundOwnerKey(userId)
        return _storyUploadVerifications.value.containsKey(key)
    }

    fun markStoryUploadVerified(
        userId: String,
        method: String,
        contactValue: String,
        verifiedAtMillis: Long = System.currentTimeMillis()
    ) {
        val key = normalizeBackgroundOwnerKey(userId)
        val cleanMethod = com.example.data.model.normalizeVerificationMethod(method)
        val cleanContact = contactValue.trim().take(120)
        if (cleanContact.isEmpty()) return
        val updated = _storyUploadVerifications.value.toMutableMap()
        updated[key] = StoryVerificationRecord(
            method = cleanMethod,
            contactValue = cleanContact,
            verifiedAtMillis = verifiedAtMillis
        )
        saveStoryUploadVerifications(updated)
        _storyUploadVerifications.value = updated
    }

    private fun storyDailyBucketKey(userId: String, nowMillis: Long): String =
        "${normalizeBackgroundOwnerKey(userId)}|${com.example.data.model.formatLocalDateKey(nowMillis)}"

    private fun loadDailyUploadedStoryIds(): Map<String, Set<String>> {
        val raw = prefs.getString(KEY_DAILY_UPLOADED_STORY_IDS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val bucket = keys.next()
                    val arr = obj.optJSONArray(bucket) ?: continue
                    val ids = buildSet {
                        for (i in 0 until arr.length()) {
                            val id = arr.optString(i, "").trim()
                            if (id.isNotEmpty()) add(id)
                        }
                    }
                    if (bucket.isNotBlank() && ids.isNotEmpty()) {
                        put(bucket, ids)
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveDailyUploadedStoryIds(buckets: Map<String, Set<String>>) {
        val obj = JSONObject()
        buckets.forEach { (bucket, ids) ->
            if (ids.isNotEmpty()) {
                val arr = JSONArray()
                ids.forEach { arr.put(it) }
                obj.put(bucket, arr)
            }
        }
        prefs.edit().putString(KEY_DAILY_UPLOADED_STORY_IDS, obj.toString()).apply()
    }

    private fun loadStoryUploadVerifications(): Map<String, StoryVerificationRecord> {
        val raw = prefs.getString(KEY_STORY_UPLOAD_VERIFICATIONS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val userKey = keys.next()
                    val recObj = obj.optJSONObject(userKey) ?: continue
                    val contact = recObj.optString("contactValue", "").trim()
                    if (userKey.isNotBlank() && contact.isNotEmpty()) {
                        put(
                            userKey,
                            StoryVerificationRecord(
                                method = com.example.data.model.normalizeVerificationMethod(
                                    recObj.optString("method", "email")
                                ),
                                contactValue = contact,
                                verifiedAtMillis = recObj.optLong("verifiedAtMillis", 0L)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveStoryUploadVerifications(records: Map<String, StoryVerificationRecord>) {
        val obj = JSONObject()
        records.forEach { (userKey, record) ->
            obj.put(
                userKey,
                JSONObject().apply {
                    put("method", record.method)
                    put("contactValue", record.contactValue)
                    put("verifiedAtMillis", record.verifiedAtMillis)
                }
            )
        }
        prefs.edit().putString(KEY_STORY_UPLOAD_VERIFICATIONS, obj.toString()).apply()
    }

    private fun loadCommunityActionTimestamps(): Map<String, List<Long>> {
        val raw = prefs.getString(KEY_COMMUNITY_ACTION_TIMESTAMPS, null) ?: return emptyMap()
        val now = System.currentTimeMillis()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val bucket = keys.next()
                    val arr = obj.optJSONArray(bucket) ?: continue
                    val rawTimes = buildList {
                        for (i in 0 until arr.length()) {
                            val ts = arr.optLong(i, 0L)
                            if (ts > 0L) add(ts)
                        }
                    }
                    val pruned = com.example.data.model.pruneCommunityActionTimestamps(rawTimes, now)
                    if (bucket.isNotBlank() && pruned.isNotEmpty()) {
                        put(bucket, pruned)
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveCommunityActionTimestamps(buckets: Map<String, List<Long>>) {
        val obj = JSONObject()
        buckets.forEach { (bucket, list) ->
            if (list.isNotEmpty()) {
                val arr = JSONArray()
                list.forEach { arr.put(it) }
                obj.put(bucket, arr)
            }
        }
        prefs.edit().putString(KEY_COMMUNITY_ACTION_TIMESTAMPS, obj.toString()).apply()
    }

    fun setWebDesktopLayoutEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WEB_DESKTOP_LAYOUT, enabled).apply()
        _webDesktopLayoutEnabled.value = enabled
    }

    fun setIosHandoffSyncEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IOS_HANDOFF_SYNC, enabled).apply()
        _iosHandoffSyncEnabled.value = enabled
    }

    fun setTvAutoplayEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TV_AUTOPLAY_ENABLED, enabled).apply()
        _tvAutoplayEnabled.value = enabled
    }

    fun getMessagesBackground(ownerId: String): String {
        val key = normalizeBackgroundOwnerKey(ownerId)
        return _messagesBackgroundMap.value[key].orEmpty()
    }

    fun setMessagesBackground(ownerId: String, backgroundKey: String) {
        val key = normalizeBackgroundOwnerKey(ownerId)
        val cleanBg = backgroundKey.trim().take(500)
        val updated = _messagesBackgroundMap.value.toMutableMap()
        if (cleanBg.isEmpty()) {
            updated.remove(key)
        } else {
            updated[key] = cleanBg
        }
        val json = JSONObject()
        updated.forEach { (k, v) -> json.put(k, v) }
        prefs.edit().putString(KEY_MESSAGES_BG_MAP, json.toString()).apply()
        _messagesBackgroundMap.value = updated
    }

    fun getMessagesBackgroundDim(ownerId: String): Float {
        val key = normalizeBackgroundOwnerKey(ownerId)
        return _messagesBackgroundDimMap.value[key] ?: DEFAULT_MESSAGES_BG_DIM
    }

    fun setMessagesBackgroundDim(ownerId: String, dimAlpha: Float) {
        val key = normalizeBackgroundOwnerKey(ownerId)
        val clamped = dimAlpha.coerceIn(0.15f, 0.78f)
        val updated = _messagesBackgroundDimMap.value.toMutableMap()
        updated[key] = clamped
        val json = JSONObject()
        updated.forEach { (k, v) -> json.put(k, v.toDouble()) }
        prefs.edit().putString(KEY_MESSAGES_BG_DIM_MAP, json.toString()).apply()
        _messagesBackgroundDimMap.value = updated
    }

    fun incrementMar10Coins(): Int {
        val next = (_mar10CoinCount.value + 1).coerceAtMost(99_999)
        prefs.edit().putInt(KEY_MAR10_COINS, next).apply()
        _mar10CoinCount.value = next
        return next
    }

    private fun loadMessagesBackgroundMap(): Map<String, String> {
        val raw = prefs.getString(KEY_MESSAGES_BG_MAP, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optString(k, "").trim()
                    if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun loadMessagesBackgroundDimMap(): Map<String, Float> {
        val raw = prefs.getString(KEY_MESSAGES_BG_DIM_MAP, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optDouble(k, DEFAULT_MESSAGES_BG_DIM.toDouble()).toFloat()
                    if (k.isNotBlank()) put(k, v.coerceIn(0.15f, 0.78f))
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveSignInDraft(email: String, username: String): SignInDraft? {
        val cleanEmail = email.trim().take(120)
        val cleanUsername = username.trim().removePrefix("@").take(30)
        if (cleanEmail.isEmpty() && cleanUsername.isEmpty()) return null
        val draft = SignInDraft(
            email = cleanEmail,
            username = cleanUsername,
            savedAtMillis = System.currentTimeMillis()
        )
        val obj = JSONObject().apply {
            put("email", draft.email)
            put("username", draft.username)
            put("savedAtMillis", draft.savedAtMillis)
        }
        prefs.edit().putString(KEY_SIGN_IN_DRAFT, obj.toString()).apply()
        _signInDraft.value = draft
        return draft
    }

    fun clearSignInDraft() {
        prefs.edit().remove(KEY_SIGN_IN_DRAFT).apply()
        _signInDraft.value = null
    }

    private fun loadSignInDraft(): SignInDraft? {
        val raw = prefs.getString(KEY_SIGN_IN_DRAFT, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            val cleanEmail = obj.optString("email", "").trim().take(120)
            val cleanUsername = obj.optString("username", "").trim().removePrefix("@").take(30)
            if (cleanEmail.isEmpty() && cleanUsername.isEmpty()) {
                null
            } else {
                SignInDraft(
                    email = cleanEmail,
                    username = cleanUsername,
                    savedAtMillis = obj.optLong("savedAtMillis", 0L).takeIf { it > 0L }
                        ?: System.currentTimeMillis()
                )
            }
        }.getOrNull()
    }

    fun setIncognitoEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_INCOGNITO, enabled).apply()
        _incognitoEnabled.value = enabled
    }

    fun setPrivateAccountEnabled(isPrivate: Boolean) {
        prefs.edit().putBoolean(KEY_PRIVATE_ACCOUNT, isPrivate).apply()
        _privateAccountEnabled.value = isPrivate
    }

    fun setPushNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PUSH_NOTIFICATIONS, enabled).apply()
        _pushNotificationsEnabled.value = enabled
    }

    fun setPushNotificationSound(soundKey: String): PushNotificationSoundPreset {
        val preset = PushNotificationSoundPreset.fromKey(soundKey)
        prefs.edit().putString(KEY_PUSH_NOTIFICATION_SOUND, preset.key).apply()
        _pushNotificationSound.value = preset.key
        return preset
    }

    fun setNotifyCreatorsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFY_CREATORS, enabled).apply()
        _notifyCreatorsEnabled.value = enabled
    }

    fun setNotifyInteractionsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFY_INTERACTIONS, enabled).apply()
        _notifyInteractionsEnabled.value = enabled
    }

    fun setNotifyShortsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFY_SHORTS, enabled).apply()
        _notifyShortsEnabled.value = enabled
    }

    fun dismissNotificationPrompt() {
        prefs.edit().putBoolean(KEY_NOTIFICATION_PROMPT_DISMISSED, true).apply()
        _notificationPromptDismissed.value = true
    }

    fun setLiquidGlassNavEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LIQUID_GLASS_NAV, enabled).apply()
        _liquidGlassNavEnabled.value = enabled
    }

    fun setDuotoneIconsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DUOTONE_ICONS, enabled).apply()
        _duotoneIconsEnabled.value = enabled
    }

    fun setMediaDockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MEDIA_DOCK_ENABLED, enabled).apply()
        _mediaDockEnabled.value = enabled
    }

    fun setMediaDockMode(modeKey: String) {
        val clean = if (modeKey == "floating_window") "floating_window" else "docked_bar"
        prefs.edit().putString(KEY_MEDIA_DOCK_MODE, clean).apply()
        _mediaDockMode.value = clean
    }

    fun setHideHomeTab(hidden: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_HOME_TAB, hidden).apply()
        _hideHomeTab.value = hidden
    }

    fun setHideShortsTab(hidden: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_SHORTS_TAB, hidden).apply()
        _hideShortsTab.value = hidden
    }

    fun setHideSubscriptionsTab(hidden: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_SUBSCRIPTIONS_TAB, hidden).apply()
        _hideSubscriptionsTab.value = hidden
    }

    fun setHideNotificationsTab(hidden: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_NOTIFICATIONS_TAB, hidden).apply()
        _hideNotificationsTab.value = hidden
    }

    fun setHideLibraryTab(hidden: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_LIBRARY_TAB, hidden).apply()
        _hideLibraryTab.value = hidden
    }

    fun snoozeAppUpdate(version: String = CURRENT_APP_UPDATE_VERSION) {
        val clean = version.trim().ifEmpty { CURRENT_APP_UPDATE_VERSION }
        prefs.edit().putString(KEY_SNOOZED_UPDATE_VERSION, clean).apply()
        _snoozedUpdateVersion.value = clean
    }

    fun markAppUpdateRequested(version: String = CURRENT_APP_UPDATE_VERSION) {
        val clean = version.trim().ifEmpty { CURRENT_APP_UPDATE_VERSION }
        prefs.edit()
            .putString(KEY_LAST_UPDATE_ACTION_VERSION, clean)
            .putString(KEY_SNOOZED_UPDATE_VERSION, clean)
            .apply()
        _snoozedUpdateVersion.value = clean
    }

    fun clearSnoozedAppUpdate() {
        prefs.edit().remove(KEY_SNOOZED_UPDATE_VERSION).apply()
        _snoozedUpdateVersion.value = ""
    }

    fun shouldPromptAppUpdateOnStartup(): Boolean =
        shouldShowAppUpdateDialog(
            availableVersion = CURRENT_APP_UPDATE_VERSION,
            snoozedVersion = _snoozedUpdateVersion.value
        )

    fun upsertRememberedAccount(
        uid: String,
        displayName: String?,
        email: String?,
        avatarUrl: String?,
        username: String? = null,
        isChildAccount: Boolean = false
    ) {
        if (uid.isBlank()) return
        val cleanName = displayName?.takeIf { it.isNotBlank() }
            ?: email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "Pixgram Account"
        val cleanEmail = email?.takeIf { it.isNotBlank() } ?: "$uid@pixgram.local"
        val cleanHandle = username?.takeIf { it.isNotBlank() }
            ?: cleanName.lowercase().replace(Regex("[^a-z0-9_\\-]"), "_").trim('_').ifEmpty { "creator" }
        val cleanAvatar = avatarUrl?.takeIf { it.isNotBlank() } ?: StarterShowcase.ASSET_COFFEE

        val current = _rememberedAccounts.value.filterNot { it.uid == uid }.toMutableList()
        current.add(
            0,
            RememberedAccount(
                uid = uid,
                displayName = cleanName,
                email = cleanEmail,
                username = cleanHandle,
                avatarKey = cleanAvatar,
                isChildAccount = isChildAccount
            )
        )
        val trimmed = current.take(8)
        saveAccounts(trimmed)
        _rememberedAccounts.value = trimmed
        recordLoginSessionForAccount(
            uid = uid,
            accountLabel = cleanEmail.ifBlank { "@$cleanHandle" },
            isCurrent = false
        )
    }

    fun addChildAccountProfile(name: String, handle: String): RememberedAccount {
        val cleanName = name.trim().ifEmpty { "Kids Creator" }
        val cleanHandle = handle.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_").ifEmpty { "family_studio" }
        val childUid = "child_${cleanHandle}"
        val account = RememberedAccount(
            uid = childUid,
            displayName = cleanName,
            email = "$cleanHandle@family.pixgram",
            username = cleanHandle,
            avatarKey = StarterShowcase.ASSET_COAST,
            isChildAccount = true
        )
        val updated = listOf(account) + _rememberedAccounts.value.filterNot { it.uid == childUid }
        saveAccounts(updated.take(8))
        _rememberedAccounts.value = updated.take(8)
        recordLoginSessionForAccount(
            uid = childUid,
            accountLabel = "${account.displayName} (@${account.username})",
            isCurrent = false
        )
        return account
    }

    fun removeRememberedAccount(uid: String) {
        val updated = _rememberedAccounts.value.filterNot { it.uid == uid }
        saveAccounts(updated)
        _rememberedAccounts.value = updated
        val updatedDevices = _loginDeviceSessions.value.filterNot { it.accountUid == uid && !it.isCurrentDevice }
        saveLoginDeviceSessions(updatedDevices)
        _loginDeviceSessions.value = updatedDevices
    }

    fun recordGuestSearch(query: String, thumbnailKey: String = "") {
        if (_incognitoEnabled.value) return
        val trimmed = query.trim().take(120)
        if (trimmed.isEmpty()) return
        val nowMs = System.currentTimeMillis()
        val entry = SearchHistoryItem(
            id = "guest_${trimmed.lowercase().hashCode()}",
            queryText = trimmed,
            thumbnailKey = thumbnailKey,
            createdAt = Timestamp(Date(nowMs))
        )
        val updated = (listOf(entry) + _guestSearchHistory.value.filterNot {
            it.queryText.equals(trimmed, ignoreCase = true)
        }).take(20)
        saveGuestSearchHistory(updated)
        _guestSearchHistory.value = updated
    }

    fun deleteGuestSearch(entryId: String) {
        val updated = _guestSearchHistory.value.filterNot { it.id == entryId }
        saveGuestSearchHistory(updated)
        _guestSearchHistory.value = updated
    }

    fun clearGuestSearchHistory() {
        prefs.edit().remove(KEY_GUEST_SEARCH_HISTORY).apply()
        _guestSearchHistory.value = emptyList()
    }

    // Offline cache storage for "Downloads" (Download Offline)
    fun saveOfflinePostBundle(item: BookmarkItem) {
        runCatching {
            val dir = File(appContext.filesDir, OFFLINE_DIR).apply { mkdirs() }
            val safeId = item.postId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val json = JSONObject().apply {
                put("postId", item.postId)
                put("authorHandle", item.authorHandle)
                put("authorName", item.authorName)
                put("caption", item.caption)
                put("imageKey", item.imageKey)
                put("videoUrl", item.videoUrl)
                put("mediaType", item.mediaType)
                put("savedAtMs", System.currentTimeMillis())
            }
            File(dir, "$safeId.json").writeText(json.toString())
        }
    }

    fun removeOfflinePostBundle(postId: String) {
        runCatching {
            val dir = File(appContext.filesDir, OFFLINE_DIR)
            val safeId = postId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            File(dir, "$safeId.json").delete()
        }
    }

    fun listOfflinePostBundles(): List<BookmarkItem> {
        val dir = File(appContext.filesDir, OFFLINE_DIR)
        if (!dir.exists()) return emptyList()
        return dir.listFiles { f -> f.extension == "json" }
            ?.mapNotNull { file ->
                runCatching {
                    val obj = JSONObject(file.readText())
                    val postId = obj.optString("postId")
                    if (postId.isBlank()) return@runCatching null
                    BookmarkItem(
                        id = postId,
                        postId = postId,
                        authorHandle = obj.optString("authorHandle"),
                        authorName = obj.optString("authorName"),
                        caption = obj.optString("caption"),
                        imageKey = obj.optString("imageKey"),
                        videoUrl = obj.optString("videoUrl"),
                        mediaType = obj.optString("mediaType", "photo"),
                        createdAt = Timestamp(Date(obj.optLong("savedAtMs", System.currentTimeMillis())))
                    )
                }.getOrNull()
            }
            ?.sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            .orEmpty()
    }

    private fun loadAccounts(): List<RememberedAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val uid = obj.optString("uid")
                    if (uid.isNotBlank()) {
                        add(
                            RememberedAccount(
                                uid = uid,
                                displayName = obj.optString("displayName", "Creator"),
                                email = obj.optString("email", ""),
                                username = obj.optString("username", "creator"),
                                avatarKey = obj.optString("avatarKey", StarterShowcase.ASSET_COFFEE),
                                isChildAccount = obj.optBoolean("isChildAccount", false)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveAccounts(accounts: List<RememberedAccount>) {
        val arr = JSONArray()
        accounts.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("uid", acc.uid)
                    put("displayName", acc.displayName)
                    put("email", acc.email)
                    put("username", acc.username)
                    put("avatarKey", acc.avatarKey)
                    put("isChildAccount", acc.isChildAccount)
                }
            )
        }
        prefs.edit().putString(KEY_ACCOUNTS, arr.toString()).apply()
    }

    private fun loadGuestSearchHistory(): List<SearchHistoryItem> {
        val raw = prefs.getString(KEY_GUEST_SEARCH_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val q = obj.optString("queryText")
                    if (q.isNotBlank()) {
                        add(
                            SearchHistoryItem(
                                id = obj.optString("id", "guest_$i"),
                                queryText = q,
                                thumbnailKey = obj.optString("thumbnailKey", ""),
                                createdAt = Timestamp(Date(obj.optLong("createdAtMs", System.currentTimeMillis())))
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveGuestSearchHistory(entries: List<SearchHistoryItem>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("queryText", entry.queryText)
                    put("thumbnailKey", entry.thumbnailKey)
                    put("createdAtMs", entry.createdAt?.toDate()?.time ?: System.currentTimeMillis())
                }
            )
        }
        prefs.edit().putString(KEY_GUEST_SEARCH_HISTORY, arr.toString()).apply()
    }

    fun savePendingSignUpProfile(profile: PendingSignUpProfile) {
        val obj = JSONObject().apply {
            put("fullName", profile.fullName.trim().take(60))
            put("username", profile.username.trim().lowercase().take(30))
            put("dateOfBirth", profile.dateOfBirth.trim().take(20))
            put("email", profile.email.trim().take(120))
        }
        prefs.edit().putString(KEY_PENDING_SIGNUP_PROFILE, obj.toString()).apply()
        saveDateOfBirthForAccount(profile.email, profile.dateOfBirth)
        saveDateOfBirthForAccount(profile.username, profile.dateOfBirth)
    }

    fun peekPendingSignUpProfile(): PendingSignUpProfile? {
        val raw = prefs.getString(KEY_PENDING_SIGNUP_PROFILE, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            val fullName = obj.optString("fullName").trim()
            val username = obj.optString("username").trim()
            val dob = obj.optString("dateOfBirth").trim()
            val email = obj.optString("email").trim()
            if (fullName.isBlank() || username.isBlank()) null
            else PendingSignUpProfile(
                fullName = fullName,
                username = username,
                dateOfBirth = dob,
                email = email
            )
        }.getOrNull()
    }

    fun consumePendingSignUpProfile(): PendingSignUpProfile? {
        val current = peekPendingSignUpProfile() ?: return null
        prefs.edit().remove(KEY_PENDING_SIGNUP_PROFILE).apply()
        return current
    }

    fun saveDateOfBirthForAccount(identifier: String, dateOfBirth: String) {
        val cleanId = identifier.trim().lowercase()
        val cleanDob = dateOfBirth.trim().take(20)
        if (cleanId.isBlank() || cleanDob.isBlank()) return
        val map = runCatching {
            JSONObject(prefs.getString(KEY_ACCOUNT_DOB_MAP, "{}") ?: "{}")
        }.getOrElse { JSONObject() }
        map.put(cleanId, cleanDob)
        prefs.edit().putString(KEY_ACCOUNT_DOB_MAP, map.toString()).apply()
    }

    fun getDateOfBirthForAccount(identifier: String): String {
        val cleanId = identifier.trim().lowercase()
        if (cleanId.isBlank()) return ""
        return runCatching {
            JSONObject(prefs.getString(KEY_ACCOUNT_DOB_MAP, "{}") ?: "{}").optString(cleanId, "")
        }.getOrDefault("")
    }

    fun savePendingFollowCreator(handle: String, displayName: String, avatarKey: String) {
        val cleanHandle = handle.trim().removePrefix("/u/").removePrefix("@")
        if (cleanHandle.isBlank()) return
        val obj = JSONObject().apply {
            put("handle", cleanHandle)
            put("displayName", displayName.ifBlank { cleanHandle })
            put("avatarKey", avatarKey.ifBlank { StarterShowcase.ASSET_COFFEE })
        }
        prefs.edit().putString(KEY_PENDING_FOLLOW_CREATOR, obj.toString()).apply()
    }

    fun consumePendingFollowCreator(): PendingFollowTarget? {
        val raw = prefs.getString(KEY_PENDING_FOLLOW_CREATOR, null) ?: return null
        prefs.edit().remove(KEY_PENDING_FOLLOW_CREATOR).apply()
        return runCatching {
            val obj = JSONObject(raw)
            val handle = obj.optString("handle").trim()
            if (handle.isBlank()) null
            else PendingFollowTarget(
                handle = handle,
                displayName = obj.optString("displayName", handle),
                avatarKey = obj.optString("avatarKey", StarterShowcase.ASSET_COFFEE)
            )
        }.getOrNull()
    }

    fun clearPendingFollowCreator() {
        prefs.edit().remove(KEY_PENDING_FOLLOW_CREATOR).apply()
    }

    fun loadMessagesForThread(ownerId: String, creatorHandle: String): List<StoredDirectMessage> {
        val key = "${KEY_DIRECT_MESSAGES_PREFIX}_${ownerId.ifBlank { "guest" }}_${creatorHandle.lowercase()}"
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val text = obj.optString("text")
                    if (text.isNotBlank()) {
                        add(
                            StoredDirectMessage(
                                id = obj.optString("id", "msg_$i"),
                                text = text,
                                isFromMe = obj.optBoolean("isFromMe", true),
                                timestampLabel = obj.optString("timestampLabel", "Just now")
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun appendMessageToThread(
        ownerId: String,
        creatorHandle: String,
        text: String
    ): List<StoredDirectMessage> {
        val clean = text.trim().take(500)
        val existing = loadMessagesForThread(ownerId, creatorHandle)
        if (clean.isEmpty()) return existing
        val updated = existing + StoredDirectMessage(
            id = "msg_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}",
            text = clean,
            isFromMe = true,
            timestampLabel = "Just now"
        )
        val arr = JSONArray()
        updated.takeLast(50).forEach { msg ->
            arr.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("text", msg.text)
                    put("isFromMe", msg.isFromMe)
                    put("timestampLabel", msg.timestampLabel)
                }
            )
        }
        val key = "${KEY_DIRECT_MESSAGES_PREFIX}_${ownerId.ifBlank { "guest" }}_${creatorHandle.lowercase()}"
        prefs.edit().putString(key, arr.toString()).apply()
        return updated.takeLast(50)
    }

    fun submitAccountAppeal(
        accountIdentifier: String,
        reason: String,
        details: String
    ): AccountAppealRecord {
        val cleanId = accountIdentifier.trim().take(120)
        val cleanReason = reason.trim().ifBlank { "Disabled by mistake" }.take(80)
        val cleanDetails = details.trim().take(600)
        val nowMs = System.currentTimeMillis()
        val formatter = java.text.SimpleDateFormat("MMM d, yyyy 'at' h:mm a", java.util.Locale.US)
        val record = AccountAppealRecord(
            ticketId = generateAppealTicketId(nowMs),
            accountIdentifier = cleanId,
            reason = cleanReason,
            details = cleanDetails,
            submittedAtLabel = formatter.format(Date(nowMs)),
            status = "Submitted for review"
        )
        val updated = (listOf(record) + _accountAppeals.value.filterNot { it.ticketId == record.ticketId }).take(10)
        saveAccountAppeals(updated)
        _accountAppeals.value = updated
        return record
    }

    fun removeAccountAppeal(ticketId: String) {
        val updated = _accountAppeals.value.filterNot { it.ticketId == ticketId }
        saveAccountAppeals(updated)
        _accountAppeals.value = updated
    }

    private fun loadAccountAppeals(): List<AccountAppealRecord> {
        val raw = prefs.getString(KEY_ACCOUNT_APPEALS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val ticketId = obj.optString("ticketId")
                    val identifier = obj.optString("accountIdentifier")
                    if (ticketId.isNotBlank() && identifier.isNotBlank()) {
                        add(
                            AccountAppealRecord(
                                ticketId = ticketId,
                                accountIdentifier = identifier,
                                reason = obj.optString("reason", "Disabled by mistake"),
                                details = obj.optString("details", ""),
                                submittedAtLabel = obj.optString("submittedAtLabel", "Submitted"),
                                status = obj.optString("status", "Submitted for review")
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveAccountAppeals(records: List<AccountAppealRecord>) {
        val arr = JSONArray()
        records.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("ticketId", rec.ticketId)
                    put("accountIdentifier", rec.accountIdentifier)
                    put("reason", rec.reason)
                    put("details", rec.details)
                    put("submittedAtLabel", rec.submittedAtLabel)
                    put("status", rec.status)
                }
            )
        }
        prefs.edit().putString(KEY_ACCOUNT_APPEALS, arr.toString()).apply()
    }

    fun ensureSuspensionRecorded(accountIdentifier: String = ""): SuspensionStatusRecord {
        val existing = _suspensionRecord.value
        val cleanId = accountIdentifier.trim().take(120)
        if (existing != null) {
            if (cleanId.isNotBlank() && existing.accountIdentifier.isBlank()) {
                val updated = existing.copy(accountIdentifier = cleanId)
                saveSuspensionRecord(updated)
                _suspensionRecord.value = updated
                return updated
            }
            return existing
        }
        val created = SuspensionStatusRecord(
            suspendedAtMillis = System.currentTimeMillis(),
            accountIdentifier = cleanId,
            disagreedTicketId = null
        )
        saveSuspensionRecord(created)
        _suspensionRecord.value = created
        return created
    }

    fun markSuspensionDisagreed(ticketId: String, accountIdentifier: String) {
        val base = _suspensionRecord.value ?: SuspensionStatusRecord(
            suspendedAtMillis = System.currentTimeMillis(),
            accountIdentifier = accountIdentifier.trim().take(120),
            disagreedTicketId = null
        )
        val updated = base.copy(
            accountIdentifier = accountIdentifier.trim().take(120).ifBlank { base.accountIdentifier },
            disagreedTicketId = ticketId
        )
        saveSuspensionRecord(updated)
        _suspensionRecord.value = updated
    }

    fun clearSuspensionRecord() {
        prefs.edit().remove(KEY_SUSPENSION_STATUS).apply()
        _suspensionRecord.value = null
    }

    private fun loadSuspensionRecord(): SuspensionStatusRecord? {
        val raw = prefs.getString(KEY_SUSPENSION_STATUS, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            val suspendedAt = obj.optLong("suspendedAtMillis", 0L)
            if (suspendedAt <= 0L) return@runCatching null
            SuspensionStatusRecord(
                suspendedAtMillis = suspendedAt,
                accountIdentifier = obj.optString("accountIdentifier", ""),
                disagreedTicketId = obj.optString("disagreedTicketId", "").takeIf { it.isNotBlank() }
            )
        }.getOrNull()
    }

    private fun saveSuspensionRecord(record: SuspensionStatusRecord) {
        val obj = JSONObject().apply {
            put("suspendedAtMillis", record.suspendedAtMillis)
            put("accountIdentifier", record.accountIdentifier)
            put("disagreedTicketId", record.disagreedTicketId.orEmpty())
        }
        prefs.edit().putString(KEY_SUSPENSION_STATUS, obj.toString()).apply()
    }

    fun markSignedInSessionActive(uid: String) {
        if (uid.isBlank()) return
        val existingUid = prefs.getString(KEY_ACTIVE_SESSION_UID, null)
        val existingStartedAt = prefs.getLong(KEY_ACTIVE_SESSION_AT_MS, 0L)
        val now = System.currentTimeMillis()
        val updatedStart = if (existingUid == uid && existingStartedAt > 0L) existingStartedAt else now
        prefs.edit()
            .putString(KEY_ACTIVE_SESSION_UID, uid)
            .putLong(KEY_ACTIVE_SESSION_AT_MS, updatedStart)
            .apply()
    }

    fun clearActiveSignedInSession(manualSignOut: Boolean = true) {
        prefs.edit()
            .remove(KEY_ACTIVE_SESSION_UID)
            .remove(KEY_ACTIVE_SESSION_AT_MS)
            .apply()
        if (manualSignOut) {
            prefs.edit().remove(KEY_SESSION_REVOKED_REMOTE).apply()
        }
    }

    fun consumeUnexpectedSessionExpiry(currentUid: String?): Boolean {
        val activeUid = prefs.getString(KEY_ACTIVE_SESSION_UID, null)
        val startedAt = prefs.getLong(KEY_ACTIVE_SESSION_AT_MS, 0L)
        val wasRevoked = prefs.getBoolean(KEY_SESSION_REVOKED_REMOTE, false)
        if (wasRevoked) {
            clearActiveSignedInSession(manualSignOut = true)
            return true
        }
        if (currentUid.isNullOrBlank() && !activeUid.isNullOrBlank()) {
            clearActiveSignedInSession(manualSignOut = true)
            return true
        }
        if (!currentUid.isNullOrBlank() && startedAt > 0L && isSessionTimestampExpired(startedAt)) {
            clearActiveSignedInSession(manualSignOut = true)
            return true
        }
        return false
    }

    fun ensureCurrentDeviceSession(accountUid: String, accountLabel: String) {
        val cleanUid = accountUid.trim().ifEmpty { "guest" }
        val cleanLabel = accountLabel.trim().ifEmpty {
            if (cleanUid == "guest") "Guest device session" else "Pixgram Account"
        }
        val currentSessionId = "current_${currentDeviceId}"
        val now = System.currentTimeMillis()
        val currentEntry = LoginDeviceSession(
            sessionId = currentSessionId,
            deviceId = currentDeviceId,
            deviceName = formatAndroidDeviceModel(Build.MANUFACTURER, Build.MODEL),
            platformLabel = "Android ${Build.VERSION.RELEASE} • Pixgram",
            accountUid = cleanUid,
            accountLabel = cleanLabel,
            lastActiveAtMillis = now,
            isCurrentDevice = true
        )
        val existingOthers = _loginDeviceSessions.value
            .filterNot { it.sessionId == currentSessionId || it.deviceId == currentDeviceId || it.accountUid == cleanUid }
            .map { it.copy(isCurrentDevice = false) }
        val rememberedOthers = _rememberedAccounts.value
            .filter { it.uid != cleanUid && existingOthers.none { ex -> ex.accountUid == it.uid } }
            .map { acc ->
                LoginDeviceSession(
                    sessionId = "acct_${acc.uid}",
                    deviceId = "linked_${acc.uid.take(10)}",
                    deviceName = formatAndroidDeviceModel(Build.MANUFACTURER, Build.MODEL),
                    platformLabel = if (acc.isChildAccount) "Pixgram Family Profile" else "Pixgram Linked Session",
                    accountUid = acc.uid,
                    accountLabel = acc.email.ifBlank { "@${acc.username}" },
                    lastActiveAtMillis = now - 60_000L,
                    isCurrentDevice = false
                )
            }
        val merged = (listOf(currentEntry) + existingOthers + rememberedOthers).take(12)
        saveLoginDeviceSessions(merged)
        _loginDeviceSessions.value = merged
    }

    private fun recordLoginSessionForAccount(uid: String, accountLabel: String, isCurrent: Boolean) {
        if (uid.isBlank()) return
        val sessionId = if (isCurrent) "current_${currentDeviceId}" else "acct_${uid}"
        val now = System.currentTimeMillis()
        val existing = _loginDeviceSessions.value
        if (existing.any { it.isCurrentDevice && it.accountUid == uid }) return
        val entry = LoginDeviceSession(
            sessionId = sessionId,
            deviceId = if (isCurrent) currentDeviceId else "linked_${uid.take(10)}",
            deviceName = formatAndroidDeviceModel(Build.MANUFACTURER, Build.MODEL),
            platformLabel = "Android ${Build.VERSION.RELEASE} • Pixgram",
            accountUid = uid,
            accountLabel = accountLabel.ifBlank { uid },
            lastActiveAtMillis = now,
            isCurrentDevice = isCurrent
        )
        val updated = (listOf(entry) + existing.filterNot { it.sessionId == sessionId }).take(12)
        saveLoginDeviceSessions(updated)
        _loginDeviceSessions.value = updated
    }

    fun logOutDeviceSessions(sessionIds: Set<String>, currentUserId: String): LogOutDevicesResult {
        if (sessionIds.isEmpty()) return LogOutDevicesResult(0, false)
        val currentList = _loginDeviceSessions.value
        val removed = currentList.filter { it.sessionId in sessionIds }
        val currentRemoved = removed.any {
            it.isCurrentDevice || (currentUserId.isNotBlank() && it.accountUid == currentUserId)
        }
        val remaining = currentList.filterNot { it.sessionId in sessionIds }
        saveLoginDeviceSessions(remaining)
        _loginDeviceSessions.value = remaining

        val removedOtherUids = removed
            .filter { !it.isCurrentDevice && it.accountUid != currentUserId }
            .map { it.accountUid }
            .toSet()
        if (removedOtherUids.isNotEmpty()) {
            val updatedAccounts = _rememberedAccounts.value.filterNot { it.uid in removedOtherUids }
            saveAccounts(updatedAccounts)
            _rememberedAccounts.value = updatedAccounts
        }
        return LogOutDevicesResult(
            loggedOutCount = removed.size,
            currentDeviceLoggedOut = currentRemoved
        )
    }

    fun linkCompanionDevice(
        platform: PixgramPlatformKind,
        deviceName: String,
        pairingCode: String,
        accountUid: String,
        accountLabel: String
    ): LoginDeviceSession {
        val cleanName = deviceName.trim().ifEmpty {
            when (platform) {
                PixgramPlatformKind.WEB -> "Pixgram Web Browser"
                PixgramPlatformKind.IOS -> "iPhone • Pixgram iOS"
                PixgramPlatformKind.SMART_TV -> "Living Room Smart TV"
            }
        }.take(60)
        val normalizedCode = normalizePairingCode(pairingCode).ifEmpty {
            generatePlatformPairingCode(platform)
        }
        val cleanUid = accountUid.trim().ifEmpty { "guest" }
        val cleanLabel = accountLabel.trim().ifEmpty {
            if (cleanUid == "guest") "Guest session" else "Pixgram Account"
        }
        val platformLabel = when (platform) {
            PixgramPlatformKind.WEB -> "Pixgram Web • Code $normalizedCode"
            PixgramPlatformKind.IOS -> "iOS App • Handoff $normalizedCode"
            PixgramPlatformKind.SMART_TV -> "Smart TV • Leanback $normalizedCode"
        }
        val sessionId = "${platform.name.lowercase()}_${normalizedCode.lowercase()}_${UUID.randomUUID().toString().take(6)}"
        val entry = LoginDeviceSession(
            sessionId = sessionId,
            deviceId = "${platform.name.lowercase()}_$normalizedCode",
            deviceName = cleanName,
            platformLabel = platformLabel,
            accountUid = cleanUid,
            accountLabel = cleanLabel,
            lastActiveAtMillis = System.currentTimeMillis(),
            isCurrentDevice = false
        )
        val existing = _loginDeviceSessions.value.filterNot {
            it.deviceName.equals(cleanName, ignoreCase = true) &&
                detectDevicePlatformKind(it.platformLabel) == platform
        }
        val updated = (listOf(entry) + existing).take(12)
        saveLoginDeviceSessions(updated)
        _loginDeviceSessions.value = updated
        return entry
    }

    private fun loadLoginDeviceSessions(): List<LoginDeviceSession> {
        val raw = prefs.getString(KEY_LOGIN_DEVICE_SESSIONS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val sessionId = obj.optString("sessionId")
                    if (sessionId.isNotBlank()) {
                        add(
                            LoginDeviceSession(
                                sessionId = sessionId,
                                deviceId = obj.optString("deviceId", sessionId),
                                deviceName = obj.optString("deviceName", "Android Device"),
                                platformLabel = obj.optString("platformLabel", "Android • Pixgram"),
                                accountUid = obj.optString("accountUid", ""),
                                accountLabel = obj.optString("accountLabel", ""),
                                lastActiveAtMillis = obj.optLong("lastActiveAtMillis", System.currentTimeMillis()),
                                isCurrentDevice = obj.optBoolean("isCurrentDevice", false)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveLoginDeviceSessions(sessions: List<LoginDeviceSession>) {
        val arr = JSONArray()
        sessions.forEach { session ->
            arr.put(
                JSONObject().apply {
                    put("sessionId", session.sessionId)
                    put("deviceId", session.deviceId)
                    put("deviceName", session.deviceName)
                    put("platformLabel", session.platformLabel)
                    put("accountUid", session.accountUid)
                    put("accountLabel", session.accountLabel)
                    put("lastActiveAtMillis", session.lastActiveAtMillis)
                    put("isCurrentDevice", session.isCurrentDevice)
                }
            )
        }
        prefs.edit().putString(KEY_LOGIN_DEVICE_SESSIONS, arr.toString()).apply()
    }

    fun recordShortViewImpression(postId: String) {
        val cleanId = postId.trim()
        if (cleanId.isEmpty() || _incognitoEnabled.value) return
        val current = _shortViewCounts.value.toMutableMap()
        current[cleanId] = (current[cleanId] ?: 0L) + 1L
        val trimmed = if (current.size > 200) {
            current.entries.take(200).associate { it.key to it.value }
        } else {
            current
        }
        saveShortViewCounts(trimmed)
        _shortViewCounts.value = trimmed
    }

    private fun loadShortViewCounts(): Map<String, Long> {
        val raw = prefs.getString(KEY_SHORT_VIEW_COUNTS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val count = obj.optLong(key, 0L)
                    if (key.isNotBlank() && count > 0L) {
                        put(key, count)
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun saveShortViewCounts(counts: Map<String, Long>) {
        val obj = JSONObject()
        counts.forEach { (id, count) -> obj.put(id, count) }
        prefs.edit().putString(KEY_SHORT_VIEW_COUNTS, obj.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "pixgram_account_prefs"
        private const val KEY_INCOGNITO = "incognito_enabled"
        private const val KEY_PRIVATE_ACCOUNT = "private_account_enabled"
        private const val KEY_PUSH_NOTIFICATIONS = "push_notifications_enabled"
        private const val KEY_PUSH_NOTIFICATION_SOUND = "push_notification_sound"
        private const val KEY_NOTIFY_CREATORS = "notify_creators_enabled"
        private const val KEY_NOTIFY_INTERACTIONS = "notify_interactions_enabled"
        private const val KEY_NOTIFY_SHORTS = "notify_shorts_enabled"
        private const val KEY_NOTIFICATION_PROMPT_DISMISSED = "notification_prompt_dismissed"
        private const val KEY_ACCOUNTS = "remembered_accounts"
        private const val KEY_GUEST_SEARCH_HISTORY = "guest_search_history"
        private const val KEY_PENDING_SIGNUP_PROFILE = "pending_signup_profile"
        private const val KEY_ACCOUNT_DOB_MAP = "account_dob_map"
        private const val KEY_PENDING_FOLLOW_CREATOR = "pending_follow_creator"
        private const val KEY_DIRECT_MESSAGES_PREFIX = "direct_messages"
        private const val KEY_ACCOUNT_APPEALS = "account_restoration_appeals"
        private const val KEY_SUSPENSION_STATUS = "account_suspension_status"
        private const val KEY_LIQUID_GLASS_NAV = "liquid_glass_nav_enabled"
        private const val KEY_DUOTONE_ICONS = "duotone_icons_enabled"
        private const val KEY_MEDIA_DOCK_ENABLED = "media_dock_enabled"
        private const val KEY_MEDIA_DOCK_MODE = "media_dock_mode"
        private const val KEY_HIDE_HOME_TAB = "hide_home_tab"
        private const val KEY_HIDE_SHORTS_TAB = "hide_shorts_tab"
        private const val KEY_HIDE_SUBSCRIPTIONS_TAB = "hide_subscriptions_tab"
        private const val KEY_HIDE_NOTIFICATIONS_TAB = "hide_notifications_tab"
        private const val KEY_HIDE_LIBRARY_TAB = "hide_library_tab"
        private const val KEY_CURRENT_DEVICE_ID = "current_device_id"
        private const val KEY_LOGIN_DEVICE_SESSIONS = "login_device_sessions"
        private const val KEY_ACTIVE_SESSION_UID = "active_signed_in_uid"
        private const val KEY_ACTIVE_SESSION_AT_MS = "active_signed_in_at_ms"
        private const val KEY_SESSION_REVOKED_REMOTE = "session_revoked_remote"
        private const val KEY_SNOOZED_UPDATE_VERSION = "snoozed_update_version"
        private const val KEY_LAST_UPDATE_ACTION_VERSION = "last_update_action_version"
        private const val KEY_SHORT_VIEW_COUNTS = "short_view_counts"
        private const val KEY_SIGN_IN_DRAFT = "sign_in_draft"
        private const val KEY_MESSAGES_BG_MAP = "messages_bg_map"
        private const val KEY_MESSAGES_BG_DIM_MAP = "messages_bg_dim_map"
        private const val KEY_MAR10_COINS = "mar10_coin_count"
        private const val KEY_WEB_DESKTOP_LAYOUT = "web_desktop_layout_enabled"
        private const val KEY_IOS_HANDOFF_SYNC = "ios_handoff_sync_enabled"
        private const val KEY_TV_AUTOPLAY_ENABLED = "tv_autoplay_enabled"
        private const val KEY_DAILY_UPLOADED_STORY_IDS = "daily_uploaded_story_ids"
        private const val KEY_STORY_UPLOAD_VERIFICATIONS = "story_upload_verifications"
        private const val KEY_COMMUNITY_ACTION_TIMESTAMPS = "community_action_timestamps"
        private const val KEY_COPYRIGHT_STRIKES_MAP = "copyright_strikes_map"
        private const val KEY_COPYRIGHT_SCHOOL_OWNERS = "copyright_school_owners"
        private const val KEY_USER_PLAYLISTS_MAP = "user_playlists_map"
        private const val KEY_UP_NEXT_AUTOPLAY = "up_next_autoplay_enabled"
        private const val OFFLINE_DIR = "offline_downloads"
        const val DEFAULT_MESSAGES_BG_DIM = 0.42f
        const val CURRENT_APP_UPDATE_VERSION = "2.5.0"
        const val SUSPENSION_APPEAL_WINDOW_DAYS = 30
        const val SESSION_MAX_AGE_MS = 7L * 86_400_000L
        private const val MILLIS_PER_DAY = 86_400_000L

        fun normalizeBackgroundOwnerKey(ownerId: String): String =
            ownerId.trim().lowercase().ifEmpty { "guest" }.take(64)

        fun formatMessagesBackgroundLabel(backgroundKey: String): String {
            val clean = backgroundKey.trim()
            if (clean.isEmpty()) return "Default"
            return StarterShowcase.messagesWallpaperPresets
                .firstOrNull { it.first == clean }
                ?.second
                ?: StarterShowcase.bannerBackgroundPresets
                    .firstOrNull { it.first == clean }
                    ?.second
                ?: if (clean.startsWith("file://") || clean.startsWith("data:image")) "Custom Photo" else "Custom"
        }

        fun formatSignInDraftTimestamp(savedAtMillis: Long): String {
            if (savedAtMillis <= 0L) return "Saved locally"
            val formatter = java.text.SimpleDateFormat("MMM d, h:mm a", java.util.Locale.US)
            return formatter.format(Date(savedAtMillis))
        }

        fun shouldShowAppUpdateDialog(
            availableVersion: String = CURRENT_APP_UPDATE_VERSION,
            snoozedVersion: String
        ): Boolean {
            val cleanAvailable = availableVersion.trim()
            val cleanSnoozed = snoozedVersion.trim()
            if (cleanAvailable.isEmpty()) return false
            return cleanAvailable != cleanSnoozed
        }

        fun formatAppUpdateSummary(version: String = CURRENT_APP_UPDATE_VERSION): String =
            "Pixgram v${version.trim().ifEmpty { CURRENT_APP_UPDATE_VERSION }} adds GIF Comments, Notifications navigation, and link paste search."

        fun isSessionTimestampExpired(
            startedAtMillis: Long,
            nowMillis: Long = System.currentTimeMillis(),
            maxAgeMillis: Long = SESSION_MAX_AGE_MS
        ): Boolean {
            if (startedAtMillis <= 0L) return false
            return (nowMillis - startedAtMillis) >= maxAgeMillis
        }

        fun formatAndroidDeviceModel(manufacturer: String?, model: String?): String {
            val cleanModel = model?.trim().orEmpty()
            val cleanManufacturer = manufacturer?.trim().orEmpty()
            if (cleanModel.isEmpty() && cleanManufacturer.isEmpty()) return "Android Device"
            if (cleanModel.startsWith(cleanManufacturer, ignoreCase = true)) {
                return cleanModel.replaceFirstChar { it.uppercase() }
            }
            val titledManufacturer = cleanManufacturer.replaceFirstChar { it.uppercase() }
            return "$titledManufacturer $cleanModel".trim()
        }

        fun formatRelativeDeviceActivity(
            lastActiveMillis: Long,
            nowMillis: Long = System.currentTimeMillis()
        ): String {
            val diffMs = (nowMillis - lastActiveMillis).coerceAtLeast(0L)
            val mins = diffMs / 60_000L
            return when {
                mins < 2L -> "Active recently"
                mins < 60L -> "${mins}m ago"
                mins < 24L * 60L -> "${mins / 60L}h ago"
                else -> "${mins / (24L * 60L)}d ago"
            }
        }

        fun computeRemainingAppealDays(
            suspendedAtMillis: Long,
            nowMillis: Long = System.currentTimeMillis()
        ): Int {
            if (suspendedAtMillis <= 0L) return SUSPENSION_APPEAL_WINDOW_DAYS
            val elapsedDays = ((nowMillis - suspendedAtMillis).coerceAtLeast(0L) / MILLIS_PER_DAY).toInt()
            return (SUSPENSION_APPEAL_WINDOW_DAYS - elapsedDays).coerceIn(0, SUSPENSION_APPEAL_WINDOW_DAYS)
        }

        fun formatSuspensionDate(millis: Long): String {
            val safeMillis = if (millis > 0L) millis else System.currentTimeMillis()
            val sdf = java.text.SimpleDateFormat("MMMM d, yyyy", java.util.Locale.US)
            return sdf.format(Date(safeMillis))
        }

        fun generateAppealTicketId(seedMillis: Long = System.currentTimeMillis()): String {
            val tail = (seedMillis % 1_000_000L).toString().padStart(6, '0')
            return "PG-RST-$tail"
        }

        fun validateAppealSubmission(accountIdentifier: String, details: String): String? {
            val cleanId = accountIdentifier.trim()
            val cleanDetails = details.trim()
            return when {
                cleanId.isEmpty() -> "Enter the email address or @username of the suspended account."
                cleanDetails.length < 10 -> "Explain briefly why you disagree with this decision (at least 10 characters)."
                else -> null
            }
        }

        fun normalizePairingCode(raw: String): String =
            raw.uppercase().filter { it.isLetterOrDigit() }.take(10)

        fun isValidPairingCode(raw: String): Boolean =
            normalizePairingCode(raw).length >= 6

        fun generatePlatformPairingCode(platform: PixgramPlatformKind): String {
            val prefix = when (platform) {
                PixgramPlatformKind.WEB -> "WEB"
                PixgramPlatformKind.IOS -> "IOS"
                PixgramPlatformKind.SMART_TV -> "TV"
            }
            val digits = (100_000 + java.security.SecureRandom().nextInt(900_000)).toString()
            return "$prefix-$digits"
        }

        fun buildPixgramWebProfileUrl(handle: String): String {
            val clean = handle.trim().removePrefix("@")
                .lowercase()
                .filter { it.isLetterOrDigit() || it == '_' || it == '.' }
                .ifEmpty { "pixgram" }
            return "https://pixgram.app/u/$clean"
        }

        fun buildPixgramIosHandoffUrl(handle: String): String {
            val clean = handle.trim().removePrefix("@")
                .lowercase()
                .filter { it.isLetterOrDigit() || it == '_' || it == '.' }
                .ifEmpty { "pixgram" }
            return "https://pixgram.app/ios/handoff?user=$clean"
        }

        fun detectDevicePlatformKind(platformLabel: String): PixgramPlatformKind? {
            val lower = platformLabel.lowercase()
            return when {
                lower.contains("pixgram web") || lower.contains("browser") -> PixgramPlatformKind.WEB
                lower.contains("ios") || lower.contains("iphone") || lower.contains("ipad") -> PixgramPlatformKind.IOS
                lower.contains("smart tv") || lower.contains("leanback") || lower.contains("tv") -> PixgramPlatformKind.SMART_TV
                else -> null
            }
        }

        fun getSavedPushNotificationSound(context: Context): PushNotificationSoundPreset {
            val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return PushNotificationSoundPreset.fromKey(
                sp.getString(KEY_PUSH_NOTIFICATION_SOUND, DEFAULT_PUSH_NOTIFICATION_SOUND)
            )
        }

        fun normalizePushNotificationSoundKey(raw: String?): String =
            PushNotificationSoundPreset.fromKey(raw).key

        fun formatPushNotificationSoundLabel(raw: String?): String =
            PushNotificationSoundPreset.fromKey(raw).displayName

        fun resolveNotificationChannelId(
            baseChannelId: String,
            soundPreset: PushNotificationSoundPreset
        ): String {
            val cleanBase = baseChannelId.trim().ifEmpty { "pixgram_creators" }
            val knownSuffixes = PushNotificationSoundPreset.entries.map { "_${it.channelSuffix}" }
            val strippedBase = knownSuffixes.firstOrNull { cleanBase.endsWith(it) }
                ?.let { cleanBase.removeSuffix(it) }
                ?: cleanBase
            return "${strippedBase}_${soundPreset.channelSuffix}"
        }

        const val DEFAULT_PUSH_NOTIFICATION_SOUND: String =
            "we_wish_you_a_merry_christmas_instrumental"
    }
}

enum class PushNotificationSoundPreset(
    val key: String,
    val displayName: String,
    val subtitle: String,
    val channelSuffix: String
) {
    WE_WISH_YOU_A_MERRY_CHRISTMAS(
        key = "we_wish_you_a_merry_christmas_instrumental",
        displayName = "We Wish You A Merry Christmas (Instrumental)",
        subtitle = "Festive instrumental celesta & chimes",
        channelSuffix = "merry_christmas"
    ),
    SYSTEM_DEFAULT(
        key = "default",
        displayName = "Default Notification Sound",
        subtitle = "Standard device notification chime",
        channelSuffix = "default"
    ),
    SILENT(
        key = "silent",
        displayName = "Silent",
        subtitle = "Deliver push alerts without sound",
        channelSuffix = "silent"
    );

    companion object {
        fun fromKey(raw: String?): PushNotificationSoundPreset {
            val clean = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.key == clean } ?: WE_WISH_YOU_A_MERRY_CHRISTMAS
        }
    }
}

enum class PixgramPlatformKind {
    WEB,
    IOS,
    SMART_TV
}

data class PendingSignUpProfile(
    val fullName: String,
    val username: String,
    val dateOfBirth: String,
    val email: String
)

data class PendingFollowTarget(
    val handle: String,
    val displayName: String,
    val avatarKey: String
)

data class StoredDirectMessage(
    val id: String,
    val text: String,
    val isFromMe: Boolean,
    val timestampLabel: String
)

data class AccountAppealRecord(
    val ticketId: String,
    val accountIdentifier: String,
    val reason: String,
    val details: String,
    val submittedAtLabel: String,
    val status: String
)

data class SuspensionStatusRecord(
    val suspendedAtMillis: Long,
    val accountIdentifier: String,
    val disagreedTicketId: String? = null
)

data class LoginDeviceSession(
    val sessionId: String,
    val deviceId: String,
    val deviceName: String,
    val platformLabel: String,
    val accountUid: String,
    val accountLabel: String,
    val lastActiveAtMillis: Long,
    val isCurrentDevice: Boolean = false
)

data class LogOutDevicesResult(
    val loggedOutCount: Int,
    val currentDeviceLoggedOut: Boolean
)

data class SignInDraft(
    val email: String,
    val username: String,
    val savedAtMillis: Long
)

data class StoryVerificationRecord(
    val method: String,
    val contactValue: String,
    val verifiedAtMillis: Long
)
