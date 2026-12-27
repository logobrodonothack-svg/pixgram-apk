package com.example

import com.example.data.model.PlaylistMediaKind
import com.example.ui.components.MediaDockMode
import com.example.ui.components.QuickMediaChannel
import com.example.ui.components.clampFloatingOffset
import com.example.ui.components.resolveChannelAccentColor
import com.example.ui.components.resolveNextChannel
import com.example.ui.components.toggleDockMode
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaDockUnitTest {

    @Test
    fun mediaDockMode_fromKeyAndToggle_behaveProperly() {
        assertEquals(MediaDockMode.DOCKED_BAR, MediaDockMode.fromKey("docked_bar"))
        assertEquals(MediaDockMode.FLOATING_WINDOW, MediaDockMode.fromKey("floating_window"))
        assertEquals(MediaDockMode.DOCKED_BAR, MediaDockMode.fromKey("unknown"))
        assertEquals(MediaDockMode.FLOATING_WINDOW, toggleDockMode(MediaDockMode.DOCKED_BAR))
        assertEquals(MediaDockMode.DOCKED_BAR, toggleDockMode(MediaDockMode.FLOATING_WINDOW))
    }

    @Test
    fun quickMediaChannels_coverAllFiveKindsWithDistinctColors() {
        val kinds = QuickMediaChannel.entries.map { it.playlistKind }
        assertEquals(
            listOf(
                PlaylistMediaKind.PHOTO,
                PlaylistMediaKind.VIDEO,
                PlaylistMediaKind.SHORT,
                PlaylistMediaKind.STORY,
                PlaylistMediaKind.LIVE
            ),
            kinds
        )
        assertEquals(5, QuickMediaChannel.entries.map { resolveChannelAccentColor(it, isDark = false) }.distinct().size)
        assertEquals(5, QuickMediaChannel.entries.map { resolveChannelAccentColor(it, isDark = true) }.distinct().size)
        assertEquals(QuickMediaChannel.VIDEOS, resolveNextChannel(QuickMediaChannel.PHOTOS))
        assertEquals(QuickMediaChannel.PHOTOS, resolveNextChannel(QuickMediaChannel.LIVE))
    }

    @Test
    fun clampFloatingOffset_keepsWindowWithinBounds() {
        assertEquals(0f to 0f, clampFloatingOffset(-40f, -20f, 200f, 400f))
        assertEquals(200f to 400f, clampFloatingOffset(350f, 900f, 200f, 400f))
        assertEquals(75f to 150f, clampFloatingOffset(75f, 150f, 200f, 400f))
        assertEquals(0f to 0f, clampFloatingOffset(10f, 10f, -5f, -5f))
    }
}
