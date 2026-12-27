package com.example.data

import com.example.data.model.CommentItem
import com.example.data.model.CreatorSpotlight
import com.example.data.model.FeedPost
import com.example.data.model.NoteBubble
import com.example.data.model.PostItem
import com.example.data.model.StoryCircle
import com.example.data.model.StorySlide

object StarterShowcase {
    const val ASSET_COFFEE = "asset:coffee"
    const val ASSET_COAST = "asset:coast"
    const val ASSET_ARCHITECTURE = "asset:architecture"
    const val ASSET_NEON = "asset:neon"
    const val ASSET_MAR10_BANNER = "asset:mar10_banner"
    const val ASSET_MAR10_WALLPAPER = "asset:mar10_wallpaper"
    const val ASSET_USA_ANTHEM = "asset:usa_anthem"
    const val AUDIO_USA_ANTHEM = "raw://star_spangled_banner_usa"
    const val VIDEO_USA_ANTHEM = "raw://star_spangled_banner_lyrics_video"

    const val USA_ANTHEM_SONG_TITLE =
        "The Star-Spangled Banner — National Anthem of the United States of America (Lyrics)"
    const val USA_ANTHEM_SHORT_TITLE = "The Star-Spangled Banner (U.S. National Anthem)"
    const val USA_ANTHEM_ARTIST = "usa_heritage"
    const val USA_ANTHEM_LYRICIST = "Francis Scott Key (1814) • Public Domain"
    const val USA_ANTHEM_STORY_CAPTION =
        "O say can you see, by the dawn's early light — The Star-Spangled Banner (Lyrics)"

    data class AnthemLyricCue(
        val startMs: Int,
        val endMs: Int,
        val line: String
    )

    data class AnthemStanza(
        val number: Int,
        val label: String,
        val lines: List<String>
    )

    val STAR_SPANGLED_BANNER_TIMED_LINES: List<AnthemLyricCue> = listOf(
        AnthemLyricCue(0, 3500, "O say can you see, by the dawn's early light,"),
        AnthemLyricCue(3500, 7000, "What so proudly we hailed at the twilight's last gleaming,"),
        AnthemLyricCue(7000, 10500, "Whose broad stripes and bright stars"),
        AnthemLyricCue(10500, 14000, "through the perilous fight,"),
        AnthemLyricCue(14000, 17500, "O'er the ramparts we watched,"),
        AnthemLyricCue(17500, 21000, "were so gallantly streaming?"),
        AnthemLyricCue(21000, 24500, "And the rocket's red glare,"),
        AnthemLyricCue(24500, 28000, "the bombs bursting in air,"),
        AnthemLyricCue(28000, 31500, "Gave proof through the night"),
        AnthemLyricCue(31500, 35000, "that our flag was still there;"),
        AnthemLyricCue(35000, 38500, "O say does that star-spangled"),
        AnthemLyricCue(38500, 42000, "banner yet wave"),
        AnthemLyricCue(42000, 46500, "O'er the land of the free"),
        AnthemLyricCue(46500, 56000, "and the home of the brave?")
    )

    val STAR_SPANGLED_BANNER_STANZAS: List<AnthemStanza> = listOf(
        AnthemStanza(
            number = 1,
            label = "Verse 1",
            lines = listOf(
                "O say can you see, by the dawn's early light,",
                "What so proudly we hailed at the twilight's last gleaming,",
                "Whose broad stripes and bright stars through the perilous fight,",
                "O'er the ramparts we watched, were so gallantly streaming?",
                "And the rocket's red glare, the bombs bursting in air,",
                "Gave proof through the night that our flag was still there;",
                "O say does that star-spangled banner yet wave",
                "O'er the land of the free and the home of the brave?"
            )
        ),
        AnthemStanza(
            number = 2,
            label = "Verse 2",
            lines = listOf(
                "On the shore dimly seen through the mists of the deep,",
                "Where the foe's haughty host in dread silence reposes,",
                "What is that which the breeze, o'er the towering steep,",
                "As it fitfully blows, half conceals, half discloses?",
                "Now it catches the gleam of the morning's first beam,",
                "In full glory reflected now shines in the stream:",
                "'Tis the star-spangled banner, O! long may it wave",
                "O'er the land of the free and the home of the brave."
            )
        ),
        AnthemStanza(
            number = 3,
            label = "Verse 3",
            lines = listOf(
                "And where is that band who so vauntingly swore",
                "That the havoc of war and the battle's confusion,",
                "A home and a country, should leave us no more?",
                "Their blood has washed out their foul footsteps' pollution.",
                "No refuge could save the hireling and slave",
                "From the terror of flight, or the gloom of the grave:",
                "And the star-spangled banner in triumph doth wave,",
                "O'er the land of the free and the home of the brave."
            )
        ),
        AnthemStanza(
            number = 4,
            label = "Verse 4",
            lines = listOf(
                "O thus be it ever, when freemen shall stand",
                "Between their loved home and the war's desolation.",
                "Blest with vict'ry and peace, may the Heav'n rescued land",
                "Praise the Power that hath made and preserved us a nation!",
                "Then conquer we must, when our cause it is just,",
                "And this be our motto: 'In God is our trust.'",
                "And the star-spangled banner in triumph shall wave",
                "O'er the land of the free and the home of the brave!"
            )
        )
    )

