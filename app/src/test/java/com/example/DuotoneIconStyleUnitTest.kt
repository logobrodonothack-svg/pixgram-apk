package com.example

import com.example.ui.PixgramTab
import com.example.ui.components.DuotoneAccentKind
import com.example.ui.components.PixgramIconStyle
import com.example.ui.components.duotoneColorForKind
import com.example.ui.components.duotoneNavAccentColor
import com.example.ui.components.resolveDuotoneAccentKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DuotoneIconStyleUnitTest {

    @Test
    fun iconStyle_fromEnabled_mapsDuotoneAndClassic() {
        assertEquals(PixgramIconStyle.DUOTONE, PixgramIconStyle.fromEnabled(true))
        assertEquals(PixgramIconStyle.CLASSIC, PixgramIconStyle.fromEnabled(false))
        assertEquals("duotone", PixgramIconStyle.DUOTONE.key)
        assertEquals("classic", PixgramIconStyle.CLASSIC.key)
    }

    @Test
    fun resolveDuotoneAccentKind_mapsSemanticIcons() {
        assertEquals(DuotoneAccentKind.RED, resolveDuotoneAccentKind("Outlined.Videocam"))
        assertEquals(DuotoneAccentKind.RED, resolveDuotoneAccentKind("Outlined.Notifications"))
        assertEquals(DuotoneAccentKind.RED, resolveDuotoneAccentKind("AutoMirrored.Outlined.ExitToApp"))
        assertEquals(DuotoneAccentKind.HEART, resolveDuotoneAccentKind("Outlined.FavoriteBorder"))
        assertEquals(DuotoneAccentKind.INDIGO, resolveDuotoneAccentKind("AutoMirrored.Outlined.PlaylistPlay"))
        assertEquals(DuotoneAccentKind.GREEN, resolveDuotoneAccentKind("Outlined.VerticalAlignBottom"))
        assertEquals(DuotoneAccentKind.GREEN, resolveDuotoneAccentKind("Outlined.VerifiedUser"))
        assertEquals(DuotoneAccentKind.VIOLET, resolveDuotoneAccentKind("Outlined.BookmarkBorder"))
        assertEquals(DuotoneAccentKind.VIOLET, resolveDuotoneAccentKind("Filled.BarChart"))
        assertEquals(DuotoneAccentKind.MAGENTA, resolveDuotoneAccentKind("Filled.AutoAwesome"))
        assertEquals(DuotoneAccentKind.CORAL, resolveDuotoneAccentKind("Outlined.LibraryMusic"))
        assertEquals(DuotoneAccentKind.CORAL, resolveDuotoneAccentKind("Filled.UploadFile"))
        assertEquals(DuotoneAccentKind.AMBER, resolveDuotoneAccentKind("Outlined.CalendarMonth"))
        assertEquals(DuotoneAccentKind.AMBER, resolveDuotoneAccentKind("Outlined.LockReset"))
        assertEquals(DuotoneAccentKind.BLUE, resolveDuotoneAccentKind("Outlined.History"))
        assertEquals(DuotoneAccentKind.BLUE, resolveDuotoneAccentKind("Outlined.Settings"))
    }

    @Test
    fun duotoneNavAccentColors_areDistinctAcrossTabsAndAdaptForDarkTheme() {
        val lightColors = PixgramTab.entries.map { duotoneNavAccentColor(it, isDark = false) }
        val darkColors = PixgramTab.entries.map { duotoneNavAccentColor(it, isDark = true) }

        assertEquals(PixgramTab.entries.size, lightColors.distinct().size)
        assertEquals(PixgramTab.entries.size, darkColors.distinct().size)
        assertNotEquals(
            duotoneColorForKind(DuotoneAccentKind.BLUE, isDark = false),
            duotoneColorForKind(DuotoneAccentKind.BLUE, isDark = true)
        )
    }
}
