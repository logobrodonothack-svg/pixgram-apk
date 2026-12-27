package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val MAX_PROFILE_LINKS = 31

enum class SocialLinkPlatform(
    val key: String,
    val displayName: String,
    val domainHint: String
) {
    INSTAGRAM("instagram", "Instagram", "instagram.com/username"),
    YOUTUBE("youtube", "YouTube", "youtube.com/@channel"),
    TIKTOK("tiktok", "TikTok", "tiktok.com/@username"),
    FACEBOOK("facebook", "Facebook", "facebook.com/page"),
    X("x", "X", "x.com/handle"),
    SPOTIFY("spotify", "Spotify", "open.spotify.com/artist/..."),
    THREADS("threads", "Threads", "threads.net/@username"),
    SNAPCHAT("snapchat", "Snapchat", "snapchat.com/add/user"),
    LINKEDIN("linkedin", "LinkedIn", "linkedin.com/in/name"),
    GITHUB("github", "GitHub", "github.com/username"),
    PINTEREST("pinterest", "Pinterest", "pinterest.com/username"),
    TWITCH("twitch", "Twitch", "twitch.tv/channel"),
    DISCORD("discord", "Discord", "discord.gg/invite"),
    WEBSITE("website", "Website", "yourdomain.com"),
    CUSTOM("custom", "Social Link", "link.example.com");

    companion object {
        fun fromKey(key: String): SocialLinkPlatform =
            entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: WEBSITE
    }
}

fun normalizeProfileLinkUrl(raw: String): String = normalizeStoryLinkUrl(raw)

fun isValidProfileLinkUrl(raw: String): Boolean = isValidStoryLinkUrl(raw)

fun detectSocialLinkPlatform(rawUrl: String): SocialLinkPlatform {
    val host = normalizeProfileLinkUrl(rawUrl)
        .lowercase()
        .removePrefix("https://")
        .substringBefore('/')
        .substringBefore('?')
        .removePrefix("www.")
    return when {
        host == "instagram.com" || host.endsWith(".instagram.com") || host == "instagr.am" -> SocialLinkPlatform.INSTAGRAM
        host == "youtube.com" || host.endsWith(".youtube.com") || host == "youtu.be" -> SocialLinkPlatform.YOUTUBE
        host == "tiktok.com" || host.endsWith(".tiktok.com") -> SocialLinkPlatform.TIKTOK
        host == "facebook.com" || host.endsWith(".facebook.com") || host == "fb.com" -> SocialLinkPlatform.FACEBOOK
        host == "x.com" || host == "twitter.com" || host.endsWith(".twitter.com") -> SocialLinkPlatform.X
        host == "spotify.com" || host.endsWith(".spotify.com") -> SocialLinkPlatform.SPOTIFY
        host == "threads.net" || host.endsWith(".threads.net") -> SocialLinkPlatform.THREADS
        host == "snapchat.com" || host.endsWith(".snapchat.com") -> SocialLinkPlatform.SNAPCHAT
        host == "linkedin.com" || host.endsWith(".linkedin.com") -> SocialLinkPlatform.LINKEDIN
        host == "github.com" || host.endsWith(".github.com") -> SocialLinkPlatform.GITHUB
        host == "pinterest.com" || host.endsWith(".pinterest.com") || host == "pin.it" -> SocialLinkPlatform.PINTEREST
        host == "twitch.tv" || host.endsWith(".twitch.tv") -> SocialLinkPlatform.TWITCH
        host == "discord.gg" || host == "discord.com" || host.endsWith(".discord.com") -> SocialLinkPlatform.DISCORD
        else -> SocialLinkPlatform.WEBSITE
    }
}

@IgnoreExtraProperties
data class ProfileLinkItem(
    val id: String = "",
    val platform: String = SocialLinkPlatform.WEBSITE.key,
    val label: String = "",
    val url: String = ""
)

fun sanitizeProfileLinks(links: List<ProfileLinkItem>): List<ProfileLinkItem> {
    return links
        .asSequence()
        .mapIndexedNotNull { index, item ->
            val normalizedUrl = normalizeProfileLinkUrl(item.url).take(400)
            if (!isValidProfileLinkUrl(normalizedUrl)) {
                null
            } else {
                val detected = detectSocialLinkPlatform(normalizedUrl)
                val platformObj = if (item.platform.isBlank() || item.platform == SocialLinkPlatform.WEBSITE.key) {
                    detected
                } else {
                    SocialLinkPlatform.fromKey(item.platform)
                }
                val cleanLabel = item.label.trim().take(60).ifEmpty { platformObj.displayName }
                val cleanId = item.id.trim().take(48).ifEmpty { "lnk_${index + 1}" }
                ProfileLinkItem(
                    id = cleanId,
                    platform = platformObj.key,
                    label = cleanLabel,
                    url = normalizedUrl
                )
            }
        }
        .take(MAX_PROFILE_LINKS)
        .toList()
}

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarKey: String = "",
    val avatarCaption: String = "",
    val bannerImageKey: String = "",
    val email: String = "",
    val accountPrivacy: String = PostItem.VISIBILITY_PUBLIC,
    val profileLinks: List<ProfileLinkItem> = emptyList(),
    val profileMusicTitle: String = "",
    val profileMusicArtist: String = "",
    val profileMusicSource: String = "",
    val profileMusicExternalUrl: String = "",
    val profileMusicPreviewUrl: String = "",
    val profileMusicArtworkKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @Exclude
    fun isPrivateProfile(): Boolean = accountPrivacy == PostItem.VISIBILITY_PRIVATE

    @get:Exclude
    val hasProfileMusic: Boolean
        get() = profileMusicTitle.isNotBlank()
}

@IgnoreExtraProperties
data class PostItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorHandle: String = "",
    val authorName: String = "",
    val authorAvatarKey: String = "",
    val caption: String = "",
    val location: String = "",
    val mediaType: String = MEDIA_PHOTO,
    val imageKey: String = "",
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val externalVideoId: String = "",
    val soundTitle: String = "",
    val soundAuthorHandle: String = "",
    val soundSource: String = "",
    val soundExternalUrl: String = "",
    val soundPreviewUrl: String = "",
    val soundArtworkUrl: String = "",
    val filterPreset: String = "",
    val effectPreset: String = "",
    val overlayText: String = "",
    val overlayTextStyle: String = "",
    val overlaySticker: String = "",
    val remixSourcePostId: String = "",
    val remixAuthorHandle: String = "",
    val visibility: String = VISIBILITY_PUBLIC,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val repostsCount: Long = 0L,
    val repostOfId: String = "",
    val repostOfAuthorHandle: String = "",
    val repostOfKind: String = "",
    val mediaCount: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val MAX_CAROUSEL_ITEMS = 100
        const val MEDIA_PHOTO = "photo"
        const val MEDIA_VIDEO = "video"
        const val MEDIA_SHORT = "short"
        const val REPOST_KIND_PHOTO = "photo"
        const val REPOST_KIND_VIDEO = "video"
        const val REPOST_KIND_POST = "post"
        const val REPOST_KIND_SHORT = "short"
        const val REPOST_KIND_STORY = "story"
        const val VISIBILITY_PUBLIC = "public"
        const val VISIBILITY_PRIVATE = "private"
        const val SOUND_ORIGINAL = "original"
        const val SOUND_SPOTIFY = "spotify"
        const val SOUND_AUDIO = "audio"
        const val SOURCE_YOUTUBE = "youtube"
        const val SOURCE_INSTAGRAM = "instagram"
        const val SOURCE_TIKTOK = "tiktok"
        const val SOURCE_FACEBOOK = "facebook"
        const val SOURCE_GALLERY = "gallery"
    }
}