    fun isUsNationalAnthemTrack(titleOrText: String, uriOrKey: String = ""): Boolean {
        val text = titleOrText.lowercase()
        val uri = uriOrKey.lowercase()
        return text.contains("star-spangled banner") ||
            text.contains("star spangled banner") ||
            text.contains("national anthem of the united states") ||
            uri == AUDIO_USA_ANTHEM.lowercase() ||
            uri == VIDEO_USA_ANTHEM.lowercase() ||
            uri == ASSET_USA_ANTHEM.lowercase() ||
            uri.contains("star_spangled_banner")
    }

    fun lyricCueForProgress(fraction: Float): String {
        val clamped = fraction.coerceIn(0f, 1f)
        val positionMs = (clamped * 56_000f).toInt()
        return STAR_SPANGLED_BANNER_TIMED_LINES.firstOrNull { cue ->
            positionMs >= cue.startMs && positionMs < cue.endMs
        }?.line ?: STAR_SPANGLED_BANNER_TIMED_LINES.last().line
    }

    val creators: List<CreatorSpotlight> = listOf(
        CreatorSpotlight(
            handle = "atelier_milan",
            displayName = "Atelier Milan",
            avatarKey = ASSET_COFFEE,
            tagline = "Morning rituals & slow espresso"
        ),
        CreatorSpotlight(
            handle = "coastal_lens",
            displayName = "Elena Rossi",
            avatarKey = ASSET_COAST,
            tagline = "35mm Mediterranean travelogues"
        ),
        CreatorSpotlight(
            handle = "brutal_forms",
            displayName = "Studio Solis",
            avatarKey = ASSET_ARCHITECTURE,
            tagline = "Sunlit concrete & light studies"
        ),
        CreatorSpotlight(
            handle = "tokyo_frames",
            displayName = "Kenji Sato",
            avatarKey = ASSET_NEON,
            tagline = "Rain-soaked neon & street cinema"
        ),
        CreatorSpotlight(
            handle = USA_ANTHEM_ARTIST,
            displayName = "U.S. Heritage Archives",
            avatarKey = ASSET_USA_ANTHEM,
            tagline = "National Anthem of the United States of America • Official Lyrics"
        )
    )

