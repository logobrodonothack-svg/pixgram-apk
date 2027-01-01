package com.example

import com.example.ui.PixgramTab
import com.example.ui.components.computeVisibleTabs
import com.example.ui.components.liquidGlassTabIndex
import com.example.ui.components.resolveVisibleActiveTab
import org.junit.Assert.assertEquals
import org.junit.Test

class FeedVisibilitySettingsUnitTest {

    @Test
    fun computeVisibleTabs_filtersHiddenAndAllowsEmptyWhenAllHidden() {
        assertEquals(PixgramTab.entries, computeVisibleTabs(emptySet()))

        assertEquals(
            listOf(PixgramTab.HOME, PixgramTab.SUBSCRIPTIONS, PixgramTab.LIBRARY),
            computeVisibleTabs(setOf(PixgramTab.SHORTS, PixgramTab.NOTIFICATIONS))
        )

        assertEquals(
            emptyList<PixgramTab>(),
            computeVisibleTabs(PixgramTab.entries.toSet())
        )
    }

    @Test
    fun resolveVisibleActiveTab_switchesOnlyWhenActiveTabIsHiddenAndAnotherIsVisible() {
        assertEquals(
            PixgramTab.SHORTS,
            resolveVisibleActiveTab(PixgramTab.SHORTS, setOf(PixgramTab.LIBRARY))
        )

        assertEquals(
            PixgramTab.HOME,
            resolveVisibleActiveTab(PixgramTab.SHORTS, setOf(PixgramTab.SHORTS))
        )

        assertEquals(
            PixgramTab.SUBSCRIPTIONS,
            resolveVisibleActiveTab(PixgramTab.HOME, setOf(PixgramTab.HOME, PixgramTab.SHORTS))
        )

        assertEquals(
            PixgramTab.LIBRARY,
            resolveVisibleActiveTab(PixgramTab.LIBRARY, PixgramTab.entries.toSet())
        )
    }

    @Test
    fun liquidGlassTabIndex_usesCompressedVisibleTabIndexAndHandlesEmpty() {
        val visible = computeVisibleTabs(setOf(PixgramTab.HOME, PixgramTab.SHORTS))
        assertEquals(0, liquidGlassTabIndex(PixgramTab.SUBSCRIPTIONS, visible))
        assertEquals(1, liquidGlassTabIndex(PixgramTab.NOTIFICATIONS, visible))
        assertEquals(2, liquidGlassTabIndex(PixgramTab.LIBRARY, visible))
        assertEquals(0, liquidGlassTabIndex(PixgramTab.HOME, visible))
        assertEquals(0, liquidGlassTabIndex(PixgramTab.LIBRARY, emptyList()))
    }
}