@IgnoreExtraProperties
data class PostMediaItem(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val orderIndex: Int = 0,
    val mediaKind: String = PostItem.MEDIA_PHOTO,
    val mediaKey: String = "",
    val videoUrl: String = "",
    val durationLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class CommentItem(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorHandle: String = "",
    val text: String = "",
    val gifKey: String = "",
    val gifLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    @get:Exclude
    val hasGif: Boolean
        get() = gifKey.isNotBlank()
}

@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorHandle: String = "",
    val authorName: String = "",
    val caption: String = "",
    val imageKey: String = "",
    val mediaType: String = PostItem.MEDIA_PHOTO,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @get:Exclude val videoUrl: String = ""
)

@IgnoreExtraProperties
data class LikeRecord(
    @DocumentId val id: String = "",
    val postId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class RepostRecord(
    @DocumentId val id: String = "",
    val targetId: String = "",
    val targetKind: String = PostItem.REPOST_KIND_POST,
    val repostPostId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class SubscriptionItem(
    @DocumentId val id: String = "",
    val creatorHandle: String = "",
    val creatorName: String = "",
    val avatarKey: String = "",
    val hasUnread: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorHandle: String = "",
    val authorAvatarKey: String = "",
    val imageKey: String = "",
    val mediaKind: String = PostItem.MEDIA_PHOTO,
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val caption: String = "",
    val visibility: String = PostItem.VISIBILITY_PUBLIC,
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicSource: String = "",
    val musicExternalUrl: String = "",
    val musicPreviewUrl: String = "",
    val musicArtworkKey: String = "",
    val pollQuestion: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val pollVotesA: Long = 0L,
    val pollVotesB: Long = 0L,
    val questionPrompt: String = "",
    val gifStickerKey: String = "",
    val gifStickerLabel: String = "",
    val linkUrl: String = "",
    val linkLabel: String = "",
    val locationSticker: String = "",
    val mentionSticker: String = "",
    val moodSticker: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class StoryHighlightItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorHandle: String = "",
    val title: String = "",
    val coverImageKey: String = "",
    val visibility: String = PostItem.VISIBILITY_PUBLIC,
    val slidesCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class StoryHighlightSlideItem(
    @DocumentId val id: String = "",
    val highlightId: String = "",
    val authorId: String = "",
    val visibility: String = PostItem.VISIBILITY_PUBLIC,
    val storySlideId: String = "",
    val orderIndex: Int = 0,
    val mediaKind: String = PostItem.MEDIA_PHOTO,
    val imageKey: String = "",
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val caption: String = "",
    val timeLabel: String = "",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicSource: String = "",
    val musicExternalUrl: String = "",
    val musicPreviewUrl: String = "",
    val musicArtworkKey: String = "",
    val pollQuestion: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val pollVotesA: Long = 0L,
    val pollVotesB: Long = 0L,
    val questionPrompt: String = "",
    val gifStickerKey: String = "",
    val gifStickerLabel: String = "",
    val linkUrl: String = "",
    val linkLabel: String = "",
    val locationSticker: String = "",
    val mentionSticker: String = "",
    val moodSticker: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class StoryPollVoteItem(
    @DocumentId val id: String = "",
    val storyId: String = "",
    val voterId: String = "",
    val option: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class StoryQuestionAnswerItem(
    @DocumentId val id: String = "",
    val storyId: String = "",
    val storyAuthorId: String = "",
    val responderId: String = "",
    val responderHandle: String = "",
    val answerText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class StoryStickersDraft(
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicSource: String = "",
    val musicExternalUrl: String = "",
    val musicPreviewUrl: String = "",
    val musicArtworkKey: String = "",
    val pollQuestion: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val questionPrompt: String = "",
    val gifStickerKey: String = "",
    val gifStickerLabel: String = "",
    val linkUrl: String = "",
    val linkLabel: String = "",
    val locationSticker: String = "",
    val mentionSticker: String = "",
    val moodSticker: String = ""
) {
    val hasMusic: Boolean get() = musicTitle.isNotBlank()
    val hasPoll: Boolean get() = pollQuestion.isNotBlank() && pollOptionA.isNotBlank() && pollOptionB.isNotBlank()
    val hasQuestion: Boolean get() = questionPrompt.isNotBlank()
    val hasGif: Boolean get() = gifStickerKey.isNotBlank()
    val hasLink: Boolean get() = isValidStoryLinkUrl(linkUrl)
}

fun isValidStoryLinkUrl(raw: String): Boolean {
    val trimmed = raw.trim()
    return trimmed.startsWith("https://", ignoreCase = true) && trimmed.length > "https://".length
}

fun normalizeStoryLinkUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    val normalized = when {
        trimmed.startsWith("https://", ignoreCase = true) -> {
            val rest = trimmed.substring(8)
            if (rest.isBlank()) "" else "https://$rest"
        }
        trimmed.startsWith("http://", ignoreCase = true) -> {
            val rest = trimmed.substring(7)
            if (rest.isBlank()) "" else "https://$rest"
        }
        trimmed.contains("://") -> ""
        trimmed.contains('.') -> "https://$trimmed"
        else -> ""
    }
    return if (normalized.length > "https://".length) normalized else ""
}

fun computePollPercentages(votesA: Long, votesB: Long): Pair<Int, Int> {
    val safeA = votesA.coerceAtLeast(0L)
    val safeB = votesB.coerceAtLeast(0L)
    val total = safeA + safeB
    if (total <= 0L) return 50 to 50
    val pctA = ((safeA * 100.0) / total).toInt().coerceIn(0, 100)
    return pctA to (100 - pctA)
}

@IgnoreExtraProperties
data class SearchHistoryItem(
    @DocumentId val id: String = "",
    val queryText: String = "",
    val thumbnailKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class RememberedAccount(
    val uid: String,
    val displayName: String,
    val email: String,
    val username: String,
    val avatarKey: String,
    val isChildAccount: Boolean = false
)

@IgnoreExtraProperties
data class ImportedSoundItem(
    @DocumentId val id: String = "",
    val soundId: String = "",
    val title: String = "",
    val artistName: String = "",
    val source: String = PostItem.SOUND_SPOTIFY,
    val externalUrl: String = "",
    val previewUrl: String = "",
    val artworkKey: String = "",
    val lyrics: String = "",
    val durationMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ImportedVideoItem(
    @DocumentId val id: String = "",
    val videoId: String = "",
    val title: String = "",
    val channelName: String = "",
    val source: String = PostItem.SOURCE_YOUTUBE,
    val watchUrl: String = "",
    val thumbnailUrl: String = "",
    val isShort: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class FeedPost(
    val id: String,
    val authorId: String,
    val authorHandle: String,
    val authorName: String,
    val authorAvatarKey: String,
    val caption: String,
    val location: String,
    val mediaType: String,
    val imageKey: String,
    val likesCount: Long,
    val commentsCount: Long,
    val createdAt: Timestamp?,
    val isCommunityPost: Boolean,
    val isLiked: Boolean,
    val isBookmarked: Boolean,
    val isSubscribed: Boolean,
    val timeLabel: String,
    val isWatchLater: Boolean = false,
    val isDownloaded: Boolean = false,
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val externalVideoId: String = "",
    val soundTitle: String = "",
    val soundAuthorHandle: String = "",
    val soundSource: String = "",
    val soundExternalUrl: String = "",
    val soundPreviewUrl: String = "",
    val soundArtworkUrl: String = "",
    val filterPreset: String = "",
    val effectPreset: String = "",
    val overlayText: String = "",
    val overlayTextStyle: String = "",
    val overlaySticker: String = "",
    val remixSourcePostId: String = "",
    val remixAuthorHandle: String = "",
    val visibility: String = PostItem.VISIBILITY_PUBLIC,
    val repostsCount: Long = 0L,
    val repostOfId: String = "",
    val repostOfAuthorHandle: String = "",
    val repostOfKind: String = "",
    val isReposted: Boolean = false,
    val mediaCount: Int = 1,
    val mediaItems: List<PostMediaItem> = emptyList(),
    val dateLabel: String = ""
) {
    val isVideoPost: Boolean
        get() = mediaType == PostItem.MEDIA_VIDEO || mediaType == PostItem.MEDIA_SHORT || videoUrl.isNotBlank()

    val isRemixShort: Boolean
        get() = mediaType == PostItem.MEDIA_SHORT && remixAuthorHandle.isNotBlank()

    val isMultiItemPost: Boolean
        get() = mediaCount > 1 || mediaItems.size > 1

    val isRepost: Boolean
        get() = repostOfAuthorHandle.isNotBlank() || repostOfId.isNotBlank()

    fun resolveRepostKindLabel(): String = when (repostOfKind.lowercase()) {
        PostItem.REPOST_KIND_STORY -> "Story"
        PostItem.REPOST_KIND_SHORT -> "Short"
        PostItem.REPOST_KIND_VIDEO -> "Video"
        PostItem.REPOST_KIND_PHOTO -> "Photo"
        PostItem.REPOST_KIND_POST -> "Post"
        else -> when {
            mediaType == PostItem.MEDIA_SHORT -> "Short"
            isVideoPost -> "Video"
            isMultiItemPost -> "Post"
            else -> "Photo"
        }
    }

    fun resolveTargetRepostKind(): String = when {
        mediaType == PostItem.MEDIA_SHORT -> PostItem.REPOST_KIND_SHORT
        mediaType == PostItem.MEDIA_VIDEO || isVideoPost -> PostItem.REPOST_KIND_VIDEO
        isMultiItemPost -> PostItem.REPOST_KIND_POST
        else -> PostItem.REPOST_KIND_PHOTO
    }

    fun resolvedDateLabel(nowMillis: Long = System.currentTimeMillis()): String {
        if (dateLabel.isNotBlank()) return dateLabel
        return PixgramDateUtils.formatExplicitDate(
            timestamp = createdAt,
            relativeFallback = timeLabel,
            nowMillis = nowMillis
        )
    }

    fun resolvedShortDateBadge(nowMillis: Long = System.currentTimeMillis()): String {
        return PixgramDateUtils.formatShortDateBadge(
            timestamp = createdAt,
            relativeFallback = timeLabel,
            nowMillis = nowMillis
        )
    }

    val effectiveMediaSlides: List<PostMediaItem>
        get() = if (mediaItems.isNotEmpty()) {
            mediaItems.sortedBy { it.orderIndex }
        } else {
            listOf(
                PostMediaItem(
                    id = "cover",
                    postId = id,
                    authorId = authorId,
                    orderIndex = 0,
                    mediaKind = if (videoUrl.isNotBlank()) PostItem.MEDIA_VIDEO else PostItem.MEDIA_PHOTO,
                    mediaKey = imageKey,
                    videoUrl = videoUrl
                )
            )
        }
}

data class StoryCircle(
    val id: String,
    val authorHandle: String,
    val authorAvatarKey: String,
    val slides: List<StorySlide>,
    val isOwnStory: Boolean = false,
    val isViewed: Boolean = false
)

data class StorySlide(
    val id: String,
    val imageKey: String,
    val caption: String,
    val timeLabel: String,
    val mediaKind: String = PostItem.MEDIA_PHOTO,
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val authorId: String = "",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicSource: String = "",
    val musicExternalUrl: String = "",
    val musicPreviewUrl: String = "",
    val musicArtworkKey: String = "",
    val pollQuestion: String = "",
    val pollOptionA: String = "",
    val pollOptionB: String = "",
    val pollVotesA: Long = 0L,
    val pollVotesB: Long = 0L,
    val questionPrompt: String = "",
    val gifStickerKey: String = "",
    val gifStickerLabel: String = "",
    val linkUrl: String = "",
    val linkLabel: String = "",
    val locationSticker: String = "",
    val mentionSticker: String = "",
    val moodSticker: String = "",
    val createdAt: Timestamp? = null,
    val dateLabel: String = ""
) {
    val isVideo: Boolean
        get() = mediaKind == PostItem.MEDIA_VIDEO || videoUrl.isNotBlank()

    val hasMusicSticker: Boolean
        get() = musicTitle.isNotBlank()

    val hasPollSticker: Boolean
        get() = pollQuestion.isNotBlank() && pollOptionA.isNotBlank() && pollOptionB.isNotBlank()

    val hasQuestionSticker: Boolean
        get() = questionPrompt.isNotBlank()

    val hasGifSticker: Boolean
        get() = gifStickerKey.isNotBlank()

    val hasLinkSticker: Boolean
        get() = isValidStoryLinkUrl(linkUrl)

    val hasAnyExtraSticker: Boolean
        get() = hasPollSticker || hasQuestionSticker || hasGifSticker || hasLinkSticker ||
            locationSticker.isNotBlank() || mentionSticker.isNotBlank() || moodSticker.isNotBlank()

    fun resolvedDateLabel(nowMillis: Long = System.currentTimeMillis()): String {
        if (dateLabel.isNotBlank()) return dateLabel
        return PixgramDateUtils.formatExplicitDate(
            timestamp = createdAt,
            relativeFallback = timeLabel,
            nowMillis = nowMillis
        )
    }

    fun resolvedShortDateBadge(nowMillis: Long = System.currentTimeMillis()): String {
        return PixgramDateUtils.formatShortDateBadge(
            timestamp = createdAt,
            relativeFallback = timeLabel,
            nowMillis = nowMillis
        )
    }
}

data class StoryHighlight(
    val id: String,
    val authorId: String = "",
    val authorHandle: String,
    val title: String,
    val coverImageKey: String,
    val slides: List<StorySlide>,
    val isOwnHighlight: Boolean = false
) {
    fun toStoryCircle(): StoryCircle = StoryCircle(
        id = "highlight_$id",
        authorHandle = title,
        authorAvatarKey = coverImageKey,
        slides = slides.ifEmpty {
            listOf(
                StorySlide(
                    id = "hl_cover_$id",
                    imageKey = coverImageKey,
                    caption = title,
                    timeLabel = "Highlight"
                )
            )
        },
        isOwnStory = isOwnHighlight,
        isViewed = false
    )
}

data class CreatorSpotlight(
    val handle: String,
    val displayName: String,
    val avatarKey: String,
    val tagline: String
)

data class ShortCreativeDraft(
    val filterPreset: String = "ORIGINAL",
    val effectPreset: String = "NONE",
    val overlayText: String = "",
    val overlayTextStyle: String = "WHITE_PILL",
    val overlaySticker: String = "",
    val remixSourcePostId: String = "",
    val remixAuthorHandle: String = ""
) {
    val isRemix: Boolean get() = remixAuthorHandle.isNotBlank()
}

const val MAX_NOTE_TEXT_LENGTH = 80
const val MAX_NOTE_MEDIA_CHARS = 500_000

@IgnoreExtraProperties
data class NoteItem(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorHandle: String = "",
    val authorName: String = "",
    val authorAvatarKey: String = "",
    val text: String = "",
    val emoji: String = "",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicSource: String = "",
    val musicExternalUrl: String = "",
    val musicPreviewUrl: String = "",
    val musicArtworkKey: String = "",
    val gifKey: String = "",
    val gifLabel: String = "",
    val mediaKind: String = "",
    val mediaKey: String = "",
    val videoUrl: String = "",
    val visibility: String = PostItem.VISIBILITY_PUBLIC,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val hasMusic: Boolean get() = musicTitle.isNotBlank()

    @get:Exclude
    val hasGif: Boolean get() = gifKey.isNotBlank()

    @get:Exclude
    val hasPhoto: Boolean get() = mediaKind == PostItem.MEDIA_PHOTO && mediaKey.isNotBlank()

    @get:Exclude
    val hasVideo: Boolean get() = mediaKind == PostItem.MEDIA_VIDEO && (videoUrl.isNotBlank() || mediaKey.isNotBlank())

    @get:Exclude
    val hasMedia: Boolean get() = hasPhoto || hasVideo

    @get:Exclude
    val hasContent: Boolean
        get() = text.isNotBlank() || emoji.isNotBlank() || hasMusic || hasGif || hasMedia
}

data class NoteDraft(
    val text: String = "",
    val emoji: String = "",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicSource: String = "",
    val musicExternalUrl: String = "",
    val musicPreviewUrl: String = "",
    val musicArtworkKey: String = "",
    val gifKey: String = "",
    val gifLabel: String = "",
    val mediaKind: String = "",
    val mediaKey: String = "",
    val videoUrl: String = ""
) {
    val hasMusic: Boolean get() = musicTitle.isNotBlank()
    val hasGif: Boolean get() = gifKey.isNotBlank()
    val hasPhoto: Boolean get() = mediaKind == PostItem.MEDIA_PHOTO && mediaKey.isNotBlank()
    val hasVideo: Boolean get() = mediaKind == PostItem.MEDIA_VIDEO && (videoUrl.isNotBlank() || mediaKey.isNotBlank())
    val hasMedia: Boolean get() = hasPhoto || hasVideo
    val hasContent: Boolean
        get() = text.trim().isNotEmpty() || emoji.trim().isNotEmpty() || hasMusic || hasGif || hasMedia
}

fun sanitizeNoteDraft(draft: NoteDraft): NoteDraft {
    val cleanMediaKind = when (draft.mediaKind.trim().lowercase()) {
        PostItem.MEDIA_PHOTO -> if (draft.mediaKey.isNotBlank()) PostItem.MEDIA_PHOTO else ""
        PostItem.MEDIA_VIDEO -> if (draft.videoUrl.isNotBlank() || draft.mediaKey.isNotBlank()) PostItem.MEDIA_VIDEO else ""
        else -> ""
    }
    val cleanTitle = draft.musicTitle.trim().take(120)
    val cleanMusicSource = when (draft.musicSource.trim().lowercase()) {
        PostItem.SOUND_ORIGINAL,
        PostItem.SOUND_SPOTIFY,
        PostItem.SOUND_AUDIO -> draft.musicSource.trim().lowercase()
        else -> if (cleanTitle.isNotEmpty()) PostItem.SOUND_AUDIO else ""
    }
    return NoteDraft(
        text = draft.text.trim().take(MAX_NOTE_TEXT_LENGTH),
        emoji = draft.emoji.trim().take(16),
        musicTitle = cleanTitle,
        musicArtist = if (cleanTitle.isNotEmpty()) draft.musicArtist.trim().take(80) else "",
        musicSource = if (cleanTitle.isNotEmpty()) cleanMusicSource else "",
        musicExternalUrl = if (cleanTitle.isNotEmpty()) draft.musicExternalUrl.trim().take(300) else "",
        musicPreviewUrl = if (cleanTitle.isNotEmpty()) draft.musicPreviewUrl.trim().take(300) else "",
        musicArtworkKey = if (cleanTitle.isNotEmpty()) draft.musicArtworkKey.trim().take(400) else "",
        gifKey = draft.gifKey.trim().take(120),
        gifLabel = if (draft.gifKey.isNotBlank()) draft.gifLabel.trim().take(60) else "",
        mediaKind = cleanMediaKind,
        mediaKey = if (cleanMediaKind.isNotEmpty()) draft.mediaKey.trim().take(MAX_NOTE_MEDIA_CHARS) else "",
        videoUrl = if (cleanMediaKind == PostItem.MEDIA_VIDEO) draft.videoUrl.trim().take(400) else ""
    )
}

data class NoteBubble(
    val id: String,
    val authorId: String,
    val authorHandle: String,
    val authorName: String,
    val authorAvatarKey: String,
    val text: String,
    val emoji: String = "",
    val musicTitle: String = "",
    val musicArtist: String = "",
    val musicSource: String = "",
    val musicExternalUrl: String = "",
    val musicPreviewUrl: String = "",
    val musicArtworkKey: String = "",
    val gifKey: String = "",
    val gifLabel: String = "",
    val mediaKind: String = "",
    val mediaKey: String = "",
    val videoUrl: String = "",
    val visibility: String = PostItem.VISIBILITY_PUBLIC,
    val timeLabel: String = "Now",
    val isOwnNote: Boolean = false
) {
    val hasMusic: Boolean get() = musicTitle.isNotBlank()
    val hasGif: Boolean get() = gifKey.isNotBlank()
    val hasPhoto: Boolean get() = mediaKind == PostItem.MEDIA_PHOTO && mediaKey.isNotBlank()
    val hasVideo: Boolean get() = mediaKind == PostItem.MEDIA_VIDEO && (videoUrl.isNotBlank() || mediaKey.isNotBlank())
    val hasMedia: Boolean get() = hasPhoto || hasVideo

    fun toDraft(): NoteDraft = NoteDraft(
        text = text,
        emoji = emoji,
        musicTitle = musicTitle,
        musicArtist = musicArtist,
        musicSource = musicSource,
        musicExternalUrl = musicExternalUrl,
        musicPreviewUrl = musicPreviewUrl,
        musicArtworkKey = musicArtworkKey,
        gifKey = gifKey,
        gifLabel = gifLabel,
        mediaKind = mediaKind,
        mediaKey = mediaKey,
        videoUrl = videoUrl
    )
}

val NOTE_EMOJI_PRESETS: List<Pair<String, String>> = listOf(
    "🎮" to "MAR10 Day",
    "🍄" to "Power-Up",
    "🪙" to "Coin Run",
    "⭐" to "Super Star",
    "🎧" to "Vibing",
    "☕" to "Coffee",
    "✨" to "Sparkle",
    "🔥" to "On Fire",
    "📸" to "Shooting",
    "🎬" to "Filming",
    "🌊" to "Coastal",
    "🎉" to "Party"
)

const val MAX_STORY_BATCH_ITEMS = 10
const val UNVERIFIED_DAILY_STORY_LIMIT = 10
const val VERIFIED_DAILY_STORY_LIMIT = 100
const val STORY_DAILY_LIMIT_ERROR_MESSAGE =
    "Error uploading story: daily limit reached. Verification needed to upload more daily."

class StoryDailyLimitException(
    message: String = STORY_DAILY_LIMIT_ERROR_MESSAGE
) : IllegalStateException(message)

data class StoryUploadInput(
    val imageKey: String,
    val caption: String = "",
    val mediaKind: String = PostItem.MEDIA_PHOTO,
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val stickers: StoryStickersDraft = StoryStickersDraft()
)

data class StoryUploadOutcome(
    val success: Boolean,
    val uploadedCount: Int = 0,
    val errorMessage: String? = null,
    val requiresVerification: Boolean = false
)

data class StoryDailyQuotaStatus(
    val uploadedToday: Int,
    val dailyLimit: Int,
    val isVerified: Boolean,
    val remainingToday: Int,
    val requestedCount: Int,
    val canUploadBatch: Boolean,
    val requiresVerification: Boolean
)

fun computeStoryDailyQuotaStatus(
    uploadedToday: Int,
    isVerified: Boolean,
    requestedCount: Int = 1
): StoryDailyQuotaStatus {
    val safeUploaded = uploadedToday.coerceAtLeast(0)
    val safeRequested = requestedCount.coerceAtLeast(1)
    val dailyLimit = if (isVerified) VERIFIED_DAILY_STORY_LIMIT else UNVERIFIED_DAILY_STORY_LIMIT
    val remaining = (dailyLimit - safeUploaded).coerceAtLeast(0)
    val canUpload = safeRequested <= MAX_STORY_BATCH_ITEMS && (safeUploaded + safeRequested) <= dailyLimit
    val needsVerification = !isVerified && !canUpload && (safeUploaded >= UNVERIFIED_DAILY_STORY_LIMIT || (safeUploaded + safeRequested) > UNVERIFIED_DAILY_STORY_LIMIT)
    return StoryDailyQuotaStatus(
        uploadedToday = safeUploaded,
        dailyLimit = dailyLimit,
        isVerified = isVerified,
        remainingToday = remaining,
        requestedCount = safeRequested,
        canUploadBatch = canUpload,
        requiresVerification = needsVerification
    )
}

fun formatLocalDateKey(
    timeMillis: Long = System.currentTimeMillis(),
    timeZone: java.util.TimeZone = java.util.TimeZone.getDefault()
): String {
    val cal = java.util.Calendar.getInstance(timeZone).apply {
        this.timeInMillis = timeMillis
    }
    val year = cal.get(java.util.Calendar.YEAR)
    val month = cal.get(java.util.Calendar.MONTH) + 1
    val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
    return java.lang.String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month, day)
}

fun isTimestampOnSameLocalDay(
    timestampMillis: Long,
    referenceMillis: Long = System.currentTimeMillis(),
    timeZone: java.util.TimeZone = java.util.TimeZone.getDefault()
): Boolean {
    if (timestampMillis <= 0L) return false
    return formatLocalDateKey(timestampMillis, timeZone) == formatLocalDateKey(referenceMillis, timeZone)
}

fun normalizeVerificationMethod(raw: String): String =
    if (raw.trim().equals("phone", ignoreCase = true)) "phone" else "email"

fun isValidVerificationContact(method: String, contactValue: String): Boolean {
    val trimmed = contactValue.trim()
    if (trimmed.length > 120) return false
    return if (normalizeVerificationMethod(method) == "phone") {
        val digits = trimmed.count { it.isDigit() }
        digits in 7..15 && trimmed.all { it.isDigit() || it in setOf('+', '-', ' ', '(', ')') }
    } else {
        val atIdx = trimmed.indexOf('@')
        val dotIdx = trimmed.lastIndexOf('.')
        trimmed.length in 5..120 &&
            !trimmed.contains(' ') &&
            atIdx > 0 &&
            dotIdx > atIdx + 1 &&
            dotIdx < trimmed.length - 1
    }
}

fun generateStoryVerificationCode(): String =
    (100_000 + java.security.SecureRandom().nextInt(900_000)).toString()

enum class CommunityActionKind {
    FOLLOW,
    UNFOLLOW,
    LIKE
}

const val UNVERIFIED_COMMUNITY_ACTION_LIMIT = 3
const val VERIFIED_COMMUNITY_ACTION_LIMIT = 30
const val COMMUNITY_ACTION_RATE_WINDOW_MILLIS = 10 * 60 * 1000L

data class CommunityActionRateLimitStatus(
    val kind: CommunityActionKind,
    val recentCount: Int,
    val limit: Int,
    val isVerified: Boolean,
    val isAllowed: Boolean,
    val requiresVerification: Boolean,
    val remainingActions: Int,
    val retryAfterSeconds: Long
)

fun pruneCommunityActionTimestamps(
    timestampsMillis: List<Long>,
    nowMillis: Long = System.currentTimeMillis(),
    windowMillis: Long = COMMUNITY_ACTION_RATE_WINDOW_MILLIS
): List<Long> {
    val cutoff = nowMillis - windowMillis.coerceAtLeast(1_000L)
    return timestampsMillis
        .filter { it in (cutoff + 1L)..nowMillis }
        .sorted()
}

fun computeCommunityActionRateLimit(
    kind: CommunityActionKind,
    recentTimestampsMillis: List<Long>,
    isVerified: Boolean,
    nowMillis: Long = System.currentTimeMillis(),
    windowMillis: Long = COMMUNITY_ACTION_RATE_WINDOW_MILLIS
): CommunityActionRateLimitStatus {
    val active = pruneCommunityActionTimestamps(
        timestampsMillis = recentTimestampsMillis,
        nowMillis = nowMillis,
        windowMillis = windowMillis
    )
    val limit = if (isVerified) VERIFIED_COMMUNITY_ACTION_LIMIT else UNVERIFIED_COMMUNITY_ACTION_LIMIT
    val recentCount = active.size
    val isAllowed = recentCount < limit
    val requiresVerification = !isVerified && !isAllowed
    val remainingActions = (limit - recentCount).coerceAtLeast(0)
    val retryAfterSeconds = if (isAllowed || active.isEmpty()) {
        0L
    } else {
        val oldestActive = active.first()
        ((oldestActive + windowMillis - nowMillis).coerceAtLeast(1_000L) + 999L) / 1000L
    }
    return CommunityActionRateLimitStatus(
        kind = kind,
        recentCount = recentCount,
        limit = limit,
        isVerified = isVerified,
        isAllowed = isAllowed,
        requiresVerification = requiresVerification,
        remainingActions = remainingActions,
        retryAfterSeconds = retryAfterSeconds
    )
}

fun buildTryAgainLaterMessage(
    kind: CommunityActionKind,
    requiresVerification: Boolean
): String {
    val actionPhrase = when (kind) {
        CommunityActionKind.FOLLOW -> "following people"
        CommunityActionKind.UNFOLLOW -> "unfollowing people"
        CommunityActionKind.LIKE -> "liking posts"
    }
    val base = "We limit how often you can do certain things on Pixgram, like $actionPhrase, to protect our community."
    return if (requiresVerification) {
        "$base Verification needed."
    } else {
        base
    }
}

const val MAX_COPYRIGHT_STRIKES = 3
const val COPYRIGHT_STRIKE_EXPIRY_DAYS = 90L

enum class CopyrightStrikeLevel(val strikeCount: Int) {
    NONE(0),
    ONE(1),
    TWO(2),
    THREE(3);

    companion object {
        fun fromCount(count: Int): CopyrightStrikeLevel = when {
            count <= 0 -> NONE
            count == 1 -> ONE
            count == 2 -> TWO
            else -> THREE
        }
    }
}

enum class CopyrightStrikeResolutionState {
    ACTIVE,
    COUNTER_NOTIFICATION_PENDING,
    RESOLVED;

    companion object {
        fun fromKey(raw: String?): CopyrightStrikeResolutionState {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
        }
    }
}

data class CopyrightStrikeRecord(
    val id: String,
    val strikeNumber: Int,
    val claimantName: String,
    val contentTitle: String,
    val mediaKind: String,
    val policyDetail: String,
    val issuedAtMillis: Long,
    val expiresAtMillis: Long,
    val status: CopyrightStrikeResolutionState = CopyrightStrikeResolutionState.ACTIVE,
    val counterNotificationNote: String = ""
) {
    val isCountingAgainstStanding: Boolean
        get() = status != CopyrightStrikeResolutionState.RESOLVED
}

data class AccountStandingSummary(
    val activeStrikeCount: Int,
    val maxStrikes: Int = MAX_COPYRIGHT_STRIKES,
    val level: CopyrightStrikeLevel,
    val isSuspended: Boolean,
    val copyrightSchoolCompleted: Boolean,
    val activeStrikes: List<CopyrightStrikeRecord>,
    val allStrikes: List<CopyrightStrikeRecord>
) {
    val counterLabel: String
        get() = "$activeStrikeCount/$maxStrikes Copyright Strike"

    val headlineLabel: String
        get() = when (level) {
            CopyrightStrikeLevel.NONE -> "No Copyright Strike"
            CopyrightStrikeLevel.ONE -> "1 Copyright Strike"
            CopyrightStrikeLevel.TWO -> "2 Copyright Strike"
            CopyrightStrikeLevel.THREE -> "3 Copyright Strike"
        }

    val standingBadgeLabel: String
        get() = if (isSuspended) {
            "Suspended Account"
        } else {
            when (level) {
                CopyrightStrikeLevel.NONE -> "Good Standing"
                CopyrightStrikeLevel.ONE -> "1st Strike Warning"
                CopyrightStrikeLevel.TWO -> "Final Warning"
                CopyrightStrikeLevel.THREE -> "Suspended Account"
            }
        }
}

fun buildDefaultCopyrightStrikesForCount(
    count: Int,
    nowMillis: Long = System.currentTimeMillis()
): List<CopyrightStrikeRecord> {
    val clamped = count.coerceIn(0, MAX_COPYRIGHT_STRIKES)
    if (clamped == 0) return emptyList()
    val dayMs = 86_400_000L
    val expiryWindowMs = COPYRIGHT_STRIKE_EXPIRY_DAYS * dayMs
    val templates = listOf(
        Triple(
            "Horizon Motion Pictures Ltd.",
            "Midnight Neon Highlight Reel (Audio Match)",
            "Shorts"
        ),
        Triple(
            "Vanguard Records Publishing",
            "City Rooftop Session — Unlicensed Track Clip",
            "Video"
        ),
        Triple(
            "Global Broadcast Rights Network",
            "Live Arena Finale Re-upload Clip",
            "Story"
        )
    )
    return (0 until clamped).map { index ->
        val (claimant, title, mediaKind) = templates[index]
        val issuedAt = nowMillis - ((clamped - index) * 3L * dayMs)
        CopyrightStrikeRecord(
            id = "cs_strike_${index + 1}",
            strikeNumber = index + 1,
            claimantName = claimant,
            contentTitle = title,
            mediaKind = mediaKind,
            policyDetail = "Copyright takedown notice under DMCA / Pixgram Rights Protection Policy.",
            issuedAtMillis = issuedAt,
            expiresAtMillis = issuedAt + expiryWindowMs,
            status = CopyrightStrikeResolutionState.ACTIVE
        )
    }
}

fun computeAccountStandingSummary(
    strikes: List<CopyrightStrikeRecord>,
    copyrightSchoolCompleted: Boolean,
    nowMillis: Long = System.currentTimeMillis()
): AccountStandingSummary {
    val active = strikes
        .filter { record ->
            record.isCountingAgainstStanding &&
                (record.expiresAtMillis <= 0L || record.expiresAtMillis > nowMillis)
        }
        .sortedBy { it.strikeNumber }
        .take(MAX_COPYRIGHT_STRIKES)
    val activeCount = active.size.coerceIn(0, MAX_COPYRIGHT_STRIKES)
    val level = CopyrightStrikeLevel.fromCount(activeCount)
    return AccountStandingSummary(
        activeStrikeCount = activeCount,
        maxStrikes = MAX_COPYRIGHT_STRIKES,
        level = level,
        isSuspended = activeCount >= MAX_COPYRIGHT_STRIKES,
        copyrightSchoolCompleted = copyrightSchoolCompleted,
        activeStrikes = active,
        allStrikes = strikes.sortedBy { it.strikeNumber }
    )
}

enum class PlaylistMediaKind(val key: String, val singularLabel: String, val pluralLabel: String) {
    PHOTO("photo", "Photo", "Photos"),
    VIDEO("video", "Video", "Videos"),
    SHORT("short", "Short", "Shorts"),
    LIVE("live", "Go Live", "Go Live"),
    STORY("story", "Story", "Stories");

    companion object {
        fun fromKey(raw: String?): PlaylistMediaKind {
            val clean = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.key == clean || it.name.equals(clean, ignoreCase = true) }
                ?: VIDEO
        }
    }
}

data class PlaylistItemRecord(
    val id: String,
    val mediaKind: PlaylistMediaKind,
    val title: String,
    val authorHandle: String,
    val authorName: String = "",
    val authorAvatarKey: String = "",
    val imageKey: String = "",
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val caption: String = "",
    val likesCount: Long = 0L,
    val viewsCount: Long = 0L,
    val dateLabel: String = "",
    val addedAtMillis: Long = System.currentTimeMillis()
) {
    val compositeKey: String
        get() = "${mediaKind.key}:$id"

    val isVideoLike: Boolean
        get() = mediaKind == PlaylistMediaKind.VIDEO ||
            mediaKind == PlaylistMediaKind.SHORT ||
            mediaKind == PlaylistMediaKind.LIVE ||
            videoUrl.isNotBlank()
}

data class UserPlaylistRecord(
    val id: String,
    val ownerId: String,
    val ownerHandle: String,
    val title: String,
    val description: String = "",
    val isPublic: Boolean = true,
    val coverImageKey: String = "",
    val includedKinds: List<PlaylistMediaKind> = PlaylistMediaKind.entries,
    val items: List<PlaylistItemRecord> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val totalCount: Int
        get() = items.size

    val resolvedCoverImageKey: String
        get() = coverImageKey.ifBlank {
            items.firstOrNull { it.imageKey.isNotBlank() }?.imageKey.orEmpty()
        }

    fun countByKind(kind: PlaylistMediaKind): Int = items.count { it.mediaKind == kind }

    fun breakdownLabel(): String {
        if (items.isEmpty()) {
            return if (includedKinds.isNotEmpty() && includedKinds.size < PlaylistMediaKind.entries.size) {
                includedKinds.joinToString(" • ") { it.pluralLabel }
            } else {
                "Empty playlist"
            }
        }
        val parts = buildList {
            val photos = countByKind(PlaylistMediaKind.PHOTO)
            val videos = countByKind(PlaylistMediaKind.VIDEO)
            val shorts = countByKind(PlaylistMediaKind.SHORT)
            val lives = countByKind(PlaylistMediaKind.LIVE)
            val stories = countByKind(PlaylistMediaKind.STORY)
            if (photos > 0) add("$photos ${if (photos == 1) "Photo" else "Photos"}")
            if (videos > 0) add("$videos ${if (videos == 1) "Video" else "Videos"}")
            if (shorts > 0) add("$shorts ${if (shorts == 1) "Short" else "Shorts"}")
            if (lives > 0) add("$lives Go Live")
            if (stories > 0) add("$stories ${if (stories == 1) "Story" else "Stories"}")
        }
        return parts.joinToString(" • ")
    }
}

fun FeedPost.toPlaylistMediaKind(): PlaylistMediaKind = when {
    location.equals("Go Live", ignoreCase = true) -> PlaylistMediaKind.LIVE
    mediaType == PostItem.MEDIA_SHORT -> PlaylistMediaKind.SHORT
    mediaType == PostItem.MEDIA_VIDEO -> PlaylistMediaKind.VIDEO
    videoUrl.isNotBlank() -> PlaylistMediaKind.VIDEO
    else -> PlaylistMediaKind.PHOTO
}

fun FeedPost.toPlaylistItemRecord(
    nowMillis: Long = System.currentTimeMillis()
): PlaylistItemRecord {
    val kind = toPlaylistMediaKind()
    val resolvedTitle = caption.trim().ifBlank {
        "${kind.singularLabel} by @$authorHandle"
    }.take(120)
    val estimatedViews = when {
        likesCount > 0L -> likesCount * 14L + 120L
        else -> 1_240L
    }
    return PlaylistItemRecord(
        id = id,
        mediaKind = kind,
        title = resolvedTitle,
        authorHandle = authorHandle.removePrefix("@"),
        authorName = authorName.ifBlank { authorHandle },
        authorAvatarKey = authorAvatarKey,
        imageKey = imageKey,
        videoUrl = videoUrl,
        externalSource = externalSource,
        externalUrl = externalUrl,
        caption = caption,
        likesCount = likesCount,
        viewsCount = estimatedViews,
        dateLabel = resolvedDateLabel().ifBlank { timeLabel },
        addedAtMillis = nowMillis
    )
}

fun StorySlide.toPlaylistItemRecord(
    authorHandle: String,
    authorName: String = authorHandle,
    authorAvatarKey: String = imageKey,
    nowMillis: Long = System.currentTimeMillis()
): PlaylistItemRecord {
    val cleanHandle = authorHandle.removePrefix("@").ifBlank { "creator" }
    val resolvedTitle = caption.trim().ifBlank { "Story by @$cleanHandle" }.take(120)
    return PlaylistItemRecord(
        id = id.ifBlank { "story_${cleanHandle}_${imageKey.hashCode()}" },
        mediaKind = PlaylistMediaKind.STORY,
        title = resolvedTitle,
        authorHandle = cleanHandle,
        authorName = authorName.ifBlank { cleanHandle },
        authorAvatarKey = authorAvatarKey.ifBlank { imageKey },
        imageKey = imageKey,
        videoUrl = videoUrl,
        externalSource = externalSource,
        externalUrl = externalUrl,
        caption = caption,
        likesCount = 128L,
        viewsCount = 1_850L,
        dateLabel = timeLabel.ifBlank { "Story" },
        addedAtMillis = nowMillis
    )
}

fun LiveBroadcastSummary.toPlaylistItemRecord(
    authorHandle: String,
    authorName: String = authorHandle,
    authorAvatarKey: String = "",
    imageKey: String = "",
    nowMillis: Long = System.currentTimeMillis()
): PlaylistItemRecord {
    val cleanHandle = authorHandle.removePrefix("@").ifBlank { "creator" }
    val normalizedTitle = LiveBroadcastHelper.normalizeTitle(title, mode)
    val idSlug = normalizedTitle.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(24)
        .ifBlank { "stream" }
    val detailsCaption = buildString {
        append("🔴 ${mode.label} • $normalizedTitle")
        if (description.isNotBlank()) {
            append("\n")
            append(description.trim())
        }
        append("\nDuration: ${LiveBroadcastHelper.formatDuration(durationMillis)} • Audience: ${audience.label}")
    }
    return PlaylistItemRecord(
        id = "live_${mode.name.lowercase()}_${idSlug}_${(durationMillis / 1000L)}",
        mediaKind = PlaylistMediaKind.LIVE,
        title = normalizedTitle,
        authorHandle = cleanHandle,
        authorName = authorName.ifBlank { cleanHandle },
        authorAvatarKey = authorAvatarKey.ifBlank { imageKey },
        imageKey = imageKey,
        caption = detailsCaption,
        likesCount = 0L,
        viewsCount = 0L,
        dateLabel = "Go Live • ${LiveBroadcastHelper.formatDuration(durationMillis)}",
        addedAtMillis = nowMillis
    )
}

fun PlaylistItemRecord.toFeedPost(): FeedPost {
    val mediaType = when (mediaKind) {
        PlaylistMediaKind.SHORT -> PostItem.MEDIA_SHORT
        PlaylistMediaKind.VIDEO, PlaylistMediaKind.LIVE -> PostItem.MEDIA_VIDEO
        PlaylistMediaKind.PHOTO, PlaylistMediaKind.STORY -> {
            if (videoUrl.isNotBlank()) PostItem.MEDIA_VIDEO else PostItem.MEDIA_PHOTO
        }
    }
    return FeedPost(
        id = id,
        authorId = "",
        authorHandle = authorHandle,
        authorName = authorName.ifBlank { authorHandle },
        authorAvatarKey = authorAvatarKey.ifBlank { imageKey },
        caption = caption.ifBlank { title },
        location = when (mediaKind) {
            PlaylistMediaKind.STORY -> "Story"
            PlaylistMediaKind.LIVE -> "Go Live"
            else -> ""
        },
        mediaType = mediaType,
        imageKey = imageKey,
        likesCount = likesCount,
        commentsCount = 0L,
        createdAt = null,
        isCommunityPost = false,
        isLiked = false,
        isBookmarked = false,
        isSubscribed = false,
        timeLabel = dateLabel.ifBlank { "Recent" },
        videoUrl = videoUrl,
        externalSource = externalSource,
        externalUrl = externalUrl
    )
}

fun buildStoryItemsPool(stories: List<StoryCircle>): List<PlaylistItemRecord> {
    return stories.flatMap { circle ->
        val cleanHandle = circle.authorHandle.removePrefix("@").ifBlank { "creator" }
        circle.slides.map { slide ->
            slide.toPlaylistItemRecord(
                authorHandle = cleanHandle,
                authorName = cleanHandle,
                authorAvatarKey = circle.authorAvatarKey.ifBlank { slide.imageKey }
            )
        }
    }.distinctBy { it.compositeKey }
}

data class MoreMediaBundle(
    val moreVideos: List<PlaylistItemRecord>,
    val morePhotos: List<PlaylistItemRecord>,
    val moreStories: List<PlaylistItemRecord>,
    val upNextQueue: List<PlaylistItemRecord>
)

fun buildMoreAndUpNextBundle(
    currentItem: PlaylistItemRecord,
    allPosts: List<FeedPost>,
    allStories: List<StoryCircle>,
    playlistQueue: List<PlaylistItemRecord> = emptyList()
): MoreMediaBundle {
    val postItems = allPosts.map { it.toPlaylistItemRecord() }.distinctBy { it.compositeKey }
    val storyItems = buildStoryItemsPool(allStories)
    val creatorHandle = currentItem.authorHandle

    val rankCreatorFirst: (PlaylistItemRecord) -> Int = { item ->
        if (item.authorHandle.equals(creatorHandle, ignoreCase = true)) 0 else 1
    }

    val moreVideos = postItems
        .filter { (it.mediaKind == PlaylistMediaKind.VIDEO || it.mediaKind == PlaylistMediaKind.SHORT) && it.compositeKey != currentItem.compositeKey }
        .sortedBy(rankCreatorFirst)

    val morePhotos = postItems
        .filter { it.mediaKind == PlaylistMediaKind.PHOTO && it.compositeKey != currentItem.compositeKey }
        .sortedBy(rankCreatorFirst)

    val moreStories = storyItems
        .filter { it.compositeKey != currentItem.compositeKey }
        .sortedBy(rankCreatorFirst)

    val upNextQueue = buildList {
        if (playlistQueue.isNotEmpty()) {
            val currentIdx = playlistQueue.indexOfFirst { it.compositeKey == currentItem.compositeKey }
            if (currentIdx >= 0) {
                addAll(playlistQueue.drop(currentIdx + 1))
                addAll(playlistQueue.take(currentIdx))
            } else {
                addAll(playlistQueue)
            }
        }
        val existingKeys = map { it.compositeKey }.toMutableSet().apply { add(currentItem.compositeKey) }
        val fallbackPool = (moreVideos + moreStories + morePhotos)
        fallbackPool.forEach { candidate ->
            if (existingKeys.add(candidate.compositeKey)) {
                add(candidate)
            }
        }
    }.take(24)

    return MoreMediaBundle(
        moreVideos = moreVideos.take(16),
        morePhotos = morePhotos.take(16),
        moreStories = moreStories.take(16),
        upNextQueue = upNextQueue
    )
}

fun buildStarterCreatorPlaylists(
    creatorHandle: String,
    creatorAvatarKey: String,
    allPosts: List<FeedPost>,
    allStories: List<StoryCircle>
): List<UserPlaylistRecord> {
    val cleanHandle = creatorHandle.removePrefix("@").ifBlank { "creator" }
    val matchingPosts = allPosts.filter { it.authorHandle.equals(cleanHandle, ignoreCase = true) }
    val fallbackPosts = if (matchingPosts.isNotEmpty()) matchingPosts else allPosts.take(6)
    val matchingStories = allStories
        .filter { it.authorHandle.equals(cleanHandle, ignoreCase = true) }
        .flatMap { circle ->
            circle.slides.map { it.toPlaylistItemRecord(cleanHandle, cleanHandle, circle.authorAvatarKey) }
        }
    val allItems = (fallbackPosts.map { it.toPlaylistItemRecord() } + matchingStories)
        .distinctBy { it.compositeKey }
    if (allItems.isEmpty()) return emptyList()

    val videoItems = allItems.filter { it.mediaKind == PlaylistMediaKind.VIDEO || it.mediaKind == PlaylistMediaKind.SHORT }
    val mixItems = allItems.take(6)
    return buildList {
        add(
            UserPlaylistRecord(
                id = "creator_pl_highlights_$cleanHandle",
                ownerId = "creator:$cleanHandle",
                ownerHandle = cleanHandle,
                title = "Best of @$cleanHandle",
                description = "Public videos, photos, stories & Shorts from @$cleanHandle.",
                isPublic = true,
                coverImageKey = mixItems.firstOrNull()?.imageKey ?: creatorAvatarKey,
                items = mixItems
            )
        )
        if (videoItems.isNotEmpty()) {
            add(
                UserPlaylistRecord(
                    id = "creator_pl_videos_$cleanHandle",
                    ownerId = "creator:$cleanHandle",
                    ownerHandle = cleanHandle,
                    title = "Videos & Shorts Mix",
                    description = "Watch back-to-back videos and Shorts in Up Next.",
                    isPublic = true,
                    coverImageKey = videoItems.first().imageKey.ifBlank { creatorAvatarKey },
                    items = videoItems.take(8)
                )
            )
        }
    }
}