    val starterPosts: List<FeedPost> = listOf(
        FeedPost(
            id = "starter_post_coffee",
            authorId = "starter_atelier_milan",
            authorHandle = "atelier_milan",
            authorName = "Atelier Milan",
            authorAvatarKey = ASSET_COFFEE,
            caption = "Golden morning light across travertine and ceremonial matcha. Slow mornings set the cadence for the week.",
            location = "Brera, Milan",
            mediaType = PostItem.MEDIA_PHOTO,
            imageKey = ASSET_COFFEE,
            likesCount = 1284L,
            commentsCount = 24L,
            createdAt = null,
            isCommunityPost = false,
            isLiked = false,
            isBookmarked = false,
            isSubscribed = false,
            timeLabel = "2h"
        ),
        FeedPost(
            id = "starter_short_coast",
            authorId = "starter_coastal_lens",
            authorHandle = "coastal_lens",
            authorName = "Elena Rossi",
            authorAvatarKey = ASSET_COAST,
            caption = "Chasing the last golden reflections along the Amalfi cliffs. Shot on 35mm Portra. #amalfi #shorts",
            location = "Ravello, Amalfi Coast",
            mediaType = PostItem.MEDIA_SHORT,
            imageKey = ASSET_COAST,
            likesCount = 4920L,
            commentsCount = 87L,
            createdAt = null,
            isCommunityPost = false,
            isLiked = false,
            isBookmarked = false,
            isSubscribed = false,
            timeLabel = "4h",
            soundTitle = "Original sound - coastal_lens",
            soundAuthorHandle = "coastal_lens",
            filterPreset = "WARM_SUNSET",
            effectPreset = "CINEMA_BARS",
            overlayText = "Golden Hour on 35mm",
            overlayTextStyle = "WHITE_PILL",
            overlaySticker = "🌅 Sunset"
        ),
        FeedPost(
            id = "starter_post_architecture",
            authorId = "starter_brutal_forms",
            authorHandle = "brutal_forms",
            authorName = "Studio Solis",
            authorAvatarKey = ASSET_ARCHITECTURE,
            caption = "Geometry and quiet olive shade inside the south courtyard at noon.",
            location = "Valencia, Spain",
            mediaType = PostItem.MEDIA_PHOTO,
            imageKey = ASSET_ARCHITECTURE,
            likesCount = 2150L,
            commentsCount = 41L,
            createdAt = null,
            isCommunityPost = false,
            isLiked = false,
            isBookmarked = false,
            isSubscribed = false,
            timeLabel = "7h"
        ),
        FeedPost(
            id = "starter_short_neon",
            authorId = "starter_tokyo_frames",
            authorHandle = "tokyo_frames",
            authorName = "Kenji Sato",
            authorAvatarKey = ASSET_NEON,
            caption = "Midnight rain in Shinjuku alleys—warm lanterns reflected on wet stone. #tokyo #neon",
            location = "Shinjuku, Tokyo",
            mediaType = PostItem.MEDIA_SHORT,
            imageKey = ASSET_NEON,
            likesCount = 7340L,
            commentsCount = 112L,
            createdAt = null,
            isCommunityPost = false,
            isLiked = false,
            isBookmarked = false,
            isSubscribed = false,
            timeLabel = "11h",
            soundTitle = "Original sound - tokyo_frames",
            soundAuthorHandle = "tokyo_frames",
            filterPreset = "NEON_POP",
            effectPreset = "GLOW",
            overlayText = "Shinjuku After Rain",
            overlayTextStyle = "DARK_PILL",
            overlaySticker = "🔥 On Fire"
        ),
        FeedPost(
            id = "starter_short_courtyard_remix",
            authorId = "starter_brutal_forms",
            authorHandle = "brutal_forms",
            authorName = "Studio Solis",
            authorAvatarKey = ASSET_ARCHITECTURE,
            caption = "Remix angle: sunlit arches paired with coastal_lens film sound. #remix #architecture",
            location = "Valencia, Spain",
            mediaType = PostItem.MEDIA_SHORT,
            imageKey = ASSET_ARCHITECTURE,
            likesCount = 3180L,
            commentsCount = 54L,
            createdAt = null,
            isCommunityPost = false,
            isLiked = false,
            isBookmarked = false,
            isSubscribed = false,
            timeLabel = "14h",
            soundTitle = "Original sound - coastal_lens",
            soundAuthorHandle = "coastal_lens",
            soundArtworkUrl = ASSET_COAST,
            filterPreset = "VIVID_FILM",
            effectPreset = "VIGNETTE",
            overlayText = "Architectural Remix",
            overlayTextStyle = "ACCENT_BANNER",
            overlaySticker = "✨ Golden",
            remixSourcePostId = "starter_short_coast",
            remixAuthorHandle = "coastal_lens"
        ),
        FeedPost(
            id = "starter_video_usa_anthem",
            authorId = "starter_usa_heritage",
            authorHandle = USA_ANTHEM_ARTIST,
            authorName = "U.S. Heritage Archives",
            authorAvatarKey = ASSET_USA_ANTHEM,
            caption = "The Star-Spangled Banner — National Anthem of the United States of America (Lyrics Video). O say can you see, by the dawn's early light... Tap Lyrics to read all 4 verses.",
            location = "Fort McHenry, Baltimore",
            mediaType = PostItem.MEDIA_VIDEO,
            imageKey = ASSET_USA_ANTHEM,
            videoUrl = VIDEO_USA_ANTHEM,
            externalSource = PostItem.SOURCE_GALLERY,
            likesCount = 17760L,
            commentsCount = 248L,
            createdAt = null,
            isCommunityPost = false,
            isLiked = false,
            isBookmarked = false,
            isSubscribed = false,
            timeLabel = "1h",
            soundTitle = USA_ANTHEM_SONG_TITLE,
            soundAuthorHandle = USA_ANTHEM_ARTIST,
            soundSource = PostItem.SOUND_ORIGINAL,
            soundPreviewUrl = AUDIO_USA_ANTHEM,
            soundArtworkUrl = ASSET_USA_ANTHEM
        ),
        FeedPost(
            id = "starter_short_usa_anthem",
            authorId = "starter_usa_heritage",
            authorHandle = USA_ANTHEM_ARTIST,
            authorName = "U.S. Heritage Archives",
            authorAvatarKey = ASSET_USA_ANTHEM,
            caption = "National Anthem of the United States of America (Lyrics) — The Star-Spangled Banner #USA #NationalAnthem #Lyrics",
            location = "Washington, D.C.",
            mediaType = PostItem.MEDIA_SHORT,
            imageKey = ASSET_USA_ANTHEM,
            videoUrl = VIDEO_USA_ANTHEM,
            externalSource = PostItem.SOURCE_GALLERY,
            likesCount = 24500L,
            commentsCount = 412L,
            createdAt = null,
            isCommunityPost = false,
            isLiked = false,
            isBookmarked = false,
            isSubscribed = false,
            timeLabel = "3h",
            soundTitle = USA_ANTHEM_SONG_TITLE,
            soundAuthorHandle = USA_ANTHEM_ARTIST,
            soundSource = PostItem.SOUND_ORIGINAL,
            soundPreviewUrl = AUDIO_USA_ANTHEM,
            soundArtworkUrl = ASSET_USA_ANTHEM,
            overlayText = "The Star-Spangled Banner",
            overlayTextStyle = "ACCENT_BANNER",
            overlaySticker = "🇺🇸 Lyrics"
        )
    )

    val starterComments: Map<String, List<CommentItem>> = mapOf(
        "starter_post_coffee" to listOf(
            CommentItem(
                id = "sc_1",
                postId = "starter_post_coffee",
                authorId = "starter_coastal_lens",
                authorHandle = "coastal_lens",
                text = "The morning shadow lines on that travertine are unreal.",
                gifKey = "gif:coffee_time",
                gifLabel = "Coffee"
            ),
            CommentItem(
                id = "sc_2",
                postId = "starter_post_coffee",
                authorId = "starter_brutal_forms",
                authorHandle = "brutal_forms",
                text = "Saving this for our studio moodboard."
            )
        ),
        "starter_short_coast" to listOf(
            CommentItem(
                id = "sc_3",
                postId = "starter_short_coast",
                authorId = "starter_tokyo_frames",
                authorHandle = "tokyo_frames",
                text = "Color grading feels straight out of a classic film reel.",
                gifKey = "gif:camera_flash",
                gifLabel = "35mm"
            )
        ),
        "starter_post_architecture" to listOf(
            CommentItem(
                id = "sc_4",
                postId = "starter_post_architecture",
                authorId = "starter_atelier_milan",
                authorHandle = "atelier_milan",
                text = "Pure serenity. That olive tree placement is perfection."
            )
        ),
        "starter_short_neon" to listOf(
            CommentItem(
                id = "sc_5",
                postId = "starter_short_neon",
                authorId = "starter_coastal_lens",
                authorHandle = "coastal_lens",
                text = "Rain reflections never miss in Tokyo!",
                gifKey = "gif:fire",
                gifLabel = "On Fire"
            )
        ),
        "starter_video_usa_anthem" to listOf(
            CommentItem(
                id = "sc_6",
                postId = "starter_video_usa_anthem",
                authorId = "starter_coastal_lens",
                authorHandle = "coastal_lens",
                text = "Love having the synchronized lyrics video and full 4 verses right in Pixgram!",
                gifKey = "gif:usa_flag",
                gifLabel = "USA Anthem"
            )
        ),
        "starter_short_usa_anthem" to listOf(
            CommentItem(
                id = "sc_7",
                postId = "starter_short_usa_anthem",
                authorId = "starter_atelier_milan",
                authorHandle = "atelier_milan",
                text = "Such a crisp instrumental and lyric visual.",
                gifKey = "gif:sparkle",
                gifLabel = "Golden"
            )
        )
    )

    data class StoryGifStickerPreset(
        val key: String,
        val label: String,
        val glyph: String,
        val accentHex: Long
    )

    val gifStickerPresets: List<StoryGifStickerPreset> = listOf(
        StoryGifStickerPreset("gif:fire", "On Fire", "🔥", 0xFFFF5722),
        StoryGifStickerPreset("gif:heart_eyes", "Love It", "😍", 0xFFE91E63),
        StoryGifStickerPreset("gif:sparkle", "Golden", "✨", 0xFFFFB300),
        StoryGifStickerPreset("gif:100", "100%", "💯", 0xFFD32F2F),
        StoryGifStickerPreset("gif:coffee_time", "Coffee", "☕", 0xFF6D4C41),
        StoryGifStickerPreset("gif:sunset_vibes", "Sunset", "🌅", 0xFFFF7043),
        StoryGifStickerPreset("gif:camera_flash", "35mm", "📸", 0xFF3949AB),
        StoryGifStickerPreset("gif:party", "Vibes", "🎉", 0xFF8E24AA),
        StoryGifStickerPreset("gif:mar10_coin", "MAR10 Coin", "🪙", 0xFFF59E0B),
        StoryGifStickerPreset("gif:mar10_star", "Power Star", "⭐", 0xFFEAB308),
        StoryGifStickerPreset("gif:mar10_kart", "MAR10 Race", "🏎️", 0xFFE53935),
        StoryGifStickerPreset("gif:usa_flag", "USA Anthem", "🇺🇸", 0xFF1D4ED8)
    )

    val moodStickerPresets: List<String> = listOf(
        "☕ Cozy Morning",
        "✨ Golden Hour",
        "🎧 On Repeat",
        "🌊 Coastal Breeze",
        "🎬 Behind the Scenes",
        "🎮 MAR10 Day",
        "🍄 Power-Up Mode",
        "🪙 Coin Run",
        "🇺🇸 Star-Spangled Banner"
    )

    val bannerBackgroundPresets: List<Pair<String, String>> = listOf(
        ASSET_MAR10_BANNER to "MAR10 Day",
        ASSET_USA_ANTHEM to "Star-Spangled Dawn",
        ASSET_COAST to "Amalfi Coast",
        ASSET_NEON to "Tokyo Neon",
        ASSET_ARCHITECTURE to "Courtyard",
        ASSET_COFFEE to "Milan Espresso"
    )

    val messagesWallpaperPresets: List<Pair<String, String>> = listOf(
        ASSET_MAR10_WALLPAPER to "MAR10 Night",
        ASSET_MAR10_BANNER to "MAR10 Arcade",
        ASSET_USA_ANTHEM to "Star-Spangled Dawn",
        ASSET_NEON to "Tokyo Rain",
        ASSET_COAST to "Amalfi Sea",
        ASSET_ARCHITECTURE to "Studio Shade",
        ASSET_COFFEE to "Warm Roast"
    )

    val starterNotes: List<NoteBubble> = listOf(
        NoteBubble(
            id = "starter_note_mar10",
            authorId = "starter_tokyo_frames",
            authorHandle = "tokyo_frames",
            authorName = "Kenji Sato",
            authorAvatarKey = ASSET_NEON,
            text = "Happy MAR10 Day! 16-bit Arcade speedrun tonight",
            emoji = "🎮",
            musicTitle = "MAR10 Retro Chiptune Beat (8-Bit)",
            musicArtist = "arcade_remix",
            musicSource = PostItem.SOUND_ORIGINAL,
            musicArtworkKey = ASSET_MAR10_BANNER,
            gifKey = "gif:mar10_coin",
            gifLabel = "MAR10 Coin",
            mediaKind = PostItem.MEDIA_PHOTO,
            mediaKey = ASSET_MAR10_BANNER,
            timeLabel = "15m"
        ),
        NoteBubble(
            id = "starter_note_atelier",
            authorId = "starter_atelier_milan",
            authorHandle = "atelier_milan",
            authorName = "Atelier Milan",
            authorAvatarKey = ASSET_COFFEE,
            text = "First espresso pull before studio shoots",
            emoji = "☕",
            musicTitle = "Morning Espresso Tape (35mm)",
            musicArtist = "atelier_milan",
            musicSource = PostItem.SOUND_ORIGINAL,
            musicArtworkKey = ASSET_COFFEE,
            timeLabel = "1h"
        ),
        NoteBubble(
            id = "starter_note_coastal",
            authorId = "starter_coastal_lens",
            authorHandle = "coastal_lens",
            authorName = "Elena Rossi",
            authorAvatarKey = ASSET_COAST,
            text = "35mm roll just came back from Ravello!",
            emoji = "🌊",
            gifKey = "gif:camera_flash",
            gifLabel = "35mm",
            mediaKind = PostItem.MEDIA_PHOTO,
            mediaKey = ASSET_COAST,
            timeLabel = "2h"
        ),
        NoteBubble(
            id = "starter_note_solis",
            authorId = "starter_brutal_forms",
            authorHandle = "brutal_forms",
            authorName = "Studio Solis",
            authorAvatarKey = ASSET_ARCHITECTURE,
            text = "Chasing golden hour shadows on concrete",
            emoji = "✨",
            musicTitle = "Sunlit Courtyard Acoustic",
            musicArtist = "brutal_forms",
            musicSource = PostItem.SOUND_ORIGINAL,
            musicArtworkKey = ASSET_ARCHITECTURE,
            timeLabel = "4h"
        )
    )

    val starterStories: List<StoryCircle> = listOf(
        StoryCircle(
            id = "story_atelier_milan",
            authorHandle = "atelier_milan",
            authorAvatarKey = ASSET_COFFEE,
            slides = listOf(
                StorySlide(
                    id = "s_coffee_1",
                    imageKey = ASSET_COFFEE,
                    caption = "9:15 AM — First pour in Brera",
                    timeLabel = "2h",
                    musicTitle = "Morning Espresso Tape (35mm)",
                    musicArtist = "atelier_milan",
                    musicSource = PostItem.SOUND_ORIGINAL,
                    musicArtworkKey = ASSET_COFFEE,
                    pollQuestion = "Morning brew pick?",
                    pollOptionA = "Cortado ☕",
                    pollOptionB = "Iced Matcha 🍵",
                    pollVotesA = 34L,
                    pollVotesB = 22L,
                    gifStickerKey = "gif:coffee_time",
                    gifStickerLabel = "Coffee",
                    locationSticker = "Brera, Milan",
                    moodSticker = "☕ Cozy Morning"
                )
            )
        ),
        StoryCircle(
            id = "story_coastal_lens",
            authorHandle = "coastal_lens",
            authorAvatarKey = ASSET_COAST,
            slides = listOf(
                StorySlide(
                    id = "s_coast_1",
                    imageKey = ASSET_COAST,
                    caption = "Cliffside light before sunset",
                    timeLabel = "4h",
                    musicTitle = "Original sound - coastal_lens",
                    musicArtist = "coastal_lens",
                    musicSource = PostItem.SOUND_ORIGINAL,
                    musicArtworkKey = ASSET_COAST,
                    questionPrompt = "Where should I shoot 35mm next?",
                    linkUrl = "https://pixgram.app/coastal-presets",
                    linkLabel = "35mm Film Lookbook",
                    mentionSticker = "@atelier_milan",
                    locationSticker = "Ravello, Amalfi Coast"
                )
            )
        ),
        StoryCircle(
            id = "story_brutal_forms",
            authorHandle = "brutal_forms",
            authorAvatarKey = ASSET_ARCHITECTURE,
            slides = listOf(
                StorySlide(
                    id = "s_arch_1",
                    imageKey = ASSET_ARCHITECTURE,
                    caption = "Midday shadow study",
                    timeLabel = "6h",
                    musicTitle = "Sunlit Courtyard Acoustic",
                    musicArtist = "brutal_forms",
                    musicSource = PostItem.SOUND_ORIGINAL,
                    musicArtworkKey = ASSET_ARCHITECTURE,
                    pollQuestion = "Shadow angle preference?",
                    pollOptionA = "High Noon",
                    pollOptionB = "Golden Hour",
                    pollVotesA = 19L,
                    pollVotesB = 41L,
                    gifStickerKey = "gif:sparkle",
                    gifStickerLabel = "Golden"
                )
            )
        ),
        StoryCircle(
            id = "story_tokyo_frames",
            authorHandle = "tokyo_frames",
            authorAvatarKey = ASSET_NEON,
            slides = listOf(
                StorySlide(
                    id = "s_neon_1",
                    imageKey = ASSET_NEON,
                    caption = "After the rain in Shinjuku",
                    timeLabel = "9h",
                    musicTitle = "Original sound - tokyo_frames",
                    musicArtist = "tokyo_frames",
                    musicSource = PostItem.SOUND_ORIGINAL,
                    musicArtworkKey = ASSET_NEON,
                    gifStickerKey = "gif:camera_flash",
                    gifStickerLabel = "35mm",
                    questionPrompt = "Favorite night lens focal length?",
                    locationSticker = "Shinjuku, Tokyo",
                    moodSticker = "🎧 On Repeat"
                )
            )
        ),
        StoryCircle(
            id = "story_usa_heritage",
            authorHandle = USA_ANTHEM_ARTIST,
            authorAvatarKey = ASSET_USA_ANTHEM,
            slides = listOf(
                StorySlide(
                    id = "s_usa_anthem_1",
                    imageKey = ASSET_USA_ANTHEM,
                    caption = USA_ANTHEM_STORY_CAPTION,
                    timeLabel = "1h",
                    mediaKind = PostItem.MEDIA_VIDEO,
                    videoUrl = VIDEO_USA_ANTHEM,
                    externalSource = PostItem.SOURCE_GALLERY,
                    musicTitle = USA_ANTHEM_SONG_TITLE,
                    musicArtist = USA_ANTHEM_ARTIST,
                    musicSource = PostItem.SOUND_ORIGINAL,
                    musicPreviewUrl = AUDIO_USA_ANTHEM,
                    musicArtworkKey = ASSET_USA_ANTHEM,
                    gifStickerKey = "gif:usa_flag",
                    gifStickerLabel = "USA Anthem",
                    locationSticker = "Fort McHenry, Baltimore",
                    moodSticker = "🇺🇸 Star-Spangled Banner"
                )
            )
        )
    )

    fun monthlyArchivedStoriesFor(
        handle: String,
        avatarKey: String = ASSET_COFFEE
    ): List<StoryCircle> {
        val buckets = listOf(
            Triple(6, ASSET_ARCHITECTURE, "Golden light & quiet courtyard shadows"),
            Triple(5, ASSET_NEON, "Late evening neon reflections after rain"),
            Triple(4, ASSET_COAST, "Mediterranean cliffside trail on 35mm"),
            Triple(3, ASSET_COFFEE, "Morning pour & warm travertine textures"),
            Triple(2, ASSET_ARCHITECTURE, "Architectural lines & studio moodboard"),
            Triple(1, ASSET_COAST, "Sunset breeze overlooking the water")
        )
        return buckets.map { (monthsAgo, asset, caption) ->
            val label = if (monthsAgo == 1) {
                "Stories 1 month ago"
            } else {
                "Stories $monthsAgo months ago"
            }
            val musicTrack = when (monthsAgo) {
                1 -> "Original sound - coastal_lens"
                3 -> "Morning Espresso Tape (35mm)"
                5 -> "Original sound - tokyo_frames"
                else -> ""
            }
            StoryCircle(
                id = "archive_${handle}_${monthsAgo}m",
                authorHandle = label,
                authorAvatarKey = avatarKey.ifBlank { asset },
                slides = listOf(
                    StorySlide(
                        id = "arch_slide_${handle}_${monthsAgo}m_1",
                        imageKey = asset,
                        caption = "@$handle • $caption",
                        timeLabel = if (monthsAgo == 1) "1 month ago" else "$monthsAgo months ago",
                        musicTitle = musicTrack,
                        musicArtist = if (musicTrack.isNotBlank()) handle else "",
                        musicSource = if (musicTrack.isNotBlank()) PostItem.SOUND_ORIGINAL else "",
                        musicArtworkKey = if (musicTrack.isNotBlank()) asset else "",
                        gifStickerKey = if (monthsAgo % 2 == 0) "gif:sparkle" else "",
                        gifStickerLabel = if (monthsAgo % 2 == 0) "Golden" else "",
                        pollQuestion = if (monthsAgo == 2) "Keep this frame in Highlights?" else "",
                        pollOptionA = if (monthsAgo == 2) "Yes, save it!" else "",
                        pollOptionB = if (monthsAgo == 2) "Share another" else "",
                        pollVotesA = if (monthsAgo == 2) 14L else 0L,
                        pollVotesB = if (monthsAgo == 2) 3L else 0L,
                        moodSticker = if (monthsAgo == 4) "🌊 Coastal Breeze" else ""
                    )
                ),
                isViewed = monthsAgo > 2
            )
        }
    }

    fun starterHighlightsFor(
        handle: String,
        avatarKey: String = ASSET_COFFEE
    ): List<com.example.data.model.StoryHighlight> {
        val clean = handle.ifBlank { "creator" }
        val primaryAsset = when (clean.lowercase()) {
            "coastal_lens" -> ASSET_COAST
            "brutal_forms" -> ASSET_ARCHITECTURE
            "tokyo_frames" -> ASSET_NEON
            else -> avatarKey.ifBlank { ASSET_COFFEE }
        }
        return listOf(
            com.example.data.model.StoryHighlight(
                id = "starter_hl_${clean}_featured",
                authorHandle = clean,
                title = "Highlights",
                coverImageKey = primaryAsset,
                slides = listOf(
                    StorySlide(
                        id = "shl_${clean}_1",
                        imageKey = primaryAsset,
                        caption = "@$clean • Favorite visual moments",
                        timeLabel = "Highlight",
                        musicTitle = "Morning Espresso Tape (35mm)",
                        musicArtist = clean,
                        musicSource = PostItem.SOUND_ORIGINAL,
                        musicArtworkKey = primaryAsset,
                        gifStickerKey = "gif:sparkle",
                        gifStickerLabel = "Golden"
                    ),
                    StorySlide(
                        id = "shl_${clean}_2",
                        imageKey = ASSET_ARCHITECTURE,
                        caption = "@$clean • Behind the lens",
                        timeLabel = "Highlight",
                        locationSticker = "Studio"
                    )
                )
            ),
            com.example.data.model.StoryHighlight(
                id = "starter_hl_${clean}_studio",
                authorHandle = clean,
                title = "Studio",
                coverImageKey = ASSET_NEON,
                slides = listOf(
                    StorySlide(
                        id = "shl_${clean}_3",
                        imageKey = ASSET_NEON,
                        caption = "@$clean • Late studio session",
                        timeLabel = "Highlight",
                        musicTitle = "Original sound - tokyo_frames",
                        musicArtist = clean,
                        musicSource = PostItem.SOUND_ORIGINAL,
                        musicArtworkKey = ASSET_NEON,
                        moodSticker = "🎧 On Repeat"
                    )
                )
            )
        )
    }

    data class SoundTrackInfo(
        val title: String,
        val authorHandle: String,
        val coverAssetKey: String,
        val source: String = PostItem.SOUND_ORIGINAL,
        val externalUrl: String = "",
        val previewUrl: String = ""
    )

    val featuredSounds: List<SoundTrackInfo> = listOf(
        SoundTrackInfo(
            title = "Original sound - coastal_lens",
            authorHandle = "coastal_lens",
            coverAssetKey = ASSET_COAST
        ),
        SoundTrackInfo(
            title = "Original sound - tokyo_frames",
            authorHandle = "tokyo_frames",
            coverAssetKey = ASSET_NEON
        ),
        SoundTrackInfo(
            title = "Morning Espresso Tape (35mm)",
            authorHandle = "atelier_milan",
            coverAssetKey = ASSET_COFFEE
        ),
        SoundTrackInfo(
            title = "Sunlit Courtyard Acoustic",
            authorHandle = "brutal_forms",
            coverAssetKey = ASSET_ARCHITECTURE
        ),
        SoundTrackInfo(
            title = "MAR10 Retro Chiptune Beat (8-Bit)",
            authorHandle = "arcade_remix",
            coverAssetKey = ASSET_MAR10_BANNER
        ),
        SoundTrackInfo(
            title = USA_ANTHEM_SONG_TITLE,
            authorHandle = USA_ANTHEM_ARTIST,
            coverAssetKey = ASSET_USA_ANTHEM,
            source = PostItem.SOUND_ORIGINAL,
            previewUrl = AUDIO_USA_ANTHEM
        )
    )

    fun resolveSoundTitle(post: FeedPost): String {
        return post.soundTitle.ifBlank { "Original sound - ${post.authorHandle}" }
    }

    fun resolveSoundAuthor(post: FeedPost): String {
        return post.soundAuthorHandle.ifBlank { post.authorHandle }
    }

    fun resolveSoundSource(post: FeedPost): String {
        return post.soundSource.ifBlank { PostItem.SOUND_ORIGINAL }
    }

    fun resolveSoundArtwork(post: FeedPost): String {
        return post.soundArtworkUrl.ifBlank { post.authorAvatarKey }
    }
}
